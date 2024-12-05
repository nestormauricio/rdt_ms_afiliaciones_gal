package com.gal.afiliaciones.application.service.contractextension.impl;

import com.gal.afiliaciones.application.service.CertificateService;
import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import com.gal.afiliaciones.application.service.contractextension.ContractExtensionService;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.domain.model.AffiliationTerminations;
import com.gal.afiliaciones.domain.model.Card;
import com.gal.afiliaciones.domain.model.Policy;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.CertificateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.ICardRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.policy.PolicyRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.AffiliationTerminationsRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirementreason.RetirementReasonRepository;
import com.gal.afiliaciones.infrastructure.dto.contractextension.ContractExtensionInfoDTO;
import com.gal.afiliaciones.infrastructure.dto.contractextension.ContractExtensionRequest;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;


@Service
@AllArgsConstructor
@Slf4j
public class ContractExtensionServiceImpl implements ContractExtensionService {

    private final AffiliateRepository affiliateRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final PolicyRepository policyRepository;
    private final ICardRepository cardRepository;
    private final CertificateRepository certificateRepository;
    private final GenerateCardAffiliatedService cardAffiliatedService;
    private final CertificateService certificateService;
    private final AffiliationTerminationsRepository retirementAffiliationRepository;

    @Override
    public ContractExtensionInfoDTO getInfoContract(String filedNumber) {

        Optional<Affiliate> affiliate = affiliateRepository.findByFiledNumber(filedNumber);

        if (affiliate.isPresent()) {
            Optional<Affiliation> affiliation = repositoryAffiliation.findByFiledNumber(affiliate.get().getFiledNumber());
            return buildContractExtensionInfoDTO(affiliation.get());

        } else {
            throw new AffiliateNotFoundException("El usuario no tiene contratos registrados en nuestra ARL");
        }
    }

    @Override
    public String saveExtensionContract(ContractExtensionRequest request) {
        Optional<Affiliate> optionalAffiliate = affiliateRepository.findByFiledNumber(request.getFiledNumber());


        Affiliate affiliate = optionalAffiliate.get();
        Optional<Affiliation> optionalAffiliation = repositoryAffiliation.findByFiledNumber(affiliate.getFiledNumber());

        if (optionalAffiliation.isEmpty()) {
            return "Affiliation not found.";
        }

        Affiliation affiliation = optionalAffiliation.get();

        if (!isValidRisk(affiliation)) {
            return "El riesgo de la afiliación no es válido.";
        }

        ContractExtensionInfoDTO contractExtensionInfoDTO = buildContractExtensionInfoDTO(affiliation);

        LocalDate currentEndDate = contractExtensionInfoDTO.getContractEndDate();
        LocalDate newEndDate = request.getContractEndDate();

        if (!validateEndDate(currentEndDate, newEndDate).isEmpty()) {
            return "La fecha seleccionada esta errada, valida e intenta nuevamente";
        }

        Optional<Policy> policy = policyRepository.findById(affiliate.getIdPolicy());
        if (policy.isPresent()) {
            policy.get().setEffectiveDateFrom(newEndDate);
            policyRepository.save(policy.get());
        }

        deleteCardAndCertificate(affiliate);

        cardAffiliatedService.createCardWithoutOtp(affiliate.getFiledNumber(), affiliate.getDocumentNumber(), affiliate.getDocumentType());
        certificateService.createCertificate(affiliate);

        retirementAffiliationRepository.save(AffiliationTerminations.builder()
                .idAfiliation(affiliate.getIdAffiliate())
                .idAfiliationDetal(affiliation.getId())
                .dateTermination(newEndDate)
                .build());

        //TODO reportar al SAT
        return "Modificación exitosa, Tu modificación de fecha fin de contrato se ha registrado correctamente.";

    }

    private void deleteCardAndCertificate(Affiliate affiliate) {
        Optional<Card> card = cardRepository.findByFiledNumberAndCompany(affiliate.getFiledNumber(), affiliate.getCompany());
        if (card.isPresent()) {
            cardRepository.delete(card.get());
        }

        Optional<Certificate> certificate = certificateRepository.findByFiledNumberAndCompany(affiliate.getFiledNumber(), affiliate.getCompany());
        if (certificate.isPresent()) {
            certificateRepository.delete(certificate.get());
        }
    }


    private ContractExtensionInfoDTO buildContractExtensionInfoDTO(Affiliation affiliation) {
        return ContractExtensionInfoDTO.builder()
                .contractStartDate(affiliation.getContractStartDate())
                .contractEndDate(affiliation.getContractEndDate())
                .contractType(affiliation.getContractType())
                .contractQuality(affiliation.getContractQuality())
                .contractTrasnport(affiliation.getTransportSupply())
                .contractDuration(affiliation.getContractDuration())
                .journeyEstablishment(affiliation.getJourneyEstablished())
                .contractMonthlyValue(affiliation.getContractMonthlyValue())
                .build();
    }

    private boolean isValidRisk(Affiliation affiliation) {
        return Stream.of("1", "2", "3").anyMatch(affiliation.getRisk()::contains);
    }

    private String validateEndDate(LocalDate currentEndDate, LocalDate newEndDate) {
        if (newEndDate.isEqual(currentEndDate)) {
            return "La fecha de fin del contrato no puede ser igual a la fecha actual.";
        }

        if (!newEndDate.isAfter(currentEndDate)) {
            return "La nueva fecha de fin del contrato debe ser al menos un día posterior a la fecha actual.";
        }

        if (newEndDate.isAfter(currentEndDate.plusMonths(6))) {
            return "La nueva fecha de fin del contrato no puede ser más de seis meses posterior a la fecha actual.";
        }

        return "";
    }


}

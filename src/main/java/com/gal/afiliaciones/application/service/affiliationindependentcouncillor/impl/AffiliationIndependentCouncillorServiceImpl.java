package com.gal.afiliaciones.application.service.affiliationindependentcouncillor.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.application.service.affiliationindependentcouncillor.AffiliationIndependentCouncillorService;
import com.gal.afiliaciones.application.service.affiliationtaxidriverindependent.impl.AffiliationTaxiDriverIndependentServiceImpl;
import com.gal.afiliaciones.config.ex.Error;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationAlreadyExistsError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.affiliation.WSConsultIndependentWorkerFound;
import com.gal.afiliaciones.domain.model.Occupation;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ConsultIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ResponseConsultWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AffiliationIndependentCouncillorServiceImpl implements AffiliationIndependentCouncillorService {

    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final AffiliateRepository affiliateRepository;
    private final AffiliationTaxiDriverIndependentServiceImpl taxiDriverIndependentService;
    private final GenericWebClient webClient;

    private static final List<Long> arrayCausal = new ArrayList<>(Arrays.asList(0L, 1L, 2L));
    private static final List<String> excludedOccupations = Arrays.asList(
            "0510", "0520", "0899", "0610", "0620", "0721", "0710", "0722", "0723", "0729", "0811", "0812", "0891",
            "0892", "0820", "0899", "9700");

    @Override
    public AffiliationTaxiDriverIndependentCreateDTO createAffiliationStep1(AffiliationTaxiDriverIndependentCreateDTO dto){
        try {
            Affiliation affiliation = new Affiliation();
            if(dto.getAffiliationId() == 0) {
                // Valida si existe una afiliacion de independiente activa
                List<Affiliate> affiliateExists = findAffiliationIndependentActive(
                        dto.getIdentificationDocumentType(), dto.getIdentificationDocumentNumber());

                if (!affiliateExists.isEmpty()) {
                    throw new AffiliationAlreadyExistsError(Error.Type.AFFILIATE_IDEPENDENT_EXIST);
                } else {
                    //Consultar SAT para saber si el usuario se puede afiliacion
                    ConsultIndependentWorkerDTO consultIndependentWorkerDTO = new ConsultIndependentWorkerDTO();
                    consultIndependentWorkerDTO.setWorkerDocumentType(dto.getIdentificationDocumentType());
                    consultIndependentWorkerDTO.setWorkerDocumentNumber(dto.getIdentificationDocumentNumber());
                    ResponseConsultWorkerDTO consultWorkerDTO = webClient.consultWorkerDTO(consultIndependentWorkerDTO);
                    if (consultWorkerDTO != null && arrayCausal.contains(consultWorkerDTO.getCausal())){
                        throw new WSConsultIndependentWorkerFound("Ten en cuenta, Te encuentras afiliado a otra ARL, para afiliarte debes realizar " +
                                "el traslado de tu afiliación con todos tus contratos a nuestra ARL.");
                    }
                }
            }else{
                affiliation = repositoryAffiliation.findById(dto.getAffiliationId())
                        .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
            }

            // Crear la entidad Affiliation
            Affiliation affiliationExists = taxiDriverIndependentService.convertToEntity(dto);
            BeanUtils.copyProperties(affiliationExists, affiliation);
            affiliation.setId(dto.getAffiliationId());
            Affiliation newAffiliation = repositoryAffiliation.save(affiliation);

            dto.setAffiliationId(newAffiliation.getId());
            return dto;
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al crear la afiliacion de independiente concejal/edil en el paso 1");
        }
    }

    private List<Affiliate> findAffiliationIndependentActive(String typeDocument, String numberDocument){
        Specification<Affiliate> specAffiliate = AffiliateSpecification.hasAffiliateByUser(numberDocument, typeDocument);
        List<Affiliate> affiliationsByUser = affiliateRepository.findAll(specAffiliate);
        return affiliationsByUser.stream().filter(a -> a.getAffiliationType()
                .equals(Constant.TYPE_AFFILLATE_INDEPENDENT) && a.getAffiliationStatus()
                .equals(Constant.AFFILIATION_STATUS_ACTIVE)).toList();
    }

    @Override
    public List<Occupation> findOccupationsCouncillor(){
        List<Occupation> allOccupations = webClient.getAllOccupations();
        ObjectMapper mapper = new ObjectMapper();
        List<Occupation> occupationList = mapper.convertValue(allOccupations,
                new TypeReference<List<Occupation>>() {
                });
        List<Occupation> response = new ArrayList<>();

        if(!allOccupations.isEmpty()){
            response = occupationList.stream()
                    .filter(occupation -> !excludedOccupations.contains(occupation.getCodeOccupation()))
                    .toList();
        }

        return response;
    }

}

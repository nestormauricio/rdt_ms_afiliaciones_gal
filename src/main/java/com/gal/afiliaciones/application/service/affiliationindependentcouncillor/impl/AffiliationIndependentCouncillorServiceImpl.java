package com.gal.afiliaciones.application.service.affiliationindependentcouncillor.impl;

import com.gal.afiliaciones.application.service.affiliationindependentcouncillor.AffiliationIndependentCouncillorService;
import com.gal.afiliaciones.config.ex.Error;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationAlreadyExistsError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.affiliation.WSConsultIndependentWorkerFound;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.mayoraltydependence.MayoraltyDependenceBogota;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.mayoraltydependence.MayoraltyDependenceBogotaDao;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ConsultIndependentWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerprovisionserviceindependent.ResponseConsultWorkerDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentcouncillor.AffiliationCouncillorStep1DTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AffiliationIndependentCouncillorServiceImpl implements AffiliationIndependentCouncillorService {

    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final AffiliateRepository affiliateRepository;
    private final GenericWebClient webClient;
    private final MayoraltyDependenceBogotaDao mayoraltyDependenceBogotaDao;

    private static final List<Long> arrayCausal = new ArrayList<>(Arrays.asList(0L, 1L, 2L));
    private static final String NIT_MAYORALTY_BOGOTA = "899999061";
    private static final int DV_MAYORALTY_BOGOTA = 9;

    @Override
    public AffiliationCouncillorStep1DTO createAffiliationStep1(AffiliationCouncillorStep1DTO dto){
        try {
            Affiliation affiliation = new Affiliation();
            if(dto.getId() == 0) {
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
                affiliation = repositoryAffiliation.findById(dto.getId())
                        .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
            }

            // Mapea los campos a la entidad
            BeanUtils.copyProperties(convertDataDtoToIndependent(dto), affiliation);
            BeanUtils.copyProperties(dto, affiliation);
            BeanUtils.copyProperties(dto.getContractorDataDTO(), affiliation);
            BeanUtils.copyProperties(dto.getInformationIndependentWorkerDTO(), affiliation);
            BeanUtils.copyProperties(dto.getInformationIndependentWorkerDTO().getAddressIndependentWorkerDTO(), affiliation);
            affiliation.setId(dto.getId());
            Affiliation newAffiliation = repositoryAffiliation.save(affiliation);

            dto.setId(newAffiliation.getId());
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

    private Affiliation convertDataDtoToIndependent(AffiliationCouncillorStep1DTO dto){
        Affiliation affiliation = new Affiliation();
        affiliation.setFirstName(dto.getInformationIndependentWorkerDTO().getFirstNameIndependentWorker());
        affiliation.setSecondName(dto.getInformationIndependentWorkerDTO().getSecondNameIndependentWorker());
        affiliation.setSurname(dto.getInformationIndependentWorkerDTO().getSurnameIndependentWorker());
        affiliation.setSecondSurname(dto.getInformationIndependentWorkerDTO().getSecondSurnameIndependentWorker());
        affiliation.setDateOfBirth(dto.getInformationIndependentWorkerDTO().getDateOfBirthIndependentWorker());
        affiliation.setAge(dto.getInformationIndependentWorkerDTO().getAge());
        affiliation.setGender(dto.getInformationIndependentWorkerDTO().getGender());
        affiliation.setNationality(dto.getInformationIndependentWorkerDTO().getNationalityIndependentWorker());
        affiliation.setHealthPromotingEntity(dto.getInformationIndependentWorkerDTO().getHealthPromotingEntity());
        affiliation.setPensionFundAdministrator(dto.getInformationIndependentWorkerDTO().getPensionFundAdministrator());
        affiliation.setPhone1(dto.getInformationIndependentWorkerDTO().getPhone1IndependentWorker());
        affiliation.setPhone2(dto.getInformationIndependentWorkerDTO().getPhone2IndependentWorker());
        affiliation.setEmail(dto.getInformationIndependentWorkerDTO().getEmailIndependentWorker());

        return affiliation;
    }

    @Override
    public List<MayoraltyDependenceBogota> findMayoraltyDependenceBogota(String nit, int dv){
        if(!nit.equals(NIT_MAYORALTY_BOGOTA) || dv!=DV_MAYORALTY_BOGOTA){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contratante inválido. Recuerde que esta opción " +
                    "es solo para Concejal/Edil.");
        }
        return mayoraltyDependenceBogotaDao.findDependenciesByNit(nit, dv);
    }

}

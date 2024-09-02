package com.gal.afiliaciones.application.service.affiliationindependentvolunteer.impl;

import com.gal.afiliaciones.application.service.affiliationindependentvolunteer.AffiliationIndependentVolunteerService;
import com.gal.afiliaciones.config.ex.Error;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationAlreadyExistsError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.mapper.AddressMapper;
import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.FamilyMember;
import com.gal.afiliaciones.domain.model.Municipality;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.Danger;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.DangerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.FamilyMemberRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep1DTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentvolunteer.AffiliationIndependentVolunteerStep2DTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.apache.velocity.exception.ResourceNotFoundException;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AffiliationIndependentVolunteerServiceImpl implements AffiliationIndependentVolunteerService {

    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final AffiliateRepository affiliateRepository;
    private final DepartmentRepository departmentRepository;
    private final MunicipalityRepository municipalityRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final AddressMapper addressMapper;
    private final DangerRepository dangerRepository;

    @Override
    public Affiliation createAffiliationStep1(AffiliationIndependentVolunteerStep1DTO dto){
        try {
            // Valida si existe una afiliacion de independiente activa
            List<Affiliate> affiliateExists = findAffiliationIndependentActive(
                    dto.getIndependentVolunteerData().getIdentificationDocumentType(),
                    dto.getIndependentVolunteerData().getIdentificationDocumentNumber());

            if(!affiliateExists.isEmpty())
                throw new AffiliationAlreadyExistsError(Error.Type.AFFILIATE_IDEPENDENT_EXIST);

            Affiliation affiliation = new Affiliation();
            // Guardar datos de la ocupacion
            addressMapper.updateAffiliation(affiliation, addressMapper.addressOccupationToAffiliation(dto.getOccupationAddress()));
            Department departmentOccupation = findDepartmentById(dto.getOccupationAddress().getIdDepartment());
            affiliation.setDepartmentEmployer(departmentOccupation.getDepartmentName());
            Municipality municipalityOccupation = findMunicipalityById(dto.getOccupationAddress().getIdCity());
            affiliation.setMunicipalityEmployer(municipalityOccupation.getMunicipalityName());
            affiliation.setSecondaryPhone1(dto.getOccupationPhone1());
            affiliation.setSecondaryPhone2(dto.getOccupationPhone2());

            // Enviar datos trabajador independiente voluntario a la afiliacion
            BeanUtils.copyProperties(dto, affiliation);
            BeanUtils.copyProperties(dto.getIndependentVolunteerData(), affiliation);
            BeanUtils.copyProperties(dto.getIndependentVolunteerAddress(), affiliation);
            Department department = findDepartmentById(dto.getIndependentVolunteerAddress().getIdDepartment());
            affiliation.setDepartment(department.getDepartmentName());
            Municipality municipality = findMunicipalityById(dto.getIndependentVolunteerAddress().getIdCity());
            affiliation.setCityMunicipality(municipality.getMunicipalityName());

            // Guardar datos del familiar del trabajador
            FamilyMember familyMember = new FamilyMember();
            BeanUtils.copyProperties(dto.getFamilyMember(), familyMember);
            BeanUtils.copyProperties(dto.getFamilyMember().getAddressFamilyMember(), familyMember);
            familyMember.setDepartment(dto.getFamilyMember().getAddressFamilyMember().getIdDepartment());
            familyMember.setCityMunicipality(dto.getFamilyMember().getAddressFamilyMember().getIdCity());
            FamilyMember familyMemberSave = familyMemberRepository.save(familyMember);
            affiliation.setIdFamilyMember(familyMemberSave.getId());

            // Guardar datos generales de la afiliacion
            affiliation.setTypeAffiliation(Constant.TYPE_AFFILLATE_INDEPENDENT);
            affiliation.setDateRequest(LocalDateTime.now().toString());
            affiliation.setIdProcedureType(Constant.PROCEDURE_TYPE_AFFILIATION); // Afiliacion
            affiliation.setNameContributorType(Constant.NAME_CONTRIBUTOR_TYPE_INDEPENDENT_COLUNTEER);
            affiliation.setCodeContributorType(Constant.CODE_CONTRIBUTOR_TYPE_INDEPENDENT_COLUNTEER);

            return repositoryAffiliation.save(affiliation);
        } catch (AffiliationError ex){
            throw new AffiliationError("Error al crear la afiliacion de independiente voluntario en el paso 1");
        }
    }

    private List<Affiliate> findAffiliationIndependentActive(String typeDocument, String numberDocument){
        Specification<Affiliate> specAffiliate = AffiliateSpecification.hasAffiliateByUser(numberDocument, typeDocument);
        List<Affiliate> affiliationsByUser = affiliateRepository.findAll(specAffiliate);
        return affiliationsByUser.stream().filter(a -> a.getAffiliationType()
                        .equals(Constant.TYPE_AFFILLATE_INDEPENDENT) && a.getAffiliationStatus()
                .equals(Constant.AFFILIATION_STATUS_ACTIVE)).toList();
    }

    private Department findDepartmentById(Long idDepartment){
        return departmentRepository.findById(idDepartment)
                .orElseThrow(() -> new ResourceNotFoundException("Department cannot exists"));
    }

    private Municipality findMunicipalityById(Long idMunicipality){
        return municipalityRepository.findById(idMunicipality)
                .orElseThrow(() -> new ResourceNotFoundException("Municipality cannot exists"));
    }

    @Override
    public Danger createAffiliationStep2(AffiliationIndependentVolunteerStep2DTO dto){
        Danger newDanger = new Danger();
        BeanUtils.copyProperties(dto, newDanger);
        BeanUtils.copyProperties(dto.getPhysicalDanger(), newDanger);
        BeanUtils.copyProperties(dto.getChemistDanger(), newDanger);
        BeanUtils.copyProperties(dto.getBiologicsDanger(), newDanger);
        BeanUtils.copyProperties(dto.getErgonomicDanger(), newDanger);
        BeanUtils.copyProperties(dto.getSecurityDanger(), newDanger);
        BeanUtils.copyProperties(dto.getNaturalPhenomenaDanger(), newDanger);
        BeanUtils.copyProperties(dto.getPsychosocialDanger(), newDanger);
        return dangerRepository.save(newDanger);
    }

}

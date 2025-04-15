package com.gal.afiliaciones.application.service.novelty.impl;

import com.gal.afiliaciones.application.service.novelty.PermanentNoveltyService;
import com.gal.afiliaciones.config.ex.NoveltyException;
import com.gal.afiliaciones.domain.model.Arl;
import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.Health;
import com.gal.afiliaciones.domain.model.Municipality;
import com.gal.afiliaciones.domain.model.affiliate.RequestChannel;
import com.gal.afiliaciones.domain.model.novelty.ContributorType;
import com.gal.afiliaciones.domain.model.novelty.NoveltyStatus;
import com.gal.afiliaciones.domain.model.novelty.NoveltyStatusCausal;
import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.domain.model.novelty.SubContributorType;
import com.gal.afiliaciones.domain.model.novelty.TypeOfContributor;
import com.gal.afiliaciones.domain.model.novelty.TypeOfUpdate;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.RequestChannelRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.arl.ArlRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.eps.HealthPromotingEntityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.ContributorTypeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.NoveltyStatusCausalRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.NoveltyStatusRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.PermanentNoveltyDao;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.SubContributorTypeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.TypeOfContributorRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.novelty.TypeOfUpdateRepository;
import com.gal.afiliaciones.infrastructure.dto.novelty.CreatePermanentNoveltyDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.FilterConsultNoveltyDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.NoveltyGeneralDataDTO;
import com.gal.afiliaciones.infrastructure.dto.novelty.ResponseConsultNoveltyDTO;
import lombok.RequiredArgsConstructor;
import org.apache.velocity.exception.ResourceNotFoundException;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PermanentNoveltyServiceImpl implements PermanentNoveltyService {

    private final PermanentNoveltyDao permanentNoveltyDao;
    private final TypeOfUpdateRepository noveltyTypeRepository;
    private final RequestChannelRepository channelRepository;
    private final ContributorTypeRepository contributorTypeRepository;
    private final TypeOfContributorRepository contributantTypeRepository;
    private final SubContributorTypeRepository subContributanTypeRepository;
    private final DepartmentRepository departmentRepository;
    private final MunicipalityRepository municipalityRepository;
    private final HealthPromotingEntityRepository epsRepository;
    private final ArlRepository arlRepository;
    private final IEconomicActivityRepository economicActivityRepository;
    private final NoveltyStatusRepository noveltyStatusRepository;
    private final NoveltyStatusCausalRepository causalRepository;

    private static final String CHANNEL_PILA = "PILA";
    private static final String PENDING_STATUS = "Pendiente";
    private static final String PERMANENT_GROUP = "Permanente";

    @Override
    public PermanentNovelty createPermanentNovelty(CreatePermanentNoveltyDTO dto){
        try {
            PermanentNovelty novelty = new PermanentNovelty();
            BeanUtils.copyProperties(dto, novelty);

            TypeOfUpdate noveltyType = noveltyTypeRepository.findById(dto.getNoveltyTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Novelty type not found."));
            novelty.setNoveltyType(noveltyType);

            RequestChannel channel = channelRepository.findByName(CHANNEL_PILA)
                    .orElseThrow(() -> new ResourceNotFoundException("Request channel not found."));
            novelty.setChannel(channel);

            // Tipo aportante
            ContributorType contributorType = contributorTypeRepository.findByCode(dto.getContributorTypeCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Contributor type not found."));
            novelty.setContributorType(contributorType);

            // Tipo cotizante
            TypeOfContributor contributanType = contributantTypeRepository.findByCode(dto.getContributantTypeCode().shortValue())
                    .orElseThrow(() -> new ResourceNotFoundException("Contributan type not found."));
            novelty.setContributantType(contributanType);

            // Subtipo cotizante
            SubContributorType contributantSubtype = subContributanTypeRepository.findByCode(dto.getContributantSubtypeCode().toString())
                    .orElseThrow(() -> new ResourceNotFoundException("Sub Contributan type not found."));
            novelty.setContributantSubtype(contributantSubtype);

            Department department = departmentRepository.findByDepartmentCode(dto.getDepartmentCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
            novelty.setDepartment(department);

            Municipality municipality = municipalityRepository.findByDivipolaCode(
                            dto.getDepartmentCode().concat(dto.getMunicipalityCode()))
                    .orElseThrow(() -> new ResourceNotFoundException("Municipality not found."));
            novelty.setMunicipality(municipality);

            Health healthPromotingEntity = epsRepository.findByCodeEPS(dto.getEpsCode())
                    .orElseThrow(() -> new ResourceNotFoundException("EPS not found."));
            novelty.setHealthPromotingEntity(healthPromotingEntity);

            Arl occupationalRiskManager = arlRepository.findByCodeARL(dto.getArlCode())
                    .orElseThrow(() -> new ResourceNotFoundException("ARL not found."));
            novelty.setOccupationalRiskManager(occupationalRiskManager);

            EconomicActivity economicActivity = economicActivityRepository.findByEconomicActivityCode(dto.getEconomicActivityCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Economic activity not found."));
            novelty.setEconomicActivity(economicActivity);

            NoveltyStatus status = noveltyStatusRepository.findByStatus(PENDING_STATUS)
                    .orElseThrow(() -> new ResourceNotFoundException("Novelty status not found."));
            novelty.setStatus(status);

            NoveltyStatusCausal causal = causalRepository.findByStatus(status)
                    .orElseThrow(() -> new ResourceNotFoundException("Novelty status causal not found."));
            novelty.setCausal(causal);

            return permanentNoveltyDao.createNovelty(novelty);
        }catch(Exception ex){
            throw new NoveltyException("Error creando la novedad: "+ex.getMessage());
        }
    }

    @Override
    public List<TypeOfUpdate> getNoveltyTypes(){
        return noveltyTypeRepository.findAll().stream()
                .filter(noveltyType -> noveltyType.getGroup().equalsIgnoreCase(PERMANENT_GROUP)).toList();
    }

    @Override
    public List<NoveltyStatus> getNoveltyStatus(){
        return noveltyStatusRepository.findAll();
    }

    @Override
    public Page<NoveltyGeneralDataDTO> getConsultByFilter(FilterConsultNoveltyDTO filter){
        List<NoveltyGeneralDataDTO> response = permanentNoveltyDao.findByFilters(filter)
                .stream()
                .map(item -> NoveltyGeneralDataDTO.builder()
                        .id(item.getId())
                        .channel(item.getChannel())
                        .registryDate(item.getRegistryDate()!=null ? LocalDate.parse(item.getRegistryDate()) : null)
                        .contributorIdentificationType(item.getContributorIdentificationType())
                        .contributorIdentification(item.getContributorIdentification())
                        .nameOrCompanyName(item.getNameOrCompanyName())
                        .contributantIdentificationType(item.getContributantIdentificationType())
                        .contributantIdentification(item.getContributantIdentification())
                        .contributantName(completeContributantName(item))
                        .noveltyType(item.getNoveltyType())
                        .status(item.getStatus())
                        .causal(item.getCausal())
                        .build()).toList();

        return new PageImpl<>(response);
    }

    private String completeContributantName(ResponseConsultNoveltyDTO novelty){
        String completeName = novelty.getContributantFirstName();

        if (novelty.getContributantSecondName()!=null)
            completeName = completeName.concat(" ").concat(novelty.getContributantSecondName());

        completeName = completeName.concat(" ").concat(novelty.getContributantSurname());

        if (novelty.getContributantSecondSurname()!=null)
            completeName = completeName.concat(" ").concat(novelty.getContributantSecondSurname());

        return completeName;
    }

}

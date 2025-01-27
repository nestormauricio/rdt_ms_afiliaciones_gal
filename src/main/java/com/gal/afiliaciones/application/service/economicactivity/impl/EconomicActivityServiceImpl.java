package com.gal.afiliaciones.application.service.economicactivity.impl;

import com.gal.afiliaciones.application.service.economicactivity.IEconomicActivityService;
import com.gal.afiliaciones.config.ex.economicactivity.CodeCIIUNotFound;
import com.gal.afiliaciones.config.ex.economicactivity.CodeCIIUShorterLength;
import com.gal.afiliaciones.config.ex.economicactivity.DescriptionNotFound;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.infrastructure.dao.repository.economicactivity.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.EconomicActivitySpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.economicactivity.EconomicActivityDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EconomicActivityServiceImpl implements IEconomicActivityService {
    private final IEconomicActivityRepository iEconomicActivityRepository;

    @Override
    public List<EconomicActivityDTO> getEconomicActivityByCodeCIIU(String codeCIIUDecree, String description) {
        if (codeCIIUDecree == null && description == null) {
            List<EconomicActivity> listAll = iEconomicActivityRepository.findAll();
            return getEconomicActivityDTOS(listAll);
        }

        if (codeCIIUDecree != null){
            Specification<EconomicActivity> spec = UserSpecifications.findActivityEconomicByCodeCIIU(codeCIIUDecree);
            List<EconomicActivity> activityList = iEconomicActivityRepository.findAll(spec);
            int length = codeCIIUDecree.length();
            if (length != Constant.LENGTH_CODE_CIIU_DECREE){
                throw new CodeCIIUShorterLength(Constant.CODE_CIIU_SHORTER_LENGTH);
            }
            if (activityList.isEmpty()){
                throw new DescriptionNotFound(Constant.CODE_CIIU_NOT_FOUND_MESSAGE);
            }
            return getEconomicActivityDTOS(activityList);
        }

        if(description.length() < Constant.LENGTH_CODE_CIIU_DECREE){
            throw new DescriptionNotFound(Constant.CODE_DESCRIPTION_NULL);
        }

        Specification<EconomicActivity> spec = UserSpecifications.findActivityEconomicByDescription(description);
        List<EconomicActivity> activityList = iEconomicActivityRepository.findAll(spec);
        if (activityList.isEmpty()){
            throw new CodeCIIUNotFound(Constant.DESCRIPTION_NOT_FOUND_MESSAGE);
        }

        return getEconomicActivityDTOS(activityList);
    }

    @NotNull
    private List<EconomicActivityDTO> getEconomicActivityDTOS(List<EconomicActivity> activityList) {
        List<EconomicActivityDTO> economicActivityDTOList = new ArrayList<>();
        for (EconomicActivity activity : activityList) {
            EconomicActivityDTO dto = new EconomicActivityDTO();
            BeanUtils.copyProperties(activity, dto);
            dto.setEconomicActivityCode(dto.getClassRisk().concat(dto.getCodeCIIU()).concat(dto.getAdditionalCode()));
            economicActivityDTOList.add(dto);
        }
        return economicActivityDTOList;
    }

    @Override
    public EconomicActivity getEconomicActivityByRiskCodeCIIUCodeAdditional
            (String risk, String codeCIIU, String codeAdditional){
        Specification<EconomicActivity> spec = UserSpecifications.findActivityEconomicByRiskCodeCIIUCodeAdditional
                (risk, codeCIIU, codeAdditional);
        List<EconomicActivity> allActivities = iEconomicActivityRepository.findAll(spec);
        if(!allActivities.isEmpty()){
            return allActivities.get(0);
        }
        return null;
    }

    @Override
    public EconomicActivityDTO getEconomicActivityByCode(String code){
        if(!code.isEmpty() && code.length() == 7){
            String risk = code.substring(0,1);
            String codeCIIU = code.substring(1,5);
            String additionalCode = code.substring(5);
            EconomicActivity activity = getEconomicActivityByRiskCodeCIIUCodeAdditional(risk, codeCIIU, additionalCode);
            EconomicActivityDTO dto = new EconomicActivityDTO();
            BeanUtils.copyProperties(activity, dto);
            return dto;
        }else{
            throw new CodeCIIUShorterLength(Constant.ACTIVITY_ECONOMIC_CODE_LENGTH);
        }

    }

    @Override
    public List<EconomicActivity> listEconomicActivity(List<Long> ids) {
        return (ids != null && !ids.isEmpty()) ? iEconomicActivityRepository.findAll(EconomicActivitySpecification.findByIds(ids)) : Collections.emptyList();
    }

}

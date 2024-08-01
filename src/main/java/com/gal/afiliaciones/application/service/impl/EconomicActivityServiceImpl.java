package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.IEconomicActivityService;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.infrastructure.dao.repository.IEconomicActivityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.EconomicActivityDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EconomicActivityServiceImpl implements IEconomicActivityService {
    private final IEconomicActivityRepository iEconomicActivityRepository;

    @Override
    public List<EconomicActivityDTO> getEconomicActivityByCodeCIIU(String codeCIIUDecree) {
        Specification<EconomicActivity> spec = UserSpecifications.findActivityEconomicByCodeCIIU(codeCIIUDecree);
        List<EconomicActivity> activityList = iEconomicActivityRepository.findAll(spec);
        List<EconomicActivityDTO> economicActivityDTOList = new ArrayList<>();
        for (EconomicActivity activity : activityList) {
            EconomicActivityDTO dto = new EconomicActivityDTO();
            BeanUtils.copyProperties(activity, dto);
            dto.setEconomicActivityCode(dto.getClassRisk().concat(dto.getCodeCIIU()).concat(dto.getAdditionalCode()));
            economicActivityDTOList.add(dto);
        }
        return economicActivityDTOList;
    }
}

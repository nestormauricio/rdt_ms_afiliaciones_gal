package com.gal.afiliaciones.infrastructure.utils;

import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.form.ApplicationFormDao;
import com.gal.afiliaciones.infrastructure.dto.consecutive.ConsecutiveRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class GenerateConsecutiveForm {

    private final GenericWebClient webClient;
    private final ApplicationFormDao applicationFormDao;

    public String generateConsecutive(){
        long lastNumber = 1L;
        ConsecutiveRequestDTO request = new ConsecutiveRequestDTO();
        request.setPrefix(Constant.PREFIX_FORM);
        request.setProcessId(Constant.ID_PROCESS_AFFILIATIONS);
        String prefixFiled = webClient.getConsecutiveAffiliation(request);

        String lastConsecutive = applicationFormDao.findLastConsecutiveForm(prefixFiled);

        if(lastConsecutive!=null)
            lastNumber = Long.parseLong(lastConsecutive.substring(12)) + 1;

        return String.format("%s%09d", prefixFiled, lastNumber);
    }
}
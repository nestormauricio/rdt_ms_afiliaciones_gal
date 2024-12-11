package com.gal.afiliaciones.application.service.filed;

import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.WorkerRetirementRepository;
import com.gal.afiliaciones.infrastructure.dto.consecutive.ConsecutiveRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class FiledServiceImpl implements FiledService{

    private final AffiliateService affiliateService;
    private final GenericWebClient webClient;
    private final WorkerRetirementRepository workerRetirementRepository;

    @Override
    public String getNextFiledNumberAffiliation(){
        Long lastNumber = 1L;
        ConsecutiveRequestDTO request = new ConsecutiveRequestDTO();
        request.setPrefix(Constant.PREFIX_REQUEST_AFFILIATION);
        request.setProcessId(Constant.ID_PROCESS_AFFILIATIONS);
        String prefixFiled = webClient.getConsecutiveAffiliation(request);

        String lastConsecutive = affiliateService.findLastConsecutive(prefixFiled);

        if(lastConsecutive!=null)
            lastNumber = Long.parseLong(lastConsecutive.substring(12)) + 1;

        return String.format("%s%09d", prefixFiled, lastNumber);

    }

    @Override
    public String getNextFiledNumberUpdateAffiliation(){
        Long lastNumber = 1L;
        ConsecutiveRequestDTO request = new ConsecutiveRequestDTO();
        request.setPrefix(Constant.PREFIX_UPDATE_AFFILIATION);
        request.setProcessId(Constant.ID_PROCESS_AFFILIATIONS);
        String prefixFiled = webClient.getConsecutiveAffiliation(request);

        String lastConsecutive = affiliateService.findLastConsecutive(prefixFiled);

        if(lastConsecutive!=null)
            lastNumber = Long.parseLong(lastConsecutive.substring(12)) + 1;

        return String.format("%s%09d", prefixFiled, lastNumber);

    }

     @Override
    public String getNextFiledNumberWorkerRetirement(){
         Long lastNumber = 1L;
         ConsecutiveRequestDTO request = new ConsecutiveRequestDTO();
         request.setPrefix(Constant.PREFIX_WORKER_RETIREMENT);
         request.setProcessId(Constant.ID_PROCESS_AFFILIATIONS);
         String prefixFiled = webClient.getConsecutiveAffiliation(request);

         String lastConsecutive = workerRetirementRepository.findLastConsecutiveWorkerRetirement(prefixFiled);

         if(lastConsecutive!=null)
             lastNumber = Long.parseLong(lastConsecutive.substring(12)) + 1;

         return String.format("%s%09d", prefixFiled, lastNumber);
     }


}

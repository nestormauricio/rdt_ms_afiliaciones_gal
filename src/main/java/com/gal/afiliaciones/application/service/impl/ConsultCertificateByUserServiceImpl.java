package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.ConsultCertificateByUserService;
import com.gal.afiliaciones.application.service.OtpService;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorValidateCode;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import com.gal.afiliaciones.infrastructure.dao.repository.ICertificateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.certificate.ResponseGrillaCetificateDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.UserNotAffiliatedDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ConsultCertificateByUserServiceImpl implements ConsultCertificateByUserService {

    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final Map<String, UserNotAffiliatedDTO> usersNotAffiliationCache = new ConcurrentHashMap<>();
    private final OtpService otpService;
    private final ICertificateRepository iCertificateRepository;

    @Override
    public ResponseEntity<?> consultUser(String documentType, String documentNumber) {

        ValidCodeCertificateDTO consultUserDTO = new ValidCodeCertificateDTO(documentType,documentNumber,null);
        Optional<UserMain> user = findUser(consultUserDTO);
        if(user.isEmpty()){

            UserNotAffiliatedDTO userNotAffiliation = usersNotAffiliationCache.get(documentNumber);

            if (userNotAffiliation == null){
                userNotAffiliation = new UserNotAffiliatedDTO(LocalTime.now(),documentType,0);
            }

            if(!calculateTime(userNotAffiliation.getDateConsult())){

                userNotAffiliation.setNumberAttemps(0);

            }

            int numberAttemps = userNotAffiliation.getNumberAttemps();

            if(numberAttemps >= 2 && calculateTime(userNotAffiliation.getDateConsult())){

               consultUserDTO.setDetails(Map.of(Constant.STATUS, "ERROR",Constant.CODE, Constant.LIMIT_ATTEMPTS_EXCEEDED, Constant.MESSAGE, Constant.NUMBER_MAX_ATTEMPTS_FOR_DAY));
               return ResponseEntity.badRequest().body(consultUserDTO);

            }

            numberAttemps += 1;
            userNotAffiliation.setNumberAttemps(numberAttemps);
            userNotAffiliation.setDateConsult(LocalTime.now());
            usersNotAffiliationCache.put(documentNumber,userNotAffiliation);
            consultUserDTO.setDetails(Map.of(Constant.STATUS, "ERROR",Constant.CODE, "USER_NOT_FOUND", Constant.MESSAGE, Constant.USER_NOT_AFFILIATE));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(consultUserDTO);
        }

        consultUserDTO.setDetails(Map.of(Constant.STATUS, "SUCCESSFULL", Constant.MESSAGE,Constant.VALIDATION_SUCCESSFUL, "user",user.orElseThrow( () -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE))));
        return ResponseEntity.ok().body(consultUserDTO);

    }

    @Override
    public ResponseEntity<?> validateCodeOTPCertificate(ValidCodeCertificateDTO consultUserDTO) {

        String code = consultUserDTO.getDetails().get("code").toString();
        OTPRequestDTO requestDTO = new OTPRequestDTO(consultUserDTO.getIdentification(), code, null, null);

        try {
            otpService.validarOtp(requestDTO);
        } catch (Exception e) {
            String message = e.getMessage().equals(Constant.VALIDATION_CODE_HAS_EXPIRED) ? Constant.CERTIFICATE_CODE_VALIDATION_MESSAGE : e.getMessage();
            throw new ErrorValidateCode(message);
        }

        List<ResponseGrillaCetificateDTO> listResponseGrillaCardsDTO = new ArrayList<>();
        UserMain user = findUser(consultUserDTO).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));
        Specification<Certificate> specFindByUser = UserSpecifications.findUserCertificate(user.getIdentification(), user.getIdentificationType());
        List<Certificate> listCertificate = iCertificateRepository.findAll(specFindByUser);
        listCertificate.forEach(certificate ->
                listResponseGrillaCardsDTO.add(
                                        new ResponseGrillaCetificateDTO(
                                                certificate.getValidatorCode(),
                                                certificate.getCompany(),
                                                certificate.getInitContractDate(),
                                                certificate.getEndContractDate(),
                                                certificate.getStatus())));

        return ResponseEntity.ok().body(listResponseGrillaCardsDTO);
    }

//    @Scheduled(fixedRate = 10000)
    @Scheduled(cron = "0 0 0 * * *")
    public void executeTask(){
        usersNotAffiliationCache.values().removeIf(value -> !calculateTime(value.getDateConsult()));
    }

    private Optional<UserMain> findUser(ValidCodeCertificateDTO validCodeCertificateDTO){

        Specification<UserMain> spec = UserSpecifications.hasDocumentTypeAndNumber(validCodeCertificateDTO.getIdentificationType(), validCodeCertificateDTO.getIdentification());
        return iUserPreRegisterRepository.findOne(spec);
    }

    private boolean calculateTime(LocalTime dateLastAttempt){
        return Duration.between(dateLastAttempt, LocalTime.now()).toHours() <= 12;
    }


}

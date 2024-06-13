package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import com.gal.afiliaciones.application.service.OtpService;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorValidateCode;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.Affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.card.UserCardDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateAfiliationDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.UserNotAffiliatedDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@RequiredArgsConstructor
public class GenerateCardAffiliatedServiceImpl implements GenerateCardAffiliatedService {

    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final Map<String, UserNotAffiliatedDTO> usersNotAffiliationCache = new ConcurrentHashMap<>();
    private final Map<String, User> consultCardByUser = new ConcurrentHashMap<>();
    private final OtpService otpService;
    private final IAffiliateRepository iAffiliateRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public ResponseEntity<?> consultUserCard(String documentNumber, String documentType) {
        ValidCodeCertificateDTO consultUserDTO = new ValidCodeCertificateDTO(documentType,documentNumber,null);
        Optional<User> user = findUser(consultUserDTO);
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
            consultUserDTO.setDetails(Map.of(Constant.STATUS, "ERROR",Constant.CODE, "USER_NOT_FOUND", Constant.MESSAGE, Constant.USER_NOT_AFFILIATE_CARD.replace("documento", documentNumber)));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(consultUserDTO);
        }

        consultUserDTO.setDetails(Map.of(Constant.STATUS, "SUCCESSFULL", Constant.MESSAGE,Constant.VALIDATION_SUCCESSFUL, "user",user.orElseThrow( () -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE))));
        return ResponseEntity.ok().body(consultUserDTO);
    }

    @Override
    public Map<String, Object> createCardUser(ValidCodeCertificateDTO consultUserDTO){

        String code = consultUserDTO.getDetails().get("code").toString();
        OTPRequestDTO requestDTO = new OTPRequestDTO(consultUserDTO.getIdentification(), code, null, null);

        try {
            otpService.validarOtp(requestDTO);
        } catch (Exception e) {
            String message = e.getMessage().equals(Constant.VALIDATION_CODE_HAS_EXPIRED) ? Constant.CERTIFICATE_CODE_VALIDATION_MESSAGE : e.getMessage();
            throw new ErrorValidateCode(message);
        }

        User user = findUser(consultUserDTO).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));

        if(user.equals(consultCardByUser.get(consultUserDTO.getIdentification()))){

        }
        CertificateAfiliationDTO certificateAfiliationDTO = new CertificateAfiliationDTO();
        certificateAfiliationDTO.setCertificated(
                Set.of(
                        new CertificateAfiliationDTO.Certificado("1", "EM1",new Date(),new Date(),"ACTIVO"),
                        new CertificateAfiliationDTO.Certificado("2", "EM1",new Date(),new Date(),"ACTIVO"),
                        new CertificateAfiliationDTO.Certificado("3", "EM1",new Date(),new Date(),"ACTIVO"),
                        new CertificateAfiliationDTO.Certificado("4", "EM1",new Date(),new Date(),"ACTIVO"),
                        new CertificateAfiliationDTO.Certificado("5", "EM1",new Date(),new Date(),"ACTIVO"),
                        new CertificateAfiliationDTO.Certificado("6", "EM1",new Date(),new Date(),"ACTIVO"),
                        new CertificateAfiliationDTO.Certificado("7", "EM1",new Date(),new Date(),"ACTIVO"),
                        new CertificateAfiliationDTO.Certificado("8", "EM1",new Date(),new Date(),"ACTIVO"),
                        new CertificateAfiliationDTO.Certificado("9", "EM1",new Date(),new Date(),"ACTIVO"),
                        new CertificateAfiliationDTO.Certificado("10", "EM1",new Date(),new Date(),"ACTIVO")

                )
        );
        return Map.of("pagination", Map.of("token", token(code), "numberPage", 0, "numberData", 10), "certifications", certificateAfiliationDTO);

//        return getUserCardDTO(user);
    }

    private  @NotNull UserCardDTO getUserCardDTO(User user) {
        Specification<Affiliate> spec = UserSpecifications.findUserAffiliate(user.getIdentification(), user.getIdentificationType());
        Affiliate affiliate = iAffiliateRepository.findOne(spec).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND));

        UserCardDTO userCardDTO = new UserCardDTO();
        userCardDTO.setFullNameWorked(user.getFirstName()
                .concat(user.getSecondName() != null ? " ".concat(user.getSecondName()) : "")
                .concat(" ")
                .concat(user.getSurname())
                .concat(user.getSecondSurname() != null ? " ".concat(user.getSecondSurname()) : ""));

        userCardDTO.setNumberDocumentWorker(user.getIdentification());
        userCardDTO.setTypeDocumentWorker(user.getIdentificationType());
        userCardDTO.setDateAffiliation(affiliate.getAffiliationDate());
        userCardDTO.setTypeAffiliation(affiliate.getAffiliationType());
        userCardDTO.setNameARL("Nombre ARL");
        userCardDTO.setEmailARL("emailARL@correo.com.co");
        userCardDTO.setAddressARL("Calle falsa 123");
        userCardDTO.setPageWebARL("www.miARL.com");
        return userCardDTO;
    }


    @Scheduled(cron = "0 0 0 * * *")
    public void executeTask(){
        usersNotAffiliationCache.values().removeIf(value -> !calculateTime(value.getDateConsult()));
    }

    private Optional<User> findUser(ValidCodeCertificateDTO validCodeCertificateDTO){

        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(validCodeCertificateDTO.getIdentificationType(), validCodeCertificateDTO.getIdentification());
        return iUserPreRegisterRepository.findOne(spec);
    }

    private boolean calculateTime(LocalTime dateLastAttempt){
        return Duration.between(dateLastAttempt, LocalTime.now()).toHours() <= 12;
    }

    private String token(String code){
        return   passwordEncoder.encode(code);
    }
}

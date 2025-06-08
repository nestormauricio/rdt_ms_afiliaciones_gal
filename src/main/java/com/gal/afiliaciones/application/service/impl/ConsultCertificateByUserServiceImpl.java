package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.ConsultCertificateByUserService;
import com.gal.afiliaciones.application.service.OtpService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorNumberAttemptsExceeded;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorValidateCode;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.ICertificateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationDependentSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.certificate.DataCertificateDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.ResponseGrillaCetificateDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.UserNotAffiliatedDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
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

    private final OtpService otpService;
    private final AffiliateRepository affiliateRepository;
    private final ICertificateRepository iCertificateRepository;
    private final AffiliationDependentRepository dependentRepository;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final Map<String, UserNotAffiliatedDTO> usersNotAffiliationCache = new ConcurrentHashMap<>();

    private static final String NAME_SCREEN_OTP = "Certificado";

    @Override
    public ResponseEntity<ValidCodeCertificateDTO> consultUser(String documentType, String documentNumber) {

        ValidCodeCertificateDTO consultUserDTO = new ValidCodeCertificateDTO(documentType,documentNumber, null, null, null);
        DataCertificateDTO dataCertificateDTO = new DataCertificateDTO();
        List<Affiliate> optionalAffiliate = findAffiliatesByUser(consultUserDTO);

        if(optionalAffiliate.isEmpty()){

            UserNotAffiliatedDTO userNotAffiliation = usersNotAffiliationCache.get(documentNumber);

            if (userNotAffiliation == null){
                userNotAffiliation = new UserNotAffiliatedDTO(LocalTime.now(),documentType,0);
            }

            if(!calculateTime(userNotAffiliation.getDateConsult())){

                userNotAffiliation.setNumberAttemps(0);

            }

            int numberAttemps = userNotAffiliation.getNumberAttemps();

            if(numberAttemps >= 2 && calculateTime(userNotAffiliation.getDateConsult())){
                throw new ErrorNumberAttemptsExceeded(Constant.NUMBER_MAX_ATTEMPTS_FOR_DAY);

            }

            numberAttemps += 1;
            userNotAffiliation.setNumberAttemps(numberAttemps);
            userNotAffiliation.setDateConsult(LocalTime.now());
            usersNotAffiliationCache.put(documentNumber,userNotAffiliation);
            throw new UserNotFoundInDataBase(Constant.USER_NOT_AFFILIATE);
        }

        optionalAffiliate = optionalAffiliate.stream()
                .filter(affiliate -> affiliate.getAffiliationStatus().equals(Constant.AFFILIATION_STATUS_ACTIVE))
                .toList();

        if(optionalAffiliate.isEmpty())
            throw new AffiliationError(Constant.USER_NOT_AFFILIATE_ACTIVE);

        optionalAffiliate = optionalAffiliate
                .stream()
                .filter(affiliate -> affiliate.getAffiliationType().contains(Constant.NAME_CONTRIBUTOR_TYPE_EMPLOYER))
                .toList();

        if(!optionalAffiliate.isEmpty())
            throw new AffiliationError(Constant.ERROR_AFFILIATE_EMPLOYER);

        Object user = findUser(consultUserDTO);

        if(user instanceof UserMain userMain){
            dataCertificateDTO.setEmail(userMain.getEmail());
            dataCertificateDTO.setNumberPhone(userMain.getPhoneNumber());
            consultUserDTO.setDetails(dataCertificateDTO);
            String name = userMain.getFirstName().concat(" ").concat(userMain.getSurname());
            consultUserDTO.setName(name);
            return ResponseEntity.ok().body(consultUserDTO);
        }

        if(user instanceof AffiliationDependent affiliationDependent){

            dataCertificateDTO.setEmail(affiliationDependent.getEmail());
            dataCertificateDTO.setNumberPhone(affiliationDependent.getPhone1());
            consultUserDTO.setDetails(dataCertificateDTO);
            String name = affiliationDependent.getFirstName().concat(" ").concat(affiliationDependent.getSurname());
            consultUserDTO.setName(name);
            return ResponseEntity.ok().body(consultUserDTO);

        }

        throw new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE);

    }

    @Override
    public ResponseEntity<List<ResponseGrillaCetificateDTO>> validateCodeOTPCertificate(ValidCodeCertificateDTO consultUserDTO) {

        String code = consultUserDTO.getCode();
        OTPRequestDTO requestDTO = new OTPRequestDTO(consultUserDTO.getIdentification(), code, null, null, NAME_SCREEN_OTP, null, null);

        try {
            otpService.validarOtp(requestDTO);
        } catch (Exception e) {
            String message = e.getMessage() != null && e.getMessage().equals(Constant.VALIDATION_CODE_HAS_EXPIRED) ? Constant.CERTIFICATE_CODE_VALIDATION_MESSAGE : e.getMessage();
            throw new ErrorValidateCode(message);
        }

        Object user = findUser(consultUserDTO);
        String typeDocument = null;
        String numberDocument = null;

        if(user == null)
            throw new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE);

        if(user instanceof UserMain userMain){
           typeDocument = userMain.getIdentificationType();
           numberDocument = userMain.getIdentification();
        }

        if(user instanceof AffiliationDependent affiliationDependent){

            typeDocument = affiliationDependent.getIdentificationDocumentType();
            numberDocument = affiliationDependent.getIdentificationDocumentNumber();

        }

        if(typeDocument == null || numberDocument == null)
            throw new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE);


        List<ResponseGrillaCetificateDTO> listResponseGrillaCardsDTO = new ArrayList<>();
        Specification<Certificate> specFindByUser = UserSpecifications.findUserCertificate(numberDocument, typeDocument);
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

    private Object findUser(ValidCodeCertificateDTO validCodeCertificateDTO){

        Optional<UserMain> optionalUser = iUserPreRegisterRepository.findOne(UserSpecifications.hasDocumentTypeAndNumber(validCodeCertificateDTO.getIdentificationType(), validCodeCertificateDTO.getIdentification()));
        Optional<AffiliationDependent> optionalDependen = dependentRepository.findOne(AffiliationDependentSpecification.findByTypeAndNumberDocument(validCodeCertificateDTO.getIdentificationType(), validCodeCertificateDTO.getIdentification()));

        return optionalUser.isPresent() ? optionalUser.get() : (optionalDependen.orElse(null));
    }

    private boolean calculateTime(LocalTime dateLastAttempt){
        return Duration.between(dateLastAttempt, LocalTime.now()).toHours() <= 12;
    }

    private List<Affiliate> findAffiliatesByUser(ValidCodeCertificateDTO validCodeCertificateDTO){
        return affiliateRepository.findAll(AffiliateSpecification.findByIdentificationTypeAndNumber(validCodeCertificateDTO.getIdentificationType(), validCodeCertificateDTO.getIdentification()));
    }


}

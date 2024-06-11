package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.CodeValidCertificationService;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorCreateSequence;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.CodeValidCertificate;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dao.repository.ICodeValidCertificateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CodeValidCertificationServiceImpl implements CodeValidCertificationService {

    private final ICodeValidCertificateRepository iCodeValidCertificateRepository;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");

    @Override
    public String consultCode(String  numberDocument, String typeDocument) {

        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(typeDocument, numberDocument);
        User user = iUserPreRegisterRepository.findOne(spec).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));
        return dataPersonal(user);
    }

    private String dataPersonal(User user){

        LocalDateTime now = LocalDateTime.now();

        return user.getIdentificationType()
                .concat(now.format(formatter))
                .concat(user.getFirstName().substring(0,1))
                .concat(user.getIdentification())
                .concat(user.getSurname().substring(0,1)
                .concat(String.valueOf(updateCode(squence()))));

    }


    private CodeValidCertificate squence(){
        String year = String.valueOf(LocalDateTime.now().getYear());
        Specification<CodeValidCertificate> spec = UserSpecifications.codeCertificated(year);
        Optional<CodeValidCertificate> validCertificate = iCodeValidCertificateRepository.findOne(spec);

        if(validCertificate.isEmpty()){
            resetSquence();
            validCertificate = iCodeValidCertificateRepository.findOne(spec);
            return validCertificate.orElseThrow(() -> new IllegalStateException(Constant.ERROR_SEQUENCE));
        }
        return validCertificate.orElseThrow(() -> new IllegalStateException(Constant.ERROR_SEQUENCE));
    }

    private int updateCode(CodeValidCertificate codeValidCertificate){

        String year = String.valueOf(LocalDateTime.now().getYear());

        if(!year.equals(codeValidCertificate.getStartSequence())){
            resetSquence();
            codeValidCertificate = squence();
        }

        codeValidCertificate.setSequence(codeValidCertificate.getSequence() + 1);
        return iCodeValidCertificateRepository.save(codeValidCertificate).getSequence();
    }

    private void resetSquence(){
        try {
            iCodeValidCertificateRepository.save(new CodeValidCertificate(null, String.valueOf(LocalDateTime.now().getYear()), 0));
        }catch (Exception e){
            throw  new ErrorCreateSequence(Constant.ERROR_SEQUENCE);
        }
    }
}




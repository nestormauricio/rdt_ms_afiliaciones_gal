package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.CodeValidCertificationService;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.CodeValidCertificate;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dao.repository.ICodeValidCertificateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CodeValidCertificationServiceImpl implements CodeValidCertificationService {

    private final ICodeValidCertificateRepository iCodeValidCertificateRepository;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");

    @Override
    public Map<String, Object> consultCode(String  numberDocument, String typeDocument) {

        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(typeDocument, numberDocument);
        User user = iUserPreRegisterRepository.findOne(spec).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));
        return Map.of("code", dataPersonal(user));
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
        Specification<CodeValidCertificate> spec = UserSpecifications.codeCertificated();
        Page<CodeValidCertificate> resultPage = iCodeValidCertificateRepository.findAll(spec,PageRequest.of(0, 1) );

        if(resultPage.isEmpty()){
            resetSquence();
             spec = UserSpecifications.codeCertificated();
             resultPage = iCodeValidCertificateRepository.findAll(spec,PageRequest.of(0, 1) );
        }

        return resultPage.getContent().get(0);

    }

    private int updateCode(CodeValidCertificate codeValidCertificate){

        String year = String.valueOf(LocalDateTime.now().getYear());

        if(!year.equals(codeValidCertificate.getStartSequence())){
            resetSquence();
        }

        codeValidCertificate.setSequence(codeValidCertificate.getSequence() + 1);
        return iCodeValidCertificateRepository.save(codeValidCertificate).getSequence();
    }

    private void resetSquence(){
        iCodeValidCertificateRepository.save(new CodeValidCertificate(null, String.valueOf(LocalDateTime.now().getYear()), 0, null));
    }
}




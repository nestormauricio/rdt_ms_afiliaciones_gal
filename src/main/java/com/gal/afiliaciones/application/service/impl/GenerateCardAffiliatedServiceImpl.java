package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.card.UserCardDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GenerateCardAffiliatedServiceImpl implements GenerateCardAffiliatedService {

    private final IUserPreRegisterRepository iUserPreRegisterRepository;

    @Override
    public ResponseEntity<?> consultCardAffiliated(String numberDocument, String typeDocument) {

        Specification<User> spec = UserSpecifications.hasDocumentTypeAndNumber(typeDocument, numberDocument);
        User user = iUserPreRegisterRepository.findOne(spec).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));
        UserCardDTO userCardDTO = new UserCardDTO();
        userCardDTO.setFullNameWorked(user.getFirstName()
                                      .concat(user.getSecondName() != null ? " ".concat(user.getSecondName()) : "")
                                      .concat(" ")
                                      .concat(user.getSurname())
                                      .concat(user.getSecondSurname() != null ? " ".concat(user.getSecondSurname()) : ""));

        userCardDTO.setNumberDocumentWorker(user.getIdentification());
        userCardDTO.setTypeDocumentWorker(user.getIdentificationType());

        return ResponseEntity.ok().body(userCardDTO);
    }
}

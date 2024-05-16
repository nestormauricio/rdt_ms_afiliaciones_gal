package com.gal.afiliaciones.infrastructure.dao.repository;

import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.infrastructure.enums.DocumentTypeEnumExclNI;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUserPreRegisterRepository extends JpaRepository<User, Long> {
    boolean existsByDocumentTypeAndDocumentNumber(DocumentTypeEnumExclNI documentType, String documentNumber);
    Optional<User> findByDocumentTypeAndDocumentNumber(DocumentTypeEnumExclNI documentType, String documentNumber);
    boolean existsByEmail(String email);
    boolean existsByPhone1(Long phone1);


}

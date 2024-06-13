package com.gal.afiliaciones.infrastructure.dao.repository.Certificate;

import com.gal.afiliaciones.domain.model.Affiliate.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, String> {
    Certificate findByValidationCodeAndDocumentNumber(String validationCode,String documentNumber);
    Optional<Certificate> findByDocumentNumberAndDocumentType(String documentNumber, String documentType);


}
package com.gal.afiliaciones.infrastructure.dao.repository.Certificate;

import com.gal.afiliaciones.domain.model.Affiliate.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, String> {

    Certificate findByNumberDocumentAndValidatorCode(String numberDocument, String validatorCode);
    List<Certificate> findByTypeDocumentAndNumberDocument(String typeDocument, String numberDocument);

    Certificate findByValidatorCode(String validatorCode);

}
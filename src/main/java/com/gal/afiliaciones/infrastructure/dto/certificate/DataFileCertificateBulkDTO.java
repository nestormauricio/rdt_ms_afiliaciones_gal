package com.gal.afiliaciones.infrastructure.dto.certificate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.gal.afiliaciones.domain.model.affiliate.Certificate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataFileCertificateBulkDTO {

    private String idDocument;
    private List<CertificateBulkDTO> listCertificateBulkDTO;
    private LocalDateTime creationDate = LocalDateTime.now();
    private String documentNumberEmployer;
}

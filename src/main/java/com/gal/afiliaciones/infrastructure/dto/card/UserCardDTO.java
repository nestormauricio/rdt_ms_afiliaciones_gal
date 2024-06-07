package com.gal.afiliaciones.infrastructure.dto.card;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserCardDTO {

    private String codeQR;
    private String fullNameWorked;
    private String typeDocumentWorker;
    private String numberDocumentWorker;
    private String typeDocumentEmployer;
    private String numberDocumentEmployer;
    private String nameBusiness;
    private String fistNameEmployer;
    private String lastNameEmployer;
    private String surnameEmployer;
    private String lastSurnameEmployer;
    private String dateAffiliated;
    private String typeContract;
    private String phoneARL;
    private String emailARL;
    private String addressARL;
    private String siteWeb;
}

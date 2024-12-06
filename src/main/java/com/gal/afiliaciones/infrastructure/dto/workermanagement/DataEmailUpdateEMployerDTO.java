package com.gal.afiliaciones.infrastructure.dto.workermanagement;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataEmailUpdateEMployerDTO {

    private String nameWhoMadeUpdate;
    private String sectionUpdated;
    private String emailEmployer;

}

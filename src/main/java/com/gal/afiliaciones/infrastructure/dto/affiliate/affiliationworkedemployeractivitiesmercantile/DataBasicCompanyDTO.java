package com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationworkedemployeractivitiesmercantile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataBasicCompanyDTO {

    private String typeDocumentIdentification;
    private String numberIdentification;
    private Long digitVerificationDV;
    private String businessName;
    private char typePerson;
    private Long numberWorkers;
    private char zoneLocationEmployer;
    private String department;
    private String cityMunicipality;
    private String address;
    private String phoneOne;
    private String phoneTwo;
    private String email;
    // verifica si la informacion de la direccion de contacto es la misma informacion de la empresa, con el fin de no duplicar la
    private Boolean addressContactSameCompany;


}

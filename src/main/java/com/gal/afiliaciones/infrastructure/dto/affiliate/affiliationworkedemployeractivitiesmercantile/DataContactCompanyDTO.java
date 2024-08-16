package com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationworkedemployeractivitiesmercantile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataContactCompanyDTO {

    private Long idDataBasicCompany;
    private String department;
    private String cityMunicipality;
    private String address;
    private String phoneOne;
    private String phoneTwo;
    private String email;
}

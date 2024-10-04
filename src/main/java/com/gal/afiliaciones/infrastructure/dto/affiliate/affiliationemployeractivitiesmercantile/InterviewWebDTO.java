package com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewWebDTO {

    DataLegalRepresentativeDTO dataLegalRepresentativeDTO;
    DataBasicCompanyDTO dataBasicCompanyDTO;
    String filedNumber;

    public boolean hasNullDataLegalRepresentativeDTO(){
        return dataLegalRepresentativeDTO != null;
    }

    public boolean hasNullDataBasicCompanyDTO(){
        return dataBasicCompanyDTO != null;
    }

}

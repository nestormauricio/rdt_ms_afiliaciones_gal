package com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationworkedemployeractivitiesmercantile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataLegalRepresentativeDTO {

    private String typeDocumentIdentification;
    private String numberDocumentIdentification;
    private char typePerson;
    private String firstName;
    private String secondName;
    private String surname;
    private String secondSurname;
    private LocalDate dateBirth;
    private Long age;
    private String sex;
    private String nacionality;
    private String eps;
    private String afp;
    private String phoneOne;
    private String phoneTwo;
    private String email;
}

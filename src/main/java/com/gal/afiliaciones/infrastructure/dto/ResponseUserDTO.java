package com.gal.afiliaciones.infrastructure.dto;

import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseUserDTO {
    private Long id;
    private String identificationType;
    private String identification;
    private String firstName;
    private String secondName;
    private String surname;
    private String secondSurname;
    private LocalDate dateBirth;
    private int age;
    private String sex;
    private String otherSex;
    private Long nationality;
    private AddressDTO address;
    private String phoneNumber;
    private String phone2;
    private String email;
    private Boolean statusPreRegister;
    private Boolean statusActive;
    private Boolean statusStartAfiiliate;
    private Boolean statusInactive;
    private LocalDateTime lastAffiliationAttempt;
    private LocalDateTime statusInactiveSince;
    private Integer loginAttempts;
    private LocalDateTime lockoutTime;
    private Integer validAttempts;
    private LocalDateTime validOutTime;
    private Integer generateAttempts;
    private LocalDateTime generateOutTime;
    private String profileImage;
    private String profile;
    private LocalDateTime lastPasswordUpdate;
    private Boolean isPasswordExpired;
    private Long healthPromotingEntity;
    private Long pensionFundAdministrator;

}

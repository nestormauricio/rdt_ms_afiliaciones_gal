package com.gal.afiliaciones.domain.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@Data
@Table(name = "user_pre_register")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "identification_type")
    private String identificationType;
    @Column(name = "identification")
    private String identification;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "second_name")
    private String secondName;
    @Column(name = "surname")
    private String surname;
    @Column(name = "second_surname")
    private String secondSurname;
    @Column(name = "date_birth")
    private LocalDate dateBirth;
    @Column(name = "age")
    private int age;
    @Column(name = "sex")
    private String sex;
    @Column(name = "other_sex")
    private String otherSex;
    @Column(name = "nationality")
    private String nationality;
    @Column(name = "address")
    private String address;
    @Column(name = "phoneNumber")
    private String phoneNumber;
    @Column(name = "phone2")
    private Long phone2;
    @Column(name = "email")
    private String email;
    @Column(name = "status_pre_register")
    private Boolean statusPreRegister;
    @Column(name = "status_active")
    private Boolean statusActive;
    @Column(name = "status_start_affiliate")
    private Boolean statusStartAfiiliate;
    @Column(name = "status_inactive")
    private Boolean statusInactive;
    @Column(name = "last_affiliation_attempt")
    private LocalDateTime lastAffiliationAttempt;
    @Column(name = "status_inactive_since")
    private LocalDateTime statusInactiveSince;
    @Column(name = "login_attempts")
    private int loginAttempts;
    @Column(name = "lockout_time")
    private LocalDateTime lockoutTime;
    @Column(name = "valid_attempts")
    private Integer validAttempts;
    @Column(name = "valid_time")
    private LocalDateTime validOutTime;
    @Column(name = "generate_attempts")
    private Integer generateAttempts;
    @Column(name = "generate_time")
    private LocalDateTime generateOutTime;
    @Column(name = "profile_image")
    private String profileImage;
    @Column(name = "profile")
    private String profile;
    @Column(name = "id_department")
    private Long idDepartment;
    @Column(name = "id_city")
    private Long idCity;
    @Column(name = "id_main_street")
    private Long idMainStreet;
    @Column(name = "id_number_main_street")
    private Long idNumberMainStreet;
    @Column(name = "id_letter1_main_street")
    private Long idLetter1MainStreet;
    @Column(name = "bis")
    private Boolean isBis;
    @Column(name = "id_letter2_main_street")
    private Long idLetter2MainStreet;
    @Column(name = "id_cardinal_point_main_street")
    private Long idCardinalPointMainStreet;
    @Column(name = "id_number1_second_street")
    private Long idNum1SecondStreet;
    @Column(name = "id_letter_second_street")
    private Long idLetterSecondStreet;
    @Column(name = "id_number2_second_street")
    private Long idNum2SecondStreet;
    @Column(name = "id_cardinal_point2")
    private Long idCardinalPoint2;
    @Column(name = "id_horizontal_property1")
    private Long idHorizontalProperty1;
    @Column(name = "id_number_horizontal_property1")
    private Long idNumHorizontalProperty1;
    @Column(name = "id_horizontal_property2")
    private Long idHorizontalProperty2;
    @Column(name = "id_number_horizontal_property2")
    private Long idNumHorizontalProperty2;
    @Column(name = "id_horizontal_property3")
    private Long idHorizontalProperty3;
    @Column(name = "id_number_horizontal_property3")
    private Long idNumHorizontalProperty3;
    @Column(name = "id_horizontal_property4")
    private Long idHorizontalProperty4;
    @Column(name = "id_number_horizontal_property4")
    private Long idNumHorizontalProperty4;
}

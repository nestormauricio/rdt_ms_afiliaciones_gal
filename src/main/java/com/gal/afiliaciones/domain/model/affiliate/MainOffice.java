package com.gal.afiliaciones.domain.model.affiliate;

import com.gal.afiliaciones.domain.model.UserMain;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "main_office")
public class MainOffice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "code")
    private String code;
    @Column(name = "name")
    private String mainOfficeName;
    @Column(name = "department")
    private String mainOfficeDepartment;
    @Column(name = "city")
    private String mainOfficeCity;
    @Column(name = "zone")
    private String mainOfficeZone;
    @Column(name = "address")
    private String mainOfficeAddress;
    @Column(name = "phone")
    private String mainOfficePhoneNumber;
    @Column(name = "email")
    private String mainOfficeEmail;
    @ManyToOne
    @JoinColumn(name = "office_manager", referencedColumnName = "id")
    private UserMain officeManager;

}
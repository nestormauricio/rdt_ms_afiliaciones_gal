package com.gal.afiliaciones.domain.model.affiliate;

import com.gal.afiliaciones.domain.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

@Table(name = "main_office")
public class MainOffice {

    @Id
    private String officeCode;

    @Column(nullable = false)
    private String officeName;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private String municipality;

    @Column(nullable = false)
    private String locationZone;

    @Column(nullable = false)
    private String address;

    private String phone;

    private String email;

    @ManyToOne
    @JoinColumn(name = "office_manager", referencedColumnName = "id")
    private User officeManager;

    @Column(nullable = false)
    private String idDocumentType;

    @Column(nullable = false)
    private String idDocumentNumber;

    private String managerEmail;

    // Getters and setters, equals and hashCode
}
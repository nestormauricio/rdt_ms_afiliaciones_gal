package com.gal.afiliaciones.domain.model;


import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Set;

@Entity
@NoArgsConstructor
@Data
@Table(name = "tmp_dependent_worked")
public class DependentWorked {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToMany(mappedBy = "id", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TypeAffiliation> id_type_affiliation;
    private String document_number_employer;
    private String business_name;
    private String first_name_employer;
    private String last_name_employer;
    private String surname_employer;
    private String second_surname_employer;
    private Date date_affiliation;
    private Date date_start_coverage;
    private String status_affiliation;
    private Date date_withdrawal;
    private String position;
    private String farewell;
}

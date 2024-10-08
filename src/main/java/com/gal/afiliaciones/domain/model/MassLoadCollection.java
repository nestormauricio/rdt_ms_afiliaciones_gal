package com.gal.afiliaciones.domain.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "carga_masiva_recaudo")
@Entity
public class MassLoadCollection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "estado_de_carga")
    private String loadStatus;

    @Column(name = "fecha_de_carga")
    private LocalDateTime dateLoad;

    @OneToMany(mappedBy = "massLoadCollection", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<MassiveCollection> massiveCollectionList = new ArrayList<>();

    @OneToMany(mappedBy = "massLoadCollection")
    private List<MassiveUploadDetail>  massiveUploadDetails;

    @Column(name = "tipo_carga")
    private String loadType;

    @Column(name = "identification_user")
    private String identificationUser;
}
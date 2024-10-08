package com.gal.afiliaciones.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "massive_upload_detail")
@Entity
public class MassiveUploadDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "row_number")
    private String rowNumber;

    @Column(name = "status")
    private String status;

    @Column(name = "error_description")
    private String errorDescription;

    @Column(name = "file_type")
    private Long fileType;

    @ManyToOne
    @JoinColumn(name = "id_massive_upload")
    private MassLoadCollection massLoadCollection;
}
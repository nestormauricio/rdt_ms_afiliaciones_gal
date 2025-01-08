package com.gal.afiliaciones.domain.model.workspaceofficial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "workspace_option_official")
public class WorkspaceOfficialOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "id_module")
    private Long idModule;
    @Column(name = "id_option")
    private Long idOption;
    @Column(name = "id_official")
    private Long idOfficial;
    @Column(name = "name_image")
    private String nameImage;

}

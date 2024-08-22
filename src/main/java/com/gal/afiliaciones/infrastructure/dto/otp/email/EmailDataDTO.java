package com.gal.afiliaciones.infrastructure.dto.otp.email;

import com.gal.afiliaciones.infrastructure.dto.alfresco.FileBase64DTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EmailDataDTO {

    private String destinatario;
    private String plantilla;
    private Map<String, Object> datos;
    private byte[] adjunto;
    private List<FileBase64DTO> adjuntos;
    private String[] concopia;
    private String de;
}
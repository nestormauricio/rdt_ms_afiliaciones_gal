package com.gal.afiliaciones.infrastructure.dto.typeemployerdocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentRequestDTO {

    private Long idDocument;
    private MultipartFile file;

}


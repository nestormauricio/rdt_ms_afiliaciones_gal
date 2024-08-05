package com.gal.afiliaciones.infrastructure.dto.alfresco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
@AllArgsConstructor
public class AlfrescoUploadRequest {

    private Long deliquentId;
    private String folderId;
    private MultipartFile file;

}

package com.gal.afiliaciones.application.service.alfresco;

import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadRequest;
import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadResponse;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ConsultFiles;

import java.io.IOException;
import java.util.Optional;

public interface AlfrescoService {

    AlfrescoUploadResponse uploadFileAlfresco(AlfrescoUploadRequest request) throws IOException;
    AlfrescoUploadResponse createFolder(String idParentNode, String nameFolder);
    Optional<ConsultFiles> getIdDocumentsFolder(String idFolder);
    Optional<String> getDocument(String idDocument);
}

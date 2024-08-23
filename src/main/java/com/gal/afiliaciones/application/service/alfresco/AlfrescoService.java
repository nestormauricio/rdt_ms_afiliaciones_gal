package com.gal.afiliaciones.application.service.alfresco;

import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadRequest;
import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadResponse;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ConsultFiles;
import com.gal.afiliaciones.infrastructure.dto.alfresco.DocumentBase64;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface AlfrescoService {

    AlfrescoUploadResponse uploadFileAlfresco(AlfrescoUploadRequest request) throws IOException;
    AlfrescoUploadResponse createFolder(String idParentNode, String nameFolder);
    Optional<ConsultFiles> getIdDocumentsFolder(String idFolder);
    List<DocumentBase64> getDocument(String idDocument);
}

package com.gal.afiliaciones.application.service.ruaf;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

public interface RuafFilesHelper {

    void saveRuafFile(String fileName, String idAlfresco, boolean isSuccessful);
    String uploadAlfrescoFile(String fileName, MultipartFile file, String idFolderAlfresco) throws IOException;
    String buildFileName();
    String buildName(String firstName, String secondName, String lastName, String secondLastName);

}

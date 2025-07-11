package com.gal.afiliaciones.application.service.ruaf;

import java.io.File;
import java.io.IOException;

public interface RuafService {

    String generateFiles();
    String uploadAlfrescoFile(String fileName, File file, String idFolderAlfresco) throws IOException;

}

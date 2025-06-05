package com.gal.afiliaciones.application.service.documentnamestandardization.impl;

import com.gal.afiliaciones.application.service.documentnamestandardization.DocumentNameStandardizationService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import org.springframework.stereotype.Service;

@Service
public class DocumentNameStandardizationServiceImpl implements DocumentNameStandardizationService {

    @Override
    public String getName(String fileName, String nomenclature, String numberDocument) {

        if(fileName == null || !fileName.contains(".") || numberDocument == null || numberDocument.isEmpty())
            throw new AffiliationError("Error al generar el nombre del documento");

        return nomenclature + "-" + numberDocument + fileName.substring(fileName.lastIndexOf('.'));
    }
}

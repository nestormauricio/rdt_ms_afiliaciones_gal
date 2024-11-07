package com.gal.afiliaciones.application.service.affiliate;

import com.gal.afiliaciones.domain.model.affiliate.MainOffice;

import java.util.List;

public interface MainOfficeService {
    List<MainOffice> getAllMainOffices();
    MainOffice getMainOfficeByCode(String officeCode);
    MainOffice saveMainOffice(MainOffice mainOffice);
    MainOffice findById(Long id);
}
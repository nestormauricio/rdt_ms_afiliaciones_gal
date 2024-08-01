package com.gal.afiliaciones.application.service;

import com.gal.afiliaciones.domain.model.affiliate.MainOffice;

import java.util.List;

public interface MainOfficeService {
    List<MainOffice> getAllMainOffices();
    MainOffice getMainOfficeByCode(String officeCode);
}
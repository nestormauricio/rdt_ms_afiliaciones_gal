package com.gal.afiliaciones.application.service.impl.affiliate;

import com.gal.afiliaciones.application.service.MainOfficeService;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.MainOfficeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MainOfficeServiceImpl implements MainOfficeService {

    @Autowired
    private MainOfficeRepository repository;

    @Override
    public List<MainOffice> getAllMainOffices() {
        return repository.findAll();
    }

    @Override
    public MainOffice getMainOfficeByCode(String officeCode) {
        return repository.findById(officeCode).orElse(null);
    }
}

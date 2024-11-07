package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.MainOfficeService;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.MainOfficeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MainOfficeServiceImpl implements MainOfficeService {

    private final MainOfficeRepository repository;

    @Override
    public List<MainOffice> getAllMainOffices() {
        return repository.findAll();
    }

    @Override
    public MainOffice getMainOfficeByCode(String officeCode) {
        return repository.findByCode(officeCode);
    }

    @Override
    public MainOffice saveMainOffice(MainOffice mainOffice){
        return repository.save(mainOffice);
    }

    @Override
    public MainOffice findById(Long id){
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Sede no encontrada"));
    }

}

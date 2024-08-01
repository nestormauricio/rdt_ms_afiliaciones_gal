package com.gal.afiliaciones.application.service.impl.affiliate;

import com.gal.afiliaciones.application.service.AffiliateService;
import com.gal.afiliaciones.application.service.CreationAffiliateService;
import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.DomesticServiceAffiliationDTO;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.MainOfficeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.WorkCenterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CreationAffiliateServiceImpl implements CreationAffiliateService {

    @Autowired
    private IUserPreRegisterRepository userRepository;

    @Autowired
    private WorkCenterRepository workCenterRepository;

    @Autowired
    private MainOfficeRepository mainOfficeRepository;

    @Autowired
    private AffiliateRepository affiliateRepository;


    @Override
    public DomesticServiceAffiliationDTO createDomesticServiceAffiliation(DomesticServiceAffiliationDTO dto) {
        Affiliate savedAffiliate = affiliateRepository.save(dto.getAffiliate());
        User savedUser = userRepository.save(dto.getUsuario());
        User savedUserLegalRepresentative = userRepository.save(dto.getUserLegalRepresentative());

        // Save Main Office and Work Center
        dto.getMainOffice().setOfficeManager(savedUser);
        dto.getWorkCenter().setWorkCenterManager(savedUser);


        mainOfficeRepository.save(dto.getMainOffice());
        workCenterRepository.save(dto.getWorkCenter());

        // Assuming we might need to update the DTO with the saved entities' info
        dto.setUsuario(savedUser);
        dto.setUserLegalRepresentative(savedUserLegalRepresentative);

        return dto;
    }
}

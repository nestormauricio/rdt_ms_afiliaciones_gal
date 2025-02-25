package com.gal.afiliaciones.application.service.validatecontributorelationship.impl;


import com.gal.afiliaciones.infrastructure.dto.validatecontributorelationship.ValidateContributorRequest;
import com.gal.afiliaciones.application.service.validatecontributorelationship.ValidateContributorRelationShipService;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ValidateContributorRelationShipServiceImpl implements ValidateContributorRelationShipService {
    private final AffiliateRepository affiliateRepository;

    @Override
    public String validateRelationShip(ValidateContributorRequest request){

        List<Affiliate> affiliates = new ArrayList<>();
        if (!request.getEmployerIdentificationType().equals(Constant.NI)) {
            affiliates = affiliateRepository.findAllByDocumentTypeAndDocumentNumber
                    (request.getEmployerIdentificationType(), request.getEmployerIdentificationNumber());
        } else {
            Specification<Affiliate> spc = AffiliateSpecification.findByNit(request.getEmployerIdentificationNumber());
            affiliates = affiliateRepository.findAll(spc);
        }

        if (affiliates.isEmpty()) {
            throw new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND);
        }

        Affiliate affiliate = affiliates.get(0);

        //Consultar los cotizantes por NIT_Company
        List<Affiliate> affiliatesByNitCompany = affiliateRepository.findByNitCompany(affiliate.getNitCompany());

        if (affiliatesByNitCompany.isEmpty()) {
            throw new AffiliateNotFound(Constant.AFFILIATE_NOT_FOUND);
        }

        List<Affiliate> employees = filterNonEmployerAffiliates(affiliatesByNitCompany);

        Optional<Affiliate> employeeOptional = findEmployee(employees, request);

        return employeeOptional.isPresent() ?
                "Ok" : "El cotizante no tiene un vínculo laboral vigente con el aportante. ¿Desea continuar de todas formas?";
    }

    private Optional<Affiliate> findEmployee(List<Affiliate> employees, ValidateContributorRequest request) {
        return employees.stream()
                .filter(employee ->
                        employee.getDocumentNumber().equals(request.getEmployeeIdentificationNumber())
                                && employee.getDocumentType().equals(request.getEmployeeIdentificationType())
                )
                .findFirst();
    }

    private List<Affiliate> filterNonEmployerAffiliates(List<Affiliate> affiliates) {
        return affiliates.stream()
                .filter(aff ->
                        !aff.getAffiliationSubType().equals(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE)
                                && !aff.getAffiliationSubType().equals(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC)
                )
                .toList();
    }
}

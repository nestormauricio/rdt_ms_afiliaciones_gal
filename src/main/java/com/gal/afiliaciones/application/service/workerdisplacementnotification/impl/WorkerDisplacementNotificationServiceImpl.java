package com.gal.afiliaciones.application.service.workerdisplacementnotification.impl;

import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.application.service.workerdisplacementnotification.WorkerDisplacementNotificationService;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.domain.model.Department;
import com.gal.afiliaciones.domain.model.Municipality;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.workerdisplacementnotification.WorkerDisplacementNotification;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.DepartmentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.MunicipalityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.workerdisplacementnotification.WorkerDisplacementNotificationRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.eps.HealthPromotingEntityRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.afp.FundPensionRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.domain.model.Health;
import com.gal.afiliaciones.domain.model.FundPension;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.CreateDisplacementRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementListResponse;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementNotificationDTO;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.DisplacementQueryResponse;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.UpdateDisplacementRequest;
import com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.WorkerSummaryDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class WorkerDisplacementNotificationServiceImpl implements WorkerDisplacementNotificationService {

    private final AffiliateRepository affiliateRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationRepository;
    private final WorkerDisplacementNotificationRepository displacementRepository;
    private final DepartmentRepository departmentRepository;
    private final MunicipalityRepository municipalityRepository;
    private final HealthPromotingEntityRepository healthRepository;
    private final FundPensionRepository fundPensionRepository;
    private final FiledService filedService;
    private final IUserPreRegisterRepository userPreRegisterRepository;

    @Override
    public List<com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.EmploymentRelationshipDTO> getEmploymentRelationships(
            String workerDocType, String workerDocNumber, String employerNit) {
        log.info("Listando relaciones laborales activas - Trabajador: {} {}, Empleador: {}",
                workerDocType, workerDocNumber, employerNit);

        try {
            List<Affiliate> allForEmployer = affiliateRepository.findByNitCompany(employerNit);
            List<Affiliate> employees = filterNonEmployerAffiliates(allForEmployer);
            List<Affiliate> workerAffiliations = employees.stream()
                    .filter(aff -> workerDocType.equals(aff.getDocumentType())
                            && workerDocNumber.equals(aff.getDocumentNumber()))
                    .toList();
            List<Affiliate> active = filterActiveRelationships(workerAffiliations);

            return active.stream().map(aff ->
                    com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.EmploymentRelationshipDTO.builder()
                            .relationshipId(String.valueOf(aff.getIdAffiliate()))
                            .affiliationType(aff.getAffiliationType())
                            .jobPosition(null)
                            .contractStartDate(aff.getCoverageStartDate() != null ? aff.getCoverageStartDate().toString() : null)
                            .contractEndDate(aff.getRetirementDate() != null ? aff.getRetirementDate().toString() : null)
                            .status(aff.getAffiliationStatus())
                            .description(String.format("%s - %s", aff.getAffiliationType(), aff.getAffiliationStatus()))
                            .build()
            ).toList();
        } catch (Exception ex) {
            log.error("Error obteniendo relaciones laborales: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error obteniendo relaciones laborales", ex);
        }
    }

    @Override
    public java.util.List<com.gal.afiliaciones.infrastructure.dto.workerdisplacementnotification.SubCompanyDTO> getSubCompanies(String employerNit) {
        log.info("Listando sub-empresas para empleador: {}", employerNit);
        try {
            // Placeholder: Integrate with proper repository/source if available
            if (!com.gal.afiliaciones.infrastructure.utils.Constant.NIT_MAYORALTY_BOGOTA.equals(employerNit)) {
                return java.util.List.of();
            }
            return java.util.List.of();
        } catch (Exception ex) {
            log.error("Error obteniendo sub-empresas: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error obteniendo sub-empresas", ex);
        }
    }

    @Override
    public DisplacementQueryResponse consultWorkerByDocument(DisplacementQueryRequest request) {
        log.info("Consultando trabajador con documento: {} - {} para empleador: {} - {}", 
                request.getWorkerIdentificationType(), request.getWorkerIdentificationNumber(),
                request.getEmployerIdentificationType(), request.getEmployerIdentificationNumber());

        try {
            // Validate request
            validateRequest(request);

            // Find employer by document
            Affiliate employer = findEmployer(request);
            log.info("Empleador encontrado: {} - NIT: {}", employer.getCompany(), employer.getNitCompany());
            
            // Find all workers for this employer
            log.debug("=== SEARCHING FOR ALL AFFILIATES BY EMPLOYER NIT ===");
            log.debug("SQL Query equivalent: SELECT * FROM affiliate WHERE nit_company = '{}'", employer.getNitCompany());
            
            List<Affiliate> allWorkers = affiliateRepository.findByNitCompany(employer.getNitCompany());
            log.info("Total afiliados encontrados para el empleador NIT '{}': {}", employer.getNitCompany(), allWorkers.size());
            
            if (log.isDebugEnabled()) {
                log.debug("All affiliates for employer:");
                for (int i = 0; i < allWorkers.size(); i++) {
                    Affiliate aff = allWorkers.get(i);
                    log.debug("  [{}] ID: {}, Doc: {}-{}, Type: '{}', SubType: '{}', Status: '{}'", 
                            i+1, aff.getIdAffiliate(), aff.getDocumentType(), aff.getDocumentNumber(), 
                            aff.getAffiliationType(), aff.getAffiliationSubType(), aff.getAffiliationStatus());
                }
            }
            
            // Filter to get only employees (not employers)
            log.debug("=== FILTERING NON-EMPLOYER AFFILIATES ===");
            log.debug("Filtering out affiliates with subtypes: '{}' and '{}'", 
                    Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE, Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
            
            List<Affiliate> employees = filterNonEmployerAffiliates(allWorkers);
            log.info("Total empleados (sin empleadores): {}", employees.size());
            
            if (log.isDebugEnabled()) {
                log.debug("Filtered employees:");
                for (int i = 0; i < employees.size(); i++) {
                    Affiliate emp = employees.get(i);
                    log.debug("  [{}] ID: {}, Doc: {}-{}, Type: '{}', SubType: '{}', Status: '{}'", 
                            i+1, emp.getIdAffiliate(), emp.getDocumentType(), emp.getDocumentNumber(), 
                            emp.getAffiliationType(), emp.getAffiliationSubType(), emp.getAffiliationStatus());
                }
            }
            
            // Find the specific worker
            log.debug("=== SEARCHING FOR SPECIFIC WORKER ===");
            log.debug("Looking for worker with document: {}-{}", 
                    request.getWorkerIdentificationType(), request.getWorkerIdentificationNumber());
            
            List<Affiliate> workerAffiliations = findWorkerAffiliations(employees, request);
            log.info("Afiliaciones encontradas para el trabajador {}-{}: {}", 
                    request.getWorkerIdentificationType(), request.getWorkerIdentificationNumber(), workerAffiliations.size());
            
            if (workerAffiliations.isEmpty()) {
                return buildWorkerNotFoundResponse();
            }

            // Get the first worker affiliation to build basic info
            Affiliate workerAffiliate = workerAffiliations.get(0);
            
            // Check if worker has multiple active relationships with this employer
            List<Affiliate> activeRelationships = filterActiveRelationships(workerAffiliations);
            boolean hasMultipleActive = activeRelationships.size() > 1;
            
            log.info("=== FINAL RESULT ===");
            log.info("Worker found: YES");
            log.info("Total affiliations: {}", workerAffiliations.size());
            log.info("Active relationships: {}", activeRelationships.size());
            log.info("Has multiple active relationships: {}", hasMultipleActive);
            
            // Build response with worker information
            DisplacementQueryResponse response = buildWorkerFoundResponse(workerAffiliate, hasMultipleActive, activeRelationships.size());
            
            log.info("Response built successfully - Worker exists: {}, Multiple relationships: {}", 
                    response.isWorkerExists(), response.isHasMultipleActiveRelationships());
            
            return response;
            
        } catch (AffiliateNotFound ex) {
            log.error("Empleador no encontrado: {} - {}", 
                    request.getEmployerIdentificationType(), request.getEmployerIdentificationNumber());
            return buildEmployerNotFoundResponse(request);
        } catch (Exception ex) {
            log.error("Error inesperado consultando trabajador: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error consultando trabajador", ex);
        }
    }

    @Override
    public boolean hasMultipleActiveRelationships(String workerDocType, String workerDocNumber, String employerNit) {
        try {
            List<Affiliate> allWorkers = affiliateRepository.findByNitCompany(employerNit);
            List<Affiliate> employees = filterNonEmployerAffiliates(allWorkers);
            
            List<Affiliate> workerAffiliations = employees.stream()
                    .filter(aff -> aff.getDocumentType().equals(workerDocType) 
                                && aff.getDocumentNumber().equals(workerDocNumber))
                    .toList();
            
            List<Affiliate> activeRelationships = filterActiveRelationships(workerAffiliations);
            
            return activeRelationships.size() > 1;
        } catch (Exception ex) {
            log.error("Error verificando múltiples relaciones activas: {}", ex.getMessage(), ex);
            return false;
        }
    }

    private void validateRequest(DisplacementQueryRequest request) {
        log.debug("=== VALIDATING REQUEST ===");
        log.debug("Request object: {}", request);
        
        if (request == null) {
            log.error("Request is null");
            throw new IllegalArgumentException("La solicitud no puede ser nula");
        }
        
        log.debug("Employer ID Type: '{}', Employer ID Number: '{}'", 
                request.getEmployerIdentificationType(), request.getEmployerIdentificationNumber());
        log.debug("Worker ID Type: '{}', Worker ID Number: '{}'", 
                request.getWorkerIdentificationType(), request.getWorkerIdentificationNumber());
        
        if (request.getEmployerIdentificationNumber() == null || request.getEmployerIdentificationNumber().trim().isEmpty()) {
            log.error("Employer identification number is null or empty");
            throw new IllegalArgumentException("El número de identificación del empleador es requerido");
        }
        if (request.getWorkerIdentificationNumber() == null || request.getWorkerIdentificationNumber().trim().isEmpty()) {
            log.error("Worker identification number is null or empty");
            throw new IllegalArgumentException("El número de identificación del trabajador es requerido");
        }
        
        log.debug("Request validation passed successfully");
    }

    private Affiliate findEmployer(DisplacementQueryRequest request) {
        log.debug("=== SEARCHING FOR EMPLOYER ===");
        log.debug("Employer search criteria - Type: '{}', Number: '{}'", 
                request.getEmployerIdentificationType(), request.getEmployerIdentificationNumber());
        log.debug("Constant.NI value: '{}'", Constant.NI);
        log.debug("Is employer type NI? {}", request.getEmployerIdentificationType().equals(Constant.NI));
        
        List<Affiliate> employers;
        
        if (request.getEmployerIdentificationType().equals(Constant.NI)) {
            // For NIT, search by nit_company field (this is the correct approach for companies)
            log.debug("Searching employer by NIT in 'affiliate' table using nit_company field");
            log.debug("SQL Query equivalent: SELECT * FROM affiliate WHERE nit_company = '{}'", 
                    request.getEmployerIdentificationNumber());
            
            employers = affiliateRepository.findByNitCompany(request.getEmployerIdentificationNumber());
            
            log.debug("NIT search result: Found {} records with nit_company = '{}'", 
                    employers.size(), request.getEmployerIdentificationNumber());
            
            // Filter to get employer records (not workers)
            if (!employers.isEmpty()) {
                List<Affiliate> employerRecords = employers.stream()
                        .filter(aff -> aff.getAffiliationSubType() != null && 
                                (aff.getAffiliationSubType().contains("Empleador") || 
                                 aff.getAffiliationType() != null && aff.getAffiliationType().contains("Empleador")))
                        .toList();
                
                log.debug("Filtered employer records: {} out of {} total records", 
                        employerRecords.size(), employers.size());
                
                if (!employerRecords.isEmpty()) {
                    employers = employerRecords;
                } else {
                    // If no specific employer records found, use the first record as it represents the company
                    log.debug("No specific employer records found, using first record as company representative");
                }
            }
        } else {
            // For other document types, search by document type and number
            log.debug("Searching employer by document type and number in 'affiliate' table");
            log.debug("SQL Query equivalent: SELECT * FROM affiliate WHERE document_type = '{}' AND document_number = '{}'", 
                    request.getEmployerIdentificationType(), request.getEmployerIdentificationNumber());
            
            employers = affiliateRepository.findAllByDocumentTypeAndDocumentNumber(
                    request.getEmployerIdentificationType(), 
                    request.getEmployerIdentificationNumber());
            
            log.debug("Document search result: Found {} employers with document type '{}' and number '{}'", 
                    employers.size(), request.getEmployerIdentificationType(), request.getEmployerIdentificationNumber());
        }

        if (employers.isEmpty()) {
            log.error("NO EMPLOYER FOUND - Search criteria: Type='{}', Number='{}'", 
                    request.getEmployerIdentificationType(), request.getEmployerIdentificationNumber());
            log.error("Database table 'affiliate' returned 0 results");
            throw new AffiliateNotFound("Empleador no encontrado con los datos proporcionados");
        }

        Affiliate foundEmployer = employers.get(0);
        log.info("EMPLOYER FOUND - ID: {}, Company: '{}', NIT: '{}', Document: '{}-{}', SubType: '{}'", 
                foundEmployer.getIdAffiliate(), foundEmployer.getCompany(), foundEmployer.getNitCompany(),
                foundEmployer.getDocumentType(), foundEmployer.getDocumentNumber(), foundEmployer.getAffiliationSubType());
        log.debug("Employer details: {}", foundEmployer);
        
        return foundEmployer;
    }

    private List<Affiliate> filterNonEmployerAffiliates(List<Affiliate> affiliates) {
        log.debug("Filtering {} affiliates to exclude employers", affiliates.size());
        log.debug("Exclusion criteria - SubType NOT IN: ['{}', '{}']", 
                Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE, Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
        
        List<Affiliate> filtered = affiliates.stream()
                .filter(aff -> {
                    boolean isEmployerMercantile = Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE.equals(aff.getAffiliationSubType());
                    boolean isEmployerDomestic = Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC.equals(aff.getAffiliationSubType());
                    boolean shouldInclude = !isEmployerMercantile && !isEmployerDomestic;
                    
                    log.debug("Affiliate ID {}: SubType='{}' -> Include: {} (Mercantile: {}, Domestic: {})", 
                            aff.getIdAffiliate(), aff.getAffiliationSubType(), shouldInclude, isEmployerMercantile, isEmployerDomestic);
                    
                    return shouldInclude;
                })
                .toList();
        
        log.debug("Filtering result: {} employees after excluding {} employers", 
                filtered.size(), affiliates.size() - filtered.size());
        
        return filtered;
    }

    private List<Affiliate> findWorkerAffiliations(List<Affiliate> employees, DisplacementQueryRequest request) {
        log.debug("Searching for worker in {} employees", employees.size());
        log.debug("Worker search criteria: document_type = '{}' AND document_number = '{}'", 
                request.getWorkerIdentificationType(), request.getWorkerIdentificationNumber());
        
        List<Affiliate> workerAffiliations = employees.stream()
                .filter(employee -> {
                    boolean docNumberMatch = employee.getDocumentNumber().equals(request.getWorkerIdentificationNumber());
                    boolean docTypeMatch = employee.getDocumentType().equals(request.getWorkerIdentificationType());
                    boolean isMatch = docNumberMatch && docTypeMatch;
                    
                    log.debug("Employee ID {}: Doc {}-{} -> Match: {} (Type: {}, Number: {})", 
                            employee.getIdAffiliate(), employee.getDocumentType(), employee.getDocumentNumber(),
                            isMatch, docTypeMatch, docNumberMatch);
                    
                    return isMatch;
                })
                .toList();
        
        log.debug("Worker search result: Found {} affiliations for worker {}-{}", 
                workerAffiliations.size(), request.getWorkerIdentificationType(), request.getWorkerIdentificationNumber());
        
        if (!workerAffiliations.isEmpty()) {
            log.debug("Worker affiliations found:");
            for (int i = 0; i < workerAffiliations.size(); i++) {
                Affiliate worker = workerAffiliations.get(i);
                log.debug("  [{}] ID: {}, Filed: '{}', Type: '{}', Status: '{}', Date: {}", 
                        i+1, worker.getIdAffiliate(), worker.getFiledNumber(), worker.getAffiliationType(), 
                        worker.getAffiliationStatus(), worker.getAffiliationDate());
            }
        }
        
        return workerAffiliations;
    }

    private List<Affiliate> filterActiveRelationships(List<Affiliate> workerAffiliations) {
        log.debug("=== FILTERING ACTIVE RELATIONSHIPS ===");
        log.debug("Filtering {} worker affiliations for active status", workerAffiliations.size());
        log.debug("Active status constant: '{}'", Constant.AFFILIATION_STATUS_ACTIVE);
        
        List<Affiliate> activeRelationships = workerAffiliations.stream()
                .filter(aff -> {
                    boolean isActive = Constant.AFFILIATION_STATUS_ACTIVE.equals(aff.getAffiliationStatus());
                    log.debug("Affiliation ID {}: Status='{}' -> Active: {}", 
                            aff.getIdAffiliate(), aff.getAffiliationStatus(), isActive);
                    return isActive;
                })
                .toList();
        
        log.info("Active relationships found: {} out of {} total affiliations", 
                activeRelationships.size(), workerAffiliations.size());
        
        if (!activeRelationships.isEmpty()) {
            log.debug("Active relationships details:");
            for (int i = 0; i < activeRelationships.size(); i++) {
                Affiliate active = activeRelationships.get(i);
                log.debug("  [{}] ID: {}, Filed: '{}', Type: '{}', Status: '{}', Coverage: {}", 
                        i+1, active.getIdAffiliate(), active.getFiledNumber(), active.getAffiliationType(), 
                        active.getAffiliationStatus(), active.getCoverageStartDate());
            }
        }
        
        return activeRelationships;
    }

    private DisplacementQueryResponse buildWorkerNotFoundResponse() {
        return DisplacementQueryResponse.builder()
                .workerExists(false)
                .hasMultipleActiveRelationships(false)
                .messageResponse("Atención. El trabajador no existe, por favor valida nuevamente.")
                .activeRelationshipsCount(0)
                .build();
    }

    private DisplacementQueryResponse buildEmployerNotFoundResponse(DisplacementQueryRequest request) {
        return DisplacementQueryResponse.builder()
                .workerExists(false)
                .hasMultipleActiveRelationships(false)
                .messageResponse(String.format("Atención. El empleador con documento %s - %s no existe, por favor valida nuevamente.", 
                        request.getEmployerIdentificationType(), request.getEmployerIdentificationNumber()))
                .activeRelationshipsCount(0)
                .build();
    }

    private DisplacementQueryResponse buildWorkerFoundResponse(Affiliate workerAffiliate, boolean hasMultipleActive, int activeCount) {
        DisplacementQueryResponse.DisplacementQueryResponseBuilder responseBuilder = DisplacementQueryResponse.builder()
                .workerExists(true)
                .hasMultipleActiveRelationships(hasMultipleActive)
                .activeRelationshipsCount(activeCount)
                .workerDocumentType(workerAffiliate.getDocumentType())
                .workerDocumentNumber(workerAffiliate.getDocumentNumber())
                .workerAffiliationType(workerAffiliate.getAffiliationType())
                .workerStatus(workerAffiliate.getAffiliationStatus());

        // Get detailed worker information based on affiliation type
        if (Constant.TYPE_AFFILLATE_INDEPENDENT.equals(workerAffiliate.getAffiliationType())) {
            setIndependentWorkerDetails(responseBuilder, workerAffiliate);
        } else {
            setDependentWorkerDetails(responseBuilder, workerAffiliate);
        }

        if (hasMultipleActive) {
            responseBuilder.messageResponse("Trabajador encontrado. Se habilitará la grilla de desplazamientos debido a múltiples relaciones activas.");
        } else {
            responseBuilder.messageResponse("Trabajador encontrado con una relación laboral activa.");
        }

        return responseBuilder.build();
    }

    private void setIndependentWorkerDetails(DisplacementQueryResponse.DisplacementQueryResponseBuilder responseBuilder, Affiliate workerAffiliate) {
        log.debug("=== RETRIEVING INDEPENDENT WORKER DETAILS ===");
        log.debug("Searching in 'affiliation_detail' table for filed_number: '{}'", workerAffiliate.getFiledNumber());
        log.debug("SQL Query equivalent: SELECT * FROM affiliation_detail WHERE filed_number = '{}'", workerAffiliate.getFiledNumber());
        
        try {
            Optional<Affiliation> affiliationOpt = affiliationRepository.findByFiledNumber(workerAffiliate.getFiledNumber());
            
            if (affiliationOpt.isPresent()) {
                Affiliation affiliation = affiliationOpt.get();
                log.info("Independent worker details found in 'affiliation_detail' table - Name: {} {}", 
                        affiliation.getFirstName(), affiliation.getSurname());
                log.debug("Worker details: FirstName='{}', SecondName='{}', Surname='{}', SecondSurname='{}', Email='{}', Phone1='{}'", 
                        affiliation.getFirstName(), affiliation.getSecondName(), affiliation.getSurname(), 
                        affiliation.getSecondSurname(), affiliation.getEmail(), affiliation.getPhone1());
                
                responseBuilder
                        .workerFirstName(affiliation.getFirstName())
                        .workerSecondName(affiliation.getSecondName())
                        .workerFirstSurname(affiliation.getSurname())
                        .workerSecondSurname(affiliation.getSecondSurname())
                        .workerBirthDate(affiliation.getDateOfBirth() != null ? affiliation.getDateOfBirth().toString() : null)
                        .workerAge(calculateAge(affiliation.getDateOfBirth()))
                        .workerSex(affiliation.getGender())
                        .workerNationality(affiliation.getNationality() != null ? affiliation.getNationality().toString() : null)
                        .workerCompleteAddress(buildCompleteAddress(affiliation))
                        .workerPhone1(affiliation.getPhone1())
                        .workerPhone2(affiliation.getPhone2())
                        .workerEmail(affiliation.getEmail());
            } else {
                log.warn("No independent worker details found in 'affiliation_detail' table for filed_number: '{}'", workerAffiliate.getFiledNumber());
            }
        } catch (Exception ex) {
            log.error("Error obteniendo detalles del trabajador independiente: {}", ex.getMessage(), ex);
        }
    }

    private void setDependentWorkerDetails(DisplacementQueryResponse.DisplacementQueryResponseBuilder responseBuilder, Affiliate workerAffiliate) {
        log.debug("=== RETRIEVING DEPENDENT WORKER DETAILS ===");
        log.debug("Searching in 'affiliation_dependent' table for filed_number: '{}'", workerAffiliate.getFiledNumber());
        log.debug("SQL Query equivalent: SELECT * FROM affiliation_dependent WHERE filed_number = '{}'", workerAffiliate.getFiledNumber());
        
        try {
            Optional<AffiliationDependent> affiliationOpt = affiliationDependentRepository.findByFiledNumber(workerAffiliate.getFiledNumber());
            
            if (affiliationOpt.isPresent()) {
                AffiliationDependent affiliation = affiliationOpt.get();
                log.info("Dependent worker details found in 'affiliation_dependent' table - Name: {} {}", 
                        affiliation.getFirstName(), affiliation.getSurname());
                log.debug("Worker details: FirstName='{}', SecondName='{}', Surname='{}', SecondSurname='{}', Email='{}', Phone1='{}'", 
                        affiliation.getFirstName(), affiliation.getSecondName(), affiliation.getSurname(), 
                        affiliation.getSecondSurname(), affiliation.getEmail(), affiliation.getPhone1());
                
                responseBuilder
                        .workerFirstName(affiliation.getFirstName())
                        .workerSecondName(affiliation.getSecondName())
                        .workerFirstSurname(affiliation.getSurname())
                        .workerSecondSurname(affiliation.getSecondSurname())
                        .workerBirthDate(affiliation.getDateOfBirth() != null ? affiliation.getDateOfBirth().toString() : null)
                        .workerAge(calculateAge(affiliation.getDateOfBirth()))
                        .workerSex(affiliation.getGender())
                        .workerNationality(affiliation.getNationality() != null ? affiliation.getNationality().toString() : null)
                        .workerCompleteAddress(buildCompleteAddress(affiliation))
                        .workerPhone1(affiliation.getPhone1())
                        .workerPhone2(affiliation.getPhone2())
                        .workerEmail(affiliation.getEmail());
            } else {
                log.warn("No dependent worker details found in 'affiliation_dependent' table for filed_number: '{}'", workerAffiliate.getFiledNumber());
            }
        } catch (Exception ex) {
            log.error("Error obteniendo detalles del trabajador dependiente: {}", ex.getMessage(), ex);
        }
    }

    private Integer calculateAge(LocalDate birthDate) {
        if (birthDate == null) {
            return null;
        }
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    private String buildCompleteAddress(Affiliation affiliation) {
        // Build complete address from affiliation data
        // This is a simplified version - you might need to adjust based on actual address fields
        StringBuilder address = new StringBuilder();
        
        if (affiliation.getAddress() != null) {
            address.append(affiliation.getAddress());
        }
        
        return address.length() > 0 ? address.toString() : null;
    }

    private String buildCompleteAddress(AffiliationDependent affiliation) {
        // Build complete address from dependent affiliation data
        StringBuilder address = new StringBuilder();
        
        if (affiliation.getAddress() != null) {
            address.append(affiliation.getAddress());
        }
        
        return address.length() > 0 ? address.toString() : null;
    }

    // ===== NEW DISPLACEMENT CRUD METHODS =====

    @Override
    public List<DisplacementNotificationDTO> getWorkerDisplacements(String workerDocType, String workerDocNumber, String employerNit) {
        log.info("Obteniendo desplazamientos para trabajador: {} - {} y empleador NIT: {}", 
                workerDocType, workerDocNumber, employerNit);

        try {
            List<WorkerDisplacementNotification> displacements = displacementRepository
                    .findByWorkerAndEmployer(workerDocType, workerDocNumber, employerNit);
            
            log.info("Encontrados {} desplazamientos", displacements.size());
            
            return displacements.stream()
                    .map(this::mapToDTO)
                    .toList();
                    
        } catch (Exception ex) {
            log.error("Error obteniendo desplazamientos: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error obteniendo desplazamientos", ex);
        }
    }

    @Override
    public List<DisplacementNotificationDTO> getEmployerDisplacements(String employerNit) {
        log.info("Obteniendo todos los desplazamientos para empleador NIT: {}", employerNit);

        try {
            List<WorkerDisplacementNotification> displacements = displacementRepository
                    .findByEmployerNit(employerNit);
            
            log.info("Encontrados {} desplazamientos para el empleador", displacements.size());
            
            return displacements.stream()
                    .map(this::mapToDTO)
                    .toList();
                    
        } catch (Exception ex) {
            log.error("Error obteniendo desplazamientos del empleador: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error obteniendo desplazamientos del empleador", ex);
        }
    }

    @Override
    public DisplacementListResponse getWorkerDisplacementsWithRelationshipStatus(DisplacementQueryRequest request) {
        log.info("Obteniendo desplazamientos con estado de relaciones para trabajador: {} - {} y empleador: {} - {}", 
                request.getWorkerIdentificationType(), request.getWorkerIdentificationNumber(),
                request.getEmployerIdentificationType(), request.getEmployerIdentificationNumber());

        try {
            // Validate request
            validateRequest(request);
            
            // Find employer to get NIT
            Affiliate employer = findEmployer(request);
            String employerNit = employer.getNitCompany();
            
            // Get displacement list
            List<DisplacementNotificationDTO> displacements = getWorkerDisplacements(
                    request.getWorkerIdentificationType(), 
                    request.getWorkerIdentificationNumber(), 
                    employerNit);
            
            // Check multiple relationships
            boolean hasMultiple = hasMultipleActiveRelationships(
                    request.getWorkerIdentificationType(), 
                    request.getWorkerIdentificationNumber(), 
                    employerNit);
            
            // Count active relationships
            int activeRelationshipsCount = countActiveRelationships(
                    request.getWorkerIdentificationType(), 
                    request.getWorkerIdentificationNumber(), 
                    employerNit);
            
            // Count displacement statuses
            long activeDisplacements = displacements.stream()
                    .filter(d -> "ACTIVO".equals(d.getStatus()))
                    .count();
            
            long inactiveDisplacements = displacements.stream()
                    .filter(d -> "INACTIVO".equals(d.getStatus()))
                    .count();
            
            String message = String.format("Se encontraron %d desplazamientos (%d activos, %d inactivos). %s", 
                    displacements.size(), activeDisplacements, inactiveDisplacements,
                    hasMultiple ? "El trabajador tiene múltiples relaciones activas." : "El trabajador tiene una relación activa.");
            
            // Build worker header using existing detailed fetch helpers
            WorkerSummaryDTO workerHeader = buildWorkerSummaryHeader(request, displacements);

            DisplacementListResponse response = DisplacementListResponse.builder()
                    .worker(workerHeader)
                    .hasMultipleActiveRelationships(hasMultiple)
                    .activeRelationshipsCount(activeRelationshipsCount)
                    .displacements(displacements)
                    .totalDisplacements(displacements.size())
                    .activeDisplacements((int) activeDisplacements)
                    .inactiveDisplacements((int) inactiveDisplacements)
                    .message(message)
                    .build();
            
            log.info("Respuesta generada exitosamente - Total desplazamientos: {}, Múltiples relaciones: {}", 
                    displacements.size(), hasMultiple);
            
            return response;
            
        } catch (Exception ex) {
            log.error("Error obteniendo desplazamientos con estado de relaciones: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error obteniendo información de desplazamientos", ex);
        }
    }

    private WorkerSummaryDTO buildWorkerSummaryHeader(DisplacementQueryRequest request, List<DisplacementNotificationDTO> displacements) {
        WorkerSummaryDTO.WorkerSummaryDTOBuilder builder = WorkerSummaryDTO.builder()
                .documentType(request.getWorkerIdentificationType())
                .documentNumber(request.getWorkerIdentificationNumber());

        // attempt to enrich from affiliation detail tables based on first displacement
        try {
            Affiliate worker = findWorkerAffiliate(request.getWorkerIdentificationType(), request.getWorkerIdentificationNumber());
            if (Constant.TYPE_AFFILLATE_INDEPENDENT.equals(worker.getAffiliationType())) {
                Optional<Affiliation> affOpt = affiliationRepository.findByFiledNumber(worker.getFiledNumber());
                if (affOpt.isPresent()) {
                    Affiliation aff = affOpt.get();
                    builder
                            .firstName(aff.getFirstName())
                            .secondName(aff.getSecondName())
                            .firstSurname(aff.getSurname())
                            .secondSurname(aff.getSecondSurname())
                            .birthDate(aff.getDateOfBirth() != null ? aff.getDateOfBirth().toString() : null)
                            .age(calculateAge(aff.getDateOfBirth()))
                            .gender(aff.getGender())
                            .nationality(aff.getNationality() != null ? aff.getNationality().toString() : null)
                            .completeAddress(buildCompleteAddress(aff))
                            .eps(resolveEpsName(aff.getHealthPromotingEntity()))
                            .afp(resolveAfpName(aff.getPensionFundAdministrator()))
                            .phone1(aff.getPhone1())
                            .phone2(aff.getPhone2())
                            .email(aff.getEmail());
                }
            } else {
                Optional<AffiliationDependent> depOpt = affiliationDependentRepository.findByFiledNumber(worker.getFiledNumber());
                if (depOpt.isPresent()) {
                    AffiliationDependent aff = depOpt.get();
                    builder
                            .firstName(aff.getFirstName())
                            .secondName(aff.getSecondName())
                            .firstSurname(aff.getSurname())
                            .secondSurname(aff.getSecondSurname())
                            .birthDate(aff.getDateOfBirth() != null ? aff.getDateOfBirth().toString() : null)
                            .age(calculateAge(aff.getDateOfBirth()))
                            .gender(aff.getGender())
                            .nationality(aff.getNationality() != null ? aff.getNationality().toString() : null)
                            .completeAddress(buildCompleteAddress(aff))
                            .eps(resolveEpsName(aff.getHealthPromotingEntity()))
                            .afp(resolveAfpName(aff.getPensionFundAdministrator()))
                            .phone1(aff.getPhone1())
                            .phone2(aff.getPhone2())
                            .email(aff.getEmail());
                }
            }
        } catch (Exception ex) {
            log.warn("No se pudo construir cabecera completa del trabajador: {}", ex.getMessage());
        }

        // derive full name, affiliation type, display name from first displacement as fallback
        String fullName = displacements.isEmpty() ? null : displacements.get(0).getWorkerFullName();
        String affiliationType = displacements.isEmpty() ? null : displacements.get(0).getWorkerAffiliationType();
        builder
                .fullName(fullName)
                .affiliationType(affiliationType)
                .displayName(String.format("%s - %s (%s)",
                        request.getWorkerIdentificationType(),
                        request.getWorkerIdentificationNumber(),
                        fullName != null ? fullName : ""));

        return builder.build();
    }

    private String resolveEpsName(Long epsId) {
        if (epsId == null) return null;
        try {
            return healthRepository.findById(epsId).map(Health::getNameEPS).orElse(null);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String resolveAfpName(Long afpId) {
        if (afpId == null) return null;
        try {
            return fundPensionRepository.findById(afpId).map(FundPension::getNameAfp).orElse(null);
        } catch (Exception ignored) {
            return null;
        }
    }

    private int countActiveRelationships(String workerDocType, String workerDocNumber, String employerNit) {
        log.debug("Contando relaciones activas para trabajador: {} - {} con empleador NIT: {}", 
                workerDocType, workerDocNumber, employerNit);
        
        // Find all employees for this employer
        List<Affiliate> employerAffiliates = affiliateRepository.findByNitCompany(employerNit);
        List<Affiliate> employees = filterNonEmployerAffiliates(employerAffiliates);
        
        // Filter for this specific worker and count active relationships
        int count = (int) employees.stream()
                .filter(aff -> aff.getDocumentType().equals(workerDocType) 
                            && aff.getDocumentNumber().equals(workerDocNumber)
                            && Constant.AFFILIATION_STATUS_ACTIVE.equals(aff.getAffiliationStatus()))
                .count();
        
        log.debug("Encontradas {} relaciones activas", count);
        return count;
    }

    @Override
    public DisplacementNotificationDTO createDisplacement(CreateDisplacementRequest request) {
        log.info("Creando desplazamiento para trabajador: {} - {} y empleador: {} - {}", 
                request.getWorkerDocumentType(), request.getWorkerDocumentNumber(),
                request.getEmployerDocumentType(), request.getEmployerDocumentNumber());

        try {
            // Validate request
            validateCreateRequest(request);
            
            // Find worker and employer affiliates
            Affiliate workerAffiliate = findWorkerAffiliate(request.getWorkerDocumentType(), request.getWorkerDocumentNumber());
            Affiliate employerAffiliate = findEmployerAffiliate(request.getEmployerDocumentType(), request.getEmployerDocumentNumber());
            
            // Validate date overlaps
            if (!validateDisplacementDates(request.getWorkerDocumentType(), request.getWorkerDocumentNumber(), 
                    employerAffiliate.getNitCompany(), request.getDisplacementStartDate(), 
                    request.getDisplacementEndDate(), null)) {
                throw new IllegalArgumentException("El trabajador tiene un registro que coincide con los datos registrados, por favor valida de nuevo.");
            }
            
            // Find department and municipality (lookups only, validation is handled externally)
            Department department = findDepartmentByCode(request.getDisplacementDepartmentCode());
            Municipality municipality = findMunicipalityByDepartmentAndCode(department, request.getDisplacementMunicipalityCode());
            
            // Generate filed number using centralized service
            String filedNumber = filedService.getNextFiledNumberAffiliation();
            
            // Create displacement entity
            WorkerDisplacementNotification displacement = WorkerDisplacementNotification.builder()
                    .filedNumber(filedNumber)
                    .workerAffiliate(workerAffiliate)
                    .employerAffiliate(employerAffiliate)
                    .displacementDepartment(department)
                    .displacementMunicipality(municipality)
                    .displacementStartDate(request.getDisplacementStartDate())
                    .displacementEndDate(request.getDisplacementEndDate())
                    .displacementReason(request.getDisplacementReason())
                    .status("ACTIVO")
                    .createdByUserId(resolveCurrentUserId())
                    .build();
            
            // Save displacement
            WorkerDisplacementNotification saved = displacementRepository.save(displacement);
            
            log.info("Desplazamiento creado exitosamente con radicado: {}", filedNumber);
            
            return mapToDTO(saved);
            
        } catch (IllegalArgumentException ex) {
            log.error("Error de validación creando desplazamiento: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Error inesperado creando desplazamiento: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error creando desplazamiento", ex);
        }
    }

    @Override
    public DisplacementNotificationDTO updateDisplacement(UpdateDisplacementRequest request) {
        log.info("Actualizando desplazamiento ID: {}", request.getId());

        try {
            // Find existing displacement
            WorkerDisplacementNotification existing = displacementRepository.findById(request.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Desplazamiento no encontrado"));
            
            // Validate business rules
            if (!existing.canBeEdited()) {
                throw new IllegalArgumentException("El desplazamiento registrado ya inició, Favor validar");
            }
            
            // Validate request
            validateUpdateRequest(request);
            
            // Validate date overlaps (excluding current record)
            String employerNit = existing.getEmployerAffiliate().getNitCompany();
            String workerDocType = existing.getWorkerAffiliate().getDocumentType();
            String workerDocNumber = existing.getWorkerAffiliate().getDocumentNumber();
            
            if (!validateDisplacementDates(workerDocType, workerDocNumber, employerNit, 
                    request.getDisplacementStartDate(), request.getDisplacementEndDate(), request.getId())) {
                throw new IllegalArgumentException("El trabajador tiene un registro que coincide con los datos registrados, por favor valida de nuevo.");
            }
            
            // Find department and municipality (lookups only, validation is handled externally)
            Department department = findDepartmentByCode(request.getDisplacementDepartmentCode());
            Municipality municipality = findMunicipalityByDepartmentAndCode(department, request.getDisplacementMunicipalityCode());
            
            // Update displacement
            existing.setDisplacementStartDate(request.getDisplacementStartDate());
            existing.setDisplacementEndDate(request.getDisplacementEndDate());
            existing.setDisplacementDepartment(department);
            existing.setDisplacementMunicipality(municipality);
            existing.setDisplacementReason(request.getDisplacementReason());
            existing.setUpdatedByUserId(resolveCurrentUserId());
            
            // Save updated displacement
            WorkerDisplacementNotification updated = displacementRepository.save(existing);
            
            log.info("Desplazamiento actualizado exitosamente");
            
            return mapToDTO(updated);
            
        } catch (IllegalArgumentException ex) {
            log.error("Error de validación actualizando desplazamiento: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Error inesperado actualizando desplazamiento: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error actualizando desplazamiento", ex);
        }
    }

    @Override
    public void inactivateDisplacement(Long displacementId) {
        log.info("Inactivando desplazamiento ID: {}", displacementId);

        try {
            WorkerDisplacementNotification displacement = displacementRepository.findById(displacementId)
                    .orElseThrow(() -> new IllegalArgumentException("Desplazamiento no encontrado"));
            
            if (!displacement.canBeInactivated()) {
                throw new IllegalArgumentException("El desplazamiento no puede ser inactivado");
            }
            
            displacement.inactivate();
            displacement.setUpdatedByUserId(resolveCurrentUserId());
            
            displacementRepository.save(displacement);
            
            log.info("Desplazamiento inactivado exitosamente");
            
        } catch (IllegalArgumentException ex) {
            log.error("Error de validación inactivando desplazamiento: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Error inesperado inactivando desplazamiento: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error inactivando desplazamiento", ex);
        }
    }

    @Override
    public DisplacementNotificationDTO getDisplacementById(Long displacementId) {
        log.info("Obteniendo desplazamiento por ID: {}", displacementId);

        try {
            WorkerDisplacementNotification displacement = displacementRepository.findById(displacementId)
                    .orElseThrow(() -> new IllegalArgumentException("Desplazamiento no encontrado"));
            
            return mapToDTO(displacement);
            
        } catch (Exception ex) {
            log.error("Error obteniendo desplazamiento por ID: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error obteniendo desplazamiento", ex);
        }
    }

    @Override
    public DisplacementNotificationDTO getDisplacementByFiledNumber(String filedNumber) {
        log.info("Obteniendo desplazamiento por radicado: {}", filedNumber);

        try {
            WorkerDisplacementNotification displacement = displacementRepository.findByFiledNumber(filedNumber)
                    .orElseThrow(() -> new IllegalArgumentException("Desplazamiento no encontrado"));
            
            return mapToDTO(displacement);
            
        } catch (Exception ex) {
            log.error("Error obteniendo desplazamiento por radicado: {}", ex.getMessage(), ex);
            throw new RuntimeException("Error obteniendo desplazamiento", ex);
        }
    }

    @Override
    public boolean validateDisplacementDates(String workerDocType, String workerDocNumber, String employerNit, 
                                           LocalDate startDate, LocalDate endDate, Long excludeId) {
        log.debug("Validando fechas de desplazamiento para trabajador: {} - {}", workerDocType, workerDocNumber);

        try {
            List<WorkerDisplacementNotification> overlapping = displacementRepository
                    .findOverlappingDisplacements(workerDocType, workerDocNumber, employerNit, 
                                                startDate, endDate, excludeId);
            
            boolean isValid = overlapping.isEmpty();
            log.debug("Validación de fechas: {} (solapamientos encontrados: {})", 
                    isValid ? "VÁLIDA" : "INVÁLIDA", overlapping.size());
            
            return isValid;
            
        } catch (Exception ex) {
            log.error("Error validando fechas de desplazamiento: {}", ex.getMessage(), ex);
            return false;
        }
    }

    @Override
    public String generateFiledNumber() {
        // Delegate to centralized consecutive/filing number service for consistency
        return filedService.getNextFiledNumberAffiliation();
    }

    @Override
    public int autoInactivateExpiredDisplacements() {
        log.info("Iniciando inactivación automática de desplazamientos vencidos");

        try {
            List<WorkerDisplacementNotification> expired = displacementRepository
                    .findDisplacementsToAutoInactivate(LocalDate.now());
            
            int count = 0;
            for (WorkerDisplacementNotification displacement : expired) {
                if (displacement.shouldBeAutoInactivated()) {
                    displacement.inactivate();
                    displacementRepository.save(displacement);
                    count++;
                }
            }
            
            log.info("Inactivados automáticamente {} desplazamientos vencidos", count);
            
            return count;
            
        } catch (Exception ex) {
            log.error("Error en inactivación automática: {}", ex.getMessage(), ex);
            return 0;
        }
    }

    // ===== HELPER METHODS =====

    private DisplacementNotificationDTO mapToDTO(WorkerDisplacementNotification entity) {
        return DisplacementNotificationDTO.builder()
                .id(entity.getId())
                .filedNumber(entity.getFiledNumber())
                .workerDocumentType(entity.getWorkerAffiliate().getDocumentType())
                .workerDocumentNumber(entity.getWorkerAffiliate().getDocumentNumber())
                .workerFullName(buildWorkerFullName(entity.getWorkerAffiliate()))
                .workerAffiliationType(entity.getWorkerAffiliate().getAffiliationType())
                .employerDocumentType(entity.getEmployerAffiliate().getDocumentType())
                .employerDocumentNumber(entity.getEmployerAffiliate().getNitCompany())
                .contractorCompanyName(entity.getEmployerAffiliate().getCompany())
                .displacementStartDate(entity.getDisplacementStartDate())
                .displacementEndDate(entity.getDisplacementEndDate())
                .displacementDepartmentCode(entity.getDisplacementDepartment() != null ? 
                        entity.getDisplacementDepartment().getDepartmentCode() : null)
                .displacementDepartmentName(entity.getDisplacementDepartment() != null ? 
                        entity.getDisplacementDepartment().getDepartmentName() : null)
                .displacementMunicipalityCode(entity.getDisplacementMunicipality() != null ? 
                        entity.getDisplacementMunicipality().getMunicipalityCode() : null)
                .displacementMunicipalityName(entity.getDisplacementMunicipality() != null ? 
                        entity.getDisplacementMunicipality().getMunicipalityName() : null)
                .displacementReason(entity.getDisplacementReason())
                .status(entity.getStatus())
                .canBeEdited(entity.canBeEdited())
                .canBeInactivated(entity.canBeInactivated())
                .createdDate(entity.getCreatedDate())
                .createdByUserId(entity.getCreatedByUserId())
                .updatedDate(entity.getUpdatedDate())
                .updatedByUserId(entity.getUpdatedByUserId())
                .build();
    }

    private String buildWorkerFullName(Affiliate workerAffiliate) {
        // Try to get full name from detailed tables
        try {
            if (Constant.TYPE_AFFILLATE_INDEPENDENT.equals(workerAffiliate.getAffiliationType())) {
                Optional<Affiliation> affiliationOpt = affiliationRepository.findByFiledNumber(workerAffiliate.getFiledNumber());
                if (affiliationOpt.isPresent()) {
                    Affiliation affiliation = affiliationOpt.get();
                    return String.format("%s %s %s %s", 
                            affiliation.getFirstName() != null ? affiliation.getFirstName() : "",
                            affiliation.getSecondName() != null ? affiliation.getSecondName() : "",
                            affiliation.getSurname() != null ? affiliation.getSurname() : "",
                            affiliation.getSecondSurname() != null ? affiliation.getSecondSurname() : "").trim();
                }
            } else {
                Optional<AffiliationDependent> affiliationOpt = affiliationDependentRepository.findByFiledNumber(workerAffiliate.getFiledNumber());
                if (affiliationOpt.isPresent()) {
                    AffiliationDependent affiliation = affiliationOpt.get();
                    return String.format("%s %s %s %s", 
                            affiliation.getFirstName() != null ? affiliation.getFirstName() : "",
                            affiliation.getSecondName() != null ? affiliation.getSecondName() : "",
                            affiliation.getSurname() != null ? affiliation.getSurname() : "",
                            affiliation.getSecondSurname() != null ? affiliation.getSecondSurname() : "").trim();
                }
            }
        } catch (Exception ex) {
            log.warn("Error obteniendo nombre completo del trabajador: {}", ex.getMessage());
        }
        
        return "Nombre no disponible";
    }

    private void validateCreateRequest(CreateDisplacementRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula");
        }
        if (!request.isDateRangeValid()) {
            throw new IllegalArgumentException("La fecha de fin debe ser posterior a la fecha de inicio");
        }
        if (request.getDisplacementStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser anterior a la fecha actual");
        }
    }

    private void validateUpdateRequest(UpdateDisplacementRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula");
        }
        if (!request.isDateRangeValid()) {
            throw new IllegalArgumentException("La fecha de fin debe ser posterior a la fecha de inicio");
        }
    }

    private Affiliate findWorkerAffiliate(String docType, String docNumber) {
        List<Affiliate> affiliates = affiliateRepository.findAllByDocumentTypeAndDocumentNumber(docType, docNumber);
        if (affiliates.isEmpty()) {
            throw new IllegalArgumentException("Trabajador no encontrado");
        }
        return affiliates.get(0); // Get first active affiliation
    }

    private Affiliate findEmployerAffiliate(String docType, String docNumber) {
        List<Affiliate> affiliates;
        if (Constant.NI.equals(docType)) {
            affiliates = affiliateRepository.findByNitCompany(docNumber);
        } else {
            affiliates = affiliateRepository.findAllByDocumentTypeAndDocumentNumber(docType, docNumber);
        }
        
        if (affiliates.isEmpty()) {
            throw new IllegalArgumentException("Empleador no encontrado");
        }
        return affiliates.get(0);
    }

    private Department findDepartmentByCode(Integer departmentCode) {
        // Convert Integer to String for the departmentCode lookup
        return departmentRepository.findByDepartmentCode(String.valueOf(departmentCode))
                .orElseThrow(() -> new IllegalArgumentException("Departamento no encontrado"));
    }

    private Municipality findMunicipalityByDepartmentAndCode(Department department, String municipalityCode) {
        Long departmentId = department.getIdDepartment() != null ? department.getIdDepartment().longValue() : null;
        if (departmentId == null) {
            throw new IllegalArgumentException("Departamento no válido");
        }
        return municipalityRepository
                .findByIdDepartmentAndMunicipalityCode(departmentId, municipalityCode)
                .orElseThrow(() -> new IllegalArgumentException("Municipio no encontrado"));
    }

    private Long resolveCurrentUserId() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof Jwt jwt) {
                // Standard project pattern: resolve user by email -> id
                String email = jwt.getClaim("email");
                return userPreRegisterRepository
                        .findByEmailIgnoreCase(email)
                        .map(com.gal.afiliaciones.domain.model.UserMain::getId)
                        .orElse(null);
            }
        } catch (Exception ignored) { }
        return null;
    }
}

package com.gal.afiliaciones.application.service.officialreport.impl;

import com.gal.afiliaciones.application.service.excelprocessingdata.ExcelProcessingServiceData;
import com.gal.afiliaciones.application.service.officialreport.OfficialReportService;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdetail.AffiliationDetailRepository;
import com.gal.afiliaciones.infrastructure.dto.ExportDocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.employerreport.EmployerReportResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.employerreport.ExportEmployerReportResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.officialreport.ExportOfficialReportResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.officialreport.OfficialReportRequestDTO;
import com.gal.afiliaciones.infrastructure.dto.officialreport.OfficialReportResponseDTO;
import com.gal.afiliaciones.infrastructure.dto.wsconfecamaras.RequestExportDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OfficialReportServiceImpl implements OfficialReportService {

    private final AffiliateRepository affiliateRepository;
    private final AffiliationDetailRepository affiliationDetailRepository;
    private final ExcelProcessingServiceData excelProcessingServiceData;

    @Override
    public List<OfficialReportResponseDTO> findByFilter(OfficialReportRequestDTO officialReportRequestDTO) {

        Pageable pageable = PageRequest.of(officialReportRequestDTO.getPage(), officialReportRequestDTO.getSize());
        return findByFilter(officialReportRequestDTO, pageable);
    }

    @Override
    public ExportDocumentsDTO exportDataGrid(OfficialReportRequestDTO officialReportRequestDTO) {

        List<ExportOfficialReportResponseDTO> officialReportResponseDTOList =
                findByFilter(officialReportRequestDTO, Pageable.unpaged())
                        .stream()
                        .map(item -> ExportOfficialReportResponseDTO.builder()
                                .identification(item.getIdentification())
                                .fullName(item.getFullName().replaceAll("\\s+", " ").trim())
                                .occupation(item.getOccupation())
                                .age(item.getAge())
                                .affiliationType(item.getAffiliationType())
                                .noveltyType(item.getNoveltyType())
                                .affiliationStatus(item.getAffiliationStatus())
                                .affiliationDate(formatterDate(item.getAffiliationDate()))
                                .department(item.getDepartment())
                                .city(item.getCity())
                                .economicActivityCode(item.getEconomicActivityCode())
                                .descriptionEconomicActivity(item.getDescriptionEconomicActivity())
                                .coverageStartDate(formatterDate(item.getCoverageStartDate()))
                                .noveltyDate(formatterDate(item.getNoveltyDate()))
                                .personType(item.getPersonType())
                                .build()
                        ).toList();

        return excelProcessingServiceData.exportDataGrid(
                new RequestExportDTO(
                        officialReportResponseDTOList,
                        officialReportRequestDTO.getFileExportType(),
                        "reporteEmployer"
                ));
    }

    public List<OfficialReportResponseDTO> findByFilter(
            OfficialReportRequestDTO officialReportRequestDTO,
            Pageable pageable) {

        Affiliate affiliate =
                affiliateRepository.findByDocumentNumber(officialReportRequestDTO.getDocumentNumber())
                        .orElseThrow(null);

        if("Trabajadores".equals(officialReportRequestDTO.getReportType())) {
            List<String> affiliationTypes = (officialReportRequestDTO.getAffiliationType() != null) ?
                    List.of(officialReportRequestDTO.getAffiliationType()) :
                    List.of("Trabajador Dependiente", "Trabajador Independiente");

            return affiliationDetailRepository.findOfficialReportByWorkers(
                    affiliate.getNitCompany(),
                    officialReportRequestDTO.getStartDate(),
                    officialReportRequestDTO.getEndDate(),
                    affiliationTypes,
                    officialReportRequestDTO.getDepartment(),
                    officialReportRequestDTO.getCity(),
                    officialReportRequestDTO.getOccupation(),
                    pageable
            ).stream()
            .map(item -> OfficialReportResponseDTO.builder()
                    .identification(item.getIdentification())
                    .fullName(item.getFullName().replaceAll("\\s+", " ").trim())
                    .occupation(item.getOccupation())
                    .age(item.getAge())
                    .affiliationType(item.getAffiliationType().replace("Trabajador ",""))
                    .affiliationStatus(item.getAffiliationStatus())
                    .affiliationDate(item.getAffiliationDate())
                    .department(item.getDepartment())
                    .city(item.getCity()).build()
            ).toList();
        }

        if("Novedades".equals(officialReportRequestDTO.getReportType())) {
            List<String> noveltyTypes =  List.of("Afiliación", "Retiro");

            return affiliationDetailRepository.findOfficialReportByNovelty(
                            affiliate.getNitCompany(),
                            officialReportRequestDTO.getStartDate(),
                            officialReportRequestDTO.getEndDate(),
                            noveltyTypes,
                            officialReportRequestDTO.getDepartment(),
                            officialReportRequestDTO.getCity(),
                            officialReportRequestDTO.getEconomicActivity(),
                            pageable
                    ).stream()
                    .map(item -> OfficialReportResponseDTO.builder()
                            .identification(item.getIdentification())
                            .fullName(item.getFullName().replaceAll("\\s+", " ").trim())
                            .economicActivityCode(item.getEconomicActivityCode())
                            .descriptionEconomicActivity(item.getDescriptionEconomicActivity())
                            .coverageStartDate(item.getCoverageStartDate())
                            .noveltyDate(item.getNoveltyDate())
                            .noveltyType(item.getNoveltyType())
                            .affiliationStatus(item.getAffiliationStatus())
                            .department(item.getDepartment())
                            .city(item.getCity()).build()
                    ).toList();
        }

        return null;
    }

    private String formatterDate(String dateString) {

        if(dateString != null && !dateString.trim().isEmpty()) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date = LocalDate.parse(dateString, formatter);

            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return date.format(outputFormatter);
        }

        return null;
    }
}
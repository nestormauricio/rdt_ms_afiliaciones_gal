package com.gal.afiliaciones.application.service.individualindependentaffiliation.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.application.service.individualindependentaffiliation.IndividualIndependentAffiliationService;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.infrastructure.dto.individualindependentaffiliation.IndividualIndependentAffiliationDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JRException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class IndividualIndependentAffiliationServiceImpl implements IndividualIndependentAffiliationService {

    private final GenericWebClient genericWebClient;

    @Override
    public String generatePdfReport(IndividualIndependentAffiliationDTO dto) throws JRException {
        // Parámetros para el reporte
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("codeRadicated", dto.getFiledNumber());

        //Encabezados de trámite
        headersData(parameters, dto);

        //Datos generales del trabajador independiente
        generalInformationData(parameters, dto);

        //Información de la afiliación o del contrato
        affiliateContractInformation(parameters, dto);

        /*Información del contratante, empresa transportadora
        (habilitada por el ministerio de transporte para taxistas)
        o contratante para independiente voluntario.*/
        informationContractSignerData(parameters, dto);

        //ARL
        arl(parameters, dto);

        //Dangers identification format
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> dangersMap = objectMapper.convertValue(dto.getAffiliationIndependentVolunteerStep2DTO(), Map.class);
        parameters.put("riesgos", dangersMap);

        CertificateReportRequestDTO certificateReportRequestDTO = new CertificateReportRequestDTO();
        certificateReportRequestDTO.setIdReport("19");
        certificateReportRequestDTO.setReportName("formulario afiliacion individual independientes");
        certificateReportRequestDTO.setParameters(parameters);

        // Exportar el reporte a PDF
        return genericWebClient.generateReportCertificate(certificateReportRequestDTO);
    }

    private void headersData(Map<String, Object> parameters, IndividualIndependentAffiliationDTO dto){
        parameters.put("radicado", dto.getFiledNumber());
        parameters.put("fechaRadicado", dateFormatter(dto.getFilingDate()));
        parameters.put("fechaInicioAfiliacion", dateFormatter(dto.getAffiliationStartDate()));
        parameters.put(Constant.CONSECUTIVE_DOCUMENT, dto.getConsecutiveDoc());
    }

    private void generalInformationData(Map<String, Object> parameters, IndividualIndependentAffiliationDTO dto){
        parameters.put("tipoDocumentoIdentificacionGI", dto.getIdentificationDocumentTypeGI());
        parameters.put("numeroDocumentoIdentificacionGI", dto.getIdentificationDocumentNumberGI());
        parameters.put("nombresApellidosRazonSocialGI", dto.getFullNameOrBusinessNameGI());
        parameters.put("fechaNacimientoGI", dateFormatter(dto.getDateOfBirthGI()));
        parameters.put("sexoGI", dto.getGenderGI());
        parameters.put("nacionalidadGI", dto.getNationalityGI());
        parameters.put("epsActualGI", dto.getCurrentHealthInsuranceGI());
        parameters.put("afpActualGI", dto.getCurrentPensionFundGI());
        parameters.put("direccionResidenciaGI", dto.getAddressGI());
        parameters.put("departamentoGI", dto.getDepartmentGI());
        parameters.put("municipioDistritoGI", dto.getCityOrDistrictGI());
        parameters.put("celularTelefonoFijoGI", dto.getMobileOrLandlineGI());
        parameters.put("correoElectronicoGI", dto.getEmailGI());
    }

    private void affiliateContractInformation(Map<String, Object> parameters, IndividualIndependentAffiliationDTO dto) {
        parameters.put("tipoContratoACI", dto.getContractTypeACI());
        parameters.put("calidadContratoACI", dto.getContractQualityACI());
        parameters.put("suministroTransporteACI", dto.getTransportSupplyACI());
        parameters.put("fechaInicioContratoACI", dateFormatter(dto.getContractStartDateACI()));
        parameters.put("fechaFinContratoACI", dto.getContractEndDateACI() != Constant.DOES_NOT_APPLY && 
                dto.getContractEndDateACI() != null ? dateFormatter(dto.getContractEndDateACI()) : Constant.DOES_NOT_APPLY);
        parameters.put("numeroMesesACI", dto.getNumberOfMonthsACI());
        parameters.put("jornadaEstablecidaACI", dto.getEstablishedWorkShiftACI());
        parameters.put("valorTotalContratoACI", dto.getTotalContractValueACI());
        parameters.put("valorMensualContratoACI", dto.getMonthlyContractValueACI());
        parameters.put("ingresoBaseCotizacionACI", dto.getBaseContributionIncomeACI());
        parameters.put("actividadEjecutarACI", dto.getActivityCarriedACI());
        parameters.put("codigoActividadEconomicaACI", dto.getEconomicActivityCodeACI());
        parameters.put("cargoOcupacionACI", dto.getJobPositionACI());
        parameters.put("taxistaACI", dto.getTaxiDriverACI());
        parameters.put("direccionACI", dto.getAddressACI());
        parameters.put("departamentoACI", dto.getDepartmentACI());
        parameters.put("municipioDistritoACI", dto.getCityOrDistrictACI());
    }

    private void informationContractSignerData(Map<String, Object> parameters, IndividualIndependentAffiliationDTO dto) {
        parameters.put("nombresApellidosRazonSocialCI", dto.getFullNameOrBusinessNameCI());
        parameters.put("tipoDocumentoIdentificacionCI", dto.getIdentificationDocumentTypeCI());
        parameters.put("numeroDocumentoIdentificacionCI", dto.getIdentificationDocumentNumberCI());
        parameters.put("dvCI", dto.getDvCI());

        parameters.put("codigoActividadEconomicaCI", dto.getEconomicActivityCodeCI());
        parameters.put("direccionCI", dto.getAddressCI());
        parameters.put("departamentoCI", dto.getDepartmentCI());
        parameters.put("municipioDistritoCI", dto.getCityOrDistrictCI());
        parameters.put("celularTelefonoFijoCI", dto.getMobileOrLandlineCI());

        parameters.put("correoElectronicoCI", dto.getEmailCI());

        parameters.put("nombresApellidosRazonSocialICS", dto.getFullNameOrBusinessNameICS());
        parameters.put("tipoDocumentoIdentificacionICS", dto.getIdentificationDocumentTypeICS());
        parameters.put("numeroDocumentoIdentificacionICS", dto.getIdentificationDocumentNumberICS());

        parameters.put("firmaIndependiente", getClass().getResourceAsStream(dto.getSignatureIndependent()));
    }

    private void arl(Map<String, Object> parameters, IndividualIndependentAffiliationDTO dto){
        parameters.put("codigoActividadEconomicaARL", dto.getEconomicActivityCodeARL());
        parameters.put("claseRiesgo", dto.getRiskClassARL());
        parameters.put("tarifa", dto.getFeeARL());
    }

    private String dateFormatter(String date){
        if(date != null) {
            date = date.substring(0, 10);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return String.valueOf(LocalDate.parse(date).format(formatter));
        }
        return "";
    }
}
package com.gal.afiliaciones.application.service.affiliationtaxidriverindependent.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliate.MainOfficeService;
import com.gal.afiliaciones.application.service.affiliate.WorkCenterService;
import com.gal.afiliaciones.application.service.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.domain.model.EconomicActivity;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.domain.model.ibc.IBCDetail;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentDAO;
import com.gal.afiliaciones.infrastructure.dto.EconomicActivityDTO;
import com.gal.afiliaciones.infrastructure.dto.UserDtoApiRegistry;
import com.gal.afiliaciones.infrastructure.dto.WorkCenterDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentCreateDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentPreLoadDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationtaxidriverindependent.AffiliationTaxiDriverIndependentUpdateDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadRequest;
import com.gal.afiliaciones.infrastructure.dto.user.UserDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.config.ex.Error.Type;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AffiliationTaxiDriverIndependentServiceImpl implements AffiliationTaxiDriverIndependentService {

    private final AffiliationTaxiDriverIndependentDAO dao;

    private final AffiliateService affiliateService;
    private final GenericWebClient webClient;
    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final IDataDocumentRepository dataDocumentRepository;
    private final AlfrescoService alfrescoService;
    private final FiledService filedService;
    private final MainOfficeService mainOfficeService;
    private final WorkCenterService workCenterService;
    private static final String STAGE_MANAGEMENT_DOCUMENTAL_REVIEW = "Documental Review";

    @Value("${folderId.document}")
    private String affiliationFolderId;

    @Override
    public void createAffiliation(AffiliationTaxiDriverIndependentCreateDTO dto) {
        // Obtener el UserMain (sin necesidad de usarlo en este punto)
        dao.findPreloadedData(dto.getIdentificationDocumentType(), dto.getIdentificationDocumentNumber())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado para realizar la afiliación"));

        // Crear la entidad Affiliation sin asignar el userId
        Affiliation affiliation = convertToEntity(dto);

        // Persistir la afiliación en la base de datos
        dao.createAffiliation(affiliation);
    }

    @Override
    public Optional<AffiliationTaxiDriverIndependentPreLoadDTO> preloadAffiliationData(String identificationType, String identification) {
        try {
            // Simular una búsqueda de UserMain en la base de datos
            UserMain userMain = dao.findPreloadedData(identificationType, identification)
                    .orElseGet(() -> {
                        // Simulando los datos que se mostrarían en la imagen
                        UserMain mockUser = new UserMain();
                        mockUser.setIdentificationType("NI");
                        mockUser.setIdentification("9987883");
                        mockUser.setVerificationDigit(8);
                        mockUser.setCompanyName("Planeta Digital");
                        mockUser.setStatusPreRegister(true);

                        // Datos adicionales de la imagen
                        mockUser.setFirstName("Carlos");
                        mockUser.setSecondName("N/A");
                        mockUser.setSurname("Ramos");
                        mockUser.setSecondSurname("N/A");
                        mockUser.setEmail("Carlos_R@gmail.com");

                        return mockUser;
                    });

            // Verificar si el usuario está pre-registrado
            if (Boolean.FALSE.equals(userMain.getStatusPreRegister())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario no está pre-registrado para la afiliación como taxista independiente");
            }

            // Aquí se haría la conversión al DTO que se devolverá
            AffiliationTaxiDriverIndependentPreLoadDTO preLoadDTO = convertToPreloadDTO(userMain);

            // Validaciones de los campos requeridos en el DTO
            if (preLoadDTO.getIdentificationDocumentType() == null || preLoadDTO.getIdentificationDocumentNumber() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Faltan datos obligatorios para la afiliación");
            }

            return Optional.of(preLoadDTO);
        } catch (ResponseStatusException e) {
            // Manejar errores controlados
            throw e;
        } catch (Exception e) {
            // Agrega un log para la excepción
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error inesperado en el servidor", e);
        }
    }

    @Override
    public void updateAffiliation(AffiliationTaxiDriverIndependentUpdateDTO dto) {
        Affiliation affiliation = dao.findAffiliationById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Afiliación no encontrada"));

        // Actualizar los detalles de IBC si existen
        List<IBCDetail> ibcDetails = affiliation.getIbcDetails();
        if (ibcDetails != null && !ibcDetails.isEmpty()) {
            for (IBCDetail ibcDetail : ibcDetails) {
                if (ibcDetail.getContractType().equals(dto.getContractType())) {
                    ibcDetail.setContractType(dto.getContractType());
                    ibcDetail.setStartDate(dto.getStartDate());
                    ibcDetail.setEndDate(dto.getEndDate());
                    ibcDetail.setContractDuration(dto.getDuration());
                    ibcDetail.setTotalContractValue(dto.getTotalContractValue());
                    ibcDetail.setMonthlyContractValue(dto.getMonthlyContractValue());
                    ibcDetail.setIbcValue(calculateIBC(dto.getMonthlyContractValue(), dto.getContractType()));
                }
            }
        }

        // Actualizar otros campos de Affiliation si es necesario
        if (dto.getWorkCenter() != null) {
            // Convierte y asigna el WorkCenter
            WorkCenter workCenter = convertToWorkCenter(dto.getWorkCenter());
            affiliation.setNumWorkCenters(workCenter.getTotalWorkers()); // Asigna el número de trabajadores o cualquier campo relevante
        }

        if (dto.getEconomicActivity() != null) {
            // Convierte y asigna el EconomicActivity
            EconomicActivity economicActivity = convertToEconomicActivity(dto.getEconomicActivity());
            affiliation.setCodeMainEconomicActivity(economicActivity.getCodeCIIU()); // Asigna el código de actividad económica
        }

        if (dto.getAddress() != null) {
            affiliation.setAddress(dto.getAddress().getAddress());
        }

        dao.updateAffiliation(affiliation);
    }

    @Override
    public Affiliation uploadDocuments(Long idAffiliation, List<MultipartFile> documents) {
        try {
            // Obtener la afiliación por ID
            Affiliation newAffiliation = getAffiliationById(idAffiliation);
            String identificationDocumentNumber = newAffiliation.getIdentificationDocumentNumber();

            // Procesar y guardar cada documento
            for (MultipartFile document : documents) {
                String idDocument = saveDocument(identificationDocumentNumber, document);
                DataDocumentAffiliate dataDocument = new DataDocumentAffiliate();
                dataDocument.setIdAffiliate(newAffiliation.getId());
                dataDocument.setIdAlfresco(idDocument);
                dataDocument.setName(document.getOriginalFilename());
                dataDocument.setDateUpload(LocalDateTime.now());
                dataDocument.setState(false);
                dataDocumentRepository.save(dataDocument);
            }

            // Generar radicado
            String filedNumber = filedService.getNextFiledNumberAffiliation();

            // Crear usuario en la tabla usuario
            Long idUser = saveUser(newAffiliation);

            // Asociar a la tabla de afiliaciones
            saveAffiliate(newAffiliation, idUser, filedNumber);

            // Crear sede principal y centros de trabajo
            MainOffice mainOffice = saveMainOffice(newAffiliation);
            saveWorkCenters(newAffiliation);

            newAffiliation.setFiledNumber(filedNumber);
            newAffiliation.setStageManagement(STAGE_MANAGEMENT_DOCUMENTAL_REVIEW);
            newAffiliation.setIdMainHeadquarter(mainOffice.getId());

            return repositoryAffiliation.save(newAffiliation);
        } catch (Exception ex) {
            throw new AffiliationError("Error uploading documents for the affiliation");
        }
    }

    private BigDecimal calculateIBC(BigDecimal monthlyContractValue, String contractType) {
        BigDecimal ibcValue = monthlyContractValue.multiply(new BigDecimal("0.40"));
        BigDecimal minimumWage = new BigDecimal("1300000"); // Salario mínimo 2024
        BigDecimal maximumWage = minimumWage.multiply(new BigDecimal("25")); // Máximo 25 salarios mínimos

        switch (contractType) {
            case "Taxista":
                // El campo debe ser inactivo y no editable, se devuelve el valor calculado automáticamente
                return ibcValue;

            case "Contrato prestación de servicios", "Consejal/Edil":
                // Validar que no sea inferior al salario mínimo ni superior a 25 salarios mínimos
                if (ibcValue.compareTo(minimumWage) < 0) {
                    return minimumWage;
                } else if (ibcValue.compareTo(maximumWage) > 0) {
                    return maximumWage;
                } else {
                    return ibcValue;
                }

            case "Voluntario":
                // El valor debe ser vacío al inicio y luego debe validarse como en los casos anteriores
                if (ibcValue.compareTo(minimumWage) < 0) {
                    return minimumWage;
                } else if (ibcValue.compareTo(maximumWage) > 0) {
                    return maximumWage;
                } else {
                    return ibcValue;
                }

            default:
                throw new IllegalArgumentException("Tipo de contrato no soportado: " + contractType);
        }
    }

    private Affiliation convertToEntity(AffiliationTaxiDriverIndependentCreateDTO dto) {
        return Affiliation.builder()
                .identificationDocumentType(dto.getIdentificationDocumentType())
                .identificationDocumentNumber(dto.getIdentificationDocumentNumber())
                .companyName(dto.getCompanyName())
                .firstName(dto.getFirstName())
                .secondName(dto.getSecondName())
                .surname(dto.getSurname())
                .secondSurname(dto.getSecondSurname())
                .email(dto.getEmail())
                .currentARL(dto.getCurrentARL())
                .pensionFundAdministrator(dto.getPensionFundAdministrator())
                .healthPromotingEntity(dto.getHealthPromotingEntity())
                .isForeignPension(dto.getIsForeignPension())
                .dateOfBirth(dto.getDateOfBirth())
                .nationality(dto.getNationality())
                .gender(dto.getGender())
                .department(dto.getDepartment())
                .cityMunicipality(dto.getCityMunicipality())
                .isRuralZone(dto.getIsRuralZone())
                .address(dto.getAddress())
                .idMainStreet(dto.getIdMainStreet())
                .idNumberMainStreet(dto.getIdNumberMainStreet())
                .idLetter1MainStreet(dto.getIdLetter1MainStreet())
                .isBis(dto.getIsBis())
                .idLetter2MainStreet(dto.getIdLetter2MainStreet())
                .idCardinalPointMainStreet(dto.getIdCardinalPointMainStreet())
                .idNum1SecondStreet(dto.getIdNum1SecondStreet())
                .idLetterSecondStreet(dto.getIdLetterSecondStreet())
                .idNum2SecondStreet(dto.getIdNum2SecondStreet())
                .idCardinalPoint2(dto.getIdCardinalPoint2())
                .idHorizontalProperty1(dto.getIdHorizontalProperty1())
                .idNumHorizontalProperty1(dto.getIdNumHorizontalProperty1())
                .idHorizontalProperty2(dto.getIdHorizontalProperty2())
                .idNumHorizontalProperty2(dto.getIdNumHorizontalProperty2())
                .idHorizontalProperty3(dto.getIdHorizontalProperty3())
                .idNumHorizontalProperty3(dto.getIdNumHorizontalProperty3())
                .idHorizontalProperty4(dto.getIdHorizontalProperty4())
                .idNumHorizontalProperty4(dto.getIdNumHorizontalProperty4())
                .phone1(dto.getPhone1())
                .phone2(dto.getPhone2())
                .occupation(dto.getOccupation())
                .typeAffiliation(Constant.AFFILIATE_TIPY_TAXISTA)
                .build();
    }

    private AffiliationTaxiDriverIndependentPreLoadDTO convertToPreloadDTO(UserMain userMain) {
        return AffiliationTaxiDriverIndependentPreLoadDTO.builder()
                .identificationDocumentType(userMain.getIdentificationType())
                .identificationDocumentNumber(userMain.getIdentification())
                .verificationDigit(userMain.getVerificationDigit() != null ? userMain.getVerificationDigit().toString() : null)
                .companyName(userMain.getCompanyName())
                .firstName(userMain.getFirstName())
                .secondName(userMain.getSecondName())
                .surname(userMain.getSurname())
                .secondSurname(userMain.getSecondSurname())
                .email(userMain.getEmail())
                .currentARL(userMain.getProfile())
                .build();
    }

    private WorkCenter convertToWorkCenter(WorkCenterDTO workCenterDTO) {
        return WorkCenter.builder()
                .id(workCenterDTO.getId())
                .code(workCenterDTO.getCode())
                .economicActivityCode(workCenterDTO.getEconomicActivityCode())
                .totalWorkers(workCenterDTO.getTotalWorkers())
                .riskClass(workCenterDTO.getRiskClass())
                .workCenterDepartment(workCenterDTO.getWorkCenterDepartment())
                .workCenterCity(workCenterDTO.getWorkCenterCity())
                .workCenterZone(workCenterDTO.getWorkCenterZone())
                .build();
    }

    private EconomicActivity convertToEconomicActivity(EconomicActivityDTO economicActivityDTO) {
        return EconomicActivity.builder()
                .codeCIIUDecree(economicActivityDTO.getCodeCIIU())
                .classRisk(economicActivityDTO.getClassRisk())
                .codeCIIU(economicActivityDTO.getCodeCIIU())
                .additionalCode(economicActivityDTO.getAdditionalCode())
                .description(economicActivityDTO.getDescription())
                .economicActivityCode(economicActivityDTO.getEconomicActivityCode())
                .build();
    }

    private Affiliation getAffiliationById(Long id) {
        return repositoryAffiliation.findById(id)
                .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
    }

    private String saveDocument(String identificationDocumentNumber, MultipartFile document) throws IOException {
        String idFolderByEmployer = alfrescoService.createFolder(affiliationFolderId, identificationDocumentNumber)
                .getData().getEntry().getId();
        AlfrescoUploadRequest request = new AlfrescoUploadRequest(idFolderByEmployer, document.getOriginalFilename(), document);
        return alfrescoService.uploadFileAlfresco(request).getData().getEntry().getId();
    }

    private Long saveUser(Affiliation newAffiliation) {
        try {
            Optional<UserDtoApiRegistry> userExists = webClient.getByIdentification(newAffiliation.getIdentificationDocumentNumber());
            if (userExists.isPresent()) {
                return userExists.get().getId();
            }

            UserDTO user = new UserDTO();
            user.setIdentificationType(newAffiliation.getIdentificationDocumentType());
            user.setIdentification(newAffiliation.getIdentificationDocumentNumber());
            user.setFirstName(newAffiliation.getFirstName());
            user.setSecondName(newAffiliation.getSecondName());
            user.setSurname(newAffiliation.getSurname());
            user.setSecondSurname(newAffiliation.getSecondSurname());
            user.setStatus(Constant.USER_STATUS_ACTIVE);
            user.setUserType(Constant.EXTERNAL_USER_TYPE);
            user.setEmail(newAffiliation.getEmail());
            user.setPhoneNumber(newAffiliation.getPhone1());
            user.setCreateDate(new Timestamp(new Date().getTime()));

            BodyResponseConfig<UserDTO> responseUser = webClient.createUser(user);

            ObjectMapper mapper = new ObjectMapper();
            UserDTO userDTO = mapper.convertValue(responseUser.getData(),
                    new TypeReference<UserDTO>() {});

            return userDTO.getId();
        } catch (Exception ex) {
            throw new AffiliationError("Error guardando el usuario de la afiliacion");
        }
    }

    private void saveAffiliate(Affiliation newAffiliation, Long idUser, String filedNumber) {
        Affiliate newAffiliate = new Affiliate();
        newAffiliate.setDocumentType(newAffiliation.getIdentificationDocumentType());
        newAffiliate.setDocumentNumber(newAffiliation.getIdentificationDocumentNumber());
        newAffiliate.setCompany(newAffiliation.getFirstName() + " " + newAffiliation.getSecondName() + " " + newAffiliation.getSurname() + " " +
                newAffiliation.getSecondSurname());
        newAffiliate.setNitCompany(newAffiliation.getIdentificationDocumentNumber());
        newAffiliate.setIdTypeAffiliate(newAffiliation.getId());
        newAffiliate.setAffiliationDate(LocalDateTime.now());
        newAffiliate.setAffiliationType(Constant.TYPE_AFFILLATE_EMPLOYER_DOMESTIC);
        newAffiliate.setAffiliationSubType(Constant.AFFILIATION_SUBTYPE_DOMESTIC_SERVICES);
        newAffiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_INACTIVE);
        newAffiliate.setAffiliationCancelled(false);
        newAffiliate.setStatusDocument(false);
        newAffiliate.setUserId(idUser);
        newAffiliate.setFiledNumber(filedNumber);
        affiliateService.createAffiliate(newAffiliate);
    }

    private MainOffice saveMainOffice(Affiliation newAffiliation) {
        UserMain userMain = new UserMain();
        userMain.setIdentification(newAffiliation.getIdentificationDocumentNumber());
        userMain.setFirstName(newAffiliation.getFirstName());
        userMain.setSecondName(newAffiliation.getSecondName());
        userMain.setSurname(newAffiliation.getSurname());
        userMain.setSecondSurname(newAffiliation.getSecondSurname());

        String zone = "Urbana";
        if (Boolean.TRUE.equals(newAffiliation.getIsRuralZone())) {
            zone = "Rural";
        }

        MainOffice mainOffice = new MainOffice();
        mainOffice.setCode("1");
        mainOffice.setMainOfficeName("Principal");
        mainOffice.setMainOfficeDepartment(newAffiliation.getDepartment());
        mainOffice.setMainOfficeCity(newAffiliation.getCityMunicipality());
        mainOffice.setMainOfficeZone(zone);
        mainOffice.setMainOfficeAddress(newAffiliation.getAddress());
        mainOffice.setMainOfficePhoneNumber(newAffiliation.getPhone2());
        mainOffice.setMainOfficeEmail(newAffiliation.getEmail());
        mainOffice.setOfficeManager(userMain);

        return mainOfficeService.saveMainOffice(mainOffice);
    }

    private void saveWorkCenters(Affiliation newAffiliation) {
        UserMain userMain = new UserMain();
        userMain.setIdentification(newAffiliation.getIdentificationDocumentNumber());
        userMain.setFirstName(newAffiliation.getFirstName());
        userMain.setSecondName(newAffiliation.getSecondName());
        userMain.setSurname(newAffiliation.getSurname());
        userMain.setSecondSurname(newAffiliation.getSecondSurname());

        String zone = "Urbana";
        if (Boolean.TRUE.equals(newAffiliation.getIsRuralZone())) {
            zone = "Rural";
        }

        // Ejemplo para el primer centro de trabajo
        WorkCenter workCenter1 = new WorkCenter();
        workCenter1.setCode("1");
        workCenter1.setEconomicActivityCode("4492103");
        workCenter1.setTotalWorkers(newAffiliation.getNumDriver());
        workCenter1.setRiskClass("1");
        workCenter1.setWorkCenterDepartment(newAffiliation.getDepartment());
        workCenter1.setWorkCenterCity(newAffiliation.getCityMunicipality());
        workCenter1.setWorkCenterZone(zone);
        workCenter1.setWorkCenterManager(userMain);
        workCenterService.saveWorkCenter(workCenter1);

        // Puedes repetir este bloque para otros centros de trabajo según sea necesario
    }

}

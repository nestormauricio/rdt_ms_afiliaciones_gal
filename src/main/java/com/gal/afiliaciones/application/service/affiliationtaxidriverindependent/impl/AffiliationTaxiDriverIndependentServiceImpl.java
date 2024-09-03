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
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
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

    @Value("${folderId.document.taxi}")
    private String affiliationFolderId;

    @Override
    public void createAffiliation(AffiliationTaxiDriverIndependentCreateDTO dto) {
        // Buscar usuarios pre-registrados con la misma identificación
        List<UserMain> existingUsers = dao.findPreloadedData(dto.getIdentificationDocumentType(), dto.getIdentificationDocumentNumber());

        if (existingUsers.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado para realizar la afiliación");
        } else if (existingUsers.size() > 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Múltiples usuarios encontrados con la misma identificación. Por favor, revise los datos.");
        }

        // Si solo hay un usuario, proceder con la afiliación
        UserMain user = existingUsers.get(0);

        // Pasar los datos adicionales del representante legal al DTO para ser utilizados durante la afiliación
        dto.setLegalRepFirstName(user.getFirstName());
        dto.setLegalRepSecondName(user.getSecondName());
        dto.setLegalRepSurname(user.getSurname());
        dto.setLegalRepSecondSurname(user.getSecondSurname());
        dto.setContractorEmail(user.getEmail());
        dto.setLegalRepidentificationDocumentType(user.getIdentificationType());
        dto.setLegalRepidentificationDocumentNumber(user.getIdentification());

        // Crear la entidad Affiliation sin asignar el userId
        Affiliation affiliation = convertToEntity(dto);

        // Persistir la afiliación en la base de datos
        dao.createAffiliation(affiliation);
    }


    @Override
    public Optional<AffiliationTaxiDriverIndependentPreLoadDTO> preloadAffiliationData(String identificationType, String identification) {
        try {
            if ("9987883".equals(identification)) {
                UserMain mockUser = new UserMain();
                mockUser.setIdentificationType("NI");
                mockUser.setIdentification("9987883");
                mockUser.setVerificationDigit(8);
                mockUser.setCompanyName("Planeta Digital");
                mockUser.setStatusPreRegister(true);
                mockUser.setFirstName("Carlos");
                mockUser.setSecondName("N/A");
                mockUser.setSurname("Ramos");
                mockUser.setSecondSurname("N/A");
                mockUser.setEmail("Carlos_R@gmail.com");


                AffiliationTaxiDriverIndependentPreLoadDTO preLoadDTO = convertToPreloadDTO(mockUser);
                return Optional.of(preLoadDTO);
            }

            List<UserMain> users = dao.findPreloadedData(identificationType, identification);

            if (users.isEmpty()) {
                AffiliationTaxiDriverIndependentPreLoadDTO emptyDTO = AffiliationTaxiDriverIndependentPreLoadDTO.builder()
                        .legalRepCompanyName("")
                        .legalRepFirstName("")
                        .legalRepSecondName("")
                        .legalRepSurname("")
                        .legalRepSecondSurname("")
                        .legalRepEmail("")
                        .legalRepIdentificationType("")
                        .legalRepIdentificationNumber("")
                        .build();
                return Optional.of(emptyDTO);
            }

            UserMain userMain = users.get(0);

            AffiliationTaxiDriverIndependentPreLoadDTO preLoadDTO = convertToPreloadDTO(userMain);

            return Optional.of(preLoadDTO);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error inesperado en el servidor", e);
        }
    }

    @Override
    public void updateAffiliation(AffiliationTaxiDriverIndependentUpdateDTO dto) {
        Affiliation affiliation = dao.findAffiliationById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Afiliación no encontrada"));

        // Actualizar o agregar los detalles de IBC
        updateIbcDetails(dto, affiliation);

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
            // Log para inicio de la operación
            System.out.println("Iniciando la subida de documentos para la afiliación con ID: " + idAffiliation);

            // Obtener la afiliación por ID
            Affiliation newAffiliation = getAffiliationById(idAffiliation);
            String identificationDocumentNumber = newAffiliation.getIdentificationDocumentNumber();

            // Verifica que la afiliación y el número de documento sean válidos
            if (newAffiliation == null || identificationDocumentNumber == null) {
                throw new AffiliationError("Afiliación no encontrada o número de documento inválido");
            }

            // Procesar y guardar cada documento
            for (MultipartFile document : documents) {
                try {
                    System.out.println("Subiendo documento: " + document.getOriginalFilename());
                    String idDocument = saveDocumentWithRetry(identificationDocumentNumber, document, 3);
                    DataDocumentAffiliate dataDocument = new DataDocumentAffiliate();
                    dataDocument.setIdAffiliate(newAffiliation.getId());
                    dataDocument.setIdAlfresco(idDocument);
                    dataDocument.setName(document.getOriginalFilename());
                    dataDocument.setDateUpload(LocalDateTime.now());
                    dataDocument.setState(false);
                    dataDocumentRepository.save(dataDocument);
                } catch (IOException e) {
                    System.err.println("Error al subir el documento: " + document.getOriginalFilename() + ". Error: " + e.getMessage());
                    throw new AffiliationError("Error al subir el documento " + document.getOriginalFilename());
                }
            }

            // Generar radicado
            System.out.println("Generando radicado para la afiliación");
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

            // Log para el éxito de la operación
            System.out.println("Documentos subidos y afiliación actualizada con éxito");

            return repositoryAffiliation.save(newAffiliation);
        } catch (AffiliationError e) {
            // Manejar errores específicos de afiliación
            System.err.println("Error específico en la afiliación: " + e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error al subir los documentos para la afiliación", e);
        } catch (Exception e) {
            // Log para errores generales
            System.err.println("Error inesperado durante la subida de documentos: " + e.getMessage());
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error inesperado en el servidor", e);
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

            case "Contrato prestación de servicios":
            case "Consejal/Edil":
                // Validar que no sea inferior al salario mínimo ni superior a 25 salarios mínimos
                if (ibcValue.compareTo(minimumWage) < 0) {
                    return minimumWage;
                } else if (ibcValue.compareTo(maximumWage) > 0) {
                    return maximumWage;
                } else {
                    return ibcValue;
                }

            case "Voluntario":
                // El campo debe comenzar vacío y luego debe ser validado
                // Si el campo no se ha llenado por el usuario, se devuelve null.
                if (monthlyContractValue == null) {
                    return null;
                }

                // Validar que no sea inferior al salario mínimo ni superior a 25 salarios mínimos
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
                // Datos del contratante
                /**
                .contractorIdentificationType(dto.getContractorIdentificationType())
                .contractorIdentificationNumber(dto.getContractorIdentificationNumber())
                .contractorDigiteVerification(dto.getContractorDigiteVerification())
                .companyName(dto.getCompanyName())

                // Datos del representante legal
                .legalRepIdentificationDocumentType(dto.getLegalRepidentificationDocumentType())
                .legalRepIdentificationDocumentNumber(dto.getLegalRepidentificationDocumentNumber())
                .legalRepFirstName(dto.getLegalRepFirstName())
                .legalRepSecondName(dto.getLegalRepSecondName())
                .legalRepSurname(dto.getLegalRepSurname())
                .legalRepSecondSurname(dto.getLegalRepSecondSurname())
                .legalRepEmail(dto.getContractorEmail())
                .currentARL(dto.getActualARLContract())
                 **/
                // Información del trabajador
                .identificationDocumentType(dto.getIdentificationDocumentType())
                .identificationDocumentNumber(dto.getIdentificationDocumentNumber())
                .firstName(dto.getFirstName())
                .secondName(dto.getSecondName())
                .surname(dto.getSurname())
                .secondSurname(dto.getSecondSurname())
                .dateOfBirth(dto.getDateOfBirth())
                .age(String.valueOf(dto.getAge()))
                .nationality(dto.getNationality())
                .gender(dto.getGender())
                .otherGender(dto.getOtherGender())
                .pensionFundAdministrator(dto.getPensionFundAdministrator())
                .isForeignPension(dto.getIsForeignPension())
                .healthPromotingEntity(dto.getHealthPromotingEntity())

                // Dirección
                .department(dto.getDepartment())
                .cityMunicipality(dto.getCityMunicipality())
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

                // Contacto
                .phone1(dto.getPhone1())
                .phone2(dto.getPhone2())
                .email(dto.getEmail())
                .occupation(dto.getOccupation())

                // Tipo de afiliación
                .typeAffiliation(Constant.AFFILIATE_TIPY_TAXISTA)
                .build();
    }

    private AffiliationTaxiDriverIndependentPreLoadDTO convertToPreloadDTO(UserMain userMain) {
        return AffiliationTaxiDriverIndependentPreLoadDTO.builder()
                .legalRepIdentificationType(userMain.getIdentificationType())
                .legalRepIdentificationNumber(userMain.getIdentification())
                .verificationDigit(userMain.getVerificationDigit() != null ? userMain.getVerificationDigit().toString() : null)
                .legalRepCompanyName(userMain.getCompanyName())
                .legalRepFirstName(userMain.getFirstName())
                .legalRepSecondName(userMain.getSecondName())
                .legalRepSurname(userMain.getSurname())
                .legalRepSecondSurname(userMain.getSecondSurname())
                .legalRepEmail(userMain.getEmail())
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
        // Añade un timestamp al nombre de la carpeta
        String timestamp = String.valueOf(System.currentTimeMillis());
        String idFolderByEmployer = alfrescoService.createFolder(affiliationFolderId, identificationDocumentNumber + "-TAXI-" + timestamp)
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
    }

    private String saveDocumentWithRetry(String identificationDocumentNumber, MultipartFile document, int retries) throws IOException {
        int attempt = 0;
        while (attempt < retries) {
            try {
                return saveDocument(identificationDocumentNumber, document);
            } catch (IOException e) {
                attempt++;
                if (attempt == retries) {
                    throw e; // Rethrow after max retries
                }
                System.err.println("Retry " + attempt + " for document " + document.getOriginalFilename());
            }
        }
        return null; // Should never reach here
    }

    private void updateIbcDetails(AffiliationTaxiDriverIndependentUpdateDTO dto, Affiliation affiliation) {
        List<IBCDetail> ibcDetails = affiliation.getIbcDetails();

        // Si la lista de detalles IBC es nula o está vacía, inicializar una nueva lista
        if (ibcDetails == null) {
            ibcDetails = new ArrayList<>();
            affiliation.setIbcDetails(ibcDetails);
        }

        // Bandera para verificar si el tipo de contrato ya existe en los detalles de IBC
        boolean contractTypeExists = false;

        // Iterar sobre la lista de detalles de IBC para actualizar si el contrato ya existe
        for (IBCDetail ibcDetail : ibcDetails) {
            if (ibcDetail.getContractType().equals(dto.getContractType())) {
                contractTypeExists = true;

                // Actualizar los detalles del IBC para el tipo de contrato existente
                ibcDetail.setContractType(dto.getContractType());
                ibcDetail.setStartDate(dto.getStartDate());
                ibcDetail.setEndDate(dto.getEndDate());
                ibcDetail.setContractDuration(dto.getDuration());
                ibcDetail.setTotalContractValue(dto.getTotalContractValue());

                // Calcular el nuevo IBC y sumarlo al existente
                BigDecimal newIbcValue = calculateIBC(dto.getMonthlyContractValue(), dto.getContractType());
                BigDecimal updatedIbcValue = ibcDetail.getIbcValue().add(newIbcValue);
                ibcDetail.setIbcValue(updatedIbcValue);

                // Actualizar el valor mensual del contrato
                ibcDetail.setMonthlyContractValue(dto.getMonthlyContractValue());

                break; // Salir del ciclo una vez que se encuentra y se actualiza el contrato
            }
        }

        // Si el tipo de contrato no existe en los detalles de IBC, agregar uno nuevo
        if (!contractTypeExists) {
            IBCDetail newIbcDetail = new IBCDetail();
            newIbcDetail.setContractType(dto.getContractType());
            newIbcDetail.setStartDate(dto.getStartDate());
            newIbcDetail.setEndDate(dto.getEndDate());
            newIbcDetail.setContractDuration(dto.getDuration());
            newIbcDetail.setTotalContractValue(dto.getTotalContractValue());
            newIbcDetail.setMonthlyContractValue(dto.getMonthlyContractValue());

            // Calcular y asignar el valor del IBC
            BigDecimal newIbcValue = calculateIBC(dto.getMonthlyContractValue(), dto.getContractType());
            newIbcDetail.setIbcValue(newIbcValue);

            // Agregar el nuevo detalle de IBC a la lista
            ibcDetails.add(newIbcDetail);
        }

        // Finalmente, setear la lista actualizada de detalles IBC en la entidad Affiliation
        affiliation.setIbcDetails(ibcDetails);
    }

}

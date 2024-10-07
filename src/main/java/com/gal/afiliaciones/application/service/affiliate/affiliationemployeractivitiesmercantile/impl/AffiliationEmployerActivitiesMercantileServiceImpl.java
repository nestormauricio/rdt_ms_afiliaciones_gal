package com.gal.afiliaciones.application.service.affiliate.affiliationemployeractivitiesmercantile.impl;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.application.service.affiliate.ScheduleInterviewWebService;
import com.gal.afiliaciones.application.service.affiliate.affiliationemployeractivitiesmercantile.AffiliationEmployerActivitiesMercantileService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.application.service.typeemployerdocument.TypeEmployerDocumentService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.alfresco.ErrorFindDocumentsAlfresco;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.MainOffice;
import com.gal.afiliaciones.domain.model.affiliate.WorkCenter;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliate.typeemployerdocument.DocumentRequested;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.AffiliationCancellationTimer;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationCancellationTimerRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.MainOfficeRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.WorkCenterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliationCancellationTimerSpecifications;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.DataDocumentSpecifications;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.DateInterviewWebDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.TemplateSendEmailsDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.AffiliateMercantileDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataBasicCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataContactCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.InterviewWebDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.StateAffiliation;
import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadRequest;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ConsultFiles;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entries;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataLegalRepresentativeDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entry;
import com.gal.afiliaciones.infrastructure.dto.typeemployerdocument.DocumentRequestDTO;
import com.gal.afiliaciones.infrastructure.dto.wsconfecamaras.BondDTO;
import com.gal.afiliaciones.infrastructure.dto.wsconfecamaras.RecordResponseDTO;
import com.gal.afiliaciones.infrastructure.utils.Base64ToMultipartFile;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
@AllArgsConstructor
public class AffiliationEmployerActivitiesMercantileServiceImpl implements AffiliationEmployerActivitiesMercantileService {

    private final WebClient webClient;
    private final SendEmails sendEmails;
    private final FiledService filedService;
    private final CollectProperties properties;
    private final AlfrescoService alfrescoService;
    private final AffiliateRepository iAffiliateRepository;
    private final MainOfficeRepository mainOfficeRepository;
    private final IUserRegisterService iUserRegisterService;
    private final WorkCenterRepository workCenterRepository;
    private final IDataDocumentRepository dataDocumentRepository;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final IAffiliationCancellationTimerRepository timerRepository;
    private final ScheduleInterviewWebService scheduleInterviewWebService;
    private final TypeEmployerDocumentService typeEmployerDocumentService;
    private final AffiliateMercantileRepository affiliateMercantileRepository;




    @Override
    public DataBasicCompanyDTO validationsStepOne(@NotNull String numberDocument, String typeDocument, String dv) {


        DataBasicCompanyDTO dataBasicCompanyDTO;
        DataContactCompanyDTO dataContactCompanyDTO = new DataContactCompanyDTO();
        String typePerson = "";

        if(typeDocument.equals(Constant.TI)){
            throw new AffiliationError("De acuerdo con la resolución 2389 del año 2019, no se permite la afiliación de empleadores con tipo de documento Tarjeta de identidad");
        }

        if(!typeDocument.equals(Constant.NI)){
            throw new AffiliationError("Solo se permiten tipos de documento NIT");
        }

        if( dv == null|| dv.isEmpty()){
            throw new AffiliationError("El digito de verificacion no puede ser nulo o vacio!");
        }

        if (!dv.equals(String.valueOf(iUserRegisterService.calculateModulo11DV(numberDocument)))) {
            throw new AffiliationError("El Dígito de verificación no corresponde o no aplica para el tipo de documento seleccionado. Verifica, el tipo y número de documento del empleador, intenta nuevamente, tienes 2 intentos más");
        }

        if(iUserRegisterService.isEmployerPersonJuridica(Long.parseLong(numberDocument))){
            typePerson = "J";
        } else if (iUserRegisterService.isEmployerPersonNatural(Long.parseLong(numberDocument))) {
            typePerson = "N";
        }else{
            throw new AffiliationError("El documento no corresponde a ningun tipo de persona");
        }

        //consulta al ws de confecamaras
        dataBasicCompanyDTO = consultWSConfecamaras(numberDocument, dv);


        //Consulta el ws SAT
       //consultWsSat(numberDocument, typeDocument);

        dataBasicCompanyDTO.setDataContactCompanyDTO(dataContactCompanyDTO);
        dataBasicCompanyDTO.setTypePerson(typePerson);
        dataBasicCompanyDTO.setDigitVerificationDV(Long.parseLong(dv));

        return dataBasicCompanyDTO;
    }

    @Override
    public AffiliateMercantile stepOne(DataBasicCompanyDTO dataBasicCompanyDTO) {

        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();

        try {

            BeanUtils.copyProperties(dataBasicCompanyDTO, affiliateMercantile);

            BeanUtils.copyProperties(dataBasicCompanyDTO.getDataContactCompanyDTO(), affiliateMercantile);

            BeanUtils.copyProperties(dataBasicCompanyDTO.getAddressDTO(), affiliateMercantile);

            affiliateMercantile.setAddressContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getAddress());
            affiliateMercantile.setIdDepartmentContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdDepartment());
            affiliateMercantile.setIdCityContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdCity());
            affiliateMercantile.setIdMainStreetContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdMainStreet());
            affiliateMercantile.setIdNumberMainStreetContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdNumberMainStreet());
            affiliateMercantile.setIdLetter1MainStreetContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdLetter1MainStreet());
            affiliateMercantile.setIsBisContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIsBis());
            affiliateMercantile.setIdLetter2MainStreetContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdLetter2MainStreet());
            affiliateMercantile.setIdCardinalPointMainStreetContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdCardinalPointMainStreet());
            affiliateMercantile.setIdNum1SecondStreetContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdNum1SecondStreet());
            affiliateMercantile.setIdLetterSecondStreetContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdLetterSecondStreet());
            affiliateMercantile.setIdNum2SecondStreetContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdNum2SecondStreet());
            affiliateMercantile.setIdCardinalPoint2ContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdCardinalPoint2());
            affiliateMercantile.setIdHorizontalProperty1ContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdHorizontalProperty1());
            affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdNumHorizontalProperty1());
            affiliateMercantile.setIdHorizontalProperty2ContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdHorizontalProperty2());
            affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdNumHorizontalProperty2());
            affiliateMercantile.setIdHorizontalProperty3ContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdHorizontalProperty3());
            affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdNumHorizontalProperty3());
            affiliateMercantile.setIdHorizontalProperty4ContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdHorizontalProperty4());
            affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(dataBasicCompanyDTO.getDataContactCompanyDTO().getAddressDTO().getIdNumHorizontalProperty4());
            affiliateMercantile.setDigitVerificationDV(Integer.parseInt(String.valueOf(dataBasicCompanyDTO.getDigitVerificationDV())));
            affiliateMercantile.setStageManagement(Constant.STAGE_MANAGEMENT_DOCUMENTAL_REVIEW);
            affiliateMercantile.setArl(Constant.CODE_ARL);
            affiliateMercantile.setAffiliationStatus(Constant.AFFILIATION_STATUS_INACTIVE);
            affiliateMercantile.setTypeAffiliation(Constant.TYPE_AFFILLATE_EMPLOYER);
            affiliateMercantile.setSubTypeAffiliation(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE);

            Specification<AffiliateMercantile> spc = AffiliateMercantileSpecification.findByNumberAndTypeDocument(affiliateMercantile.getNumberIdentification(), affiliateMercantile.getTypeDocumentIdentification());
            Optional<AffiliateMercantile> optionalAffiliateMercantile = affiliateMercantileRepository.findOne(spc);

            if( optionalAffiliateMercantile.isPresent() && !Boolean.TRUE.equals(optionalAffiliateMercantile.get().getAffiliationCancelled())){
                throw new AffiliationError("Se encontro una afiliacion activa del usuario");
            }

            affiliateMercantile = affiliateMercantileRepository.save(affiliateMercantile);

            return affiliateMercantile;

        }catch (AffiliationError e){

            throw e;

        }catch (Exception e){

            throw new AffiliationError("Error, datos incompletos!!");

        }

    }

    @Override
    public DataLegalRepresentativeDTO findUser(AffiliateMercantile affiliateMercantile) {

        DataLegalRepresentativeDTO dataLegalRepresentativeDTO = new DataLegalRepresentativeDTO();
        AddressDTO addressDTO = new AddressDTO();

        try {

            String typeDocument = affiliateMercantile.getTypeDocumentIdentification();
            String numberDocument = affiliateMercantile.getNumberIdentification();

            Specification<UserMain> spUserMain = UserSpecifications.hasDocumentTypeAndNumber(typeDocument, numberDocument);
            UserMain userMain = iUserPreRegisterRepository.findOne(spUserMain).orElseThrow( () -> new AffiliationError("Error, usuario no encontrado"));

            BeanUtils.copyProperties(userMain, dataLegalRepresentativeDTO);
            BeanUtils.copyProperties(userMain, addressDTO);

            affiliateMercantile.setIdUserPreRegister(userMain.getId());
            dataLegalRepresentativeDTO.setIdAffiliationMercantile(affiliateMercantile.getId());
            dataLegalRepresentativeDTO.setTypePerson(affiliateMercantile.getTypePerson());
            dataLegalRepresentativeDTO.setAddressDTO(addressDTO);

            return dataLegalRepresentativeDTO;


        }catch (AffiliationError a){
            throw new AffiliationError(a.getError().getMessage());
        }catch (Exception e){
            throw new AffiliationError(e.getMessage());
        }

    }

    @Override
    public AffiliateMercantile stepTwo(@NotNull DataLegalRepresentativeDTO dataLegalRepresentativeDTO) {

        AffiliateMercantile affiliateMercantile = getAffiliationMercantileById(dataLegalRepresentativeDTO.getIdAffiliationMercantile());
        Specification<UserMain> spUserMain = UserSpecifications.hasDocumentTypeAndNumber(dataLegalRepresentativeDTO.getIdentificationType(), dataLegalRepresentativeDTO.getIdentification());
        UserMain userMain = iUserPreRegisterRepository.findOne(spUserMain).orElseThrow( () -> new AffiliationError("Error, usuario no encontrado"));


        try {

            affiliateMercantile.setIdUserPreRegister(userMain.getId());
            affiliateMercantile.setEps(dataLegalRepresentativeDTO.getEps());
            affiliateMercantile.setAfp(dataLegalRepresentativeDTO.getAfp());
            affiliateMercantile.setActivityEconomicPrimary(dataLegalRepresentativeDTO.getActivityEconomicPrimary());
            affiliateMercantile.setActivityEconomicSecondaryOne(dataLegalRepresentativeDTO.getActivityEconomicSecondaryOne());
            affiliateMercantile.setActivityEconomicSecondaryTwo(dataLegalRepresentativeDTO.getActivityEconomicSecondaryTwo());
            affiliateMercantile.setActivityEconomicSecondaryThree(dataLegalRepresentativeDTO.getActivityEconomicSecondaryThree());
            affiliateMercantile.setActivityEconomicSecondaryFour(dataLegalRepresentativeDTO.getActivityEconomicSecondaryFour());

            //direccion del representante legal

            affiliateMercantile.setAddressLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getAddress());
            affiliateMercantile.setIdDepartmentLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdDepartment());
            affiliateMercantile.setIdCityLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdCity());
            affiliateMercantile.setIdMainStreetLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdMainStreet());
            affiliateMercantile.setIdNumberMainStreetLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdNumberMainStreet());
            affiliateMercantile.setIdLetter1MainStreetLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdLetter1MainStreet());
            affiliateMercantile.setIsBisLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIsBis());
            affiliateMercantile.setIdLetter2MainStreetLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdLetter2MainStreet());
            affiliateMercantile.setIdCardinalPointMainStreetLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdCardinalPointMainStreet());
            affiliateMercantile.setIdNum1SecondStreetLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdNum1SecondStreet());
            affiliateMercantile.setIdLetterSecondStreetLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdLetterSecondStreet());
            affiliateMercantile.setIdNum2SecondStreetLegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdNum2SecondStreet());
            affiliateMercantile.setIdCardinalPoint2LegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdCardinalPoint2());
            affiliateMercantile.setIdHorizontalProperty1LegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdHorizontalProperty1());
            affiliateMercantile.setIdNumHorizontalProperty1LegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdNumHorizontalProperty1());
            affiliateMercantile.setIdHorizontalProperty2LegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdHorizontalProperty2());
            affiliateMercantile.setIdNumHorizontalProperty2LegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdNumHorizontalProperty2());
            affiliateMercantile.setIdHorizontalProperty3LegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdHorizontalProperty3());
            affiliateMercantile.setIdNumHorizontalProperty3LegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdNumHorizontalProperty3());
            affiliateMercantile.setIdHorizontalProperty4LegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdHorizontalProperty4());
            affiliateMercantile.setIdNumHorizontalProperty4LegalRepresentative(dataLegalRepresentativeDTO.getAddressDTO().getIdNumHorizontalProperty4());

            return affiliateMercantileRepository.save(affiliateMercantile);

        }catch (AffiliationError e){
            throw e;
        }catch (Exception e){
            throw new AffiliationError(e.getMessage());
        }
    }

    @Override
    public AffiliateMercantileDTO stepThree(Long idAffiliate,Long idTypeEmployer, Long idSubTypeEmployer, List<DocumentRequestDTO> files) {


        AffiliateMercantile affiliateMercantile = getAffiliationMercantileById(idAffiliate);
        AffiliateMercantileDTO affiliateMercantileDTO = new AffiliateMercantileDTO();
        List<DocumentsDTO> listDataDocumentAffiliate = new ArrayList<>();
        String idFolderAlfresco =  createFolderAlfresco(affiliateMercantile.getNumberIdentification());



        try {

            if (affiliateMercantile.getStageManagement().equals(Constant.SING) || affiliateMercantile.getStageManagement().equals(Constant.INTERVIEW_WEB))
                throw new AffiliationError(Constant.ERROR_AFFILIATION);


            List<DocumentRequested> listDocumentRequested = typeEmployerDocumentService.findDocumentsRequireTrueByIdSubTypeEmployer(idSubTypeEmployer);
            List<Long> ids = listDocumentRequested.stream().map(DocumentRequested::getId).toList();

            if(findDocumentsRequired(files, ids))
                throw  new AffiliationError(("No se encontraron todos los documentos requeridos"));


            files.forEach(document -> {

                DocumentsDTO documentsDTO = new DocumentsDTO();
                DataDocumentAffiliate dataDocumentAffiliate = new DataDocumentAffiliate();
                DataDocumentAffiliate dataDocument;

                MultipartFile doc = castBase64ToMultipartfile(document.getFile(),document.getName());

                String idDocumentAlfresco = saveDocument(doc, idFolderAlfresco);

                dataDocumentAffiliate.setIdAffiliate(affiliateMercantile.getId());
                dataDocumentAffiliate.setRevised(false);
                dataDocumentAffiliate.setState(false);
                dataDocumentAffiliate.setDateUpload(LocalDateTime.now());
                dataDocumentAffiliate.setIdAlfresco(idDocumentAlfresco);
                dataDocumentAffiliate.setName(doc.getOriginalFilename());
                dataDocument = dataDocumentRepository.save(dataDocumentAffiliate);

                documentsDTO.setId(dataDocument.getId());
                documentsDTO.setIdDocument(dataDocumentAffiliate.getIdAlfresco());
                documentsDTO.setReject(dataDocumentAffiliate.getState());
                documentsDTO.setRevised(dataDocumentAffiliate.getRevised());
                documentsDTO.setName(dataDocumentAffiliate.getName());
                documentsDTO.setDateTime(String.valueOf(dataDocumentAffiliate.getDateUpload()));

                listDataDocumentAffiliate.add(documentsDTO);
            });

            if(affiliateMercantile.getFiledNumber() == null){

                String filedNumber = filedService.getNextFiledNumberAffiliation();
                affiliateMercantile.setFiledNumber(filedNumber);

            }

            affiliateMercantile.setIdTypeEmployer(idTypeEmployer);
            affiliateMercantile.setIdSubTypeEmployer(idSubTypeEmployer);
            affiliateMercantile.setDateRequest(String.valueOf(LocalDate.now()));
            affiliateMercantile.setIdFolderAlfresco(idFolderAlfresco);
            affiliateMercantileRepository.save(affiliateMercantile);

            Affiliate affiliate = getAffiliate(affiliateMercantile);
            iAffiliateRepository.save(affiliate);

            BeanUtils.copyProperties(affiliateMercantile, affiliateMercantileDTO);
            affiliateMercantileDTO.setDocuments(listDataDocumentAffiliate);

            return affiliateMercantileDTO;

        }catch (AffiliationError a){
            throw a;
        }catch (Exception e){
            throw new AffiliationError(e.getMessage());
        }
    }

    @Override
    public void stateDocuments(List<DocumentsDTO> listDocumentsDTOS, Long idAffiliate) {

        listDocumentsDTOS.forEach(document -> {


            DataDocumentAffiliate dataDocumentAffiliate = dataDocumentRepository
                    .findById(document.getId())
                    .orElseThrow(() -> new ErrorFindDocumentsAlfresco(Constant.ERROR_FIND_DOCUMENT_ALFRESCO));

            dataDocumentAffiliate.setRevised(true);
            dataDocumentAffiliate.setState(document.isReject());
            dataDocumentRepository.save(dataDocumentAffiliate);

        });


    }

    @Override
    public void stateAffiliation(AffiliateMercantile affiliateMercantile, StateAffiliation stateAffiliation) {

        AffiliationCancellationTimer timer = new AffiliationCancellationTimer();
        UserMain userMain = findUserMain(affiliateMercantile.getIdUserPreRegister());
        TemplateSendEmailsDTO templateSendEmailsDTO = new TemplateSendEmailsDTO();
        BeanUtils.copyProperties(userMain, templateSendEmailsDTO);
        templateSendEmailsDTO.setFieldNumber(affiliateMercantile.getFiledNumber());
        templateSendEmailsDTO.setBusinessName(affiliateMercantile.getBusinessName());
        templateSendEmailsDTO.setDateInterview(affiliateMercantile.getDateInterview());

        if (Boolean.TRUE.equals(affiliateMercantile.getAffiliationCancelled()) || Boolean.TRUE.equals(affiliateMercantile.getStatusDocument())) {
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        if (affiliateMercantile.getStageManagement().equals(Constant.REGULARIZATION)
                || affiliateMercantile.getStageManagement().equals(Constant.SING)
                || affiliateMercantile.getStageManagement().equals(Constant.INTERVIEW_WEB)) {
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        timer.setNumberDocument(affiliateMercantile.getNumberIdentification());
        timer.setTypeDocument(affiliateMercantile.getTypeDocumentIdentification());

        if (Boolean.TRUE.equals(stateAffiliation.getRejectAffiliation())) {

            timer.setType('H');
            timer.setDateStart(LocalDateTime.now());
            timerRepository.save(timer);

            affiliateMercantile.setStatusDocument(true);
            affiliateMercantile.setStageManagement(Constant.REGULARIZATION);
            affiliateMercantileRepository.save(affiliateMercantile);

            StringBuilder observation = new StringBuilder();

            if (stateAffiliation.getComment() != null) {
                stateAffiliation.getComment().forEach(comment ->
                        observation.append(Constant.STYLES_OBSERVATION).append(comment)
                                .append(Constant.CLOSING_STYLES_OBSERVATION));

            }

            //Correo Electrónico Rechazo
            sendEmails.requestDeniedDocumentsMercantile(templateSendEmailsDTO, observation);

            return;
        }

        if(!findDocumentsRejects(affiliateMercantile.getId()).isEmpty()){
            throw new AffiliationError(Constant.ERROR_DOCUMENTS_REJECT);
        }

        timer.setType('D');
        affiliateMercantile.setStageManagement(Constant.SCHEDULING);
        affiliateMercantileRepository.save(affiliateMercantile);
        timerRepository.save(timer);

        //Correo agendar entrevista Web
        sendEmails.interviewWeb(templateSendEmailsDTO);

    }

    @Override
    public Map<String, Object> scheduleInterviewWeb(DateInterviewWebDTO dateInterviewWebDTO) {
        return scheduleInterviewWebService.createScheduleInterviewWeb(dateInterviewWebDTO);
    }

    @Override
    public void interviewWeb(StateAffiliation stateAffiliation) {

        AffiliateMercantile affiliateMercantile = getAffiliateMercantileByFieldNumber(stateAffiliation.getFieldNumber());
        AffiliationCancellationTimer timer = new AffiliationCancellationTimer();
        TemplateSendEmailsDTO templateSendEmailsDTO =  new TemplateSendEmailsDTO();
        MainOffice mainOffice = new MainOffice();
        WorkCenter workCenter = new WorkCenter();
        UserMain userMain = findUserMain(affiliateMercantile.getIdUserPreRegister());

        BeanUtils.copyProperties(userMain, templateSendEmailsDTO);

        templateSendEmailsDTO.setFieldNumber(affiliateMercantile.getFiledNumber());
        templateSendEmailsDTO.setBusinessName(affiliateMercantile.getBusinessName());
        templateSendEmailsDTO.setDateInterview(affiliateMercantile.getDateInterview());



        if (Boolean.TRUE.equals(affiliateMercantile.getAffiliationCancelled()) || Boolean.TRUE.equals(affiliateMercantile.getStatusDocument())) {
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        if (affiliateMercantile.getStageManagement().equals(Constant.REGULARIZATION)
                || affiliateMercantile.getStageManagement().equals(Constant.SING)) {
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        if (Boolean.TRUE.equals(stateAffiliation.getRejectAffiliation())) {


            affiliateMercantile.setStageManagement(Constant.SUSPENDED);
            affiliateMercantile.setAffiliationCancelled(true);
            affiliateMercantileRepository.save(affiliateMercantile);

            StringBuilder observation = new StringBuilder();

            if (stateAffiliation.getComment() != null) {
                stateAffiliation.getComment().forEach(comment ->
                        observation.append(Constant.STYLES_OBSERVATION).append(comment)
                                .append(Constant.CLOSING_STYLES_OBSERVATION));

            }


        sendEmails.requestDeniedDocumentsMercantile(templateSendEmailsDTO, observation);

            return;
        }

        String nameMainOffice = affiliateMercantile.getCityMunicipality()
                .concat((affiliateMercantile.getTypePerson().equals("N") ? affiliateMercantile.getTypePerson(): ""));
        userMain = findUserMain(affiliateMercantile.getIdUserPreRegister());

        mainOffice.setMainOfficeName(nameMainOffice);
        mainOffice.setMainOfficeDepartment(affiliateMercantile.getDepartment());
        mainOffice.setMainOfficeCity(affiliateMercantile.getCityMunicipality());
        mainOffice.setMainOfficeZone(affiliateMercantile.getZoneLocationEmployer());
        mainOffice.setMainOfficeAddress(affiliateMercantile.getAddress());
        mainOffice.setMainOfficePhoneNumber(affiliateMercantile.getPhoneOne());
        mainOffice.setMainOfficeEmail(affiliateMercantile.getEmail());
        mainOffice.setOfficeManager(userMain);
        mainOfficeRepository.save(mainOffice);

        workCenter.setCode("1");
        workCenter.setTotalWorkers(Integer.parseInt(String.valueOf(affiliateMercantile.getNumberWorkers())));
        workCenter.setWorkCenterManager(userMain);
        workCenter.setWorkCenterCity(affiliateMercantile.getCityMunicipality());
        workCenter.setWorkCenterDepartment(affiliateMercantile.getDepartment());
        workCenter.setWorkCenterZone(affiliateMercantile.getZoneLocationEmployer());
        workCenterRepository.save(workCenter);

        timer.setType('D');
        affiliateMercantile.setStageManagement(Constant.SING);
        affiliateMercantileRepository.save(affiliateMercantile);
        timerRepository.save(timer);

        sendEmails.interviewWebApproved(templateSendEmailsDTO);


    }

    @Override
    public List<DataDocumentAffiliate> regularizationDocuments(String filedNumber, Long idTypeEmployer, Long idSubTypeEmployer, List<DocumentRequestDTO> files) {

        AffiliateMercantile affiliateMercantile = getAffiliateMercantileByFieldNumber(filedNumber);
        Affiliate affiliate = findByFieldAffiliate(filedNumber);
        String idFolderAlfresco = createFolderAlfresco(affiliateMercantile.getNumberIdentification());
        List<DataDocumentAffiliate> listDocuments = new ArrayList<>();
        deleteDocumentsOlds(affiliateMercantile.getId());

        try {

            if (!affiliateMercantile.getStageManagement().equals(Constant.REGULARIZATION))
                throw new AffiliationError(Constant.ERROR_AFFILIATION);

            List<DocumentRequested> listDocumentRequested = typeEmployerDocumentService.findDocumentsRequireTrueByIdSubTypeEmployer(idSubTypeEmployer);
            List<Long> ids = listDocumentRequested.stream().map(DocumentRequested::getId).toList();

            if(findDocumentsRequired(files, ids))
                throw  new AffiliationError(("No se encontraron todos los documentos requeridos"));

            files.forEach( document -> {

                DataDocumentAffiliate dataDocument =  new DataDocumentAffiliate();
                MultipartFile doc = castBase64ToMultipartfile(document.getFile(),document.getName());

                String idDocumentAlfresco = saveDocument(doc, idFolderAlfresco);

                dataDocument.setIdAffiliate(affiliateMercantile.getId());
                dataDocument.setRevised(false);
                dataDocument.setState(false);
                dataDocument.setDateUpload(LocalDateTime.now());
                dataDocument.setIdAlfresco(idDocumentAlfresco);
                dataDocument.setName(doc.getOriginalFilename());
                dataDocument = dataDocumentRepository.save(dataDocument);
                listDocuments.add(dataDocument);

            });

            affiliateMercantile.setStatusDocument(false);
            affiliateMercantile.setStageManagement(Constant.STAGE_MANAGEMENT_DOCUMENTAL_REVIEW);
            affiliateMercantile.setIdTypeEmployer(idTypeEmployer);
            affiliateMercantile.setIdSubTypeEmployer(idSubTypeEmployer);
            affiliateMercantileRepository.save(affiliateMercantile);

            affiliate.setStatusDocument(false);
            iAffiliateRepository.save(affiliate);

            deleteTimer(affiliateMercantile.getNumberIdentification(), affiliateMercantile.getTypeDocumentIdentification(), 'H');

            return listDocuments;

        }catch (AffiliationError a){
            throw a;
        }catch (Exception e){
            throw new AffiliationError(e.getMessage());
        }

    }

    @Override
    public InterviewWebDTO updateDataInterviewWeb(InterviewWebDTO interviewWebDTO) {

       try {
           AffiliateMercantile affiliateMercantile = getAffiliateMercantileByFieldNumber(interviewWebDTO.getFiledNumber());

           if(interviewWebDTO.hasNullDataBasicCompanyDTO()){

               BeanUtils.copyProperties(interviewWebDTO.getDataBasicCompanyDTO(), affiliateMercantile);

               BeanUtils.copyProperties(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO(), affiliateMercantile);

               BeanUtils.copyProperties(interviewWebDTO.getDataBasicCompanyDTO().getAddressDTO(), affiliateMercantile);

               affiliateMercantile.setAddressContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getAddress());
               affiliateMercantile.setIdDepartmentContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdDepartment());
               affiliateMercantile.setIdCityContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdCity());
               affiliateMercantile.setIdMainStreetContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdMainStreet());
               affiliateMercantile.setIdNumberMainStreetContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdNumberMainStreet());
               affiliateMercantile.setIdLetter1MainStreetContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdLetter1MainStreet());
               affiliateMercantile.setIsBisContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIsBis());
               affiliateMercantile.setIdLetter2MainStreetContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdLetter2MainStreet());
               affiliateMercantile.setIdCardinalPointMainStreetContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdCardinalPointMainStreet());
               affiliateMercantile.setIdNum1SecondStreetContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdNum1SecondStreet());
               affiliateMercantile.setIdLetterSecondStreetContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdLetterSecondStreet());
               affiliateMercantile.setIdNum2SecondStreetContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdNum2SecondStreet());
               affiliateMercantile.setIdCardinalPoint2ContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdCardinalPoint2());
               affiliateMercantile.setIdHorizontalProperty1ContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdHorizontalProperty1());
               affiliateMercantile.setIdNumHorizontalProperty1ContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdNumHorizontalProperty1());
               affiliateMercantile.setIdHorizontalProperty2ContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdHorizontalProperty2());
               affiliateMercantile.setIdNumHorizontalProperty2ContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdNumHorizontalProperty2());
               affiliateMercantile.setIdHorizontalProperty3ContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdHorizontalProperty3());
               affiliateMercantile.setIdNumHorizontalProperty3ContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdNumHorizontalProperty3());
               affiliateMercantile.setIdHorizontalProperty4ContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdHorizontalProperty4());
               affiliateMercantile.setIdNumHorizontalProperty4ContactCompany(interviewWebDTO.getDataBasicCompanyDTO().getDataContactCompanyDTO().getAddressDTO().getIdNumHorizontalProperty4());

           }

           if(interviewWebDTO.hasNullDataLegalRepresentativeDTO()){

               affiliateMercantile.setPhoneOne(interviewWebDTO.getDataLegalRepresentativeDTO().getPhoneOne());
               affiliateMercantile.setPhoneTwo(interviewWebDTO.getDataLegalRepresentativeDTO().getPhoneTwo());
               affiliateMercantile.setEmail(interviewWebDTO.getDataLegalRepresentativeDTO().getEmail());
               affiliateMercantile.setIdDepartment(interviewWebDTO.getDataLegalRepresentativeDTO().getIdDepartment());
               affiliateMercantile.setIdCity(interviewWebDTO.getDataLegalRepresentativeDTO().getIdCity());
               affiliateMercantile.setAddress(interviewWebDTO.getDataLegalRepresentativeDTO().getAddress());
               affiliateMercantile.setEps(interviewWebDTO.getDataLegalRepresentativeDTO().getEps());
               affiliateMercantile.setAfp(interviewWebDTO.getDataLegalRepresentativeDTO().getAfp());
               affiliateMercantile.setActivityEconomicPrimary(interviewWebDTO.getDataLegalRepresentativeDTO().getActivityEconomicPrimary());
               affiliateMercantile.setActivityEconomicSecondaryOne(interviewWebDTO.getDataLegalRepresentativeDTO().getActivityEconomicSecondaryOne());
               affiliateMercantile.setActivityEconomicSecondaryTwo(interviewWebDTO.getDataLegalRepresentativeDTO().getActivityEconomicSecondaryTwo());
               affiliateMercantile.setActivityEconomicSecondaryThree(interviewWebDTO.getDataLegalRepresentativeDTO().getActivityEconomicSecondaryThree());
               affiliateMercantile.setActivityEconomicSecondaryFour(interviewWebDTO.getDataLegalRepresentativeDTO().getActivityEconomicSecondaryFour());
               affiliateMercantile.setAddressLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getAddress());
               affiliateMercantile.setIdDepartmentLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdDepartment());
               affiliateMercantile.setIdCityLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdCity());
               affiliateMercantile.setIdMainStreetLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdMainStreet());
               affiliateMercantile.setIdNumberMainStreetLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdNumberMainStreet());
               affiliateMercantile.setIdLetter1MainStreetLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdLetter1MainStreet());
               affiliateMercantile.setIsBisLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIsBis());
               affiliateMercantile.setIdLetter2MainStreetLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdLetter2MainStreet());
               affiliateMercantile.setIdCardinalPointMainStreetLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdCardinalPointMainStreet());
               affiliateMercantile.setIdNum1SecondStreetLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdNum1SecondStreet());
               affiliateMercantile.setIdLetterSecondStreetLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdLetterSecondStreet());
               affiliateMercantile.setIdNum2SecondStreetLegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdNum2SecondStreet());
               affiliateMercantile.setIdCardinalPoint2LegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdCardinalPoint2());
               affiliateMercantile.setIdHorizontalProperty1LegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdHorizontalProperty1());
               affiliateMercantile.setIdNumHorizontalProperty1LegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdNumHorizontalProperty1());
               affiliateMercantile.setIdHorizontalProperty2LegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdHorizontalProperty2());
               affiliateMercantile.setIdNumHorizontalProperty2LegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdNumHorizontalProperty2());
               affiliateMercantile.setIdHorizontalProperty3LegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdHorizontalProperty3());
               affiliateMercantile.setIdNumHorizontalProperty3LegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdNumHorizontalProperty3());
               affiliateMercantile.setIdHorizontalProperty4LegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdHorizontalProperty4());
               affiliateMercantile.setIdNumHorizontalProperty4LegalRepresentative(interviewWebDTO.getDataLegalRepresentativeDTO().getAddressDTO().getIdNumHorizontalProperty4());

           }

           affiliateMercantileRepository.save(affiliateMercantile);
           return interviewWebDTO;

       }catch(Exception e){
           throw new AffiliationError(e.getMessage());
       }

    }

    private DataBasicCompanyDTO consultWSConfecamaras(String numberDocument, String dv){

        DataBasicCompanyDTO dataBasicCompanyDTO = new DataBasicCompanyDTO();
        String url = properties.getUrlTransversal()
                .concat("ws_confecamaras?nit=")
                .concat(numberDocument)
                .concat("&dv=")
                .concat(dv);

        try {

            List<RecordResponseDTO> listRecordResponseDTO = this.webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToFlux(RecordResponseDTO.class)
                    .onErrorResume(Throwable.class, GenericWebClient::handleErrors)
                    .collectList()
                    .block();

            if(listRecordResponseDTO != null && !listRecordResponseDTO.isEmpty()){

                dataBasicCompanyDTO = fillInDataBasicCompany(listRecordResponseDTO.get(0));
                //valida si se encuentra el consecutivo descentralizado
                dataBasicCompanyDTO.setConsecutiveDecentralized("0");


                return dataBasicCompanyDTO;
            }

            throw new AffiliationError("No coincide la información del representante legal, actualiza tu Certificado de representación legal");

        }catch (AffiliationError a){
            throw  a;
        }catch (Exception e){
            //13 Indisponibilidad del ws
            throw new AffiliationError("En este momento no es posible atender tu solicitud. Puedes intentar más tarde o comunicarte a nuestros canales de atención para, recibir ayuda de uno de nuestros profesionales");

        }

    }

    private DataBasicCompanyDTO fillInDataBasicCompany(RecordResponseDTO recordResponseDTO){

        DataBasicCompanyDTO dataBasicCompanyDTO = new DataBasicCompanyDTO();
        AddressDTO addressDTO = new AddressDTO();

        recordResponseDTO.getRecords().forEach( companyRecordDto -> {

            Long numberEmployers =  companyRecordDto.getEstablishments().stream().mapToLong(establishment ->
                    Long.parseLong((establishment.getEmployees().isEmpty() ? "0" :establishment.getEmployees()))).sum();

            addressDTO.setAddress(companyRecordDto.getCommercialAddress());

            dataBasicCompanyDTO.setTypeDocumentIdentification(companyRecordDto.getIdentificationType());
            dataBasicCompanyDTO.setNumberIdentification(companyRecordDto.getIdentificationNumber());
            dataBasicCompanyDTO.setDigitVerificationDV(Long.parseLong(companyRecordDto.getVerificationDigit()));
            dataBasicCompanyDTO.setBusinessName(companyRecordDto.getCompanyName());
            dataBasicCompanyDTO.setDepartment(companyRecordDto.getCommercialDepartment());
            dataBasicCompanyDTO.setCityMunicipality(companyRecordDto.getCommercialMunicipality());
            dataBasicCompanyDTO.setPhoneOne(companyRecordDto.getCommercialPhone1());
            dataBasicCompanyDTO.setEmail(companyRecordDto.getCommercialEmail());
            dataBasicCompanyDTO.setNumberWorkers(numberEmployers);
            dataBasicCompanyDTO.setAddressDTO(addressDTO);



            if(companyRecordDto.getBonds() == null || companyRecordDto.getBonds().isEmpty()){
                throw new AffiliationError("No coincide la información del representante legal, actualiza tu Certificado de representación legal");
            }

            String numberPersonResponsible = companyRecordDto.getBonds().stream()
                    .filter(b -> b.getLinkType().contains("Principal"))
                    .map(BondDTO::getIdentificationNumber)
                    .findFirst()
                    .orElse(null);


            if(numberPersonResponsible == null)
                numberPersonResponsible = companyRecordDto.getBonds().get(0).getIdentificationNumber();


            dataBasicCompanyDTO.setNumberDocumentPersonResponsible(numberPersonResponsible);
            dataBasicCompanyDTO.setTypeDocumentPersonResponsible(
                    (companyRecordDto.getBonds().get(0).getIdentificationClass().toLowerCase().contains("cedula de ciudadania") ?
                            "CC" :
                            companyRecordDto.getBonds().get(0).getIdentificationClass())
            );

        });




        return dataBasicCompanyDTO;
    }

    private AffiliateMercantile getAffiliationMercantileById(Long id){
        return affiliateMercantileRepository.findById(id)
                .orElseThrow(() -> new AffiliationError("Afiliacion no encontrada"));
    }

    private String saveDocument(MultipartFile document, String idFolderAlfresco){

        String idDocument = null;

        try {

            if(document.isEmpty()){
                throw new AffiliationError("Error al cargar el documento, esta vacio!!");
            }

            String nameDocument = Objects.requireNonNull(document.getName()).substring(Objects.requireNonNull(document.getOriginalFilename()).lastIndexOf(".") + 1);

            if(!List.of("jpg", "pdf", "png").contains(nameDocument.toLowerCase()))
                throw new AffiliationError("Error al subir el documento. El formato del archivo no es válido. Por favor, adjunta el archivo en el formato correcto: JPG, PDF, PNG.");

            if((document.getSize() / 1048576) > 6 )
                throw new AffiliationError("Error al subir el documento. Verifica que el tamaño del archivo no supere los 6MB.");


            AlfrescoUploadRequest request = new AlfrescoUploadRequest(idFolderAlfresco, document.getOriginalFilename(), document);
            idDocument =  alfrescoService.uploadFileAlfresco(request).getData().getEntry().getId();

            if(idDocument == null)
                throw new ErrorFindDocumentsAlfresco("Error guardando el documento en alfresco");

            return idDocument;

        }catch (IOException ex){
            throw new AffiliationError("Error guardando el documento de la afiliacion");
        }

    }

    private String createFolderAlfresco(String numberIdentification){

        List<Entries> entriesByUser = new ArrayList<>();
        String idFolder = null;

        try {

            List<Entries> entriesList = new ArrayList<>();
            Optional<ConsultFiles> optionalFiles = alfrescoService.getIdDocumentsFolder(properties.getFolderIdMercantile());

            if(optionalFiles.isPresent())
                entriesList = optionalFiles.get().getList().getEntries();

            if(!entriesList.isEmpty())
                entriesByUser = entriesList.stream().filter(entry -> entry.getEntry().getName().equals(numberIdentification)).toList();

            Optional<Entries> optionalEntries = entriesByUser.stream().findFirst();

            if(optionalEntries.isPresent()){
                Entry entry = optionalEntries.get().getEntry();
                idFolder = entry.getId();
            }else{
                idFolder = alfrescoService.createFolder(properties.getFolderIdMercantile(), numberIdentification).getData().getEntry().getId();

            }

            return idFolder;

        }catch (Exception e){
            throw new AffiliationError(e.getMessage());
        }
    }

    private AffiliateMercantile getAffiliateMercantileByFieldNumber(String fieldNumber){

        Specification<AffiliateMercantile> spc = AffiliateMercantileSpecification.findByFieldNumber(fieldNumber);
        return affiliateMercantileRepository.findOne(spc)
                .orElseThrow( () -> new UserNotFoundInDataBase(Constant.AFFILIATE_NOT_FOUND));
    }

    private List<DataDocumentAffiliate> findDocumentsRejects(Long id){

        Specification<DataDocumentAffiliate> specAffiliation = DataDocumentSpecifications.hasFindDocumentReject(id);
        return dataDocumentRepository.findAll(specAffiliation);
    }

    private UserMain findUserMain(Long id){

        return iUserPreRegisterRepository.findById(id).orElseThrow( () -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND));
    }

    private boolean findDocumentsRequired(List<DocumentRequestDTO> files, List<Long> ids){

        List<Long> idsFiles = files.stream().map(DocumentRequestDTO::getIdDocument).toList();
        return ids.stream().anyMatch(id -> !idsFiles.contains(id));
    }

    private MultipartFile castBase64ToMultipartfile(String base64String, String name){
        return new Base64ToMultipartFile(base64String,name);
    }

    private static @NotNull Affiliate getAffiliate(AffiliateMercantile affiliateMercantile) {
        Affiliate affiliate =  new Affiliate();
        affiliate.setCompany(affiliateMercantile.getBusinessName());
        affiliate.setNitCompany(affiliateMercantile.getNumberIdentification());
        affiliate.setFiledNumber(affiliateMercantile.getFiledNumber());
        affiliate.setDocumentNumber(affiliateMercantile.getNumberDocumentPersonResponsible());
        affiliate.setDocumentType(affiliateMercantile.getTypeDocumentPersonResponsible());
        affiliate.setAffiliationType(affiliateMercantile.getTypeAffiliation());
        affiliate.setAffiliationSubType(affiliateMercantile.getSubTypeAffiliation());
        affiliate.setAffiliationCancelled(affiliateMercantile.getAffiliationCancelled());
        affiliate.setStatusDocument(affiliateMercantile.getStatusDocument());
        affiliate.setAffiliationStatus(affiliateMercantile.getAffiliationStatus());
        return affiliate;
    }

    private void deleteDocumentsOlds(Long idAffiliate){

        List<DataDocumentAffiliate> oldDocumentsList = dataDocumentRepository.findByIdAffiliate(idAffiliate);
        oldDocumentsList.forEach(dataDocumentRepository::delete);

    }

    private Affiliate findByFieldAffiliate(String field){
        Specification<Affiliate> spec = AffiliateSpecification.findByField(field);
        return iAffiliateRepository.findOne(spec).orElseThrow(() -> new AffiliationError(Constant.AFFILIATE_NOT_FOUND));
    }

    private void deleteTimer(String numberDocument, String typeDocument, char type){
        Specification<AffiliationCancellationTimer> spec = AffiliationCancellationTimerSpecifications.findByIdAffiliation(numberDocument, typeDocument, type);
        List<AffiliationCancellationTimer> listTimer = timerRepository.findAll(spec);
        listTimer.forEach(timerRepository::delete);
    }

}

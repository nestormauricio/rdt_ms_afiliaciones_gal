package com.gal.afiliaciones.application.service.affiliate.affiliationemployeractivitiesmercantile.impl;

import com.gal.afiliaciones.application.service.IUserRegisterService;
import com.gal.afiliaciones.application.service.affiliate.affiliationemployeractivitiesmercantile.AffiliationEmployerActivitiesMercantileService;
import com.gal.afiliaciones.application.service.alfresco.AlfrescoService;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.alfresco.ErrorFindDocumentsAlfresco;
import com.gal.afiliaciones.config.util.CollectProperties;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IDataDocumentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.AffiliateMercantileDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataBasicCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataContactCompanyDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliationemployerdomesticserviceindependent.DocumentsDTO;
import com.gal.afiliaciones.infrastructure.dto.alfresco.AlfrescoUploadRequest;
import com.gal.afiliaciones.infrastructure.dto.alfresco.ConsultFiles;
import com.gal.afiliaciones.infrastructure.dto.alfresco.Entries;
import com.gal.afiliaciones.infrastructure.dto.wsconfecamaras.CompanyRecordDTO;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationemployeractivitiesmercantile.DataLegalRepresentativeDTO;
import com.gal.afiliaciones.infrastructure.dto.wsconfecamaras.RecordResponseDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
@AllArgsConstructor
public class AffiliationEmployerActivitiesMercantileServiceImpl implements AffiliationEmployerActivitiesMercantileService {

    private final IUserRegisterService iUserRegisterService;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final WebClient webClient;
    private final AffiliateMercantileRepository affiliateMercantileRepository;
    private final AlfrescoService alfrescoService;
    private final IDataDocumentRepository dataDocumentRepository;
    private final FiledService filedService;
    private final AffiliateRepository iAffiliateRepository;
    private final IAffiliationEmployerDomesticServiceIndependentRepository repositoryAffiliation;
    private final CollectProperties properties;




    @Override
    public DataBasicCompanyDTO validationsStepOne(@NotNull String numberDocument, String typeDocument, String dv) {


        DataBasicCompanyDTO dataBasicCompanyDTO = new DataBasicCompanyDTO();
        DataContactCompanyDTO dataContactCompanyDTO = new DataContactCompanyDTO();

        if(typeDocument.equals(Constant.TI)){
            throw new AffiliationError("De acuerdo con la resolución 2389 del año 2019, no se permite la afiliación de empleadores con tipo de documento Tarjeta de identidad");
        }

        if(!typeDocument.equals(Constant.NIT)){
            throw new AffiliationError("Solo se permiten tipos de documento NIT");
        }

        if( dv == null|| dv.isEmpty()){
            throw new AffiliationError("El digito de verificacion no puede ser nulo o vacio!");
        }

        if (!dv.equals(String.valueOf(iUserRegisterService.calculateModulo11DV(numberDocument)))) {
            throw new AffiliationError("El Dígito de verificación no corresponde o no aplica para el tipo de documento seleccionado. Verifica, el tipo y número de documento del empleador, intenta nuevamente, tienes 2 intentos más");
        }

        if(iUserRegisterService.isEmployerPersonJuridica(Long.parseLong(numberDocument))){
            dataBasicCompanyDTO.setTypePerson("J");
        } else if (iUserRegisterService.isEmployerPersonNatural(Long.parseLong(numberDocument))) {
            dataBasicCompanyDTO.setTypePerson("N");
        }else{
            throw new AffiliationError("El documento no corresponde a ningun tipo de persona");
        }

        //consulta al ws de confecamaras
        dataBasicCompanyDTO = consultWSConfecamaras(numberDocument, dv);


        //Consulta el ws SAT
//        consultWsSat(numberDocument, typeDocument);

        dataBasicCompanyDTO.setDataContactCompanyDTO(dataContactCompanyDTO);

        return dataBasicCompanyDTO;
    }

    @Override
    public AffiliateMercantile stepOne(DataBasicCompanyDTO dataBasicCompanyDTO) {

        AffiliateMercantile affiliateMercantile = new AffiliateMercantile();

        try {

            DataContactCompanyDTO dataContactCompanyDTO = dataBasicCompanyDTO.getDataContactCompanyDTO();

            BeanUtils.copyProperties(dataBasicCompanyDTO, affiliateMercantile);

            BeanUtils.copyProperties(dataContactCompanyDTO, affiliateMercantile);
            affiliateMercantile = affiliateMercantileRepository.save(affiliateMercantile);

            return affiliateMercantile;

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
           affiliateMercantile.setIdUserPreRegister(dataLegalRepresentativeDTO.getIdDepartment());
           affiliateMercantile.setActivityEconomicPrimary(dataLegalRepresentativeDTO.getActivityEconomicPrimary());
           affiliateMercantile.setActivityEconomicSecondaryOne(dataLegalRepresentativeDTO.getActivityEconomicSecondaryOne());
           affiliateMercantile.setActivityEconomicSecondaryTwo(dataLegalRepresentativeDTO.getActivityEconomicSecondaryTwo());
           affiliateMercantile.setActivityEconomicSecondaryThree(dataLegalRepresentativeDTO.getActivityEconomicSecondaryThree());
           affiliateMercantile.setActivityEconomicSecondaryFour(dataLegalRepresentativeDTO.getActivityEconomicSecondaryFour());

           BeanUtils.copyProperties(dataLegalRepresentativeDTO.getAddressDTO(), userMain);

           iUserPreRegisterRepository.save(userMain);

           return affiliateMercantileRepository.save(affiliateMercantile);

       }catch (Exception e){
           throw new AffiliationError(e.getMessage());
       }
    }

    @Override
    public AffiliateMercantileDTO stepThree(Long idAffiliate, List<MultipartFile> files) {

        DataDocumentAffiliate dataDocumentAffiliate = new DataDocumentAffiliate();
        AffiliateMercantile affiliateMercantile = getAffiliationMercantileById(idAffiliate);
        AffiliateMercantileDTO affiliateMercantileDTO = new AffiliateMercantileDTO();
        String identificationDocumentNumber = affiliateMercantile.getNumberIdentification();
        List<DocumentsDTO> listDataDocumentAffiliate = new ArrayList<>();


        try {

            files.forEach(document -> {

                DocumentsDTO documentsDTO = new DocumentsDTO();
                DataDocumentAffiliate dataDocument = new DataDocumentAffiliate();

                if(document == null || document.isEmpty()){
                    throw new AffiliationError("Error al cargar el documento, esta vacio!!");
                }

                String nameDocument = Objects.requireNonNull(document.getOriginalFilename()).substring(document.getOriginalFilename().lastIndexOf(".") + 1);

                if((document.getSize() / 1048576) > 6 )
                    throw new AffiliationError("Error al subir el documento. Verifica que el tamaño del archivo no supere los 6MB.");

                if(!List.of("jpg", "pdf", "png").contains(nameDocument.toLowerCase()))
                    throw new AffiliationError("Error al subir el documento. El formato del archivo no es válido. Por favor, adjunta el archivo en el formato correcto: JPG, PDF, PNG.");


                String idFolderByEmployer = saveDocument(identificationDocumentNumber, document);

                dataDocumentAffiliate.setIdAffiliate(affiliateMercantile.getId());
                dataDocumentAffiliate.setRevised(false);
                dataDocumentAffiliate.setState(false);
                dataDocumentAffiliate.setDateUpload(LocalDateTime.now());
                dataDocumentAffiliate.setIdAlfresco(idFolderByEmployer);
                dataDocumentAffiliate.setName(document.getOriginalFilename());
                dataDocument = dataDocumentRepository.save(dataDocumentAffiliate);

                documentsDTO.setId(dataDocument.getId());
                documentsDTO.setIdDocument(dataDocumentAffiliate.getIdAlfresco());
                documentsDTO.setReject(dataDocumentAffiliate.getState());
                documentsDTO.setRevised(dataDocumentAffiliate.getRevised());
                documentsDTO.setName(dataDocumentAffiliate.getName());
                documentsDTO.setDateTime(String.valueOf(dataDocumentAffiliate.getDateUpload()));

                listDataDocumentAffiliate.add(documentsDTO);
            });

            String filedNumber = filedService.getNextFiledNumberAffiliation();
            affiliateMercantile.setFiledNumber(filedNumber);
            affiliateMercantileRepository.save(affiliateMercantile);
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

                //valida si se encuentra el consecutivo descentralizado
                        dataBasicCompanyDTO.setConsecutiveDecentralized("0");
                dataBasicCompanyDTO = fillInDataBasicCompany(listRecordResponseDTO.get(0).getRecords().get(0));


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

    private DataBasicCompanyDTO fillInDataBasicCompany(CompanyRecordDTO companyRecordDto){

        DataBasicCompanyDTO dataBasicCompanyDTO = new DataBasicCompanyDTO();

        dataBasicCompanyDTO.setTypeDocumentIdentification(companyRecordDto.getIdentificationType());
        dataBasicCompanyDTO.setNumberIdentification(companyRecordDto.getIdentificationNumber());
        dataBasicCompanyDTO.setDigitVerificationDV(Long.parseLong(companyRecordDto.getVerificationDigit()));
        dataBasicCompanyDTO.setBusinessName(companyRecordDto.getCompanyName());
        dataBasicCompanyDTO.setDepartment(companyRecordDto.getCommercialDepartment());
        dataBasicCompanyDTO.setCityMunicipality(companyRecordDto.getCommercialMunicipality());
        dataBasicCompanyDTO.setAddress(companyRecordDto.getCommercialAddress());
        dataBasicCompanyDTO.setPhoneOne(companyRecordDto.getCommercialPhone1());
        dataBasicCompanyDTO.setEmail(companyRecordDto.getCommercialEmail());

        return dataBasicCompanyDTO;
    }

    private AffiliateMercantile getAffiliationMercantileById(Long id){
        return affiliateMercantileRepository.findById(id)
                .orElseThrow(() -> new AffiliationError("Afiliacion no encontrada"));
    }

    private String saveDocument(String identificationDocumentNumber, MultipartFile document){

        List<Entries> entriesByUser = new ArrayList<>();
        String idFolderByEmployer = null;
        String idDocument = null;

        try {

            List<Entries> entriesList = new ArrayList<>();
            Optional<ConsultFiles> filesOptional = alfrescoService.getIdDocumentsFolder(properties.getAffiliationFolderId());

            if(filesOptional.isPresent())
                entriesList = filesOptional.get().getList().getEntries();

            if(!entriesList.isEmpty())
                entriesByUser = entriesList.stream().filter(entry -> entry.getEntry().getName().equals(identificationDocumentNumber)).toList();

            idFolderByEmployer = (entriesByUser.isEmpty())
                    ? alfrescoService.createFolder(properties.getAffiliationFolderId(), identificationDocumentNumber).getData().getEntry().getId()
                    : entriesByUser.stream().findFirst().get().getEntry().getId();

            AlfrescoUploadRequest request = new AlfrescoUploadRequest(idFolderByEmployer, document.getOriginalFilename(), document);
            idDocument =  alfrescoService.uploadFileAlfresco(request).getData().getEntry().getId();

            if(idDocument == null)
                throw new ErrorFindDocumentsAlfresco("Error guardando el documento en alfresco");

            return idDocument;

        }catch (IOException ex){
            throw new AffiliationError("Error guardando el documento de la afiliacion");
        }

    }


}

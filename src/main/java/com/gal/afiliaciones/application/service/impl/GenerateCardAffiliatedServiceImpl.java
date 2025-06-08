package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.application.service.GenerateCardAffiliatedService;
import com.gal.afiliaciones.application.service.OtpService;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.card.ErrorGeneratedCard;
import com.gal.afiliaciones.config.ex.certificate.AffiliateNotFoundException;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorFindCard;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorNumberAttemptsExceeded;
import com.gal.afiliaciones.config.ex.validationpreregister.ErrorValidateCode;
import com.gal.afiliaciones.config.ex.validationpreregister.LoginAttemptsError;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.ArlInformation;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.Card;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.ICardRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.arl.ArlInformationDao;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.card.ResponseGrillaCardsDTO;
import com.gal.afiliaciones.infrastructure.dto.card.UserCardDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.CertificateReportRequestDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.DataCertificateDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.UserNotAffiliatedDTO;
import com.gal.afiliaciones.infrastructure.dto.certificate.ValidCodeCertificateDTO;
import com.gal.afiliaciones.infrastructure.dto.otp.OTPRequestDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class GenerateCardAffiliatedServiceImpl implements GenerateCardAffiliatedService {

    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final Map<String, UserNotAffiliatedDTO> usersNotAffiliationCache = new ConcurrentHashMap<>();
    private final OtpService otpService;
    private final AffiliateRepository affiliateRepository;
    private final ICardRepository iCardRepository;
    private final GenericWebClient genericWebClient;
    private final ArlInformationDao arlInformationDao;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationRepository;
    private final AffiliationDependentRepository dependentRepository;

    private static final String NO_REGISTRY = "No registra";
    private static final String EMPLOYER_TEXT = "empleador";
    private static final String ACTIVE_TEXT = "Activa";
    private static final String NAME_SCREEN_OTP = "Certificado";

    @Override
    public ResponseEntity<ValidCodeCertificateDTO> consultUserCard(String documentNumber, String documentType) {
        ValidCodeCertificateDTO consultUserDTO = new ValidCodeCertificateDTO(documentType,documentNumber,null, null, null);
        DataCertificateDTO dataCertificateDTO = new DataCertificateDTO();
        Optional<UserMain> optionalUser = findUser(consultUserDTO);
        if(optionalUser.isEmpty()){

            UserNotAffiliatedDTO userNotAffiliation = usersNotAffiliationCache.get(documentNumber);

            if (userNotAffiliation == null){
                userNotAffiliation = new UserNotAffiliatedDTO(LocalTime.now(),documentType,0);
            }

            if(!calculateTime(userNotAffiliation.getDateConsult())){
                userNotAffiliation.setNumberAttemps(0);
            }

            int numberAttemps = userNotAffiliation.getNumberAttemps();

            if(numberAttemps >= 2 && calculateTime(userNotAffiliation.getDateConsult()))
                throw new ErrorNumberAttemptsExceeded(Constant.NUMBER_MAX_ATTEMPTS_FOR_DAY);


            numberAttemps += 1;
            userNotAffiliation.setNumberAttemps(numberAttemps);
            userNotAffiliation.setDateConsult(LocalTime.now());
            usersNotAffiliationCache.put(documentNumber,userNotAffiliation);
            throw new UserNotFoundInDataBase(Constant.USER_NOT_AFFILIATE_CARD.replace("documento", documentNumber));
        }

        UserMain user = optionalUser.get();

        if(user.getIdentificationType().equals("NI")){
            throw new ErrorGeneratedCard(Constant.USER_NOT_AFFILIATE_ACTIVE);
        }

        if(user.getStatusPreRegister() == null || user.getStatusActive() == null || Boolean.TRUE.equals(!user.getStatusPreRegister()) || Boolean.TRUE.equals(!user.getStatusActive())){
            throw new AffiliationError(Constant.USER_NOT_AFFILIATE_ACTIVE);
        }

        Specification<Affiliate> specAffiliation = UserSpecifications.findAffiliateByIdentification(user.getIdentification(), user.getIdentificationType());
        List<Affiliate> listCertificate = affiliateRepository.findAll(specAffiliation)
                .stream()
                .filter(affiliate -> affiliate.getAffiliationStatus().equals(Constant.AFFILIATION_STATUS_ACTIVE))
                .toList();

        if(listCertificate.isEmpty())
            throw new AffiliationError(Constant.USER_NOT_AFFILIATE_ACTIVE);

        listCertificate = listCertificate
                .stream()
                .filter(affiliate -> affiliate.getAffiliationType().contains(Constant.NAME_CONTRIBUTOR_TYPE_EMPLOYER))
                .toList();

        if(!listCertificate.isEmpty())
            throw new AffiliationError(Constant.ERROR_AFFILIATE_EMPLOYER);

        dataCertificateDTO.setEmail(user.getEmail());
        dataCertificateDTO.setNumberPhone(user.getPhoneNumber());
        consultUserDTO.setDetails(dataCertificateDTO);
        String name = user.getFirstName().concat(" ").concat(user.getSurname());
        consultUserDTO.setName(name);
        return ResponseEntity.ok().body(consultUserDTO);
    }

    @Override
    public ResponseEntity<List<ResponseGrillaCardsDTO>> createCardUser(ValidCodeCertificateDTO consultUserDTO){

        String code = consultUserDTO.getCode();
        OTPRequestDTO requestDTO = new OTPRequestDTO(consultUserDTO.getIdentification(), code, null, null,NAME_SCREEN_OTP, null,null);

        validateOtp(requestDTO);

        UserMain user = validateUser(consultUserDTO);

        Specification<Affiliate> specAffiliation = UserSpecifications.findAffiliateByIdentification(user.getIdentification(), user.getIdentificationType());
        List<Affiliate> listCertificate = affiliateRepository.findAll(specAffiliation);

        listCertificate.forEach(certificate -> {
            String dateDisaffiliate = "";
            if(certificate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_INDEPENDENT)) {
                Affiliation affiliation = affiliationRepository.findByFiledNumber(certificate.getFiledNumber())
                        .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
                dateDisaffiliate = affiliation.getContractEndDate()!=null ? affiliation.getContractEndDate().toString() : NO_REGISTRY;
            }else if(certificate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_DEPENDENT)){
                AffiliationDependent affiliation = dependentRepository.findByFiledNumber(certificate.getFiledNumber())
                        .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
                dateDisaffiliate = affiliation.getEndDate()!=null ? affiliation.getEndDate().toString() : NO_REGISTRY;
            }

            UserCardDTO userCardDTO = getUserCardDTO(user, certificate);
            Specification<Card> specCard = UserSpecifications.findCard(userCardDTO);
            Optional<Card> optionalCard = iCardRepository.findOne(specCard);

            if(optionalCard.isEmpty()){
                Card card = new Card();
                BeanUtils.copyProperties(userCardDTO, card);
                card.setEndContractDate(dateDisaffiliate);

                if(!card.getTypeAffiliation().toLowerCase().contains(EMPLOYER_TEXT) &&
                    card.getAffiliationStatus().equals(ACTIVE_TEXT)){
                    card.setDocumentTypeEmployer(findDocumentTypeEmployer(userCardDTO.getNitCompany()));
                    iCardRepository.save(card);
                }

            }
        });

        Specification<Card> specFindByUser = UserSpecifications.findCardByidentification(user.getIdentification(), user.getIdentificationType());
        List<Card> cards = iCardRepository.findAll(specFindByUser);

        return ResponseEntity.ok().body(convertCardToResponseGrillaCardsDTO(cards));
    }

    private UserMain validateUser(ValidCodeCertificateDTO consultUserDTO){
        UserMain user = findUser(consultUserDTO).orElseThrow(() -> new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));

        if(user.getIdentificationType().equals("NI")){
            throw new ErrorGeneratedCard(Constant.ERROR_GENERATED_CARD);
        }

        if(user.getStatusPreRegister() == null || user.getStatusActive() == null || Boolean.TRUE.equals(!user.getStatusPreRegister()) || Boolean.TRUE.equals(!user.getStatusActive())){
            throw new AffiliationError(Constant.USER_NOT_AFFILIATED);
        }

        return user;
    }

    private void validateOtp(OTPRequestDTO requestDTO){
        try {
            otpService.validarOtp(requestDTO);
        } catch (LoginAttemptsError e) {
            throw new ErrorValidateCode(e.getError().getMessage());
        }
    }

    private List<ResponseGrillaCardsDTO> convertCardToResponseGrillaCardsDTO(List<Card> cards){
        List<ResponseGrillaCardsDTO> responseGrillaCardsDTOList = new ArrayList<>();
        cards.forEach(card -> {

            String dateEndContract = (card.getEndContractDate() == null ? NO_REGISTRY : card.getEndContractDate());

            responseGrillaCardsDTOList.add(
                    new ResponseGrillaCardsDTO(
                            card.getId(),
                            card.getCompany(),
                            card.getDateAffiliation(),
                            dateEndContract,
                            card.getAffiliationStatus()));
        });

        return responseGrillaCardsDTOList.stream().sorted(Comparator.comparing(
                ResponseGrillaCardsDTO::getDateAffiliate).reversed()).toList();
    }

    @Override
    public ResponseEntity<Map<String, String>> consultCard(String id) {

        Specification<Card> spec = UserSpecifications.findCardById(id);
        Card card = iCardRepository.findOne(spec).orElseThrow(() -> new ErrorFindCard(Constant.ERROR_FIND_CARD));
        return ResponseEntity.ok().body(Map.of("card", generateCardPDF(card)));
    }

    private String generateCardPDF(Card card){

        CertificateReportRequestDTO reportRequestDTO = new CertificateReportRequestDTO();

        Map<String, Object> request = new HashMap<>();

        LocalDate date = LocalDate.parse(String.valueOf(card.getDateAffiliation()), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy");
        String dateFormat = date.format(formatter);

        request.put("nameUser", card.getFullNameWorked());
        request.put("documentTypeEmployer", card.getDocumentTypeEmployer());
        request.put("nit", card.getNitCompany());
        request.put("nameARL", card.getNameARL());
        request.put("identification", card.getTypeDocumentWorker().concat(" ").concat(card.getNumberDocumentWorker()));
        request.put("companyName", card.getCompany());
        request.put("membershipDate", dateFormat);
        request.put("contractType", card.getTypeAffiliation());
        request.put("phoneARL", card.getPhoneArl());
        request.put("emailARL", card.getEmailARL());
        request.put("addressARL", card.getAddressARL());
        request.put("webpageARL", card.getPageWebARL());

        reportRequestDTO.setReportName("carnet a pdf");
        reportRequestDTO.setParameters(request);

         return genericWebClient.generateReportCertificate(reportRequestDTO);
    }

    private  @NotNull UserCardDTO getUserCardDTO(UserMain user, Affiliate affiliate) {


        UserCardDTO userCardDTO = new UserCardDTO();
        userCardDTO.setFullNameWorked(user.getFirstName()
                .concat(user.getSecondName() != null ? " ".concat(user.getSecondName()) : "")
                .concat(" ")
                .concat(user.getSurname())
                .concat(user.getSecondSurname() != null ? " ".concat(user.getSecondSurname()) : ""));

        ArlInformation arlInformation =  getArlInformation();
        userCardDTO.setNumberDocumentWorker(user.getIdentification());
        userCardDTO.setTypeDocumentWorker(user.getIdentificationType());
        userCardDTO.setDateAffiliation(affiliate.getAffiliationDate() != null ? affiliate.getAffiliationDate().toLocalDate() : null);
        userCardDTO.setTypeAffiliation(affiliate.getAffiliationType());
        userCardDTO.setNameARL(arlInformation.getName());
        userCardDTO.setEmailARL(arlInformation.getEmail());
        userCardDTO.setAddressARL(arlInformation.getAddress());
        userCardDTO.setPageWebARL(arlInformation.getWebsite());
        userCardDTO.setCompany(affiliate.getCompany());
        userCardDTO.setNitCompany(affiliate.getNitCompany());
        userCardDTO.setAffiliationStatus(affiliate.getAffiliationStatus());
        if(affiliate.getRetirementDate() == null){
            userCardDTO.setEndContractDate(NO_REGISTRY);
        }else {
        userCardDTO.setEndContractDate(affiliate.getRetirementDate().toString());
        }
        userCardDTO.setAffiliationStatus(affiliate.getAffiliationStatus());
        userCardDTO.setPhoneArl(arlInformation.getPhoneNumber());
        return userCardDTO;
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void executeTask(){
        usersNotAffiliationCache.values().removeIf(value -> !calculateTime(value.getDateConsult()));
    }

    private Optional<UserMain> findUser(ValidCodeCertificateDTO validCodeCertificateDTO){

        Specification<UserMain> spec = UserSpecifications.hasDocumentTypeAndNumber(validCodeCertificateDTO.getIdentificationType(), validCodeCertificateDTO.getIdentification());
        return iUserPreRegisterRepository.findOne(spec);
    }

    private boolean calculateTime(LocalTime dateLastAttempt){
        return Duration.between(dateLastAttempt, LocalTime.now()).toHours() <= 12;
    }

    @Override
    public ResponseEntity<Object> createCardWithoutOtp(String filedNumber){
        Affiliate affiliate = affiliateRepository.findByFiledNumber(filedNumber)
                .orElseThrow(() -> new AffiliateNotFoundException("Afiliacion no existe"));

        ValidCodeCertificateDTO consultUserDTO = new ValidCodeCertificateDTO();
        consultUserDTO.setIdentification(affiliate.getDocumentNumber());
        consultUserDTO.setIdentificationType(affiliate.getDocumentType());

        UserMain user = findUser(consultUserDTO).orElseThrow(() ->
                new UserNotFoundInDataBase(Constant.USER_NOT_FOUND_IN_DATA_BASE));

        if(user.getIdentificationType().equals("NI")){
            throw new ErrorGeneratedCard(Constant.ERROR_GENERATED_CARD);
        }

        if(user.getStatusPreRegister() == null || user.getStatusActive() == null || Boolean.TRUE.equals(!user.getStatusPreRegister()) || Boolean.TRUE.equals(!user.getStatusActive())){
            throw new AffiliationError(Constant.USER_NOT_AFFILIATED);
        }

        String dateDisaffiliate = "";
        if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_INDEPENDENT)) {
            Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
            dateDisaffiliate = affiliation.getContractEndDate()!=null ? affiliation.getContractEndDate().toString() : NO_REGISTRY;
        }else if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_DEPENDENT)){
            AffiliationDependent affiliation = dependentRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
            dateDisaffiliate = affiliation.getEndDate()!=null ? affiliation.getEndDate().toString() : NO_REGISTRY;
        }

        UserCardDTO userCardDTO = getUserCardDTO(user, affiliate);
        Specification<Card> specCard = UserSpecifications.findCard(userCardDTO);
        Optional<Card> optionalCard = iCardRepository.findOne(specCard);

        if(optionalCard.isEmpty()){
            Card card = new Card();
            BeanUtils.copyProperties(userCardDTO, card);
            card.setFiledNumber(filedNumber);
            card.setEndContractDate(dateDisaffiliate);

            if(!card.getTypeAffiliation().toLowerCase().contains(EMPLOYER_TEXT) &&
                    card.getAffiliationStatus().equals(ACTIVE_TEXT)){
                card.setDocumentTypeEmployer(findDocumentTypeEmployer(userCardDTO.getNitCompany()));
                iCardRepository.save(card);
            }

        }

        Specification<Card> specFindByUser = UserSpecifications.findCardByidentification(user.getIdentification(), user.getIdentificationType());
        List<Card> cards = iCardRepository.findAll(specFindByUser);
        List<ResponseGrillaCardsDTO> responseGrillaCardsDTOList = new ArrayList<>();
        cards.forEach(card -> {

            String dateEndContract = (card.getEndContractDate() == null ? NO_REGISTRY : card.getEndContractDate());

            responseGrillaCardsDTOList.add(
                    new ResponseGrillaCardsDTO(
                            card.getId(),
                            card.getCompany(),
                            card.getDateAffiliation(),
                            dateEndContract,
                            card.getAffiliationStatus()));
        });

        return ResponseEntity.ok().body(responseGrillaCardsDTOList);
    }

    private ArlInformation getArlInformation(){
        List<ArlInformation> allArlInformation = arlInformationDao.findAllArlInformation();
        return allArlInformation.get(0);
    }

    @Override
    public String consultCardByAffiliate(String filedNumber){
        Specification<Card> spec = UserSpecifications.findCardByFiledNumber(filedNumber);
        List<Card> cardList = iCardRepository.findAll(spec);
        if(!cardList.isEmpty()) {
            cardList.sort(Comparator.comparing(Card::getId).reversed());
            return generateCardPDF(cardList.get(0));
        }
        throw new ErrorFindCard(Constant.ERROR_FIND_CARD);
    }

    @Override
    public ResponseEntity<ResponseGrillaCardsDTO> createCardDependent(Affiliate affiliate, String firstName, String secondName,
                                                      String surname, String secondSurname){

        UserCardDTO userCardDTO = getUserCardDependent(affiliate, firstName, secondName, surname, secondSurname);
        Card card = new Card();
        BeanUtils.copyProperties(userCardDTO, card);
        card.setDocumentTypeEmployer(findDocumentTypeEmployer(affiliate.getNitCompany()));
        card.setFiledNumber(affiliate.getFiledNumber());
        Card newCard = iCardRepository.save(card);

        String dateEndContract = (newCard.getEndContractDate() == null ? NO_REGISTRY : newCard.getEndContractDate());

        ResponseGrillaCardsDTO response = new ResponseGrillaCardsDTO(
                newCard.getId(),
                newCard.getCompany(),
                newCard.getDateAffiliation(),
                dateEndContract,
                newCard.getAffiliationStatus());

        return ResponseEntity.ok().body(response);
    }

    private String findDocumentTypeEmployer(String documentNumberContrator){
        Specification<Affiliate> spc = AffiliateSpecification.findByNitEmployer(documentNumberContrator);
        Optional<Affiliate> affiliateEmployer = affiliateRepository.findOne(spc);
        if(affiliateEmployer.isPresent()){
            Affiliate affiliate = affiliateEmployer.get();
            String affiliationType = affiliate.getAffiliationType();
            if(affiliationType.equalsIgnoreCase(Constant.TYPE_AFFILLATE_EMPLOYER)){
                return Constant.NI;
            }else{
                Optional<Affiliation> affiliationOpt = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber());
                return affiliationOpt.isPresent() ? affiliationOpt.get().getIdentificationDocumentType() : "";
            }

        }
        return Constant.NI;
    }

    private  @NotNull UserCardDTO getUserCardDependent(Affiliate affiliate, String firstName, String secondName,
                                                       String surname, String secondSurname) {

        UserCardDTO userCardDTO = new UserCardDTO();
        userCardDTO.setFullNameWorked(firstName
                .concat(secondName != null ? " ".concat(secondName) : "")
                .concat(" ")
                .concat(surname)
                .concat(secondSurname != null ? " ".concat(secondSurname) : ""));

        ArlInformation arlInformation =  getArlInformation();
        userCardDTO.setNumberDocumentWorker(affiliate.getDocumentNumber());
        userCardDTO.setTypeDocumentWorker(affiliate.getDocumentType());
        userCardDTO.setDateAffiliation(affiliate.getAffiliationDate().toLocalDate());
        userCardDTO.setTypeAffiliation(affiliate.getAffiliationSubType());
        userCardDTO.setNameARL(arlInformation.getName());
        userCardDTO.setEmailARL(arlInformation.getEmail());
        userCardDTO.setAddressARL(arlInformation.getAddress());
        userCardDTO.setPageWebARL(arlInformation.getWebsite());
        userCardDTO.setCompany(affiliate.getCompany());
        userCardDTO.setNitCompany(affiliate.getNitCompany());
        userCardDTO.setAffiliationStatus(affiliate.getAffiliationStatus());
        if(affiliate.getRetirementDate() == null){
            userCardDTO.setEndContractDate(NO_REGISTRY);
        }else {
            userCardDTO.setEndContractDate(affiliate.getRetirementDate().toString());
        }
        userCardDTO.setAffiliationStatus(affiliate.getAffiliationStatus());
        userCardDTO.setPhoneArl(arlInformation.getPhoneNumber());
        return userCardDTO;
    }

}

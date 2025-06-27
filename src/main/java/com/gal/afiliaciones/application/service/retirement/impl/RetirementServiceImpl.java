package com.gal.afiliaciones.application.service.retirement.impl;

import com.gal.afiliaciones.application.service.affiliate.AffiliateService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.application.service.retirement.RetirementService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.config.ex.Error.Type;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationNotFoundError;
import com.gal.afiliaciones.config.ex.validationpreregister.AffiliateNotFound;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.config.ex.workerretirement.WorkerRetirementException;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.Retirement;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.retirement.RetirementRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import com.gal.afiliaciones.infrastructure.dto.workerretirement.DataWorkerRetirementDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RetirementServiceImpl implements RetirementService {

    private final AffiliateRepository affiliateRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final IUserPreRegisterRepository userMainRepository;
    private final RetirementRepository retirementRepository;
    private final FiledService filedService;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationRepository;
    private final SendEmails sendEmails;
    private final AffiliateMercantileRepository mercantileRepository;
    private final AffiliateService affiliateService;

    private static final String AFFILIATE_NOT_FOUND = "Afiliación no encontrada.";
    private static final String WORKER_RETIRED = "El trabajador ya se encuentra retirado.";
    private static final String WORKER_INACTIVE = "El trabajador se encuentra inactivo.";

    @Override
    public BodyResponseConfig<DataWorkerRetirementDTO> consultWorker(String documentType, String documentNumber, Long idUser, String subType){

        BodyResponseConfig<DataWorkerRetirementDTO> response = new BodyResponseConfig<>();
        Affiliate affiliate = validWorkedCompany(idUser, documentType, documentNumber, subType);

        if(affiliate.getNoveltyType().equals(Constant.NOVELTY_TYPE_RETIREMENT))
            throw new WorkerRetirementException(WORKER_RETIRED);

        if(affiliate.getAffiliationStatus().equals(Constant.AFFILIATION_STATUS_INACTIVE))
            throw new WorkerRetirementException(WORKER_INACTIVE);

        Optional<Retirement> workerRetirement = retirementRepository.findByIdAffiliate(affiliate.getIdAffiliate());
        if(workerRetirement.isPresent()) {
            String formatDate = "dd/MM/yyyy";
            String retirementDate = workerRetirement.get().getRetirementDate().format(DateTimeFormatter.ofPattern(formatDate));
            response.setMessage("El trabajador ya cuenta con una solicitud de retiro para ejecutarse el " + retirementDate + ".");
        }

        DataWorkerRetirementDTO dataWorkerRetirementDTO = new DataWorkerRetirementDTO();

        if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_DEPENDENT)){
            AffiliationDependent affiliationDependent = affiliationDependentRepository
                    .findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));

            BeanUtils.copyProperties(affiliationDependent, dataWorkerRetirementDTO);
        }else if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_INDEPENDENT)){
            Affiliation affiliationIndependent = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));
            BeanUtils.copyProperties(affiliationIndependent, dataWorkerRetirementDTO);
            dataWorkerRetirementDTO.setCoverageDate(affiliationIndependent.getContractStartDate());
        }

        dataWorkerRetirementDTO.setBondingType(affiliate.getAffiliationSubType() != null ?
                affiliate.getAffiliationSubType() : Constant.BONDING_TYPE_DEPENDENT);
        dataWorkerRetirementDTO.setAffiliationStatus(affiliate.getAffiliationStatus());
        dataWorkerRetirementDTO.setAffiliationDate(affiliate.getAffiliationDate().toLocalDate());
        dataWorkerRetirementDTO.setIdAffiliation(affiliate.getIdAffiliate());

        response.setData(dataWorkerRetirementDTO);
        return response;
    }

    private Affiliate validWorkedCompany(Long idUser, String documentType, String documentNumber, String subType){

        UserMain user = userMainRepository.findById(idUser)
                .orElseThrow( () -> new WorkerRetirementException("El representante no se encuentra registrado."));

        Specification<Affiliate> specAffiliate = AffiliateSpecification
                .findByEmployerByNumberDocumentAndSubType(user.getIdentification(), subType);
        Affiliate affiliateLegalRepresentative = affiliateRepository.findOne(specAffiliate)
                .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));

        Specification<Affiliate> spc = AffiliateSpecification
                .findByEmployerAndWorker(affiliateLegalRepresentative.getNitCompany(), documentType, documentNumber);
        List<Affiliate> affiliateWorkerList = affiliateRepository.findAll(spc);

        if(affiliateWorkerList.isEmpty()){
            throw new WorkerRetirementException(Constant.WORKER_UNCONNECTED);
        }

        affiliateWorkerList.sort(Comparator.comparing(Affiliate::getAffiliationDate).reversed());
        return affiliateWorkerList.get(0);

    }

    @Override
    @Transactional
    public String retirementWorker(DataWorkerRetirementDTO dto){
        Affiliate affiliate = affiliateRepository.findByIdAffiliate(dto.getIdAffiliation())
                .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));

        validateRetirementDate(affiliate, dto.getRetirementDate());

        boolean isRetirementToday = false;
        //Actualizar affiliate si la fehca de retiro es hoy
        if(dto.getRetirementDate().equals(LocalDate.now())) {
            affiliate.setAffiliationCancelled(Boolean.TRUE);
            affiliate.setAffiliationStatus(Constant.AFFILIATION_STATUS_INACTIVE);
            affiliate.setNoveltyType(Constant.NOVELTY_TYPE_RETIREMENT);
            isRetirementToday = true;
        }
        affiliate.setRetirementDate(dto.getRetirementDate());
        affiliateRepository.save(affiliate);

        //Generar radicado
        String filedNumber = filedService.getNextFiledNumberRetirementReason();

        //Registrar retiro
        Retirement workerRetirement = retirementRepository.findByIdAffiliate(affiliate.getIdAffiliate()).orElse(new Retirement());
        if(workerRetirement.getId() == null) {
            BeanUtils.copyProperties(dto, workerRetirement);
            workerRetirement.setCompleteName(findUserNameToRetired(affiliate.getFiledNumber()));
            workerRetirement.setAffiliationType(affiliate.getAffiliationType());
            workerRetirement.setAffiliationSubType(affiliate.getAffiliationSubType());
            workerRetirement.setFiledNumber(filedNumber);
            workerRetirement.setIdAffiliate(affiliate.getIdAffiliate());
        }else{
            workerRetirement.setRetirementDate(dto.getRetirementDate());
        }
        Retirement newRetirement = retirementRepository.save(workerRetirement);

        if(isRetirementToday)
            sendEmailRetirement(newRetirement, affiliate.getNitCompany());

        //Actualizar cantidad de trabajadores del empleador
        if(dto.getRetirementDate().equals(LocalDate.now())) {
            updateRealNumberWorkers(affiliate.getNitCompany());
        }

        return newRetirement.getFiledNumber();
    }

    private String findUserNameToRetired(String filedNumber){
        AffiliationDependent affiliation = affiliationDependentRepository.findByFiledNumber(filedNumber)
                .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));
        String completeName = affiliation.getFirstName().concat(" ");
        if(!affiliation.getSecondName().isEmpty())
            completeName = completeName.concat(affiliation.getSecondName()).concat(" ");
        completeName = completeName + affiliation.getSurname();
        if(!affiliation.getSecondSurname().isEmpty())
            completeName = completeName.concat(" ").concat(affiliation.getSecondSurname());

        return completeName;
    }

    private void sendEmailRetirement(Retirement workerRetirement, String nitEmployer){
        String email = "";
        String nameEmployer = "";

        Specification<Affiliate> spc = AffiliateSpecification.findByNitEmployer(nitEmployer);
        List<Affiliate> affiliateEmployer = affiliateRepository.findAll(spc);

        if(!affiliateEmployer.isEmpty()){
            nameEmployer = affiliateEmployer.get(0).getCompany();
            if(affiliateEmployer.get(0).getAffiliationSubType().equals(Constant.SUBTYPE_AFFILLATE_EMPLOYER_MERCANTILE)){
                AffiliateMercantile affiliateMercantile = mercantileRepository.findByFiledNumber(affiliateEmployer
                        .get(0).getFiledNumber()).orElseThrow(() -> new WorkerRetirementException("Empleador mercantil no encontrado"));
                email = affiliateMercantile.getEmail();
                String legalRepresentativeName = findNameLegalRepresentative(affiliateMercantile.getTypeDocumentPersonResponsible(), affiliateMercantile.getNumberDocumentPersonResponsible());
                if(!legalRepresentativeName.isBlank())
                    nameEmployer = legalRepresentativeName;
            }else{
                Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliateEmployer.get(0)
                        .getFiledNumber()).orElseThrow(() -> new WorkerRetirementException("Empleador domestico no encontrado"));
                email = affiliation.getEmail();
            }
        }

        sendEmails.emailWorkerRetirement(workerRetirement, email, nameEmployer);
    }

    private String findNameLegalRepresentative(String identificationType, String identificationNumber){
        Specification<UserMain> spc = UserSpecifications.findExternalUserByDocumentTypeAndNumber(identificationType, identificationNumber);
        UserMain userOptional = userMainRepository.findOne(spc).orElse(null);
        return userOptional!=null ? userOptional.getFirstName().concat(userOptional.getSurname()) : "";
    }

    private void validateRetirementDate(Affiliate affiliate, LocalDate newRetirementDate){
        if(newRetirementDate == null)
            throw new WorkerRetirementException("La fecha de retiro es obligatoria.");

        LocalDate retirementDateAffiliation = LocalDate.now();
        if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_INDEPENDENT)){
            Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));
            retirementDateAffiliation = affiliation.getContractEndDate();
        }else if(affiliate.getAffiliationType().equals(Constant.TYPE_AFFILLATE_DEPENDENT)){
            AffiliationDependent affiliation = affiliationDependentRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));
            retirementDateAffiliation = affiliation.getEndDate();
        }

        if(retirementDateAffiliation!=null && newRetirementDate.isAfter(retirementDateAffiliation))
            throw new WorkerRetirementException("La fecha de retiro no puede ser superior a la fecha de fin de " +
                    "contrato, por favor validar si se requiere realizar una prorroga al contrato, de lo contrario " +
                    "captura una fecha valida.");

    }

    @Override
    public Boolean cancelRetirementWorker(Long idAffiliation){
        Affiliate affiliate = affiliateRepository.findByIdAffiliate(idAffiliation)
                .orElseThrow(() -> new WorkerRetirementException(AFFILIATE_NOT_FOUND));

        if(affiliate.getNoveltyType().equals(Constant.NOVELTY_TYPE_RETIREMENT))
            throw new WorkerRetirementException(WORKER_RETIRED);

        affiliate.setRetirementDate(null);
        affiliateRepository.save(affiliate);

        Retirement workerRetirement = retirementRepository.findByIdAffiliate(idAffiliation)
                .orElseThrow(() -> new WorkerRetirementException("No existe solicitud de retiro para el trabajador."));

        retirementRepository.delete(workerRetirement);
        return true;
    }

    @Override
    public String createRequestRetirementWork(Long idAffiliation, LocalDate dateRetirement, String name) {

        try{

            Optional<Affiliate> optionalAffiliate = affiliateRepository.findByIdAffiliate(idAffiliation);

            if(optionalAffiliate.isEmpty())
                return "Error: affiliate not found";

            Affiliate affiliate = optionalAffiliate.get();

            validateRetirementDate(affiliate, dateRetirement);

            //Generar radicado
            String filedNumber = filedService.getNextFiledNumberRetirementReason();

            Retirement workerRetirement = retirementRepository.findByIdAffiliate(affiliate.getIdAffiliate()).orElse(new Retirement());
            if(workerRetirement.getId() == null) {

                workerRetirement.setIdentificationDocumentType(affiliate.getDocumentType());
                workerRetirement.setIdentificationDocumentNumber(affiliate.getDocumentNumber());
                workerRetirement.setCompleteName(name);
                workerRetirement.setAffiliationType(affiliate.getAffiliationType());
                workerRetirement.setAffiliationSubType(affiliate.getAffiliationSubType());
                workerRetirement.setRetirementDate(dateRetirement);
                workerRetirement.setFiledNumber(filedNumber);
                workerRetirement.setIdAffiliate(affiliate.getIdAffiliate());
                workerRetirement.setIdRetirementReason(1L);

            }else{
                workerRetirement.setRetirementDate(dateRetirement);
            }

            Retirement newRetirement = retirementRepository.save(workerRetirement);
            sendEmailRetirement(newRetirement, affiliate.getNitCompany());

            return "OK: " + newRetirement.getFiledNumber();

        }catch (Exception e){
            return "Error: with withdrawal validations { " + e + "}";
        }

    }

    private void updateRealNumberWorkers(String nitEmployer){
        Specification<AffiliateMercantile> spc = AffiliateMercantileSpecification.employerAffiliationComplete(nitEmployer, Constant.NI);
        AffiliateMercantile affiliationMercantile = mercantileRepository.findOne(spc).orElse(null);

        if(affiliationMercantile!=null) {
            Long realNumWorkers = affiliationMercantile.getRealNumberWorkers()!=null ? affiliationMercantile.getRealNumberWorkers()-1L : 0L;
            affiliationMercantile.setRealNumberWorkers(realNumWorkers);
            affiliationMercantile.setIdEmployerSize(affiliateService.getEmployerSize(realNumWorkers.intValue()));
            mercantileRepository.save(affiliationMercantile);
        } else {
            Specification<Affiliate> spcAffiliate = AffiliateSpecification.findByNitEmployer(nitEmployer);
            Affiliate affiliate = affiliateRepository.findOne(spcAffiliate)
                    .orElseThrow(() -> new AffiliateNotFound("Affiliate not found"));

            Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliate.getFiledNumber())
                    .orElseThrow(() -> new AffiliationNotFoundError(Type.AFFILIATION_NOT_FOUND));

            Long realNumWorkers = affiliation.getRealNumberWorkers()!=null ? affiliation.getRealNumberWorkers()-1L : 0L;
            affiliation.setRealNumberWorkers(realNumWorkers);
            affiliation.setIdEmployerSize(affiliateService.getEmployerSize(realNumWorkers.intValue()));
            affiliationRepository.save(affiliation);
        }
    }

}

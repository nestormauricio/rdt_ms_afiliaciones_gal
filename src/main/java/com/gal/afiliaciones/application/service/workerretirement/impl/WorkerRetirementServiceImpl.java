package com.gal.afiliaciones.application.service.workerretirement.impl;

import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.application.service.filed.FiledService;
import com.gal.afiliaciones.application.service.workerretirement.WorkerRetirementService;
import com.gal.afiliaciones.config.BodyResponseConfig;
import com.gal.afiliaciones.config.ex.workerretirement.WorkerRetirementException;
import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.domain.model.affiliate.Affiliate;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.domain.model.affiliationdependent.AffiliationDependent;
import com.gal.afiliaciones.domain.model.affiliationdependent.WorkerRetirement;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dao.repository.Certificate.AffiliateRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IAffiliationEmployerDomesticServiceIndependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.AffiliationDependentRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliationdependent.WorkerRetirementRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateSpecification;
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
public class WorkerRetirementServiceImpl implements WorkerRetirementService {

    private final AffiliateRepository affiliateRepository;
    private final AffiliationDependentRepository affiliationDependentRepository;
    private final IUserPreRegisterRepository userMainRepository;
    private final WorkerRetirementRepository workerRetirementRepository;
    private final FiledService filedService;
    private final IAffiliationEmployerDomesticServiceIndependentRepository affiliationRepository;
    private final SendEmails sendEmails;
    private final AffiliateMercantileRepository mercantileRepository;

    private static final String AFFILIATE_NOT_FOUND = "Afiliación no encontrada.";
    private static final String WORKER_RETIRED = "El trabajador ya se encuentra retirado.";
    private static final String WORKER_INACTIVE = "El trabajador se encuentra inactivo.";

    @Override
    public BodyResponseConfig consultWorker(String documentType, String documentNumber, Long idUser, String subType){

        BodyResponseConfig response = new BodyResponseConfig<>();
        Affiliate affiliate = validWorkedCompany(idUser, documentType, documentNumber, subType);

        if(affiliate.getNoveltyType().equals(Constant.NOVELTY_TYPE_RETIREMENT))
            throw new WorkerRetirementException(WORKER_RETIRED);

        if(affiliate.getAffiliationStatus().equals(Constant.AFFILIATION_STATUS_INACTIVE))
            throw new WorkerRetirementException(WORKER_INACTIVE);

        Optional<WorkerRetirement> workerRetirement = workerRetirementRepository.findByIdAffiliate(affiliate.getIdAffiliate());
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
            affiliate.setIdPolicy(null);
            isRetirementToday = true;
        }
        affiliate.setRetirementDate(dto.getRetirementDate());
        affiliateRepository.save(affiliate);

        //Generar radicado
        String filedNumber = filedService.getNextFiledNumberWorkerRetirement();

        //Registrar retiro
        WorkerRetirement workerRetirement = workerRetirementRepository.findByIdAffiliate(affiliate.getIdAffiliate()).orElse(new WorkerRetirement());
        if(workerRetirement.getId() == null) {
            BeanUtils.copyProperties(dto, workerRetirement);
            workerRetirement.setAffiliationType(affiliate.getAffiliationType());
            workerRetirement.setAffiliationSubType(affiliate.getAffiliationSubType());
            workerRetirement.setFiledNumber(filedNumber);
            workerRetirement.setIdAffiliate(affiliate.getIdAffiliate());
        }else{
            workerRetirement.setRetirementDate(dto.getRetirementDate());
        }
        WorkerRetirement newRetirement = workerRetirementRepository.save(workerRetirement);

        if(isRetirementToday)
            sendEmailRetirement(newRetirement, affiliate.getNitCompany());

        return newRetirement.getFiledNumber();
    }

    private void sendEmailRetirement(WorkerRetirement workerRetirement, String nitEmployer){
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
            }else{
                Affiliation affiliation = affiliationRepository.findByFiledNumber(affiliateEmployer.get(0)
                        .getFiledNumber()).orElseThrow(() -> new WorkerRetirementException("Empleador domestico no encontrado"));
                email = affiliation.getEmail();
            }
        }

        sendEmails.emailWorkerRetirement(workerRetirement, email, nameEmployer);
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

        WorkerRetirement workerRetirement = workerRetirementRepository.findByIdAffiliate(idAffiliation)
                .orElseThrow(() -> new WorkerRetirementException("No existe solicitud de retiro para el trabajador."));

        workerRetirementRepository.delete(workerRetirement);
        return true;
    }

}

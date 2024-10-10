package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.NotesService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.config.ex.validationpreregister.UserNotFoundInDataBase;
import com.gal.afiliaciones.domain.model.Notes;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.NotesRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.affiliate.AffiliateMercantileRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.AffiliateMercantileSpecification;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.NotesSpecification;
import com.gal.afiliaciones.infrastructure.dto.NotesDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class NotesServiceImpl implements NotesService {

    private final NotesRepository notesRepository;
    private final IUserPreRegisterRepository iUserPreRegisterRepository;
    private final AffiliateMercantileRepository affiliateMercantileRepository;

    @Override
    public NotesDTO create(Notes note) {

        NotesDTO notesDTO =  new NotesDTO();
        AffiliateMercantile affiliateMercantile = findAffiliation(note.getFiledNumberAffiliation());

        if(note.getNote().length() >= 500){
            throw new AffiliationError("La nota excedio el tamaño permitido");
        }

        if(findOfficial(note.getIdOfficial())){
            throw new AffiliationError("No se encontro el funcionario");
        }

        if (!(affiliateMercantile.getStageManagement().equals(Constant.STAGE_MANAGEMENT_DOCUMENTAL_REVIEW) || affiliateMercantile.getStageManagement().equals(Constant.INTERVIEW_WEB))) {
            throw new AffiliationError(Constant.ERROR_AFFILIATION);
        }

        note.setDateInterviewWed(LocalDateTime.now());
        note.setStateManagement(affiliateMercantile.getStageManagement());

        BeanUtils.copyProperties(notesRepository.save(note),notesDTO);
        notesDTO.setTitle(generateName(numberNotes(notesDTO.getFiledNumberAffiliation())));
        return notesDTO;
    }

    @Override
    public List<NotesDTO> findByAffiliation(String filedNumber) {

        List<NotesDTO> listNotesDTO =  new ArrayList<>();
        Specification<Notes> spec = NotesSpecification.findByAffiliation(filedNumber);
        List<Notes> listNotes = notesRepository.findAll(spec);
        Long numNote = 1L;

        for(Notes note : listNotes){

            NotesDTO notesDTO = new NotesDTO();
            BeanUtils.copyProperties(note, notesDTO);
            notesDTO.setTitle(generateName(numNote));
            listNotesDTO.add(notesDTO);
            numNote++;

        }

        return listNotesDTO;
    }

    private Long numberNotes(String filedNumber){

        Specification<Notes> spec = NotesSpecification.findByAffiliation(filedNumber);
        return (long) notesRepository.findAll(spec).size();
    }

    private String generateName(Long number){
        return "Nota ".concat(String.valueOf(number));
    }

    private boolean findOfficial(Long id){
        return iUserPreRegisterRepository.findById(id).isEmpty();
    }

    private AffiliateMercantile findAffiliation(String filedNumber){

        Specification<AffiliateMercantile> spc = AffiliateMercantileSpecification.findByFieldNumber(filedNumber);
        return affiliateMercantileRepository.findOne(spc)
                .orElseThrow( () -> new UserNotFoundInDataBase(Constant.AFFILIATE_NOT_FOUND));
    }
}

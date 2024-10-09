package com.gal.afiliaciones.application.service.affiliate.impl;

import com.gal.afiliaciones.application.service.affiliate.NotesService;
import com.gal.afiliaciones.config.ex.affiliation.AffiliationError;
import com.gal.afiliaciones.domain.model.Notes;
import com.gal.afiliaciones.infrastructure.dao.repository.NotesRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.NotesSpecification;
import com.gal.afiliaciones.infrastructure.dto.NotesDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class NotesServiceImpl implements NotesService {

    private final NotesRepository notesRepository;

    @Override
    public NotesDTO create(Notes note) {

        NotesDTO notesDTO =  new NotesDTO();
        if(note.getNote().length() >= 500){
            throw new AffiliationError("La nota excedio el tamaño permitido");
        }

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
}

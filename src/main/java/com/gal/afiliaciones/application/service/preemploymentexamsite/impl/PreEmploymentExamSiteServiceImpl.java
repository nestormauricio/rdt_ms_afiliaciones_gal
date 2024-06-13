package com.gal.afiliaciones.application.service.preemploymentexamsite.impl;

import com.gal.afiliaciones.application.service.preemploymentexamsite.PreEmploymentExamSiteService;
import com.gal.afiliaciones.domain.model.PreEmploymentExamSite;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dao.repository.preemploymentexamsite.PreEmploymentExamSiteDao;
import com.gal.afiliaciones.infrastructure.dto.MessageResponse;
import com.gal.afiliaciones.infrastructure.dto.municipality.MunicipalityDTO;
import com.gal.afiliaciones.infrastructure.dto.preemploymentexamsite.CreatePreEmploymentExamSiteRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PreEmploymentExamSiteServiceImpl implements PreEmploymentExamSiteService {

    private final PreEmploymentExamSiteDao siteDao;
    private final GenericWebClient webClient;
    private static final String NAME_ENTITY = "nameSite";

    @Override
    public PreEmploymentExamSite createPreEmploymentExamSite(CreatePreEmploymentExamSiteRequest request){
        return siteDao.createPreEmploymentExamSite(request);
    }

    @Override
    public List<PreEmploymentExamSite> getPreEmploymentExamSitesByFilter(String name){
        try {
            List<PreEmploymentExamSite> sites = siteDao.findByNameFilter(filterByName(name));
            List<MunicipalityDTO> municipalities = webClient.getMunicipalities().getData();
            return sites;
        }catch(Exception ex){
            throw new RuntimeException("Error al consultar las entidades de examen pre-ocupacional: "+ex.getMessage());
        }
    }

    private Specification<PreEmploymentExamSite> filterByName(String name) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(root.get(NAME_ENTITY), name.toUpperCase());
    }

    @Override
    public PreEmploymentExamSite updatePreEmploymentExamSite(Long id, CreatePreEmploymentExamSiteRequest request){
        return siteDao.updatePreEmploymentExamSite(id, request);
    }

    @Override
    public MessageResponse deleteupdatePreEmploymentExamSite(Long id){
        MessageResponse response = new MessageResponse();
        try {
            PreEmploymentExamSite preEmploymentExamSite = siteDao.findById(id);
            if (preEmploymentExamSite != null) {
                siteDao.deletePreEmploymentExamSite(preEmploymentExamSite);
                response.setMessage("Entidad eliminada exitosamente");
                response.setStatus(HttpStatus.OK);
            } else {
                response.setMessage("Entidad no existe");
                response.setStatus(HttpStatus.NOT_FOUND);
            }
        } catch (Exception ex) {
            response.setMessage("Error eliminando la entidad");
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return response;
    }

}

package com.gal.afiliaciones.infrastructure.dao.repository.preemploymentexamsite.impl;

import com.gal.afiliaciones.domain.model.PreEmploymentExamSite;
import com.gal.afiliaciones.infrastructure.dao.repository.preemploymentexamsite.PreEmploymentExamSiteDao;
import com.gal.afiliaciones.infrastructure.dao.repository.preemploymentexamsite.PreEmploymentExamSiteRepository;
import com.gal.afiliaciones.infrastructure.dto.preemploymentexamsite.CreatePreEmploymentExamSiteRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PreEmploymentExamSiteDaoImpl implements PreEmploymentExamSiteDao {

    private final PreEmploymentExamSiteRepository repository;

    @Override
    public PreEmploymentExamSite createPreEmploymentExamSite(CreatePreEmploymentExamSiteRequest request){
        PreEmploymentExamSite newSite = new PreEmploymentExamSite();
        newSite.setNameSite(request.getNameSite());
        newSite.setPhoneNumber(request.getPhoneNumber());
        newSite.setWebSite(request.getWebSite());
        newSite.setIdDepartment(request.getIdDepartment());
        newSite.setIdMunicipality(request.getIdMunicipality());
        newSite.setLatitude(request.getLatitude());
        newSite.setLongitude(request.getLongitude());
        newSite.setAddress(request.getAddress());

        return repository.save(newSite);
    }

    @Override
    public List<PreEmploymentExamSite> findByNameFilter(String name){
        return repository.findByName(name);
    }

    @Override
    public PreEmploymentExamSite updatePreEmploymentExamSite(Long id, CreatePreEmploymentExamSiteRequest request){
        PreEmploymentExamSite existingSite = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entidad no encontrada con ID: " + id));

        existingSite.setNameSite(request.getNameSite());
        existingSite.setPhoneNumber(request.getPhoneNumber());
        existingSite.setWebSite(request.getWebSite());
        existingSite.setIdDepartment(request.getIdDepartment());
        existingSite.setIdMunicipality(request.getIdMunicipality());
        existingSite.setLatitude(request.getLatitude());
        existingSite.setLongitude(request.getLongitude());
        existingSite.setAddress(request.getAddress());

        return repository.save(existingSite);
    }

    @Override
    public PreEmploymentExamSite findById(Long id){
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entidad no encontrada con ID: " + id));
    }

    @Override
    public void deletePreEmploymentExamSite(PreEmploymentExamSite site){
        repository.delete(site);
    }

    @Override
    public List<PreEmploymentExamSite> findAll(){
        return repository.findAll();
    }

}

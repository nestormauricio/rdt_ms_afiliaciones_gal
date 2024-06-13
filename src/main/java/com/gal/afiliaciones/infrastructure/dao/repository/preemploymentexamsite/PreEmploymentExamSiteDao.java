package com.gal.afiliaciones.infrastructure.dao.repository.preemploymentexamsite;

import com.gal.afiliaciones.domain.model.PreEmploymentExamSite;
import com.gal.afiliaciones.infrastructure.dto.preemploymentexamsite.CreatePreEmploymentExamSiteRequest;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public interface PreEmploymentExamSiteDao {

    PreEmploymentExamSite createPreEmploymentExamSite(CreatePreEmploymentExamSiteRequest request);
    List<PreEmploymentExamSite> findByNameFilter(Specification<PreEmploymentExamSite> specification);
    PreEmploymentExamSite updatePreEmploymentExamSite(Long id, CreatePreEmploymentExamSiteRequest request);
    PreEmploymentExamSite findById(Long id);
    void deletePreEmploymentExamSite(PreEmploymentExamSite site);

}

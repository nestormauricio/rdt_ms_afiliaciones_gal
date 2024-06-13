package com.gal.afiliaciones.infrastructure.dao.repository.preemploymentexamsite;

import com.gal.afiliaciones.domain.model.PreEmploymentExamSite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PreEmploymentExamSiteRepository extends JpaRepository<PreEmploymentExamSite, Long>, JpaSpecificationExecutor<PreEmploymentExamSite> {
}

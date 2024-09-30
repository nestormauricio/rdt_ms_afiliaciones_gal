package com.gal.afiliaciones.infrastructure.dao.repository;

import com.gal.afiliaciones.domain.model.DateInterviewWeb;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DateInterviewWebRepository extends JpaRepository<DateInterviewWeb, Long>, JpaSpecificationExecutor<DateInterviewWeb> {
}

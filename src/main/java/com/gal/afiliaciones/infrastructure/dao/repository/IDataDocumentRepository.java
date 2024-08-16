package com.gal.afiliaciones.infrastructure.dao.repository;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.DataDocumentAffiliate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface IDataDocumentRepository extends JpaRepository<DataDocumentAffiliate, Long>, JpaSpecificationExecutor<DataDocumentAffiliate> {
}

package com.gal.afiliaciones.infrastructure.dao.repository.cancelaffiliate;

import com.gal.afiliaciones.domain.model.User;
import com.gal.afiliaciones.domain.model.UserMain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface IUserMainRepository extends JpaRepository<UserMain, Long> , JpaSpecificationExecutor<UserMain> {
}

package com.gal.afiliaciones.infrastructure.dao.repository;

import com.gal.afiliaciones.domain.model.UserMain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUserPreRegisterRepository extends JpaRepository<UserMain, Long> , JpaSpecificationExecutor<UserMain> {

    Optional<UserMain> findByIdentificationTypeAndIdentification(String identificationType, String identification);

}

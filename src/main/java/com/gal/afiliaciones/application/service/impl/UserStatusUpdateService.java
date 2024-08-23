package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.infrastructure.dao.repository.IUserPreRegisterRepository;
import com.gal.afiliaciones.infrastructure.dao.repository.specifications.UserSpecifications;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserStatusUpdateService {

    private static final Logger logger = LoggerFactory.getLogger(UserStatusUpdateService.class);
    private final IUserPreRegisterRepository iUserPreRegisterRepository;

    @Transactional
    public void updateUsersInactiveAfter72Hours(LocalDateTime timeThreshold) {
        logger.info("Iniciando la actualización de usuarios inactivos después de 72 horas. Umbral de tiempo: {}", timeThreshold);
        Specification<UserMain> spec = UserSpecifications.usersNotCompletedAffiliation(timeThreshold);
        List<UserMain> users = iUserPreRegisterRepository.findAll(spec);
        users.forEach(user -> {
            user.setStatusInactive(true);
            user.setStatusInactiveSince(LocalDateTime.now());
            iUserPreRegisterRepository.save(user);
            logger.info("Usuario actualizado a inactivo: Identification = {}, Email = {}", user.getIdentification(), user.getEmail());
        });
        logger.info("Finalizada la actualización de usuarios inactivos después de 72 horas.");
    }

    @Transactional
    public void deleteUsersInactiveAfter30Days(LocalDateTime timeThreshold) {
        logger.info("Iniciando la eliminación de usuarios inactivos después de 30 días. Umbral de tiempo: {}", timeThreshold);
        Specification<UserMain> spec = UserSpecifications.usersInactiveSince(timeThreshold);
        List<UserMain> users = iUserPreRegisterRepository.findAll(spec);
        users.forEach(user -> logger.info("Usuario eliminado: Identification = {}, Email = {}", user.getIdentification(), user.getEmail()));
        iUserPreRegisterRepository.deleteAll(users);
        logger.info("Finalizada la eliminación de usuarios inactivos después de 30 días.");
    }
}

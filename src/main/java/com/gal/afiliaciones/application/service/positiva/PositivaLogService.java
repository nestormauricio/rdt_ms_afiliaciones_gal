package com.gal.afiliaciones.application.service.positiva;

import com.gal.afiliaciones.domain.model.PositivaInsertionLog;
import com.gal.afiliaciones.infrastructure.dao.repository.positiva.PositivaInsertionLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PositivaLogService {

    private final PositivaInsertionLogRepository positivaInsertionLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void save(String serviceName,
                     String operation,
                     String documentType,
                     String documentNumber,
                     String fullName,
                     String affiliationType,
                     String affiliationSubtype,
                     String filedNumber,
                     String errorCode,
                     String errorMessage,
                     String responseBody,
                     Integer resultCode) {
        try {
            PositivaInsertionLog logEntity = PositivaInsertionLog.builder()
                    .serviceName(serviceName)
                    .operation(operation)
                    .documentType(documentType)
                    .documentNumber(documentNumber)
                    .fullName(fullName)
                    .affiliationType(affiliationType)
                    .affiliationSubtype(affiliationSubtype)
                    .filedNumber(filedNumber)
                    .errorCode(errorCode)
                    .errorMessage(errorMessage)
                    .responseBody(responseBody)
                    .resultCode(resultCode)
                    .build();

            positivaInsertionLogRepository.save(logEntity);
        } catch (Exception e) {
            // Nunca afectar el flujo principal por errores de logging
            log.debug("Error saving PositivaInsertionLog (ignored): {}", e.getMessage());
        }
    }
}



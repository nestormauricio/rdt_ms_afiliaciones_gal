package com.gal.afiliaciones.application.service.affiliate.bulkloadingdependentindependent;

import com.gal.afiliaciones.infrastructure.dto.bulkloadingdependentindependent.ResponseServiceDTO;
import org.springframework.web.multipart.MultipartFile;

public interface BulkLoadingDependentIndependentService {

    ResponseServiceDTO dataFile(MultipartFile file, String type, Long idUser);
}

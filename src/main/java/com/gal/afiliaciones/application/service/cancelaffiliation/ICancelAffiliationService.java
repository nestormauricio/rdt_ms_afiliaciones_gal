package com.gal.afiliaciones.application.service.cancelaffiliation;

import com.gal.afiliaciones.infrastructure.dto.cancelaffiliate.CancelAffiliateDTO;

public interface ICancelAffiliationService {
    CancelAffiliateDTO consultAffiliation(String numberDocument, String typeDocument, Long idUser);
    void updateStatusCanceledAffiliate(String numberDocument, String observation);
}

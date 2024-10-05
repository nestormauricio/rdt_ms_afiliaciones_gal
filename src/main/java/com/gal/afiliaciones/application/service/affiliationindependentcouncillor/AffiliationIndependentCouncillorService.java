package com.gal.afiliaciones.application.service.affiliationindependentcouncillor;

import com.gal.afiliaciones.domain.model.mayoraltydependence.MayoraltyDependenceBogota;
import com.gal.afiliaciones.infrastructure.dto.affiliationindependentcouncillor.AffiliationCouncillorStep1DTO;

import java.util.List;

public interface AffiliationIndependentCouncillorService {

    AffiliationCouncillorStep1DTO createAffiliationStep1(AffiliationCouncillorStep1DTO dto);
    List<MayoraltyDependenceBogota> findMayoraltyDependenceBogota(String nit, int dv);

}

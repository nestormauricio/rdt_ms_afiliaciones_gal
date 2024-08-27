package com.gal.afiliaciones.application.service.affiliate.affiliationemployeractivitiesmercantile;

import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.DataLegalRepresentative;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationworkedemployeractivitiesmercantile.DataLegalRepresentativeDTO;

public interface AffiliationEmployerActivitiesMercantileService {

    DataLegalRepresentative findByDocumentAndType(String numberDocument, String typeDocument);
    DataLegalRepresentative save(DataLegalRepresentativeDTO dataLegalRepresentativeDTO);

}

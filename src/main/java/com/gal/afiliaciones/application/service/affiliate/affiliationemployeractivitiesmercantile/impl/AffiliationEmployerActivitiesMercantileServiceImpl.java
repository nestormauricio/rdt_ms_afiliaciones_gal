package com.gal.afiliaciones.application.service.affiliate.affiliationemployeractivitiesmercantile.impl;

import com.gal.afiliaciones.application.service.affiliate.affiliationemployeractivitiesmercantile.AffiliationEmployerActivitiesMercantileService;
import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.DataLegalRepresentative;
import com.gal.afiliaciones.infrastructure.dto.affiliate.affiliationworkedemployeractivitiesmercantile.DataLegalRepresentativeDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AffiliationEmployerActivitiesMercantileServiceImpl implements AffiliationEmployerActivitiesMercantileService {
    @Override
    public DataLegalRepresentative findByDocumentAndType(String numberDocument, String typeDocument) {
        return null;
    }

    @Override
    public DataLegalRepresentative save(DataLegalRepresentativeDTO dataLegalRepresentativeDTO) {
        return null;
    }
}

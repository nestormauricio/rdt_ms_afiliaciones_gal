package com.gal.afiliaciones.infrastructure.dao.repository.affiliate;

import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.AffiliateMercantile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface AffiliateMercantileRepository extends JpaRepository<AffiliateMercantile, Long>, JpaSpecificationExecutor<AffiliateMercantile> {

    Optional<AffiliateMercantile> findByTypeDocumentIdentificationAndNumberIdentification(String typeDocumentIdentification, String numberIdentification);

    Optional<AffiliateMercantile> findByFiledNumber(String filedNumber);

    Optional<AffiliateMercantile> findByTypeDocumentIdentificationAndNumberIdentificationAndDigitVerificationDV(String typeDocumentIdentification, String numberIdentification, Integer digitVerificationDV);

}

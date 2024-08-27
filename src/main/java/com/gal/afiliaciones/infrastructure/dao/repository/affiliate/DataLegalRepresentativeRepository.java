package com.gal.afiliaciones.infrastructure.dao.repository.affiliate;

import com.gal.afiliaciones.domain.model.affiliate.affiliationworkedemployeractivitiesmercantile.DataLegalRepresentative;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DataLegalRepresentativeRepository extends JpaRepository<DataLegalRepresentative, Long>, JpaSpecificationExecutor<DataLegalRepresentative> {
}

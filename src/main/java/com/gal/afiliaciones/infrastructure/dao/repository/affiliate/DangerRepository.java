package com.gal.afiliaciones.infrastructure.dao.repository.affiliate;

import com.gal.afiliaciones.domain.model.affiliate.Danger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DangerRepository  extends JpaRepository<Danger, Long> {
}

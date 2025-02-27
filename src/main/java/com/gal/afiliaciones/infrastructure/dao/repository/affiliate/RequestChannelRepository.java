package com.gal.afiliaciones.infrastructure.dao.repository.affiliate;

import com.gal.afiliaciones.domain.model.affiliate.RequestChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RequestChannelRepository extends JpaRepository<RequestChannel, Long>, JpaSpecificationExecutor<RequestChannel> {
}

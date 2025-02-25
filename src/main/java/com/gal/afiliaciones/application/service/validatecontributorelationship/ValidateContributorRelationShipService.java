package com.gal.afiliaciones.application.service.validatecontributorelationship;

import com.gal.afiliaciones.infrastructure.dto.validatecontributorelationship.ValidRelationShipResponse;
import com.gal.afiliaciones.infrastructure.dto.validatecontributorelationship.ValidateContributorRequest;

public interface ValidateContributorRelationShipService {

    ValidRelationShipResponse validateRelationShip(ValidateContributorRequest request);
}

package com.gal.afiliaciones.application.service.validatecontributorelationship;

import com.gal.afiliaciones.infrastructure.dto.validatecontributorelationship.ValidateContributorRequest;

public interface ValidateContributorRelationShipService {

    String validateRelationShip(ValidateContributorRequest request);
}

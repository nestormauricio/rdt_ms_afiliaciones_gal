package com.gal.afiliaciones.infrastructure.dao.repository.affiliate;

public interface FindAllAffiliationAndMercantileView {

    Long getId();
    String getFiled();
    String getDateRequest();
    String getNumberDocument();
    String getNameOrSocialReason();
    String getSubTypeAffiliation();
    String getStageManagement();
    String getDateInterview();
    boolean getCancelled();

}

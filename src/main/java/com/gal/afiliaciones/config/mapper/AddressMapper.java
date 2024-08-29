package com.gal.afiliaciones.config.mapper;

import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.dto.address.AddressDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    @Mappings({
            @Mapping(target = "addressEmployer", source = "address"),
            @Mapping(target = "idMainStreetEmployer", source = "idMainStreet"),
            @Mapping(target = "idNumberMainStreetEmployer", source = "idNumberMainStreet"),
            @Mapping(target = "idLetter1MainStreetEmployer", source = "idLetter1MainStreet"),
            @Mapping(target = "isBisEmployer", source = "isBis"),
            @Mapping(target = "idLetter2MainStreetEmployer", source = "idLetter2MainStreet"),
            @Mapping(target = "idCardinalPointMainStreetEmployer", source = "idCardinalPointMainStreet"),
            @Mapping(target = "idNum1SecondStreetEmployer", source = "idNum1SecondStreet"),
            @Mapping(target = "idLetterSecondStreetEmployer", source = "idLetterSecondStreet"),
            @Mapping(target = "idNum2SecondStreetEmployer", source = "idNum2SecondStreet"),
            @Mapping(target = "idCardinalPoint2Employer", source = "idCardinalPoint2"),
            @Mapping(target = "idHorizontalProperty1Employer", source = "idHorizontalProperty1"),
            @Mapping(target = "idNumHorizontalProperty1Employer", source = "idNumHorizontalProperty1"),
            @Mapping(target = "idHorizontalProperty2Employer", source = "idHorizontalProperty2"),
            @Mapping(target = "idNumHorizontalProperty2Employer", source = "idNumHorizontalProperty2"),
            @Mapping(target = "idHorizontalProperty3Employer", source = "idHorizontalProperty3"),
            @Mapping(target = "idNumHorizontalProperty3Employer", source = "idNumHorizontalProperty3"),
            @Mapping(target = "idHorizontalProperty4Employer", source = "idHorizontalProperty4"),
            @Mapping(target = "idNumHorizontalProperty4Employer", source = "idNumHorizontalProperty4")
    })
    Affiliation addressOccupationToAffiliation(AddressDTO address);

    void updateAffiliation(@MappingTarget Affiliation affiliation, Affiliation addressDTO);

}

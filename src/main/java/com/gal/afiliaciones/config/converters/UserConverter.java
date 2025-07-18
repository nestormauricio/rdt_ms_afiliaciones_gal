package com.gal.afiliaciones.config.converters;

import com.gal.afiliaciones.domain.model.UserMain;
import com.gal.afiliaciones.infrastructure.dto.user.UserUpdateDTO;

import java.util.function.Function;

public class UserConverter {

    private UserConverter() {
    }

    public static final Function<UserMain, UserUpdateDTO> entityToDto = (UserMain entity) -> {
        if (entity == null)
            return null;

        return UserUpdateDTO.builder()
                .id(entity.getId())
                .identificationType(entity.getIdentificationType())
                .identification(entity.getIdentification())
                .firstName(entity.getFirstName())
                .secondName(entity.getSecondName())
                .surname(entity.getSurname())
                .secondSurname(entity.getSecondSurname())
                .dateBirth(entity.getDateBirth().toString())
                .age(entity.getAge())
                .sex(entity.getSex())
                .nationality(entity.getNationality())
                .address(AddressConverter.entityToDto.apply(entity))
                .phoneNumber(entity.getPhoneNumber())
                .phoneNumberTwo(entity.getPhoneNumber2())
                .email(entity.getEmail())
                .healthPromotingEntity(entity.getHealthPromotingEntity())
                .pensionFundAdministrator(entity.getPensionFundAdministrator())
                .isRegistryData(false)
                .build();
    };

}

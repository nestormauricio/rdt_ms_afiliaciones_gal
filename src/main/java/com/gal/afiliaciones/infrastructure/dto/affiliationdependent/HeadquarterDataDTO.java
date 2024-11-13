package com.gal.afiliaciones.infrastructure.dto.affiliationdependent;

import com.gal.afiliaciones.infrastructure.dto.economicactivity.EconomicActivityDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeadquarterDataDTO {

    private List<MainOfficeDTO> mainOfficeDTOList;
    private List<EconomicActivityDTO> economicActivityDTOList;

}

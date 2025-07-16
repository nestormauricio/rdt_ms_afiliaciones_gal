package com.gal.afiliaciones.infrastructure.dto.generalNovelty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeneralNoveltyDTO {

    private Long requestChannelId;
    private String filedNumber;
    private LocalDate affiliationDate;
    private String noveltyType;
    private String status;
    private String observation;
}
package com.gal.afiliaciones.infrastructure.dto;

import lombok.Data;

@Data
public class MessageResponse {
    private Boolean status;
    private String message;
    private Object objeto;
}

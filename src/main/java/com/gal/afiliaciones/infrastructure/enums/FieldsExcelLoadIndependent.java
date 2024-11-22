package com.gal.afiliaciones.infrastructure.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public enum FieldsExcelLoadIndependent{

    AFFILIATION_TYPE_CODE("CÓDIGO TIPO DE VINCULACIÓN", "A"),
    COVERAGE_START_DATE("FECHA INICIO COBERTURA", "B"),
    DOCUMENT_TYPE_CODE("CÓDIGO TIPO DOCUMENTO DE IDENTIFICACIÓN", "C"),
    DOCUMENT_NUMBER("NÚMERO DOCUMENTO IDENTIFICACIÓN", "D"),
    FIRST_NAME("PRIMER NOMBRE", "E"),
    SECOND_NAME("SEGUNDO NOMBRE", "F"),
    FIRST_SURNAME("PRIMER APELLIDO", "G"),
    SECOND_SURNAME("SEGUNDO APELLIDO", "H"),
    BIRTH_DATE("FECHA DE NACIMIENTO", "I"),
    GENDER_CODE("CÓDIGO SEXO", "J"),
    GENDER("SEXO", "K"),
    NATIONALITY("CÓDIGO NACIONALIDAD", "L"),
    EPS_CODE("CÓDIGO EPS TRABAJADOR", "M"),
    AFP_CODE("CÓDIGO AFP TRABAJADOR", "N"),
    DEPARTMENT_CODE("CÓDIGO DEPARTAMENTO TRABAJADOR", "O"),
    RESIDENCE_MUNICIPALITY_CODE("CÓDIGO MUNICIPIO RESIDENCIA TRABAJADOR", "P"),
    FULL_ADDRESS("DIRECCION COMPLETA TRABAJADOR", "Q"),
    PHONE("CELULAR O TELÉFONO", "R"),
    EMAIL("CORREO ELECTRÓNICO","S"),
    OCCUPATION("CÓDIGO CARGO U OCUPACIÓN", "T"),
    CONTRACT_QUALITY_CODE("CÓDIGO CALIDAD DEL CONTRATO", "U"),
    TYPE_CONTRACT_CODE("CÓDIGO TIPO DE CONTRATO", "V"),
    CODE_SUPPLIES_TRANSPORTATION("CODIGO SUMINISTRA TRANSPORTE", "W"),
    START_DATE("FECHA DE INICIO", "X"),
    CONTRACT_END_DATE("FECHA DE TERMINACIÓN", "Y"),
    CODE_ESTABLISHED_WORKING("CÓDIGO JORNADA ESTABLECIDA", "Z"),
    TOTAL_VALUE_CONTRACT("VALOR TOTAL DEL CONTRATO", "AA"),
    ECONOMIC_ACTIVITY_CODE_CONTRACT("CÓDIGO DE ACTIVIDAD ECONÓMICA  DEL CONTRATO", "AB"),
    CODE_CONTRACTING_ECONOMIC_ACTIVITY("CÓDIGO ACTIVIDAD ECONÓMICA CONTRATANTE", "AC"),
    DEPARTMENT("CÓDIGO DEPARTAMENTO SEDE", "AD"),
    MUNICIPALITY_HEADQUARTERS_CODE("CÓDIGO MUNICIPIO SEDE", "AE"),
    ADDRESS_FULL("DIRECCION COMPLETA", "AF"),
    EMPLOYER_DOCUMENT_TYPE_CODE("CÓDIGO TIPO DOCUMENTO EMPLEADOR", "AG"),
    EMPLOYER_DOCUMENT("DOCUMENTO EMPLEADOR", "AH");

    private final String description;
    private final String letter;

    FieldsExcelLoadIndependent(String description, String letter) {
        this.description = description;
        this.letter = letter;
    }

    public static FieldsExcelLoadIndependent findByDescription(String description){

        for(FieldsExcelLoadIndependent field : FieldsExcelLoadIndependent.values()){
            if(field.getDescription().equals(description)){
                return field;
            }
        }

        return null;
    }

    public static List<String> getDescripcion() {

        List<String> listDescription = new ArrayList<>();

        for(FieldsExcelLoadIndependent field : FieldsExcelLoadIndependent.values()){
           listDescription.add(field.getDescription());
        }

        return listDescription;
    }
}

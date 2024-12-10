package com.gal.afiliaciones.infrastructure.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public enum FieldsExcelLoadIndependent{

    AFFILIATION_TYPE_CODE("CÓDIGO TIPO DE VINCULACIÓN", "A", "Validar información del campo tipo de vinculación; puedes apoyarte en la pestaña Tipo de vinculación."),
    COVERAGE_START_DATE("FECHA INICIO COBERTURA", "B", "Validar información del campo fecha inicio de cobertura."),
    DOCUMENT_TYPE_CODE("CÓDIGO TIPO DOCUMENTO DE IDENTIFICACIÓN", "C", "Validar información del campo Tipo documento identificación; puedes apoyarte en la pestaña Tipos DOC."),
    DOCUMENT_NUMBER("NÚMERO DOCUMENTO IDENTIFICACIÓN", "D", "Validar información del campo Número documento identificación."),
    FIRST_NAME("PRIMER NOMBRE", "E", "Validar información del campo nombre"),
    SECOND_NAME("SEGUNDO NOMBRE", "F", "Validar información del campo nombre"),
    FIRST_SURNAME("PRIMER APELLIDO", "G", "Validar información del campo apellido"),
    SECOND_SURNAME("SEGUNDO APELLIDO", "H", "Validar información del campo apellido"),
    BIRTH_DATE("FECHA DE NACIMIENTO", "I", "Validar información del campo Fecha de nacimiento."),
    GENDER_CODE("CÓDIGO SEXO", "J", "Validar información del campo Código Sexo; puedes apoyarte en la pestaña Sexo."),
    GENDER("SEXO", "K", "Validar información del campo Sexo Otro; ya que no puede estar vacío."),
    NATIONALITY("CÓDIGO NACIONALIDAD", "L", "Validar información del campo Código nacionalidad; puedes apoyarte en la pestaña Nacionalidad."),
    EPS_CODE("CÓDIGO EPS TRABAJADOR", "M", "Validar información del campo Código EPS trabajador; puedes apoyarte en la tabla EPS del documento guía para diligenciar el archivo."),
    AFP_CODE("CÓDIGO AFP TRABAJADOR", "N", "Validar información del campo Código AFP trabajador; puedes apoyarte en la tabla AFP del documento guía para diligenciar el archivo."),
    DEPARTMENT_CODE("CÓDIGO DEPARTAMENTO TRABAJADOR", "O", "Validar información del campo Código departamento; puedes apoyarte en la pestaña Código departamento."),
    RESIDENCE_MUNICIPALITY_CODE("CÓDIGO MUNICIPIO RESIDENCIA TRABAJADOR", "P", "Validar información del campo Código municipio; puedes apoyarte en la pestaña Código municipio."),
    FULL_ADDRESS("DIRECCION COMPLETA TRABAJADOR", "Q", "Validar información del campo Dirección Trabajador"),
    PHONE("CELULAR O TELÉFONO", "R", "Validar información del campo Celular o teléfono"),
    EMAIL("CORREO ELECTRÓNICO", "S", "Validar información del campo Correo electrónico"),
    OCCUPATION("CÓDIGO CARGO U OCUPACIÓN", "T", "Validar información del campo Código cargo u ocupación;  puedes apoyarte en la pestaña Cargo-ocupación."),
    CONTRACT_QUALITY_CODE("CÓDIGO CALIDAD DEL CONTRATO", "U", ""),
    TYPE_CONTRACT_CODE("CÓDIGO TIPO DE CONTRATO", "V", ""),
    CODE_SUPPLIES_TRANSPORTATION("CODIGO SUMINISTRA TRANSPORTE", "W", ""),
    START_DATE("FECHA DE INICIO", "X", ""),
    CONTRACT_END_DATE("FECHA DE TERMINACIÓN", "Y", "Validar información del campo Fecha fin de contrato."),
    CODE_ESTABLISHED_WORKING("CÓDIGO JORNADA ESTABLECIDA", "Z", ""),
    TOTAL_VALUE_CONTRACT("VALOR TOTAL DEL CONTRATO", "AA", ""),
    ECONOMIC_ACTIVITY_CODE_CONTRACT("CÓDIGO DE ACTIVIDAD ECONÓMICA  DEL CONTRATO", "AB", "Validar información del campo Actividad económica; puedes apoyarte en la tabla Actividades Económicas del documento guía para diligenciar el archivo."),
    CODE_CONTRACTING_ECONOMIC_ACTIVITY("CÓDIGO ACTIVIDAD ECONÓMICA CONTRATANTE", "AC", "Validar información del campo Actividad económica; puedes apoyarte en la tabla Actividades Económicas del documento guía para diligenciar el archivo."),
    DEPARTMENT("CÓDIGO DEPARTAMENTO SEDE", "AD", "Validar información del campo Código departamento sede y Código municipio sede ya que no existe sede del empleador en el lugar en donde labora el trabajador;  puedes apoyarte en las tablas Departamento y Municipios y dirección completa del documento guía para diligenciar el archivo."),
    MUNICIPALITY_HEADQUARTERS_CODE("CÓDIGO MUNICIPIO SEDE", "AE", "Validar información del campo Código departamento sede y Código municipio sede ya que no existe sede del empleador en el lugar en donde labora el trabajador;  puedes apoyarte en las tablas Departamento y Municipios y dirección completa del documento guía para diligenciar el archivo."),
    ADDRESS_FULL("DIRECCION COMPLETA", "AF", "Validar información del campo Dirección"),
    EMPLOYER_DOCUMENT_TYPE_CODE("CÓDIGO TIPO DOCUMENTO EMPLEADOR", "AG", "Validar información del campo Tipo documento identificación empleador; puedes apoyarte en la pestaña Tipos DOC."),
    EMPLOYER_DOCUMENT("DOCUMENTO EMPLEADOR", "AH", "Validar información del campo Número documento identificación empleador.");


    private final String description;
    private final String letter;
    private final String error;

    FieldsExcelLoadIndependent(String description, String letter, String error) {
        this.description = description;
        this.letter = letter;
        this.error = error;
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

    public static FieldsExcelLoadIndependent  findByLetter(String letter){

        for(FieldsExcelLoadIndependent field : FieldsExcelLoadIndependent.values()){
            if(field.getLetter().equals(letter)){
                return field;
            }
        }

        return null;

    }
}

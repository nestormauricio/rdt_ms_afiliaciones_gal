package com.gal.afiliaciones.infrastructure.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public enum FieldsExcelLoadDependent{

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
    ARL_CODE("CÓDIGO ARL ACTUAL", "O", "Validar información del campo Código ARL trabajador; puedes apoyarte en la tabla ARL del documento guía para diligenciar el archivo."),
    DEPARTMENT_CODE("CÓDIGO DEPARTAMENTO TRABAJADOR", "P", "Validar información del campo Código departamento; puedes apoyarte en la pestaña Código departamento."),
    RESIDENCE_MUNICIPALITY_CODE("CÓDIGO MUNICIPIO RESIDENCIA TRABAJADOR", "Q", "Validar información del campo Código municipio; puedes apoyarte en la pestaña Código municipio."),
    FULL_ADDRESS("DIRECCION COMPLETA TRABAJADOR", "R", "Validar información del campo Dirección"),
    PHONE("CELULAR O TELÉFONO", "S", "Validar información del campo Celular o teléfono"),
    WORK_MODALITY_CODE("CÓDIGO MODALIDAD DE TRABAJO", "T", "Validar información del campo Código modalidad de trabajo; puedes apoyarte en la pestaña Modo de trabajo\""),
    SALARY("SALARIO", "U", "Validar información del campo Salario"),
    OCCUPATION("CÓDIGO CARGO U OCUPACIÓN", "V", "Validar información del campo Código cargo u ocupación;  puedes apoyarte en la pestaña Cargo-ocupación."),
    CONTRACT_END_DATE("FECHA FIN DE CONTRATO", "W", "Validar información del campo Fecha fin de contrato."),
    ECONOMIC_ACTIVITY_CODE("CÓDIGO ACTIVIDAD ECONOMICA", "X", "Validar información del campo Actividad económica; puedes apoyarte en la tabla Actividades Económicas del documento guía para diligenciar el archivo"),
    DEPARTMENT("CÓDIGO DEPARTAMENTO SEDE", "Y", "Validar información del campo Código departamento sede y Código municipio sede ya que no existe sede del empleador en el lugar en donde labora el trabajador;  puedes apoyarte en las tablas Departamento y Municipios y dirección completa del documento guía para diligenciar el archivo."),
    MUNICIPALITY_HEADQUARTERS_CODE("CÓDIGO MUNICIPIO SEDE", "Z", "Validar información del campo Código departamento sede y Código municipio sede ya que no existe sede del empleador en el lugar en donde labora el trabajador;  puedes apoyarte en las tablas Departamento y Municipios y dirección completa del documento guía para diligenciar el archivo."),
    EMPLOYER_DOCUMENT_TYPE_CODE("CÓDIGO TIPO DOCUMENTO EMPLEADOR", "AA", "Validar información del campo Tipo documento identificación empleador; puedes apoyarte en la pestaña Tipos DOC."),
    EMPLOYER_DOCUMENT("DOCUMENTO EMPLEADOR", "AB", "Validar información del campo Número documento identificación empleador.");


    private final String description;
    private final String letter;
    private final String error;

    FieldsExcelLoadDependent(String description, String letter, String error) {
        this.description = description;
        this.letter = letter;
        this.error = error;
    }

    public static FieldsExcelLoadDependent findByDescription(String description){

        for(FieldsExcelLoadDependent field : FieldsExcelLoadDependent.values()){
            if(field.getDescription().equals(description)){
                return field;
            }
        }

        return null;
    }


    public static List<String> getDescripcion() {

        List<String> listDescription = new ArrayList<>();

        for(FieldsExcelLoadDependent field : FieldsExcelLoadDependent.values()){
            listDescription.add(field.getDescription());
        }

        return listDescription;
    }

    public static FieldsExcelLoadDependent findByLetter(String letter){

        for(FieldsExcelLoadDependent field : FieldsExcelLoadDependent.values()){
            if(field.getLetter().equals(letter)){
                return field;
            }
        }

        return null;
    }
}

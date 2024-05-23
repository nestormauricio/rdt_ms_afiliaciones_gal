package com.gal.afiliaciones.application.service.impl;

import com.gal.afiliaciones.wsdl.ConsultarCedulasRequest;
import com.gal.afiliaciones.wsdl.ConsultarCedulasResponse;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;
import org.springframework.ws.soap.client.core.SoapActionCallback;

public class SoapClient extends WebServiceGatewaySupport {
    /**
     * Metodo que se encarga de traer los datos con el numero de la cedula
     * @param nuip
     * @return ConsultarCedulasResponse
     */
    public ConsultarCedulasResponse consultarCedulasResponse(String nuip){
        ConsultarCedulasRequest consultarCedulasRequest = new ConsultarCedulasRequest();
        consultarCedulasRequest.setNuip(nuip);

        SoapActionCallback soapActionCallback = new  SoapActionCallback("http://service.positiva.gov.co/return");

        ConsultarCedulasResponse cedulasResponse = (ConsultarCedulasResponse) getWebServiceTemplate().marshalSendAndReceive("http://MSI:8088/mockRegistraduriaBinding",
                consultarCedulasRequest, soapActionCallback);

        return cedulasResponse;
    }
}
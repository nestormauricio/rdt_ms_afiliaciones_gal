//
// Este archivo ha sido generado por la arquitectura JavaTM para la implantación de la referencia de enlace (JAXB) XML v2.3.0 
// Visite <a href="https://javaee.github.io/jaxb-v2/">https://javaee.github.io/jaxb-v2/</a> 
// Todas las modificaciones realizadas en este archivo se perderán si se vuelve a compilar el esquema de origen. 
// Generado el: 2024.05.10 a las 11:01:02 AM COT 
//


package com.gal.afiliaciones.wsdl;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para returnType complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="returnType"&gt;
 *   &lt;complexContent&gt;
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&gt;
 *       &lt;sequence&gt;
 *         &lt;element name="estadoConsulta" type="{http://service.positiva.gov.co/}estadoConsultaType"/&gt;
 *         &lt;element name="datosCedulas" type="{http://service.positiva.gov.co/}datosCedulasType"/&gt;
 *       &lt;/sequence&gt;
 *     &lt;/restriction&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "returnType", propOrder = {
    "estadoConsulta",
    "datosCedulas"
})
public class ReturnType {

    @XmlElement(required = true)
    protected EstadoConsultaType estadoConsulta;
    @XmlElement(required = true)
    protected DatosCedulasType datosCedulas;

    /**
     * Obtiene el valor de la propiedad estadoConsulta.
     * 
     * @return
     *     possible object is
     *     {@link EstadoConsultaType }
     *     
     */
    public EstadoConsultaType getEstadoConsulta() {
        return estadoConsulta;
    }

    /**
     * Define el valor de la propiedad estadoConsulta.
     * 
     * @param value
     *     allowed object is
     *     {@link EstadoConsultaType }
     *     
     */
    public void setEstadoConsulta(EstadoConsultaType value) {
        this.estadoConsulta = value;
    }

    /**
     * Obtiene el valor de la propiedad datosCedulas.
     * 
     * @return
     *     possible object is
     *     {@link DatosCedulasType }
     *     
     */
    public DatosCedulasType getDatosCedulas() {
        return datosCedulas;
    }

    /**
     * Define el valor de la propiedad datosCedulas.
     * 
     * @param value
     *     allowed object is
     *     {@link DatosCedulasType }
     *     
     */
    public void setDatosCedulas(DatosCedulasType value) {
        this.datosCedulas = value;
    }

}

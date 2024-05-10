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
 * <p>Clase Java para datosType complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="datosType"&gt;
 *   &lt;complexContent&gt;
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&gt;
 *       &lt;sequence&gt;
 *         &lt;element name="nuip" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="codError" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="primerApellido" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="segundoApellido" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="primerNombre" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="segundoNombre" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="municipioExpedicion" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="departamentoExpedicion" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="fechaExpedicion" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="estadoCedula" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="numResolucion" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="anoResolucion" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="genero" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="fechaNacimiento" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="informante" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="serial" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="fechaDefuncion" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="fechaReferencia" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *         &lt;element name="fechaAfectacion" type="{http://www.w3.org/2001/XMLSchema}string"/&gt;
 *       &lt;/sequence&gt;
 *     &lt;/restriction&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "datosType", propOrder = {
    "nuip",
    "codError",
    "primerApellido",
    "segundoApellido",
    "primerNombre",
    "segundoNombre",
    "municipioExpedicion",
    "departamentoExpedicion",
    "fechaExpedicion",
    "estadoCedula",
    "numResolucion",
    "anoResolucion",
    "genero",
    "fechaNacimiento",
    "informante",
    "serial",
    "fechaDefuncion",
    "fechaReferencia",
    "fechaAfectacion"
})
public class DatosType {

    @XmlElement(required = true)
    protected String nuip;
    @XmlElement(required = true)
    protected String codError;
    @XmlElement(required = true)
    protected String primerApellido;
    @XmlElement(required = true)
    protected String segundoApellido;
    @XmlElement(required = true)
    protected String primerNombre;
    @XmlElement(required = true)
    protected String segundoNombre;
    @XmlElement(required = true)
    protected String municipioExpedicion;
    @XmlElement(required = true)
    protected String departamentoExpedicion;
    @XmlElement(required = true)
    protected String fechaExpedicion;
    @XmlElement(required = true)
    protected String estadoCedula;
    @XmlElement(required = true)
    protected String numResolucion;
    @XmlElement(required = true)
    protected String anoResolucion;
    @XmlElement(required = true)
    protected String genero;
    @XmlElement(required = true)
    protected String fechaNacimiento;
    @XmlElement(required = true)
    protected String informante;
    @XmlElement(required = true)
    protected String serial;
    @XmlElement(required = true)
    protected String fechaDefuncion;
    @XmlElement(required = true)
    protected String fechaReferencia;
    @XmlElement(required = true)
    protected String fechaAfectacion;

    /**
     * Obtiene el valor de la propiedad nuip.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNuip() {
        return nuip;
    }

    /**
     * Define el valor de la propiedad nuip.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNuip(String value) {
        this.nuip = value;
    }

    /**
     * Obtiene el valor de la propiedad codError.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodError() {
        return codError;
    }

    /**
     * Define el valor de la propiedad codError.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodError(String value) {
        this.codError = value;
    }

    /**
     * Obtiene el valor de la propiedad primerApellido.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getPrimerApellido() {
        return primerApellido;
    }

    /**
     * Define el valor de la propiedad primerApellido.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setPrimerApellido(String value) {
        this.primerApellido = value;
    }

    /**
     * Obtiene el valor de la propiedad segundoApellido.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSegundoApellido() {
        return segundoApellido;
    }

    /**
     * Define el valor de la propiedad segundoApellido.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSegundoApellido(String value) {
        this.segundoApellido = value;
    }

    /**
     * Obtiene el valor de la propiedad primerNombre.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getPrimerNombre() {
        return primerNombre;
    }

    /**
     * Define el valor de la propiedad primerNombre.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setPrimerNombre(String value) {
        this.primerNombre = value;
    }

    /**
     * Obtiene el valor de la propiedad segundoNombre.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSegundoNombre() {
        return segundoNombre;
    }

    /**
     * Define el valor de la propiedad segundoNombre.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSegundoNombre(String value) {
        this.segundoNombre = value;
    }

    /**
     * Obtiene el valor de la propiedad municipioExpedicion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getMunicipioExpedicion() {
        return municipioExpedicion;
    }

    /**
     * Define el valor de la propiedad municipioExpedicion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setMunicipioExpedicion(String value) {
        this.municipioExpedicion = value;
    }

    /**
     * Obtiene el valor de la propiedad departamentoExpedicion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDepartamentoExpedicion() {
        return departamentoExpedicion;
    }

    /**
     * Define el valor de la propiedad departamentoExpedicion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDepartamentoExpedicion(String value) {
        this.departamentoExpedicion = value;
    }

    /**
     * Obtiene el valor de la propiedad fechaExpedicion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFechaExpedicion() {
        return fechaExpedicion;
    }

    /**
     * Define el valor de la propiedad fechaExpedicion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFechaExpedicion(String value) {
        this.fechaExpedicion = value;
    }

    /**
     * Obtiene el valor de la propiedad estadoCedula.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEstadoCedula() {
        return estadoCedula;
    }

    /**
     * Define el valor de la propiedad estadoCedula.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEstadoCedula(String value) {
        this.estadoCedula = value;
    }

    /**
     * Obtiene el valor de la propiedad numResolucion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNumResolucion() {
        return numResolucion;
    }

    /**
     * Define el valor de la propiedad numResolucion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNumResolucion(String value) {
        this.numResolucion = value;
    }

    /**
     * Obtiene el valor de la propiedad anoResolucion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getAnoResolucion() {
        return anoResolucion;
    }

    /**
     * Define el valor de la propiedad anoResolucion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setAnoResolucion(String value) {
        this.anoResolucion = value;
    }

    /**
     * Obtiene el valor de la propiedad genero.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getGenero() {
        return genero;
    }

    /**
     * Define el valor de la propiedad genero.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setGenero(String value) {
        this.genero = value;
    }

    /**
     * Obtiene el valor de la propiedad fechaNacimiento.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    /**
     * Define el valor de la propiedad fechaNacimiento.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFechaNacimiento(String value) {
        this.fechaNacimiento = value;
    }

    /**
     * Obtiene el valor de la propiedad informante.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getInformante() {
        return informante;
    }

    /**
     * Define el valor de la propiedad informante.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setInformante(String value) {
        this.informante = value;
    }

    /**
     * Obtiene el valor de la propiedad serial.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSerial() {
        return serial;
    }

    /**
     * Define el valor de la propiedad serial.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSerial(String value) {
        this.serial = value;
    }

    /**
     * Obtiene el valor de la propiedad fechaDefuncion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFechaDefuncion() {
        return fechaDefuncion;
    }

    /**
     * Define el valor de la propiedad fechaDefuncion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFechaDefuncion(String value) {
        this.fechaDefuncion = value;
    }

    /**
     * Obtiene el valor de la propiedad fechaReferencia.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFechaReferencia() {
        return fechaReferencia;
    }

    /**
     * Define el valor de la propiedad fechaReferencia.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFechaReferencia(String value) {
        this.fechaReferencia = value;
    }

    /**
     * Obtiene el valor de la propiedad fechaAfectacion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFechaAfectacion() {
        return fechaAfectacion;
    }

    /**
     * Define el valor de la propiedad fechaAfectacion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFechaAfectacion(String value) {
        this.fechaAfectacion = value;
    }

}

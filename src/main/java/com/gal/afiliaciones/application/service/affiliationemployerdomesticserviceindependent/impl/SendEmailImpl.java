package com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.impl;

import com.gal.afiliaciones.application.service.CertificateService;
import com.gal.afiliaciones.application.service.affiliationemployerdomesticserviceindependent.SendEmails;
import com.gal.afiliaciones.config.ex.AffiliationsExceptionBase;
import com.gal.afiliaciones.domain.model.affiliate.FindAffiliateReqDTO;
import com.gal.afiliaciones.domain.model.affiliationemployerdomesticserviceindependent.Affiliation;
import com.gal.afiliaciones.infrastructure.client.generic.GenericWebClient;
import com.gal.afiliaciones.infrastructure.dto.otp.email.EmailDataDTO;
import com.gal.afiliaciones.infrastructure.utils.Constant;
import com.gal.afiliaciones.infrastructure.utils.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(noRollbackFor = AffiliationsExceptionBase.class)
public class SendEmailImpl implements SendEmails {

    private final EmailService emailService;
    private final CertificateService certificateService;
    private final GenericWebClient webClient;

    @Value("${login.url}")
    private String link;

    @Override
    public void requestDenied(Affiliation affiliation,  StringBuilder observation) {

        Map<String, Object> data = dataAffiliated(affiliation);
        data.put("numberDocument", affiliation.getIdentificationDocumentNumber());
        data.put("observations", observation);
        data.put("date", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));


        sendEmail(data, Constant.TEMPLANTE_EMAIL_REJECT_DOCUMENTS, affiliation.getEmail());


    }

    @Override
    public void requestAccepted(Affiliation affiliation){


        Map<String, Object> data = dataAffiliated(affiliation);
        data.put("link", link );


        sendEmail(data, Constant.TEMPLANTE_EMAIL_SING, affiliation.getEmail());

    }

    @Override
    public void welcome(Affiliation affiliation, Long idAffiliate){

        Map<String, Object> data = dataAffiliated(affiliation);
        data.put("link", link );
        data.put("email", Constant.EMAIL_ARL);
        data.put("companyMotto", Constant.COMPANY_MOTTO);
        data.put("image" , "<div style=\"background-image: url(\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAG0AAAApCAYAAAA/MacsAAAACXBIWXMAAAsTAAALEwEAmpwYAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAASJSURBVHgB7ZpBchpHFIbf68FC2ZETZDiBpZUG5FTGJzA+gdAJwIuUliGrlLKRcgLkE0Q5gceVSJrKJvY+VXAE7QxG9PPrASGYaaMeNMNMlfurQoKmZ5rqv9/r914PgMVisVg0IOTM4ARckFC7E1BDBNcZwWX9HG7BsjEVyJBBF2rTXWghiT0B9BOvCZebayDmAxG/qjLgv1a0J/Bk0ZRQUBVHrEiLRfIduv8mdyP+ZtlYtEisHdFhbbqgrMmKtDVSi5YUy7JtUonGQYUPIPr81gVLYQjTjoMTccbd34EVrHAetbRZoIF/8lsfSoDneS46MIi3V5/tfh8EgVFU6jW9Hqcfv5j0RcAPRDAUSJfTKbwPw3CY5r587XF4HV5Ahqy1tCjHqirrQh/KggM9XfPo86gLOUBAe4DUkgAX6NB/zaZnJHaefFW0SLCZO9yDkhBZGcCR7jtE6vi+n3NghDVC6DUPvT4UyBpLE8olulAmxDoXjbW8rC0Op6Jt5QqhILSizYKO8ljYPWxla12TsjbYELX33FyFuPxS+yQI+ZpVGurGyt+y9SRE+/9np83/trJi08Aru82qucttaqJXe2Gt2Tx4BRmhApubv/+9rO6M9lVAEh9rPP7UhgJYEU3tY46gwjdaHXErYxcVzKOyYKUdMfMFFwQfbqdSvo23o8DnUAArohGJHpQwD/NeeH7cyhyO5tR/KemvWHc/6p8x6MQtrTgWoikr4xzjCMoIQTvWMry6CqOV/111fMEdVvIzJMjcWyDK0pTsFqLNrcwQGvIFW1l5ujCf97KFq1KuC5Y+z/HVdZAhJEUr2UYfoQAi0cytTK1o+bJ+SvX677TP7+u5i6dLpuXMNS5+lcDLeBfebzLZ21SE2Dg8ONPlh0TJcbdBVMaSILomRUghqPvDbw8bf/0UhoMTes1TNIAc0FkZf764iZWSwn/CoHHoBbBcakN5xBPeMy1tqRCe7xEbiyPEyWhPd+yk+x3bIhKNBTMKk+UdJNzBTLgoj3EhY3jzb82Oux8gwI+6QAMlBFytWGpfJNs9MBstkZdSbOwlhjvPdt9AQVRm5SrDCRdbfkyAqJNc5HSGmrkkzRnsPAE+N7U2E5SFKcGyvGdaKlPp+JybQdnQJdPpwdpkMlJe5C1kAe9h19c3x1AwAgWVrlyleKxkZQpX59tmPfENTaF+/7qj6X6ifMXV/jxywLRUBNDzsj3fEU0MJaws4FD//WPXCsRX0XHKA1GyrYKVddcR0W38rIyvO2ZX/G65jT/32eXuF+oe54+5lQqU2IHYxsWr/zg0iNZ4ogPNRCurDSAlUVT64uAPdovLhWh3PPmk7mcUiHAq1W+YHeUMuUhdN+gX5WkulIgoKUZaSWSjOqNheK0mOlnc3by0Va2Me8kqP3YbPzZaUBDGz4hsDU0yfV9nNEVSoh6prHejSVYVFxKQDD6k7GdddTGlUj+VT97Q+B5GZv0YXzmZXtQZTdndGZ2PJ9WOih4XjSmT7WWU9XI0++vq8x9YQweU23sJFovFYrFYLBaLxWKxWCyWnPkC63euznh7320AAAAASUVORK5CYII=\");\"</div>");

        List<MultipartFile> attachments = new ArrayList<>();

        // Generar certificado afiliacion
        FindAffiliateReqDTO requestCertificate = new FindAffiliateReqDTO();
        requestCertificate.setIdAffiliate(idAffiliate.intValue());
        requestCertificate.setDocumentType(affiliation.getIdentificationDocumentType());
        requestCertificate.setDocumentNumber(affiliation.getIdentificationDocumentNumber());
        requestCertificate.setAffiliationType(affiliation.getTypeAffiliation());
        String base64certificate = certificateService.createAndGenerateCertificate(requestCertificate);
        MultipartFile multipartFileCertificate = convertStringToMultipartfile(base64certificate, "Certificado_afiliacion_"+affiliation.getIdentificationDocumentNumber()+".pdf");
        attachments.add(multipartFileCertificate);

        // Generar formulario
        String base64Form = webClient.generateFormAffiliate(idAffiliate);
        MultipartFile multipartFileForm = convertStringToMultipartfile(base64Form, "Formulario_afiliacion_"+affiliation.getIdentificationDocumentNumber()+".pdf");
        attachments.add(multipartFileForm);

        sendEmailWithAttachment(data, Constant.TEMPLANTE_EMAIL_WELCOME, affiliation.getEmail(), attachments);
    }

    private void sendEmail(Map<String, Object> data, String template, String email){

        EmailDataDTO emailDataDTO = new EmailDataDTO();

        emailDataDTO.setDestinatario(email);
        emailDataDTO.setPlantilla(template);
        emailDataDTO.setDatos(data);

        try {
            emailService.sendSimpleMessage(emailDataDTO, data.get(Constant.EMAIL_SUBJECT_NAME).toString());
        }catch (Exception io){
            throw new IllegalStateException(Constant.USER_NOT_FOUND_IN_DATA_BASE);
        }
    }

    private Map<String, Object> dataAffiliated(Affiliation affiliation){

        Map<String, Object> data = new HashMap<>();

        String affair = Constant.AFFAIR_EMAIL_REJECT_DOCUMENTS
                .concat(" [CC - ")
                .concat(affiliation.getIdentificationDocumentNumber())
                .concat("] - [Radicado - ").concat(affiliation.getFiledNumber()).concat(" ] << ")
                .concat(Constant.NAME_ARL)
                .concat(" >>");

        data.put("user", affiliation.getFirstName().concat(" ").concat(affiliation.getSurname()));
        data.put("firstName", affiliation.getFirstName());
        data.put("secondName", (affiliation.getSecondName() != null ? affiliation.getSecondName()  : ""));
        data.put("surname", affiliation.getSurname());
        data.put("secondSurname", (affiliation.getSecondSurname() != null ? affiliation.getSecondSurname() : ""));
        data.put(Constant.EMAIL_SUBJECT_NAME, affair);
        data.put("nameARL", Constant.NAME_ARL);

        return data;
    }

    private void sendEmailWithAttachment(Map<String, Object> data, String template, String email,
                                         List<MultipartFile> adjuntos){

        EmailDataDTO emailDataDTO = new EmailDataDTO();

        emailDataDTO.setDestinatario(email);
        emailDataDTO.setPlantilla(template);
        emailDataDTO.setDatos(data);
        emailDataDTO.setAdjuntos(adjuntos);

        try {
            emailService.sendManyFilesMessage(emailDataDTO, data.get(Constant.EMAIL_SUBJECT_NAME).toString());
        }catch (Exception io){
            throw new IllegalStateException(Constant.USER_NOT_FOUND_IN_DATA_BASE);
        }
    }

    private MultipartFile convertStringToMultipartfile(String base64String, String fileName){
        // Decodificar el string base64 a un arreglo de bytes
        byte[] decodedBytes = Base64.getDecoder().decode(base64String);

        // Crear un FileItem usando el contenido decodificado
        FileItem fileItem = new DiskFileItem(
                fileName,                       // Nombre del archivo
                "application/octet-stream",     // Tipo de contenido
                false,                          // No es un campo de formulario
                fileName,                       // Nombre original del archivo
                decodedBytes.length,            // Tamaño del archivo
                null                            // Repositorio temporal (null para in-memory)
        );

        try {
            // Escribir los bytes decodificados en el FileItem
            IOUtils.copy(new ByteArrayInputStream(decodedBytes), fileItem.getOutputStream());
        } catch (Exception e) {
            throw new RuntimeException("Error creando MultipartFile", e);
        }

        // Crear el MultipartFile usando el FileItem
        MultipartFile multipartFile = null; //new CommonsMultipartFile(fileItem);

        return multipartFile;
    }

}

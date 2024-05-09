package com.gal.afiliaciones.infrastructure.utils;


import com.gal.afiliaciones.infrastructure.dto.otp.email.EmailDataDTO;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Properties;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender emailSender;
    private String correoPorDefecto = "no_reply_positiva@yopmail.com";
    public void sendSimpleMessage(String to, String subject, String text) {

    }

    public void sendSimpleMessage(EmailDataDTO emailDataDTO, String asunto) throws MessagingException, IOException {
        MimeMessage mimeMessage = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

        // Leer el contenido de la plantilla de correo electrónico desde el archivo
        Resource resource = new ClassPathResource("templates/"+emailDataDTO.getPlantilla());
        String templateContent = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        // Reemplazar los marcadores de posición en la plantilla con los datos proporcionados
        String mensaje = EmailUtils.replaceTemplatePlaceholders(templateContent, emailDataDTO.getDatos());

        // Adjuntar el archivo al correo electrónico
        if (emailDataDTO.getAdjunto() != null && emailDataDTO.getAdjunto().length > 0) {
            Object idRadicado = emailDataDTO.getDatos().get("idRadicado");
            String nombreFile;

            if(idRadicado != null && !idRadicado.toString().isEmpty()){
                nombreFile = idRadicado.toString() + ".pdf";
            }else {
                nombreFile = "Informe.pdf";
            }

            helper.addAttachment(nombreFile, new ByteArrayResource(emailDataDTO.getAdjunto()));
        }

        helper.setTo(emailDataDTO.getDestinatario());
        helper.setSubject(asunto);
        helper.setText(mensaje, true);

        emailSender.send(mimeMessage);
    }

    public void sendManyFilesMessage(EmailDataDTO emailDataDTO,String asunto) throws MessagingException, IOException {
        MimeMessage mimeMessage = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
        JavaMailSenderImpl javaMailSenderImpl = (JavaMailSenderImpl) emailSender;
        Properties javaMailProperties = javaMailSenderImpl.getJavaMailProperties();
        javaMailProperties.setProperty("mail.smtp.message.size", "10485760");

        // Leer el contenido de la plantilla de correo electrónico desde el archivo
        Resource resource = new ClassPathResource("templates/"+emailDataDTO.getPlantilla());
        String templateContent = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        // Reemplazar los marcadores de posición en la plantilla con los datos proporcionados
        String mensaje = EmailUtils.replaceTemplatePlaceholders(templateContent, emailDataDTO.getDatos());

        // Adjuntar el archivo al correo electrónico
        if (emailDataDTO.getAdjuntos() != null && !emailDataDTO.getAdjuntos().isEmpty()) {
            for(MultipartFile file : emailDataDTO.getAdjuntos()){
                String nombreFile = file.getOriginalFilename();
                helper.addAttachment(nombreFile, new ByteArrayResource(file.getBytes()));
            }

        }

        helper.setTo(emailDataDTO.getDestinatario());
        helper.setSubject(asunto);
        helper.setText(mensaje, true);
        if(emailDataDTO.getConcopia()!=null && emailDataDTO.getConcopia().length>0 && !emailDataDTO.getConcopia()[0].equals("")){
            helper.setCc(emailDataDTO.getConcopia());
        }
        helper.setFrom(Optional.ofNullable(emailDataDTO.getDe()).orElse(correoPorDefecto));

        emailSender.send(mimeMessage);
    }

}
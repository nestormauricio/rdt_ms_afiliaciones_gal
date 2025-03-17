package com.gal.afiliaciones.config.interceptor;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class LogTransactionInterceptor implements HandlerInterceptor {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd_HH:mm:ss");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Asigna valores predeterminados o extrae datos del contexto de seguridad o de la sesión.
        MDC.put("usuario", (request.getUserPrincipal() != null) ? request.getUserPrincipal().getName() : "Sistema");
        MDC.put("fecha_ejecucion", LocalDateTime.now().format(FORMATTER));
        // Por ejemplo, el evento puede ser la URL solicitada
        MDC.put("evento", request.getRequestURI());
        // Inicialmente, se puede dejar la respuesta y detalle vacíos
        MDC.put("respuesta", "");
        MDC.put("detalle", "");
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // Completa la información con la respuesta y detalle
        MDC.put("respuesta", String.valueOf(response.getStatus()));
        if (ex != null) {
            MDC.put("detalle", ex.getMessage());
        } else {
            MDC.put("detalle", "Operación exitosa");
        }
        // Limpia el MDC para evitar contaminación entre peticiones
        MDC.clear();
    }
}
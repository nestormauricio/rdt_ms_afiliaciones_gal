package com.gal.afiliaciones.config.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfiguration implements WebSocketMessageBrokerConfigurer {
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic", "/notificationInterviewWeb");
        registry.setApplicationDestinationPrefixes("/app", "/notification");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/websocket")
                .setAllowedOrigins("http://localhost:9000", "http://bsgaldev-application-env-1.eba-6kd3ipnc.us-east-1.elasticbeanstalk.com", "http://bsgalqa-application-env-1-env.eba-2iwpjkpi.us-east-1.elasticbeanstalk.com")
                .withSockJS();

    }
}

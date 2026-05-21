package com.emergencies.server.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuración de WebSocket para notificaciones en tiempo real.
 * Requisitos: RF-41, RF-42 (actualizaciones en tiempo real).
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Broker simple en memoria para enviar mensajes a los clientes
        registry.enableSimpleBroker("/topic", "/queue");
        
        // Prefijo para mensajes desde clientes al servidor
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint WebSocket accesible desde los clientes
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")  // En producción, especificar orígenes concretos
                .withSockJS();  // Fallback a SockJS si WebSocket no está disponible
    }
}

package com.emergencies.server.service;

import com.emergencies.server.model.Patient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

/**
 * Servicio de notificaciones en tiempo real vía WebSocket.
 * Requisitos: RF-41, RF-42 (actualizaciones en tiempo real).
 */
@Component
public class WebSocketService {

    private static final Logger log = LoggerFactory.getLogger(WebSocketService.class);

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Notificar nuevo paciente registrado.
     */
    public void notificarNuevoPaciente(Patient paciente) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "NUEVO_PACIENTE");
        mensaje.put("pacienteId", paciente.getId());
        mensaje.put("nombre", paciente.getNombre() + " " + paciente.getApellidos());
        
        enviar("/topic/pacientes", mensaje);
    }

    /**
     * Notificar triaje asignado.
     */
    public void notificarTriajeAsignado(Patient paciente) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "TRIAJE_ASIGNADO");
        mensaje.put("pacienteId", paciente.getId());
        mensaje.put("nivelMts", paciente.getNivelTriaje());
        
        enviar("/topic/pacientes", mensaje);
    }

    /**
     * Notificar triaje modificado.
     */
    public void notificarTriajeModificado(Patient paciente) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "TRIAJE_MODIFICADO");
        mensaje.put("pacienteId", paciente.getId());
        mensaje.put("nivelMts", paciente.getNivelTriaje());
        
        enviar("/topic/pacientes", mensaje);
    }

    /**
     * Notificar alta de paciente.
     */
    public void notificarAlta(Patient paciente) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "ALTA_REGISTRADA");
        mensaje.put("pacienteId", paciente.getId());
        mensaje.put("tipoAlta", paciente.getTipoAlta());
        
        enviar("/topic/pacientes", mensaje);
    }

    /**
     * Notificar cambio de estado de cama.
     */
    public void notificarCambioEstadoCama(Long camaId, String identificador, String nuevoEstado) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "CAMBIO_ESTADO_CAMA");
        mensaje.put("camaId", camaId);
        mensaje.put("identificador", identificador);
        mensaje.put("estado", nuevoEstado);
        
        enviar("/topic/camas", mensaje);
    }

    /**
     * Notificar actualización de prueba diagnóstica.
     */
    public void notificarActualizacionPrueba(Long pruebaId, String nuevoEstado) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "ACTUALIZACION_PRUEBA");
        mensaje.put("pruebaId", pruebaId);
        mensaje.put("estado", nuevoEstado);
        
        enviar("/topic/pruebas", mensaje);
    }

    /**
     * Notificar reasignación de turno completada.
     */
    public void notificarReasignacionTurno(int pacientesReasignados, String turnoSaliente, String turnoEntrante) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "REASIGNACION_TURNO");
        mensaje.put("pacientesReasignados", pacientesReasignados);
        mensaje.put("turnoSaliente", turnoSaliente);
        mensaje.put("turnoEntrante", turnoEntrante);
        
        enviar("/topic/sistema", mensaje);
    }

    /**
     * Notificar alerta de tiempo de espera (RF-09).
     */
    public void notificarAlertaEspera(Long pacienteId, String nombrePaciente, String nivelMts) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "ALERTA_ESPERA");
        mensaje.put("pacienteId", pacienteId);
        mensaje.put("nombrePaciente", nombrePaciente);
        mensaje.put("nivelMts", nivelMts);
        
        enviar("/topic/alertas", mensaje);
    }

    /**
     * Actualizar estadísticas en tiempo real.
     */
    public void notificarActualizacionEstadisticas() {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "ACTUALIZACION_ESTADISTICAS");
        mensaje.put("timestamp", System.currentTimeMillis());
        
        enviar("/topic/estadisticas", mensaje);
    }

    private void enviar(String destino, Object mensaje) {
        try {
            messagingTemplate.convertAndSend(destino, mensaje);
            log.debug("Mensaje WebSocket enviado: destino={}", destino);
        } catch (Exception e) {
            log.error("Error enviando mensaje WebSocket: {}", e.getMessage(), e);
        }
    }
}

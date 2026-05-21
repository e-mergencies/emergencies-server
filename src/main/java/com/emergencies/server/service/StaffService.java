package com.emergencies.server.service;

import com.emergencies.server.dto.StaffDto;
import com.emergencies.server.enums.WorkTurns;
import com.emergencies.server.model.MedicalStaff;
import com.emergencies.server.model.Patient;
import com.emergencies.server.repository.MedicalStaffRepository;
import com.emergencies.server.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StaffService {

    private final MedicalStaffRepository medicalStaffRepository;
    private final PatientRepository patientRepository;

    public StaffService(MedicalStaffRepository medicalStaffRepository,
                        PatientRepository patientRepository) {
        this.medicalStaffRepository = medicalStaffRepository;
        this.patientRepository = patientRepository;
    }

    /**
     * Determina el turno actual según la hora.
     * - 08:00 a 14:59 → MANANA
     * - 15:00 a 21:59 → TARDE
     * - 22:00 a 07:59 → NOCHE
     */
    private WorkTurns determinarTurnoActual() {
        LocalTime ahora = LocalTime.now();
        int hora = ahora.getHour();

        if (hora >= 8 && hora < 15) {
            return WorkTurns.MANANA;
        } else if (hora >= 15 && hora < 22) {
            return WorkTurns.TARDE;
        } else {
            return WorkTurns.NOCHE;
        }
    }

    /**
     * Obtiene el personal del turno actual (detectado automáticamente).
     */
    public List<StaffDto.ProfesionalDto> obtenerPersonalDelTurnoActual() {
        WorkTurns turnoActual = determinarTurnoActual();
        return obtenerPersonalPorTurno(turnoActual);
    }

    /**
     * Obtiene el personal de un turno específico.
     */
    public List<StaffDto.ProfesionalDto> obtenerPersonalPorTurno(WorkTurns turno) {
        List<MedicalStaff> personal = medicalStaffRepository.findByTurnoActualWithUsuario(turno);
        List<Patient> pacientesActivos = patientRepository.findByActivoTrue();

        return personal.stream()
                .map(ms -> {
                    String nombreCompleto = ms.getUsuario().getNombreCompleto();
                    String[] partes = nombreCompleto.split(" ", 2);
                    String nombre = partes.length > 0 ? partes[0] : nombreCompleto;
                    String apellidos = partes.length > 1 ? partes[1] : "";

                    int pacientesAsignados = contarPacientes(ms, pacientesActivos);
                    String zonaAsignada = determinarZona(pacientesAsignados);

                    return new StaffDto.ProfesionalDto(
                            ms.getId(),
                            nombre,
                            apellidos,
                            ms.getUsuario().getRol().name(),
                            ms.getEspecialidad(),
                            ms.getTurnoActual().name(),
                            ms.getEstado().name(),
                            pacientesAsignados,
                            zonaAsignada
                    );
                })
                .collect(Collectors.toList());
    }

    private int contarPacientes(MedicalStaff ms, List<Patient> pacientesActivos) {
        String rol = ms.getUsuario().getRol().name();

        if ("MEDICO".equals(rol)) {
            return (int) pacientesActivos.stream()
                    .filter(p -> p.getMedico() != null && p.getMedico().getId().equals(ms.getId()))
                    .count();
        } else if ("ENFERMERO".equals(rol)) {
            return (int) pacientesActivos.stream()
                    .filter(p -> p.getEnfermero() != null && p.getEnfermero().getId().equals(ms.getId()))
                    .count();
        }

        return 0;
    }

    private String determinarZona(int pacientes) {
        if (pacientes == 0) return "Disponible";
        if (pacientes <= 2) return "General";
        if (pacientes <= 4) return "Observación";
        return "Críticos";
    }
}

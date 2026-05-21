package com.emergencies.server.config;

import com.emergencies.server.enums.*;
import com.emergencies.server.model.HospitalBeds;
import com.emergencies.server.model.MedicalStaff;
import com.emergencies.server.model.User;
import com.emergencies.server.repository.BedRepository;
import com.emergencies.server.repository.MedicalStaffRepository;
import com.emergencies.server.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Inicialización de datos de prueba para desarrollo.
 * Crea usuarios, profesionales y camas al iniciar la aplicación.
 */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initData(UserRepository usuarioRepo, MedicalStaffRepository profesionalRepo, BedRepository camaRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            // Verificar si ya existen datos
            if (usuarioRepo.count() > 0) {
                log.info("Datos ya inicializados, omitiendo...");
                return;
            }

            log.info("═══════════════════════════════════════════════════════");
            log.info("INICIALIZANDO DATOS DE PRUEBA...");
            log.info("═══════════════════════════════════════════════════════");

            // ── USUARIOS ──
            String password = passwordEncoder.encode("admin123");

            User admin = User.builder()
                    .username("admin")
                    .passwordHash(password)
                    .rol(UserRol.ADMINISTRADOR)
                    .nombreCompleto("Administrador Sistema")
                    .activo(true)
                    .build();
            usuarioRepo.save(admin);

            User admision = User.builder()
                    .username("admision")
                    .passwordHash(password)
                    .rol(UserRol.ADMISION)
                    .nombreCompleto("Personal Admisión")
                    .activo(true)
                    .build();
            usuarioRepo.save(admision);

            User medico1 = User.builder()
                    .username("drgarcia")
                    .passwordHash(password)
                    .rol(UserRol.MEDICO)
                    .nombreCompleto("Dr. Juan García")
                    .activo(true)
                    .build();
            usuarioRepo.save(medico1);

            User medico2 = User.builder()
                    .username("dralopez")
                    .passwordHash(password)
                    .rol(UserRol.MEDICO)
                    .nombreCompleto("Dra. María López")
                    .activo(true)
                    .build();
            usuarioRepo.save(medico2);

            User enfermera1 = User.builder()
                    .username("enfmartinez")
                    .passwordHash(password)
                    .rol(UserRol.ENFERMERO)
                    .nombreCompleto("Ana Martínez")
                    .activo(true)
                    .build();
            usuarioRepo.save(enfermera1);

            User enfermera2 = User.builder()
                    .username("enfsanchez")
                    .passwordHash(password)
                    .rol(UserRol.ENFERMERO)
                    .nombreCompleto("Pedro Sánchez")
                    .activo(true)
                    .build();
            usuarioRepo.save(enfermera2);

            User jefe = User.builder()
                    .username("jefe")
                    .passwordHash(password)
                    .rol(UserRol.JEFE_GUARDIA)
                    .nombreCompleto("Jefe de Guardia")
                    .activo(true)
                    .build();
            usuarioRepo.save(jefe);

            log.info("✓ Usuarios creados: 7");

            // ── PROFESIONALES SANITARIOS ──
            MedicalStaff prof1 = MedicalStaff.builder()
                    .usuario(medico1)
                    .tipoProfesional(UserRol.MEDICO)
                    .especialidad("Medicina Interna")
                    .numeroColegial("28001234")
                    .turnoActual(WorkTurns.MANANA)
                    .estado(ProfesionalState.ACTIVO)
                    .build();
            profesionalRepo.save(prof1);

            MedicalStaff prof2 = MedicalStaff.builder()
                    .usuario(medico2)
                    .tipoProfesional(UserRol.MEDICO)
                    .especialidad("Urgencias")
                    .numeroColegial("28005678")
                    .turnoActual(WorkTurns.TARDE)
                    .estado(ProfesionalState.ACTIVO)
                    .build();
            profesionalRepo.save(prof2);

            MedicalStaff prof3 = MedicalStaff.builder()
                    .usuario(enfermera1)
                    .tipoProfesional(UserRol.ENFERMERO)
                    .numeroColegial("28009012")
                    .turnoActual(WorkTurns.MANANA)
                    .estado(ProfesionalState.ACTIVO)
                    .build();
            profesionalRepo.save(prof3);

            MedicalStaff prof4 = MedicalStaff.builder()
                    .usuario(enfermera2)
                    .tipoProfesional(UserRol.ENFERMERO)
                    .numeroColegial("28003456")
                    .turnoActual(WorkTurns.TARDE)
                    .estado(ProfesionalState.ACTIVO)
                    .build();
            profesionalRepo.save(prof4);

            log.info("✓ Profesionales creados: 4");

            // ── CAMAS / BOXES ──
            for (int i = 1; i <= 5; i++) {
                camaRepo.save(HospitalBeds.builder()
                        .identificador("BOX-0" + i)
                        .tipo(BedType.BOX_ATENCION)
                        .ubicacion("Zona A")
                        .estado(BedStatus.LIBRE)
                        .activa(true)
                        .build());
            }

            for (int i = 1; i <= 10; i++) {
                camaRepo.save(HospitalBeds.builder()
                        .identificador("OBS-" + String.format("%02d", i))
                        .tipo(BedType.CAMA_OBSERVACION)
                        .ubicacion("Zona B")
                        .estado(BedStatus.LIBRE)
                        .activa(true)
                        .build());
            }

            for (int i = 1; i <= 3; i++) {
                camaRepo.save(HospitalBeds.builder()
                        .identificador("SEA-0" + i)
                        .tipo(BedType.SALA_ESPERA_ASISTIDA)
                        .ubicacion("Sala Espera")
                        .estado(BedStatus.LIBRE)
                        .activa(true)
                        .build());
            }

            log.info("✓ Camas creadas: 18");

            log.info("═══════════════════════════════════════════════════════");
            log.info("DATOS DE PRUEBA INICIALIZADOS CORRECTAMENTE");
            log.info("Usuario/Password por defecto: admin/admin123");
            log.info("═══════════════════════════════════════════════════════");
        };
    }
}

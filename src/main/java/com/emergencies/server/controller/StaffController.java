package com.emergencies.server.controller;

import com.emergencies.server.dto.StaffDto;
import com.emergencies.server.service.StaffService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping("/working")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<StaffDto.ProfesionalDto>> obtenerPersonalActivo() {
        List<StaffDto.ProfesionalDto> personal = staffService.obtenerPersonalDelTurnoActual();
        return ResponseEntity.ok(personal);
    }
}

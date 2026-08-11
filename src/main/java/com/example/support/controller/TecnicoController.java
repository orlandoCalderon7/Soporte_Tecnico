package com.example.support.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tecnico")
@Tag(name = "Técnico", description = "Endpoints solo para técnicos")
public class TecnicoController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('TECNICO')")
    @Operation(summary = "Dashboard del técnico (solo TECNICO)")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<?> dashboardTecnico() {
        return ResponseEntity.ok(new DashboardResponse(
            "Bienvenido al dashboard de técnico",
            "Solo usuarios con rol TECNICO pueden acceder aquí"
        ));
    }

    @GetMapping("/solicitudes")
    @PreAuthorize("hasRole('TECNICO')")
    @Operation(summary = "Ver solicitudes asignadas (solo TECNICO)")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<?> verSolicitudes() {
        return ResponseEntity.ok(new DashboardResponse(
            "Solicitudes asignadas",
            "Aquí aparecen las solicitudes para resolver"
        ));
    }

    static class DashboardResponse {
        public String titulo;
        public String descripcion;

        public DashboardResponse(String titulo, String descripcion) {
            this.titulo = titulo;
            this.descripcion = descripcion;
        }
    }
}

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
@RequestMapping("/api/cliente")
@Tag(name = "Cliente", description = "Endpoints solo para clientes")
public class ClienteController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Dashboard del cliente (solo CLIENTE)")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<?> dashboardCliente() {
        return ResponseEntity.ok(new DashboardResponse(
            "Bienvenido al dashboard de cliente",
            "Solo usuarios con rol CLIENTE pueden acceder aquí"
        ));
    }

    @GetMapping("/mis-solicitudes")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Ver mis solicitudes (solo CLIENTE)")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<?> misSolicitudes() {
        return ResponseEntity.ok(new DashboardResponse(
            "Mis solicitudes",
            "Aquí aparecen tus solicitudes de soporte"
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

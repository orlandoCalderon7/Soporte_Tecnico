package com.example.support.controller;

import com.example.support.dto.SolicitudDTO;
import com.example.support.model.Solicitud;
import com.example.support.model.Usuario;
import com.example.support.model.EstadoSolicitud;
import com.example.support.repository.SolicitudRepository;
import com.example.support.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/solicitudes")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Solicitudes", description = "Gestión de solicitudes de soporte")
public class SolicitudController {

    @Autowired
    private SolicitudRepository solicitudRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/mis-solicitudes")
    @PreAuthorize("hasRole('CLIENTE') or hasRole('TECNICO') or hasRole('ADMIN')")
    @Operation(summary = "Ver mis solicitudes", description = "Obtiene todas las solicitudes del cliente autenticado")
    public ResponseEntity<?> misSolicitudes(Authentication authentication) {
        try {
            Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

            List<Solicitud> solicitudes = solicitudRepository.findByClienteId(usuario.getId());
            List<SolicitudDTO> dtos = solicitudes.stream().map(this::convertToDTO).toList();
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/mis-asignaciones")
    @PreAuthorize("hasRole('TECNICO') or hasRole('ADMIN')")
    @Operation(summary = "Ver mis asignaciones", description = "Obtiene todas las solicitudes asignadas al técnico")
    public ResponseEntity<?> misAsignaciones(Authentication authentication) {
        try {
            Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

            List<Solicitud> solicitudes = solicitudRepository.findByTecnicoId(usuario.getId());
            List<SolicitudDTO> dtos = solicitudes.stream().map(this::convertToDTO).toList();
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener todas las solicitudes", description = "Obtiene todas las solicitudes (solo admin)")
    public ResponseEntity<?> obtenerTodas() {
        try {
            List<Solicitud> solicitudes = solicitudRepository.findAll();
            List<SolicitudDTO> dtos = solicitudes.stream().map(this::convertToDTO).toList();
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE') or hasRole('ADMIN')")
    @Operation(summary = "Crear solicitud", description = "Crea una nueva solicitud de soporte")
    public ResponseEntity<?> crearSolicitud(
            @RequestBody SolicitudDTO solicitudDTO,
            Authentication authentication) {
        try {
            Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

            Solicitud solicitud = new Solicitud();
            solicitud.setTitulo(solicitudDTO.getTitulo());
            solicitud.setDescripcion(solicitudDTO.getDescripcion());
            solicitud.setPrioridad(solicitudDTO.getPrioridad());
            solicitud.setEstado(EstadoSolicitud.NUEVA);
            solicitud.setCliente(usuario);

            Solicitud guardada = solicitudRepository.save(solicitud);
            return ResponseEntity.ok(convertToDTO(guardada));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener solicitud", description = "Obtiene los detalles de una solicitud específica")
    public ResponseEntity<?> obtenerSolicitud(@PathVariable Long id) {
        try {
            Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada"));
            return ResponseEntity.ok(convertToDTO(solicitud));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasRole('TECNICO') or hasRole('ADMIN')")
    @Operation(summary = "Actualizar estado", description = "Actualiza el estado de una solicitud")
    public ResponseEntity<?> actualizarEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada"));

            String estadoStr = request.get("estado");
            solicitud.setEstado(EstadoSolicitud.valueOf(estadoStr));
            Solicitud actualizada = solicitudRepository.save(solicitud);
            return ResponseEntity.ok(convertToDTO(actualizada));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/observaciones")
    @PreAuthorize("hasRole('TECNICO') or hasRole('ADMIN')")
    @Operation(summary = "Agregar observaciones", description = "Agrega observaciones a una solicitud")
    public ResponseEntity<?> agregarObservaciones(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrado"));

            solicitud.setObservaciones(request.get("observaciones"));
            Solicitud actualizada = solicitudRepository.save(solicitud);
            return ResponseEntity.ok(convertToDTO(actualizada));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/asignar-tecnico")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Asignar técnico", description = "Asigna un técnico a una solicitud")
    public ResponseEntity<?> asignarTecnico(
            @PathVariable Long id,
            @RequestBody Map<String, Long> request) {
        try {
            Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada"));

            Long tecnicoId = request.get("tecnicoId");
            Usuario tecnico = usuarioRepository.findById(tecnicoId)
                .orElseThrow(() -> new IllegalArgumentException("Técnico no encontrado"));

            solicitud.setTecnico(tecnico);
            Solicitud actualizada = solicitudRepository.save(solicitud);
            return ResponseEntity.ok(convertToDTO(actualizada));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CLIENTE') or hasRole('ADMIN')")
    @Operation(summary = "Eliminar solicitud", description = "Elimina una solicitud")
    public ResponseEntity<?> eliminarSolicitud(@PathVariable Long id) {
        try {
            solicitudRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    private SolicitudDTO convertToDTO(Solicitud solicitud) {
        SolicitudDTO dto = new SolicitudDTO();
        dto.setId(solicitud.getId());
        dto.setTitulo(solicitud.getTitulo());
        dto.setDescripcion(solicitud.getDescripcion());
        dto.setEstado(solicitud.getEstado() != null ? solicitud.getEstado().toString() : "NUEVA");
        dto.setPrioridad(solicitud.getPrioridad());
        dto.setObservaciones(solicitud.getObservaciones());
        dto.setFechaCreacion(solicitud.getFechaCreacion());
        dto.setFechaActualizacion(solicitud.getFechaActualizacion());
        
        // Agregar información del cliente
        if (solicitud.getCliente() != null) {
            dto.setClienteId(solicitud.getCliente().getId());
            dto.setClienteUsername(solicitud.getCliente().getUsername());
        }
        
        // Agregar información del técnico
        if (solicitud.getTecnico() != null) {
            dto.setTecnicoId(solicitud.getTecnico().getId());
            dto.setTecnicoUsername(solicitud.getTecnico().getUsername());
        }
        
        return dto;
    }
}

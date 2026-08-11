package com.example.support.controller;

import com.example.support.dto.RegistroDTO;
import com.example.support.dto.SolicitudDTO;
import com.example.support.model.Usuario;
import com.example.support.model.Rol;
import com.example.support.model.Solicitud;
import com.example.support.repository.UsuarioRepository;
import com.example.support.repository.RolRepository;
import com.example.support.repository.SolicitudRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Administración", description = "Endpoints exclusivos para administradores")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private SolicitudRepository solicitudRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ============================================
    //  GESTIÓN DE USUARIOS
    // ============================================

    @PostMapping("/usuarios/registrar")
    @Operation(summary = "Registrar usuario", description = "ADMIN registra un nuevo usuario con rol específico")
    public ResponseEntity<?> registrarUsuario(@Valid @RequestBody RegistroDTO registroDTO) {
        try {
            if (usuarioRepository.existsByUsername(registroDTO.getUsername())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "El usuario ya existe"));
            }

            if (usuarioRepository.existsByEmail(registroDTO.getEmail())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "El email ya está registrado"));
            }

            Usuario usuario = new Usuario();
            usuario.setUsername(registroDTO.getUsername());
            usuario.setEmail(registroDTO.getEmail());
            usuario.setPassword(passwordEncoder.encode(registroDTO.getPassword()));
            usuario.setNombre(registroDTO.getNombre());        
            usuario.setApellido(registroDTO.getApellido());    
            usuario.setActivo(true);

            String rolNombre = registroDTO.getRol() != null ? registroDTO.getRol() : "CLIENTE";
            Rol rol = rolRepository.findByNombre(rolNombre)
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado: " + rolNombre));

            Set<Rol> roles = new HashSet<>();
            roles.add(rol);
            usuario.setRoles(roles);

            Usuario usuarioGuardado = usuarioRepository.save(usuario);

            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "id", usuarioGuardado.getId(),
                    "username", usuarioGuardado.getUsername(),
                    "email", usuarioGuardado.getEmail(),
                    "nombre", usuarioGuardado.getNombre(),     
                    "apellido", usuarioGuardado.getApellido(), 
                    "rol", rolNombre,
                    "mensaje", "Usuario registrado exitosamente"
                ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al registrar usuario: " + e.getMessage()));
        }
    }


    @PostMapping("/tecnicos")
    @Operation(summary = "Registrar técnico", description = "ADMIN registra un nuevo técnico")
    public ResponseEntity<?> registrarTecnico(@Valid @RequestBody RegistroDTO registroDTO) {
        try {
            registroDTO.setRol("TECNICO");
            return registrarUsuario(registroDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al registrar técnico: " + e.getMessage()));
        }
    }

    @PostMapping("/clientes")
    @Operation(summary = "Registrar cliente", description = "ADMIN registra un nuevo cliente")
    public ResponseEntity<?> registrarCliente(@Valid @RequestBody RegistroDTO registroDTO) {
        try {
            registroDTO.setRol("CLIENTE");
            return registrarUsuario(registroDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al registrar cliente: " + e.getMessage()));
        }
    }

    @GetMapping("/usuarios")
    @Operation(summary = "Listar usuarios", description = "ADMIN obtiene lista de todos los usuarios")
    public ResponseEntity<?> listarUsuarios() {
        try {
            List<Usuario> usuarios = usuarioRepository.findAll();
            return ResponseEntity.ok(usuarios.stream()
                .map(u -> Map.of(
                    "id", u.getId(),
                    "username", u.getUsername(),
                    "email", u.getEmail(),
                    "nombre", u.getNombre() != null ? u.getNombre() : "",
                    "apellido", u.getApellido() != null ? u.getApellido() : "",
                    "activo", u.getActivo(),
                    "roles", u.getRoles().stream().map(Rol::getNombre).toList()
                ))
                .toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al listar usuarios: " + e.getMessage()));
        }
    }


    @GetMapping("/usuarios/rol/TECNICO")
    @Operation(summary = "Listar técnicos", description = "Obtiene lista de todos los técnicos")
    public ResponseEntity<?> listarTecnicos() {
        try {
            List<Usuario> usuarios = usuarioRepository.findAll();
            List<Map<String, Object>> tecnicos = usuarios.stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getNombre().equals("TECNICO")))
                .map(u -> Map.of(
                    "id", (Object) u.getId(),
                    "username", (Object) u.getUsername(),
                    "email", (Object) u.getEmail(),
                    "activo", (Object) u.getActivo()
                ))
                .toList();
            return ResponseEntity.ok(tecnicos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al listar técnicos: " + e.getMessage()));
        }
    }

    @GetMapping("/usuarios/{id}")
    @Operation(summary = "Obtener usuario", description = "ADMIN obtiene detalles de un usuario específico")
    public ResponseEntity<?> obtenerUsuario(@PathVariable Long id) {
        try {
            Optional<Usuario> usuario = usuarioRepository.findById(id);

            if (usuario.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Usuario no encontrado"));
            }

            Usuario u = usuario.get();
            return ResponseEntity.ok(Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "email", u.getEmail(),
                "activo", u.getActivo(),
                "roles", u.getRoles().stream().map(Rol::getNombre).toList()
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al obtener usuario: " + e.getMessage()));
        }
    }

    @PutMapping("/usuarios/{id}")
    @Operation(summary = "Actualizar usuario", description = "ADMIN actualiza datos de un usuario")
    public ResponseEntity<?> actualizarUsuario(@PathVariable Long id, @RequestBody Map<String, String> datos) {
        try {
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);

            if (usuarioOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Usuario no encontrado"));
            }

            Usuario usuario = usuarioOpt.get();

            if (datos.containsKey("email")) {
                usuario.setEmail(datos.get("email"));
            }
            if (datos.containsKey("activo")) {
                usuario.setActivo(Boolean.parseBoolean(datos.get("activo")));
            }

            Usuario usuarioActualizado = usuarioRepository.save(usuario);

            return ResponseEntity.ok(Map.of(
                "id", usuarioActualizado.getId(),
                "username", usuarioActualizado.getUsername(),
                "email", usuarioActualizado.getEmail(),
                "activo", usuarioActualizado.getActivo(),
                "mensaje", "Usuario actualizado exitosamente"
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al actualizar usuario: " + e.getMessage()));
        }
    }

    @DeleteMapping("/usuarios/{id}")
    @Operation(summary = "Desactivar usuario", description = "ADMIN desactiva un usuario del sistema")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        try {
            Optional<Usuario> usuario = usuarioRepository.findById(id);

            if (usuario.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Usuario no encontrado"));
            }

            Usuario u = usuario.get();
            u.setActivo(false); 
            usuarioRepository.save(u);

            return ResponseEntity.ok(Map.of(
                "mensaje", "Usuario desactivado exitosamente"
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al desactivar usuario: " + e.getMessage()));
        }
    }


    // ============================================
    //  GESTIÓN DE SOLICITUDES
    // ============================================

    @GetMapping("/solicitudes")
    @Operation(summary = "Listar todas las solicitudes", description = "ADMIN obtiene lista de todas las solicitudes del sistema")
    public ResponseEntity<?> listarSolicitudes() {
        try {
            List<Solicitud> solicitudes = solicitudRepository.findAll();
            return ResponseEntity.ok(solicitudes.stream()
                .map(this::convertToDTO)
                .toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al listar solicitudes: " + e.getMessage()));
        }
    }

    @GetMapping("/solicitudes/{id}")
    @Operation(summary = "Obtener solicitud", description = "ADMIN obtiene detalles de una solicitud específica")
    public ResponseEntity<?> obtenerSolicitud(@PathVariable Long id) {
        try {
            Optional<Solicitud> solicitud = solicitudRepository.findById(id);

            if (solicitud.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Solicitud no encontrada"));
            }

            return ResponseEntity.ok(convertToDTO(solicitud.get()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al obtener solicitud: " + e.getMessage()));
        }
    }

    @PutMapping("/solicitudes/{id}/asignar")
    @Operation(summary = "Asignar técnico", description = "ADMIN asigna un técnico a una solicitud")
    public ResponseEntity<?> asignarTecnico(@PathVariable Long id, @RequestBody Map<String, Long> request) {
        try {
            Optional<Solicitud> solicitudOpt = solicitudRepository.findById(id);

            if (solicitudOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Solicitud no encontrada"));
            }

            Long tecnicoId = request.get("tecnicoId");
            if (tecnicoId == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "tecnicoId es requerido"));
            }

            Optional<Usuario> tecnicoOpt = usuarioRepository.findById(tecnicoId);

            if (tecnicoOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Técnico no encontrado"));
            }

            Usuario tecnico = tecnicoOpt.get();

            boolean esTecnico = tecnico.getRoles().stream()
                .anyMatch(r -> r.getNombre().equals("TECNICO"));

            if (!esTecnico) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "El usuario no tiene rol de TECNICO"));
            }

            Solicitud solicitud = solicitudOpt.get();
            solicitud.setTecnico(tecnico);

            Solicitud solicitudActualizada = solicitudRepository.save(solicitud);

            return ResponseEntity.ok(Map.of(
                "id", solicitudActualizada.getId(),
                "titulo", solicitudActualizada.getTitulo(),
                "tecnicoId", solicitudActualizada.getTecnico().getId(),
                "tecnicoUsername", solicitudActualizada.getTecnico().getUsername(),
                "mensaje", "Técnico asignado exitosamente"
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al asignar técnico: " + e.getMessage()));
        }
    }

    @DeleteMapping("/solicitudes/{id}")
    @Operation(summary = "Eliminar solicitud", description = "ADMIN elimina una solicitud del sistema")
    public ResponseEntity<?> eliminarSolicitud(@PathVariable Long id) {
        try {
            Optional<Solicitud> solicitud = solicitudRepository.findById(id);

            if (solicitud.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Solicitud no encontrada"));
            }

            solicitudRepository.deleteById(id);

            return ResponseEntity.ok(Map.of(
                "mensaje", "Solicitud eliminada exitosamente"
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Error al eliminar solicitud: " + e.getMessage()));
        }
    }

    // ============================================
    //  MÉTODO AUXILIAR
    // ============================================

    private SolicitudDTO convertToDTO(Solicitud solicitud) {
        SolicitudDTO dto = new SolicitudDTO();
        dto.setId(solicitud.getId());
        dto.setTitulo(solicitud.getTitulo());
        dto.setDescripcion(solicitud.getDescripcion());
        dto.setEstado(solicitud.getEstado() != null ? solicitud.getEstado().toString() : "NUEVA");
        dto.setPrioridad(solicitud.getPrioridad());
        dto.setClienteId(solicitud.getCliente() != null ? solicitud.getCliente().getId() : null);
        dto.setClienteUsername(solicitud.getCliente() != null ? solicitud.getCliente().getUsername() : null);
        dto.setTecnicoId(solicitud.getTecnico() != null ? solicitud.getTecnico().getId() : null);
        dto.setTecnicoUsername(solicitud.getTecnico() != null ? solicitud.getTecnico().getUsername() : null);
        dto.setObservaciones(solicitud.getObservaciones());
        dto.setFechaCreacion(solicitud.getFechaCreacion());
        dto.setFechaActualizacion(solicitud.getFechaActualizacion());
        return dto;
    }
}

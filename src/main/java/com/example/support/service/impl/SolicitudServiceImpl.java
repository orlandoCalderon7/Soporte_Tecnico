package com.example.support.service.impl;

import com.example.support.exception.RecursoNoEncontradoException;
import com.example.support.model.EstadoSolicitud;
import com.example.support.model.Solicitud;
import com.example.support.model.Usuario;
import com.example.support.repository.SolicitudRepository;
import com.example.support.repository.UsuarioRepository;
import com.example.support.service.SolicitudService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SolicitudServiceImpl implements SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final UsuarioRepository usuarioRepository;

    public SolicitudServiceImpl(SolicitudRepository solicitudRepository, UsuarioRepository usuarioRepository) {
        this.solicitudRepository = solicitudRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public List<Solicitud> listarTodas() {
        return solicitudRepository.findAll();
    }

    @Override
    public Solicitud obtenerPorId(Long id) {
        return solicitudRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud no encontrada con id: " + id));
    }

    @Override
    public Solicitud crear(Solicitud solicitud) {
        // Validar que el cliente existe
        if (solicitud.getCliente() != null && solicitud.getCliente().getId() != null) {
            usuarioRepository.findById(solicitud.getCliente().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con id: " + solicitud.getCliente().getId()));
        }
        return solicitudRepository.save(solicitud);
    }

    @Override
    public Solicitud actualizar(Long id, Solicitud datos) {
        Solicitud solicitud = obtenerPorId(id);
        solicitud.setTitulo(datos.getTitulo());
        solicitud.setDescripcion(datos.getDescripcion());
        
        if (datos.getCliente() != null && datos.getCliente().getId() != null) {
            Usuario cliente = usuarioRepository.findById(datos.getCliente().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));
            solicitud.setCliente(cliente);
        }
        
        if (datos.getTecnico() != null && datos.getTecnico().getId() != null) {
            Usuario tecnico = usuarioRepository.findById(datos.getTecnico().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Técnico no encontrado"));
            solicitud.setTecnico(tecnico);
        }
        
        if (datos.getEstado() != null) {
            solicitud.setEstado(datos.getEstado());
        }
        
        if (datos.getPrioridad() != null) {
            solicitud.setPrioridad(datos.getPrioridad());
        }
        
        return solicitudRepository.save(solicitud);
    }

    @Override
    public void eliminar(Long id) {
        Solicitud solicitud = obtenerPorId(id);
        solicitudRepository.delete(solicitud);
    }

    @Override
    public Solicitud completar(Long id) {
        Solicitud solicitud = obtenerPorId(id);
        solicitud.setEstado(EstadoSolicitud.COMPLETADA);
        return solicitudRepository.save(solicitud);
    }

    @Override
    public Solicitud asignarTecnico(Long solicitudId, Long tecnicoId) {
        Solicitud solicitud = obtenerPorId(solicitudId);
        Usuario tecnico = usuarioRepository.findById(tecnicoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Técnico no encontrado con id: " + tecnicoId));
        solicitud.setTecnico(tecnico);
        return solicitudRepository.save(solicitud);
    }

    @Override
    public List<Solicitud> filtrarPorEstado(String estado) {
        EstadoSolicitud estadoEnum = EstadoSolicitud.valueOf(estado.toUpperCase());
        return solicitudRepository.findByEstado(estadoEnum);
    }
}

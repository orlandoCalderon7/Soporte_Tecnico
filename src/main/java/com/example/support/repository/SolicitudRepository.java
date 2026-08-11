package com.example.support.repository;

import com.example.support.model.Solicitud;
import com.example.support.model.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {
    List<Solicitud> findByClienteId(Long clienteId);
    List<Solicitud> findByTecnicoId(Long tecnicoId);
    List<Solicitud> findByEstado(EstadoSolicitud estado);
    List<Solicitud> findByPrioridad(String prioridad);
}

package com.example.support.service.impl;

import com.example.support.exception.RecursoNoEncontradoException;
import com.example.support.model.Tecnico;
import com.example.support.repository.TecnicoRepository;
import com.example.support.service.TecnicoService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TecnicoServiceImpl implements TecnicoService {

    private final TecnicoRepository tecnicoRepository;

    public TecnicoServiceImpl(TecnicoRepository tecnicoRepository) {
        this.tecnicoRepository = tecnicoRepository;
    }

    @Override
    public List<Tecnico> listarTodos() {
        return tecnicoRepository.findAll();
    }

    @Override
    public Tecnico obtenerPorId(Long id) {
        return tecnicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Técnico no encontrado con id: " + id));
    }

    @Override
    public Tecnico crear(Tecnico tecnico) {
        return tecnicoRepository.save(tecnico);
    }
}

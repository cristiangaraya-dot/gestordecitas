package com.grupo5.doctorya.services.impl;

import com.grupo5.doctorya.entities.Especialidad;
import com.grupo5.doctorya.repositories.IEspecialidadRepository;
import com.grupo5.doctorya.services.IEspecialidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EspecialidadServiceImpl implements IEspecialidadService {

    private final IEspecialidadRepository especialidadRepository;

    @Override
    public List<Especialidad> findAll() {
        return especialidadRepository.findAll();
    }

    @Override
    public Especialidad save(Especialidad especialidad) {
        if (especialidad.getNombre() == null || especialidad.getNombre().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo nombre es obligatorio");
        }
        if (especialidadRepository.existsByNombreIgnoreCase(especialidad.getNombre())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La especialidad ya está registrada");
        }
        especialidad.setId(null);
        return especialidadRepository.save(especialidad);
    }
}

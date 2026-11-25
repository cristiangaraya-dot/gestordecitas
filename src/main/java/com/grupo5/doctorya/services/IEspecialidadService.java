package com.grupo5.doctorya.services;

import com.grupo5.doctorya.entities.Especialidad;

import java.util.List;

public interface IEspecialidadService {

    List<Especialidad> findAll();

    Especialidad save(Especialidad especialidad);
}

package com.grupo5.doctorya.services;

import com.grupo5.doctorya.entities.Paciente;

import java.util.List;

public interface IPacienteService {

    List<Paciente> findAll();

    Paciente findById(Integer id);

    Paciente save(Paciente paciente);

    Paciente update(Integer id, Paciente paciente);

    Paciente patch(Integer id, Paciente paciente);
}

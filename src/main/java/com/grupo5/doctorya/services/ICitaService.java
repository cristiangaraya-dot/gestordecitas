package com.grupo5.doctorya.services;

import com.grupo5.doctorya.entities.Cita;

import java.time.LocalDate;
import java.util.List;

public interface ICitaService {

    List<Cita> findAll();

    List<Cita> findByPacienteId(Integer pacienteId);

    Cita findById(Integer id);

    Cita save(Cita cita);

    List<String> disponibilidad(Integer medicoId, LocalDate fecha);
}

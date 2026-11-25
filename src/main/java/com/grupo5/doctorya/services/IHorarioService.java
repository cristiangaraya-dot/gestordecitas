package com.grupo5.doctorya.services;

import com.grupo5.doctorya.entities.Horario;

import java.util.List;

public interface IHorarioService {

    List<Horario> findAll();

    List<Horario> findByMedicoId(Integer medicoId);

    Horario findById(Integer id);

    Horario save(Horario horario);

    Horario update(Integer id, Horario horario);

    void deleteById(Integer id);
}

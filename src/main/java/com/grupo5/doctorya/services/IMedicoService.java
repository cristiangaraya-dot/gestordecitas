package com.grupo5.doctorya.services;

import com.grupo5.doctorya.entities.Medico;

import java.util.List;

public interface IMedicoService {

    List<Medico> findAll();

    Medico findById(Integer id);

    Medico save(Medico medico);

    Medico update(Integer id, Medico medico);

    Medico patch(Integer id, Medico medico);
}

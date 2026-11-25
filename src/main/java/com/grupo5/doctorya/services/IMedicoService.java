package com.grupo5.doctorya.services;

import com.grupo5.doctorya.entities.Especialidad;
import com.grupo5.doctorya.entities.Medico;

import java.util.List;

public interface IMedicoService {

    List<Medico> findAll();

    List<Medico> findByEspecialidadId(Integer especialidadId);

    Medico findById(Integer id);

    Medico save(Medico medico);

    Medico update(Integer id, Medico medico);

    Medico patch(Integer id, Medico medico);

    List<Especialidad> findEspecialidades(Integer id);

    List<Especialidad> asignarEspecialidades(Integer id, List<Integer> especialidadIds);
}

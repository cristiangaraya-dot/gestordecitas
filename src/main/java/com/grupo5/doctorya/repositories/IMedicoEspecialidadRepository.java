package com.grupo5.doctorya.repositories;

import com.grupo5.doctorya.entities.MedicoEspecialidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IMedicoEspecialidadRepository extends JpaRepository<MedicoEspecialidad, Integer> {

    List<MedicoEspecialidad> findByMedicoId(Integer medicoId);

    List<MedicoEspecialidad> findByEspecialidadId(Integer especialidadId);

    boolean existsByMedicoIdAndEspecialidadId(Integer medicoId, Integer especialidadId);
}

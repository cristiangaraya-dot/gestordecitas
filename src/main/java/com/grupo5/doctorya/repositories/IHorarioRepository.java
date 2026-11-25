package com.grupo5.doctorya.repositories;

import com.grupo5.doctorya.entities.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface IHorarioRepository extends JpaRepository<Horario, Integer> {

    List<Horario> findByMedicoId(Integer medicoId);

    List<Horario> findByMedicoIdAndDiaSemanaOrderByHoraInicioAsc(Integer medicoId, String diaSemana);

    boolean existsByMedicoIdAndDiaSemanaAndHoraInicioLessThanEqualAndHoraFinGreaterThan(Integer medicoId, String diaSemana, LocalTime horaInicio, LocalTime horaFin);

    boolean existsByMedicoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(Integer medicoId, String diaSemana, LocalTime horaFin, LocalTime horaInicio);

    boolean existsByMedicoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(Integer medicoId, String diaSemana, LocalTime horaFin, LocalTime horaInicio, Integer id);
}

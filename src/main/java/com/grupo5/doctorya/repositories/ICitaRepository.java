package com.grupo5.doctorya.repositories;

import com.grupo5.doctorya.entities.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ICitaRepository extends JpaRepository<Cita, Integer> {

    List<Cita> findByPacienteId(Integer pacienteId);

    List<Cita> findByMedicoIdAndFechaAndEstado(Integer medicoId, LocalDate fecha, String estado);

    List<Cita> findByMedicoIdAndEstadoAndFechaGreaterThanEqual(Integer medicoId, String estado, LocalDate fecha);

    boolean existsByMedicoIdAndFechaAndHoraAndEstado(Integer medicoId, LocalDate fecha, LocalTime hora, String estado);

    boolean existsByPacienteIdAndFechaAndHoraAndEstado(Integer pacienteId, LocalDate fecha, LocalTime hora, String estado);
}

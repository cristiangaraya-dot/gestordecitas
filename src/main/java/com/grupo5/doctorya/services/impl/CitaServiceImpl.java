package com.grupo5.doctorya.services.impl;

import com.grupo5.doctorya.entities.Cita;
import com.grupo5.doctorya.entities.Horario;
import com.grupo5.doctorya.repositories.ICitaRepository;
import com.grupo5.doctorya.repositories.IEspecialidadRepository;
import com.grupo5.doctorya.repositories.IHorarioRepository;
import com.grupo5.doctorya.repositories.IMedicoEspecialidadRepository;
import com.grupo5.doctorya.repositories.IMedicoRepository;
import com.grupo5.doctorya.repositories.IPacienteRepository;
import com.grupo5.doctorya.services.ICitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CitaServiceImpl implements ICitaService {

    private static final List<String> DIAS_SEMANA = List.of("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO");
    private static final String ESTADO_AGENDADA = "AGENDADA";

    private final ICitaRepository citaRepository;
    private final IPacienteRepository pacienteRepository;
    private final IMedicoRepository medicoRepository;
    private final IEspecialidadRepository especialidadRepository;
    private final IMedicoEspecialidadRepository medicoEspecialidadRepository;
    private final IHorarioRepository horarioRepository;

    @Override
    public List<Cita> findAll() {
        return citaRepository.findAll();
    }

    @Override
    public List<Cita> findByPacienteId(Integer pacienteId) {
        return citaRepository.findByPacienteId(pacienteId);
    }

    @Override
    public Cita findById(Integer id) {
        return citaRepository.findById(id).orElse(null);
    }

    @Override
    public Cita save(Cita cita) {
        validarObligatorio(cita.getPacienteId(), "pacienteId");
        validarObligatorio(cita.getMedicoId(), "medicoId");
        validarObligatorio(cita.getEspecialidadId(), "especialidadId");
        validarObligatorio(cita.getFecha(), "fecha");
        validarObligatorio(cita.getHora(), "hora");
        if (!pacienteRepository.existsById(cita.getPacienteId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El paciente " + cita.getPacienteId() + " no existe");
        }
        if (!medicoRepository.existsById(cita.getMedicoId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El médico " + cita.getMedicoId() + " no existe");
        }
        if (!especialidadRepository.existsById(cita.getEspecialidadId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La especialidad " + cita.getEspecialidadId() + " no existe");
        }
        if (!medicoEspecialidadRepository.existsByMedicoIdAndEspecialidadId(cita.getMedicoId(), cita.getEspecialidadId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El médico no tiene la especialidad seleccionada");
        }
        if (LocalDateTime.of(cita.getFecha(), cita.getHora()).isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha y hora de la cita no pueden estar en el pasado");
        }
        if (cita.getHora().getMinute() != 0 && cita.getHora().getMinute() != 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora debe ser en punto o y media");
        }
        if (!horarioRepository.existsByMedicoIdAndDiaSemanaAndHoraInicioLessThanEqualAndHoraFinGreaterThan(
                cita.getMedicoId(), obtenerDia(cita.getFecha()), cita.getHora(), cita.getHora())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora no está dentro de un horario de atención del médico");
        }
        if (citaRepository.existsByMedicoIdAndFechaAndHoraAndEstado(cita.getMedicoId(), cita.getFecha(), cita.getHora(), ESTADO_AGENDADA)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El horario seleccionado ya está ocupado");
        }
        if (citaRepository.existsByPacienteIdAndFechaAndHoraAndEstado(cita.getPacienteId(), cita.getFecha(), cita.getHora(), ESTADO_AGENDADA)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El paciente ya tiene otra cita en esa fecha y hora");
        }
        cita.setId(null);
        cita.setEstado(ESTADO_AGENDADA);
        try {
            return citaRepository.save(cita);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El horario seleccionado ya está ocupado");
        }
    }

    @Override
    public List<String> disponibilidad(Integer medicoId, LocalDate fecha) {
        if (!medicoRepository.existsById(medicoId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El médico " + medicoId + " no existe");
        }
        if (fecha.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha no puede estar en el pasado");
        }
        List<LocalTime> horasOcupadas = new ArrayList<>();
        for (Cita cita : citaRepository.findByMedicoIdAndFechaAndEstado(medicoId, fecha, ESTADO_AGENDADA)) {
            horasOcupadas.add(cita.getHora());
        }
        List<String> horasLibres = new ArrayList<>();
        for (Horario horario : horarioRepository.findByMedicoIdAndDiaSemanaOrderByHoraInicioAsc(medicoId, obtenerDia(fecha))) {
            LocalTime hora = horario.getHoraInicio();
            while (hora.isBefore(horario.getHoraFin())) {
                boolean yaPaso = fecha.isEqual(LocalDate.now()) && !hora.isAfter(LocalTime.now());
                if (!horasOcupadas.contains(hora) && !yaPaso) {
                    horasLibres.add(hora.toString());
                }
                hora = hora.plusMinutes(30);
            }
        }
        return horasLibres;
    }

    private String obtenerDia(LocalDate fecha) {
        return DIAS_SEMANA.get(fecha.getDayOfWeek().getValue() - 1);
    }

    private void validarObligatorio(Object valor, String campo) {
        if (valor == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo " + campo + " es obligatorio");
        }
    }
}

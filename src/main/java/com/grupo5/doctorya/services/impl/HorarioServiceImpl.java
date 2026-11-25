package com.grupo5.doctorya.services.impl;

import com.grupo5.doctorya.entities.Cita;
import com.grupo5.doctorya.entities.Horario;
import com.grupo5.doctorya.repositories.ICitaRepository;
import com.grupo5.doctorya.repositories.IHorarioRepository;
import com.grupo5.doctorya.repositories.IMedicoRepository;
import com.grupo5.doctorya.services.IHorarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HorarioServiceImpl implements IHorarioService {

    private static final List<String> DIAS_SEMANA = List.of("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO");

    private final IHorarioRepository horarioRepository;
    private final IMedicoRepository medicoRepository;
    private final ICitaRepository citaRepository;

    @Override
    public List<Horario> findAll() {
        return horarioRepository.findAll();
    }

    @Override
    public List<Horario> findByMedicoId(Integer medicoId) {
        return horarioRepository.findByMedicoId(medicoId);
    }

    @Override
    public Horario findById(Integer id) {
        return horarioRepository.findById(id).orElse(null);
    }

    @Override
    public Horario save(Horario horario) {
        validarCampos(horario);
        if (horarioRepository.existsByMedicoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThan(
                horario.getMedicoId(), horario.getDiaSemana(), horario.getHoraFin(), horario.getHoraInicio())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La franja se solapa con otro horario del médico");
        }
        horario.setId(null);
        return horarioRepository.save(horario);
    }

    @Override
    public Horario update(Integer id, Horario horario) {
        validarCampos(horario);
        Horario horarioDb = findById(id);
        if (horarioDb == null) {
            return null;
        }
        validarSinCitas(horarioDb);
        if (horarioRepository.existsByMedicoIdAndDiaSemanaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                horario.getMedicoId(), horario.getDiaSemana(), horario.getHoraFin(), horario.getHoraInicio(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La franja se solapa con otro horario del médico");
        }
        horarioDb.setMedicoId(horario.getMedicoId());
        horarioDb.setDiaSemana(horario.getDiaSemana());
        horarioDb.setHoraInicio(horario.getHoraInicio());
        horarioDb.setHoraFin(horario.getHoraFin());
        return horarioRepository.save(horarioDb);
    }

    @Override
    public void deleteById(Integer id) {
        Horario horarioDb = findById(id);
        if (horarioDb != null) {
            validarSinCitas(horarioDb);
        }
        horarioRepository.deleteById(id);
    }

    private void validarSinCitas(Horario horario) {
        for (Cita cita : citaRepository.findByMedicoIdAndEstadoAndFechaGreaterThanEqual(horario.getMedicoId(), "AGENDADA", LocalDate.now())) {
            String dia = DIAS_SEMANA.get(cita.getFecha().getDayOfWeek().getValue() - 1);
            boolean dentroDeFranja = dia.equals(horario.getDiaSemana())
                    && !cita.getHora().isBefore(horario.getHoraInicio())
                    && cita.getHora().isBefore(horario.getHoraFin());
            boolean esFutura = LocalDateTime.of(cita.getFecha(), cita.getHora()).isAfter(LocalDateTime.now());
            if (dentroDeFranja && esFutura) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El horario tiene citas agendadas");
            }
        }
    }

    private void validarCampos(Horario horario) {
        if (horario.getMedicoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo medicoId es obligatorio");
        }
        if (horario.getDiaSemana() == null || horario.getDiaSemana().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo diaSemana es obligatorio");
        }
        if (horario.getHoraInicio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo horaInicio es obligatorio");
        }
        if (horario.getHoraFin() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo horaFin es obligatorio");
        }
        if (!DIAS_SEMANA.contains(horario.getDiaSemana())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El día debe ser LUNES, MARTES, MIERCOLES, JUEVES, VIERNES, SABADO o DOMINGO");
        }
        if (!horario.getHoraInicio().isBefore(horario.getHoraFin())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora de inicio debe ser menor que la hora de fin");
        }
        validarMinutos(horario.getHoraInicio());
        validarMinutos(horario.getHoraFin());
        if (!medicoRepository.existsById(horario.getMedicoId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El médico " + horario.getMedicoId() + " no existe");
        }
    }

    private void validarMinutos(LocalTime hora) {
        if (hora.getMinute() != 0 && hora.getMinute() != 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las horas deben ser en punto o y media");
        }
    }
}

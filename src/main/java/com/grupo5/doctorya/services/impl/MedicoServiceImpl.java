package com.grupo5.doctorya.services.impl;

import com.grupo5.doctorya.entities.Especialidad;
import com.grupo5.doctorya.entities.Medico;
import com.grupo5.doctorya.entities.MedicoEspecialidad;
import com.grupo5.doctorya.repositories.IEspecialidadRepository;
import com.grupo5.doctorya.repositories.IMedicoEspecialidadRepository;
import com.grupo5.doctorya.repositories.IMedicoRepository;
import com.grupo5.doctorya.services.IMedicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicoServiceImpl implements IMedicoService {

    private static final List<String> TIPOS_DOCUMENTO = List.of("CC", "TI", "CE", "PA");

    private final IMedicoRepository medicoRepository;
    private final IEspecialidadRepository especialidadRepository;
    private final IMedicoEspecialidadRepository medicoEspecialidadRepository;

    @Override
    public List<Medico> findAll() {
        return medicoRepository.findAll();
    }

    @Override
    public List<Medico> findByEspecialidadId(Integer especialidadId) {
        List<Integer> medicoIds = new ArrayList<>();
        for (MedicoEspecialidad medicoEspecialidad : medicoEspecialidadRepository.findByEspecialidadId(especialidadId)) {
            medicoIds.add(medicoEspecialidad.getMedicoId());
        }
        return medicoRepository.findAllById(medicoIds);
    }

    @Override
    public Medico findById(Integer id) {
        return medicoRepository.findById(id).orElse(null);
    }

    @Override
    public Medico save(Medico medico) {
        validarCampos(medico);
        if (medicoRepository.existsByNumeroDocumento(medico.getNumeroDocumento())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El número de documento ya está registrado");
        }
        if (medicoRepository.existsByRegistroMedico(medico.getRegistroMedico())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El registro médico ya está registrado");
        }
        medico.setId(null);
        return medicoRepository.save(medico);
    }

    @Override
    public Medico update(Integer id, Medico medico) {
        validarCampos(medico);
        Medico medicoDb = findById(id);
        if (medicoDb == null) {
            return null;
        }
        validarDocumentoRepetido(medico.getNumeroDocumento(), id);
        validarRegistroMedicoRepetido(medico.getRegistroMedico(), id);
        medicoDb.setTipoDocumento(medico.getTipoDocumento());
        medicoDb.setNumeroDocumento(medico.getNumeroDocumento());
        medicoDb.setNombres(medico.getNombres());
        medicoDb.setApellidos(medico.getApellidos());
        medicoDb.setRegistroMedico(medico.getRegistroMedico());
        medicoDb.setCorreo(medico.getCorreo());
        medicoDb.setCelular(medico.getCelular());
        return medicoRepository.save(medicoDb);
    }

    @Override
    public Medico patch(Integer id, Medico medico) {
        validarNoVacio(medico.getTipoDocumento(), "tipoDocumento");
        validarNoVacio(medico.getNumeroDocumento(), "numeroDocumento");
        validarNoVacio(medico.getNombres(), "nombres");
        validarNoVacio(medico.getApellidos(), "apellidos");
        validarNoVacio(medico.getRegistroMedico(), "registroMedico");
        validarNoVacio(medico.getCorreo(), "correo");
        validarNoVacio(medico.getCelular(), "celular");
        if (medico.getTipoDocumento() != null) {
            validarTipoDocumento(medico.getTipoDocumento());
        }
        Medico medicoDb = findById(id);
        if (medicoDb == null) {
            return null;
        }
        if (medico.getTipoDocumento() != null) {
            medicoDb.setTipoDocumento(medico.getTipoDocumento());
        }
        if (medico.getNumeroDocumento() != null) {
            validarDocumentoRepetido(medico.getNumeroDocumento(), id);
            medicoDb.setNumeroDocumento(medico.getNumeroDocumento());
        }
        if (medico.getNombres() != null) {
            medicoDb.setNombres(medico.getNombres());
        }
        if (medico.getApellidos() != null) {
            medicoDb.setApellidos(medico.getApellidos());
        }
        if (medico.getRegistroMedico() != null) {
            validarRegistroMedicoRepetido(medico.getRegistroMedico(), id);
            medicoDb.setRegistroMedico(medico.getRegistroMedico());
        }
        if (medico.getCorreo() != null) {
            medicoDb.setCorreo(medico.getCorreo());
        }
        if (medico.getCelular() != null) {
            medicoDb.setCelular(medico.getCelular());
        }
        return medicoRepository.save(medicoDb);
    }

    @Override
    public List<Especialidad> findEspecialidades(Integer id) {
        if (findById(id) == null) {
            return null;
        }
        List<Integer> especialidadIds = new ArrayList<>();
        for (MedicoEspecialidad medicoEspecialidad : medicoEspecialidadRepository.findByMedicoId(id)) {
            especialidadIds.add(medicoEspecialidad.getEspecialidadId());
        }
        return especialidadRepository.findAllById(especialidadIds);
    }

    @Override
    public List<Especialidad> asignarEspecialidades(Integer id, List<Integer> especialidadIds) {
        if (especialidadIds == null || especialidadIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La lista de especialidades no puede estar vacía");
        }
        if (especialidadIds.contains(null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La lista de especialidades no puede tener valores vacíos");
        }
        if (findById(id) == null) {
            return null;
        }
        for (Integer especialidadId : especialidadIds) {
            if (!especialidadRepository.existsById(especialidadId)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La especialidad " + especialidadId + " no existe");
            }
        }
        for (Integer especialidadId : especialidadIds) {
            if (!medicoEspecialidadRepository.existsByMedicoIdAndEspecialidadId(id, especialidadId)) {
                medicoEspecialidadRepository.save(new MedicoEspecialidad(null, id, especialidadId));
            }
        }
        return findEspecialidades(id);
    }

    private void validarCampos(Medico medico) {
        validarObligatorio(medico.getTipoDocumento(), "tipoDocumento");
        validarObligatorio(medico.getNumeroDocumento(), "numeroDocumento");
        validarObligatorio(medico.getNombres(), "nombres");
        validarObligatorio(medico.getApellidos(), "apellidos");
        validarObligatorio(medico.getRegistroMedico(), "registroMedico");
        validarObligatorio(medico.getCorreo(), "correo");
        validarObligatorio(medico.getCelular(), "celular");
        validarTipoDocumento(medico.getTipoDocumento());
    }

    private void validarObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo " + campo + " es obligatorio");
        }
    }

    private void validarNoVacio(String valor, String campo) {
        if (valor != null && valor.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo " + campo + " no puede estar vacío");
        }
    }

    private void validarTipoDocumento(String tipoDocumento) {
        if (!TIPOS_DOCUMENTO.contains(tipoDocumento)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo de documento debe ser CC, TI, CE o PA");
        }
    }

    private void validarDocumentoRepetido(String numeroDocumento, Integer id) {
        if (medicoRepository.existsByNumeroDocumentoAndIdNot(numeroDocumento, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El número de documento ya está registrado");
        }
    }

    private void validarRegistroMedicoRepetido(String registroMedico, Integer id) {
        if (medicoRepository.existsByRegistroMedicoAndIdNot(registroMedico, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El registro médico ya está registrado");
        }
    }
}

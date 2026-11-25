package com.grupo5.doctorya.services.impl;

import com.grupo5.doctorya.entities.Paciente;
import com.grupo5.doctorya.repositories.IPacienteRepository;
import com.grupo5.doctorya.services.IPacienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PacienteServiceImpl implements IPacienteService {

    private static final List<String> TIPOS_DOCUMENTO = List.of("CC", "TI", "CE", "PA");

    private final IPacienteRepository pacienteRepository;

    @Override
    public List<Paciente> findAll() {
        return pacienteRepository.findAll();
    }

    @Override
    public Paciente findById(Integer id) {
        return pacienteRepository.findById(id).orElse(null);
    }

    @Override
    public Paciente save(Paciente paciente) {
        validarCampos(paciente);
        if (pacienteRepository.existsByNumeroDocumento(paciente.getNumeroDocumento())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El número de documento ya está registrado");
        }
        paciente.setId(null);
        return pacienteRepository.save(paciente);
    }

    @Override
    public Paciente update(Integer id, Paciente paciente) {
        validarCampos(paciente);
        Paciente pacienteDb = findById(id);
        if (pacienteDb == null) {
            return null;
        }
        validarDocumentoRepetido(paciente.getNumeroDocumento(), id);
        pacienteDb.setTipoDocumento(paciente.getTipoDocumento());
        pacienteDb.setNumeroDocumento(paciente.getNumeroDocumento());
        pacienteDb.setNombres(paciente.getNombres());
        pacienteDb.setApellidos(paciente.getApellidos());
        pacienteDb.setCorreo(paciente.getCorreo());
        pacienteDb.setCelular(paciente.getCelular());
        return pacienteRepository.save(pacienteDb);
    }

    @Override
    public Paciente patch(Integer id, Paciente paciente) {
        validarNoVacio(paciente.getTipoDocumento(), "tipoDocumento");
        validarNoVacio(paciente.getNumeroDocumento(), "numeroDocumento");
        validarNoVacio(paciente.getNombres(), "nombres");
        validarNoVacio(paciente.getApellidos(), "apellidos");
        validarNoVacio(paciente.getCorreo(), "correo");
        validarNoVacio(paciente.getCelular(), "celular");
        if (paciente.getTipoDocumento() != null) {
            validarTipoDocumento(paciente.getTipoDocumento());
        }
        Paciente pacienteDb = findById(id);
        if (pacienteDb == null) {
            return null;
        }
        if (paciente.getTipoDocumento() != null) {
            pacienteDb.setTipoDocumento(paciente.getTipoDocumento());
        }
        if (paciente.getNumeroDocumento() != null) {
            validarDocumentoRepetido(paciente.getNumeroDocumento(), id);
            pacienteDb.setNumeroDocumento(paciente.getNumeroDocumento());
        }
        if (paciente.getNombres() != null) {
            pacienteDb.setNombres(paciente.getNombres());
        }
        if (paciente.getApellidos() != null) {
            pacienteDb.setApellidos(paciente.getApellidos());
        }
        if (paciente.getCorreo() != null) {
            pacienteDb.setCorreo(paciente.getCorreo());
        }
        if (paciente.getCelular() != null) {
            pacienteDb.setCelular(paciente.getCelular());
        }
        return pacienteRepository.save(pacienteDb);
    }

    private void validarCampos(Paciente paciente) {
        validarObligatorio(paciente.getTipoDocumento(), "tipoDocumento");
        validarObligatorio(paciente.getNumeroDocumento(), "numeroDocumento");
        validarObligatorio(paciente.getNombres(), "nombres");
        validarObligatorio(paciente.getApellidos(), "apellidos");
        validarObligatorio(paciente.getCorreo(), "correo");
        validarObligatorio(paciente.getCelular(), "celular");
        validarTipoDocumento(paciente.getTipoDocumento());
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
        if (pacienteRepository.existsByNumeroDocumentoAndIdNot(numeroDocumento, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El número de documento ya está registrado");
        }
    }
}

package com.grupo5.doctorya.controllers;

import com.grupo5.doctorya.entities.Paciente;
import com.grupo5.doctorya.services.IPacienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Pacientes", description = "HU-08 Perfil del paciente")
@RestController
@RequestMapping("/pacientes")
@RequiredArgsConstructor
public class PacienteController {

    private final IPacienteService pacienteService;

    @Operation(summary = "Listar pacientes", description = "Devuelve todos los pacientes registrados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de pacientes")
    })
    @GetMapping
    public List<Paciente> findAll() {
        return pacienteService.findAll();
    }

    @Operation(summary = "Consultar paciente", description = "Devuelve el perfil del paciente con el id indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un paciente con ese id", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Paciente> findById(@Parameter(description = "Id del paciente", example = "1") @PathVariable Integer id) {
        Paciente paciente = pacienteService.findById(id);
        if (paciente == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(paciente);
    }

    @Operation(summary = "Crear perfil del paciente", description = "Todos los campos son obligatorios y el tipo de documento debe ser CC, TI, CE o PA. El número de documento no se puede repetir.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Paciente creado"),
            @ApiResponse(responseCode = "400", description = "El campo {campo} es obligatorio / El tipo de documento debe ser CC, TI, CE o PA", content = @Content),
            @ApiResponse(responseCode = "409", description = "El número de documento ya está registrado", content = @Content)
    })
    @PostMapping
    public ResponseEntity<Paciente> save(@RequestBody Paciente paciente) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pacienteService.save(paciente));
    }

    @Operation(summary = "Actualizar perfil del paciente", description = "Reemplaza todos los campos del perfil. Aplican las mismas reglas que al crear.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente actualizado"),
            @ApiResponse(responseCode = "400", description = "El campo {campo} es obligatorio / El tipo de documento debe ser CC, TI, CE o PA", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe un paciente con ese id", content = @Content),
            @ApiResponse(responseCode = "409", description = "El número de documento ya está registrado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<Paciente> update(@Parameter(description = "Id del paciente", example = "1") @PathVariable Integer id, @RequestBody Paciente paciente) {
        Paciente pacienteActualizado = pacienteService.update(id, paciente);
        if (pacienteActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(pacienteActualizado);
    }

    @Operation(summary = "Actualizar parcialmente el perfil del paciente", description = "Solo cambia los campos enviados. Un campo enviado vacío se rechaza.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente actualizado"),
            @ApiResponse(responseCode = "400", description = "El campo {campo} no puede estar vacío / El tipo de documento debe ser CC, TI, CE o PA", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe un paciente con ese id", content = @Content),
            @ApiResponse(responseCode = "409", description = "El número de documento ya está registrado", content = @Content)
    })
    @PatchMapping("/{id}")
    public ResponseEntity<Paciente> patch(@Parameter(description = "Id del paciente", example = "1") @PathVariable Integer id, @RequestBody Paciente paciente) {
        Paciente pacienteActualizado = pacienteService.patch(id, paciente);
        if (pacienteActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(pacienteActualizado);
    }
}

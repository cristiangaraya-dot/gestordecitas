package com.grupo5.doctorya.controllers;

import com.grupo5.doctorya.entities.Especialidad;
import com.grupo5.doctorya.entities.Medico;
import com.grupo5.doctorya.services.IMedicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Médicos", description = "HU-10 Perfil del personal médico y HU-11 asignación de especialidades")
@RestController
@RequestMapping("/medicos")
@RequiredArgsConstructor
public class MedicoController {

    private final IMedicoService medicoService;

    @Operation(summary = "Listar médicos", description = "Devuelve todos los médicos. Si se envía especialidadId, devuelve solo los que tienen esa especialidad; si la especialidad no existe, la lista sale vacía.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de médicos")
    })
    @GetMapping
    public List<Medico> findAll(@Parameter(description = "Id de la especialidad para filtrar (opcional)", example = "3") @RequestParam(required = false) Integer especialidadId) {
        if (especialidadId == null) {
            return medicoService.findAll();
        }
        return medicoService.findByEspecialidadId(especialidadId);
    }

    @Operation(summary = "Consultar médico", description = "Devuelve el perfil del médico con el id indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Médico encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un médico con ese id", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Medico> findById(@Parameter(description = "Id del médico", example = "1") @PathVariable Integer id) {
        Medico medico = medicoService.findById(id);
        if (medico == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(medico);
    }

    @Operation(summary = "Crear perfil del médico", description = "Todos los campos son obligatorios y el tipo de documento debe ser CC, TI, CE o PA. El número de documento y el registro médico no se pueden repetir.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Médico creado"),
            @ApiResponse(responseCode = "400", description = "El campo {campo} es obligatorio / El tipo de documento debe ser CC, TI, CE o PA", content = @Content),
            @ApiResponse(responseCode = "409", description = "El número de documento ya está registrado / El registro médico ya está registrado", content = @Content)
    })
    @PostMapping
    public ResponseEntity<Medico> save(@RequestBody Medico medico) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medicoService.save(medico));
    }

    @Operation(summary = "Actualizar perfil del médico", description = "Reemplaza todos los campos del perfil. Aplican las mismas reglas que al crear.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Médico actualizado"),
            @ApiResponse(responseCode = "400", description = "El campo {campo} es obligatorio / El tipo de documento debe ser CC, TI, CE o PA", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe un médico con ese id", content = @Content),
            @ApiResponse(responseCode = "409", description = "El número de documento ya está registrado / El registro médico ya está registrado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<Medico> update(@Parameter(description = "Id del médico", example = "1") @PathVariable Integer id, @RequestBody Medico medico) {
        Medico medicoActualizado = medicoService.update(id, medico);
        if (medicoActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(medicoActualizado);
    }

    @Operation(summary = "Actualizar parcialmente el perfil del médico", description = "Solo cambia los campos enviados. Un campo enviado vacío se rechaza.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Médico actualizado"),
            @ApiResponse(responseCode = "400", description = "El campo {campo} no puede estar vacío / El tipo de documento debe ser CC, TI, CE o PA", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe un médico con ese id", content = @Content),
            @ApiResponse(responseCode = "409", description = "El número de documento ya está registrado / El registro médico ya está registrado", content = @Content)
    })
    @PatchMapping("/{id}")
    public ResponseEntity<Medico> patch(@Parameter(description = "Id del médico", example = "1") @PathVariable Integer id, @RequestBody Medico medico) {
        Medico medicoActualizado = medicoService.patch(id, medico);
        if (medicoActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(medicoActualizado);
    }

    @Operation(summary = "Listar especialidades del médico", description = "Devuelve las especialidades asignadas al médico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de especialidades del médico"),
            @ApiResponse(responseCode = "404", description = "No existe un médico con ese id", content = @Content)
    })
    @GetMapping("/{id}/especialidades")
    public ResponseEntity<List<Especialidad>> findEspecialidades(@Parameter(description = "Id del médico", example = "1") @PathVariable Integer id) {
        List<Especialidad> especialidades = medicoService.findEspecialidades(id);
        if (especialidades == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(especialidades);
    }

    @Operation(summary = "Asignar especialidades al médico", description = "Recibe una lista de ids de especialidades, por ejemplo [1, 3]. Si alguna no existe no se guarda ninguna; las que ya tenía no se duplican.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Especialidades del médico después de asignar"),
            @ApiResponse(responseCode = "400", description = "La lista de especialidades no puede estar vacía / La lista de especialidades no puede tener valores vacíos", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe un médico con ese id / La especialidad {id} no existe", content = @Content)
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = "[1, 3]")))
    @PostMapping("/{id}/especialidades")
    public ResponseEntity<List<Especialidad>> asignarEspecialidades(@Parameter(description = "Id del médico", example = "1") @PathVariable Integer id, @RequestBody List<Integer> especialidadIds) {
        List<Especialidad> especialidades = medicoService.asignarEspecialidades(id, especialidadIds);
        if (especialidades == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(especialidades);
    }
}

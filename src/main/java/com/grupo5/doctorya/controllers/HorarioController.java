package com.grupo5.doctorya.controllers;

import com.grupo5.doctorya.entities.Horario;
import com.grupo5.doctorya.services.IHorarioService;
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

@Tag(name = "Horarios", description = "HU-12 Horarios de atención del personal médico")
@RestController
@RequestMapping("/horarios")
@RequiredArgsConstructor
public class HorarioController {

    private final IHorarioService horarioService;

    @Operation(summary = "Listar horarios", description = "Devuelve todas las franjas. Si se envía medicoId, devuelve solo las de ese médico; si el médico no existe, la lista sale vacía.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de horarios")
    })
    @GetMapping
    public List<Horario> findAll(@Parameter(description = "Id del médico para filtrar (opcional)", example = "1") @RequestParam(required = false) Integer medicoId) {
        if (medicoId == null) {
            return horarioService.findAll();
        }
        return horarioService.findByMedicoId(medicoId);
    }

    @Operation(summary = "Consultar horario", description = "Devuelve la franja con el id indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Horario encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un horario con ese id", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Horario> findById(@Parameter(description = "Id del horario", example = "1") @PathVariable Integer id) {
        Horario horario = horarioService.findById(id);
        if (horario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(horario);
    }

    @Operation(summary = "Crear franja de atención", description = "Las horas van en formato HH:mm, en punto o y media, y el inicio debe ser menor que el fin. No se puede solapar con otra franja del mismo médico el mismo día; una franja que empieza cuando termina otra sí se permite.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Horario creado"),
            @ApiResponse(responseCode = "400", description = "El campo {campo} es obligatorio / El día debe ser LUNES, MARTES, MIERCOLES, JUEVES, VIERNES, SABADO o DOMINGO / La hora de inicio debe ser menor que la hora de fin / Las horas deben ser en punto o y media / Hora con formato distinto de HH:mm", content = @Content),
            @ApiResponse(responseCode = "404", description = "El médico {id} no existe", content = @Content),
            @ApiResponse(responseCode = "409", description = "La franja se solapa con otro horario del médico", content = @Content)
    })
    @PostMapping
    public ResponseEntity<Horario> save(@RequestBody Horario horario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(horarioService.save(horario));
    }

    @Operation(summary = "Actualizar franja de atención", description = "Aplican las mismas reglas que al crear; la franja no se compara consigo misma. No se puede editar si tiene citas agendadas a futuro.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Horario actualizado"),
            @ApiResponse(responseCode = "400", description = "El campo {campo} es obligatorio / El día debe ser LUNES, MARTES, MIERCOLES, JUEVES, VIERNES, SABADO o DOMINGO / La hora de inicio debe ser menor que la hora de fin / Las horas deben ser en punto o y media / Hora con formato distinto de HH:mm", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe un horario con ese id / El médico {id} no existe", content = @Content),
            @ApiResponse(responseCode = "409", description = "El horario tiene citas agendadas / La franja se solapa con otro horario del médico", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<Horario> update(@Parameter(description = "Id del horario", example = "1") @PathVariable Integer id, @RequestBody Horario horario) {
        Horario horarioActualizado = horarioService.update(id, horario);
        if (horarioActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(horarioActualizado);
    }

    @Operation(summary = "Eliminar franja de atención", description = "Borra la franja. No se puede borrar si tiene citas agendadas a futuro.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Horario eliminado"),
            @ApiResponse(responseCode = "404", description = "No existe un horario con ese id", content = @Content),
            @ApiResponse(responseCode = "409", description = "El horario tiene citas agendadas", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@Parameter(description = "Id del horario", example = "1") @PathVariable Integer id) {
        if (horarioService.findById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        horarioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

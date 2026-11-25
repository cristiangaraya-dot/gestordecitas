package com.grupo5.doctorya.controllers;

import com.grupo5.doctorya.entities.Cita;
import com.grupo5.doctorya.services.ICitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Citas", description = "HU-01 Agendar en línea")
@RestController
@RequestMapping("/citas")
@RequiredArgsConstructor
public class CitaController {

    private final ICitaService citaService;

    @Operation(summary = "Listar citas", description = "Devuelve todas las citas. Si se envía pacienteId, devuelve solo las de ese paciente; si el paciente no existe, la lista sale vacía.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de citas")
    })
    @GetMapping
    public List<Cita> findAll(@Parameter(description = "Id del paciente para filtrar (opcional)", example = "1") @RequestParam(required = false) Integer pacienteId) {
        if (pacienteId == null) {
            return citaService.findAll();
        }
        return citaService.findByPacienteId(pacienteId);
    }

    @Operation(summary = "Consultar disponibilidad", description = "Parte las franjas del médico para el día de la semana de la fecha en bloques de 30 minutos y quita los ya agendados. Si la fecha es hoy, no incluye horas que ya pasaron.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de horas libres en formato HH:mm"),
            @ApiResponse(responseCode = "400", description = "La fecha no puede estar en el pasado / Falta medicoId o fecha, o la fecha no tiene formato yyyy-MM-dd", content = @Content),
            @ApiResponse(responseCode = "404", description = "El médico {id} no existe", content = @Content)
    })
    @GetMapping("/disponibilidad")
    public ResponseEntity<List<String>> disponibilidad(@Parameter(description = "Id del médico", example = "1") @RequestParam Integer medicoId,
                                                       @Parameter(description = "Fecha a consultar en formato yyyy-MM-dd", example = "2026-12-07") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(citaService.disponibilidad(medicoId, fecha));
    }

    @Operation(summary = "Consultar cita", description = "Devuelve la cita con el id indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una cita con ese id", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Cita> findById(@Parameter(description = "Id de la cita", example = "1") @PathVariable Integer id) {
        Cita cita = citaService.findById(id);
        if (cita == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(cita);
    }

    @Operation(summary = "Agendar cita", description = "La cita dura 30 minutos y queda en estado AGENDADA. El médico debe tener la especialidad, y la hora debe estar libre y dentro de una franja del médico para ese día.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cita agendada"),
            @ApiResponse(responseCode = "400", description = "El campo {campo} es obligatorio / El médico no tiene la especialidad seleccionada / La fecha y hora de la cita no pueden estar en el pasado / La hora debe ser en punto o y media / La hora no está dentro de un horario de atención del médico", content = @Content),
            @ApiResponse(responseCode = "404", description = "El paciente {id} no existe / El médico {id} no existe / La especialidad {id} no existe", content = @Content),
            @ApiResponse(responseCode = "409", description = "El horario seleccionado ya está ocupado / El paciente ya tiene otra cita en esa fecha y hora", content = @Content)
    })
    @PostMapping
    public ResponseEntity<Cita> save(@RequestBody Cita cita) {
        return ResponseEntity.status(HttpStatus.CREATED).body(citaService.save(cita));
    }
}

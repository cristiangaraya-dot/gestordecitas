package com.grupo5.doctorya.controllers;

import com.grupo5.doctorya.entities.Especialidad;
import com.grupo5.doctorya.services.IEspecialidadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Especialidades", description = "HU-11 Especialidades médicas")
@RestController
@RequestMapping("/especialidades")
@RequiredArgsConstructor
public class EspecialidadController {

    private final IEspecialidadService especialidadService;

    @Operation(summary = "Listar especialidades", description = "Devuelve todas las especialidades registradas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de especialidades")
    })
    @GetMapping
    public List<Especialidad> findAll() {
        return especialidadService.findAll();
    }

    @Operation(summary = "Crear especialidad", description = "El nombre es obligatorio y no se puede repetir, sin importar mayúsculas ni tildes.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Especialidad creada"),
            @ApiResponse(responseCode = "400", description = "El campo nombre es obligatorio", content = @Content),
            @ApiResponse(responseCode = "409", description = "La especialidad ya está registrada", content = @Content)
    })
    @PostMapping
    public ResponseEntity<Especialidad> save(@RequestBody Especialidad especialidad) {
        return ResponseEntity.status(HttpStatus.CREATED).body(especialidadService.save(especialidad));
    }
}

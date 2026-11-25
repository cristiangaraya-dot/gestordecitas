package com.grupo5.doctorya.controllers;

import com.grupo5.doctorya.entities.Especialidad;
import com.grupo5.doctorya.services.IEspecialidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/especialidades")
@RequiredArgsConstructor
public class EspecialidadController {

    private final IEspecialidadService especialidadService;

    @GetMapping
    public List<Especialidad> findAll() {
        return especialidadService.findAll();
    }

    @PostMapping
    public ResponseEntity<Especialidad> save(@RequestBody Especialidad especialidad) {
        return ResponseEntity.status(HttpStatus.CREATED).body(especialidadService.save(especialidad));
    }
}

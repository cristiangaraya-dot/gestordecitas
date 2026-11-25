package com.grupo5.doctorya.controllers;

import com.grupo5.doctorya.entities.Cita;
import com.grupo5.doctorya.services.ICitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/citas")
@RequiredArgsConstructor
public class CitaController {

    private final ICitaService citaService;

    @GetMapping
    public List<Cita> findAll(@RequestParam(required = false) Integer pacienteId) {
        if (pacienteId == null) {
            return citaService.findAll();
        }
        return citaService.findByPacienteId(pacienteId);
    }

    @GetMapping("/disponibilidad")
    public ResponseEntity<List<String>> disponibilidad(@RequestParam Integer medicoId,
                                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(citaService.disponibilidad(medicoId, fecha));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cita> findById(@PathVariable Integer id) {
        Cita cita = citaService.findById(id);
        if (cita == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(cita);
    }

    @PostMapping
    public ResponseEntity<Cita> save(@RequestBody Cita cita) {
        return ResponseEntity.status(HttpStatus.CREATED).body(citaService.save(cita));
    }
}

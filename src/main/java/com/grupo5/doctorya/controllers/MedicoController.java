package com.grupo5.doctorya.controllers;

import com.grupo5.doctorya.entities.Especialidad;
import com.grupo5.doctorya.entities.Medico;
import com.grupo5.doctorya.services.IMedicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medicos")
@RequiredArgsConstructor
public class MedicoController {

    private final IMedicoService medicoService;

    @GetMapping
    public List<Medico> findAll(@RequestParam(required = false) Integer especialidadId) {
        if (especialidadId == null) {
            return medicoService.findAll();
        }
        return medicoService.findByEspecialidadId(especialidadId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medico> findById(@PathVariable Integer id) {
        Medico medico = medicoService.findById(id);
        if (medico == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(medico);
    }

    @PostMapping
    public ResponseEntity<Medico> save(@RequestBody Medico medico) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medicoService.save(medico));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Medico> update(@PathVariable Integer id, @RequestBody Medico medico) {
        Medico medicoActualizado = medicoService.update(id, medico);
        if (medicoActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(medicoActualizado);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Medico> patch(@PathVariable Integer id, @RequestBody Medico medico) {
        Medico medicoActualizado = medicoService.patch(id, medico);
        if (medicoActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(medicoActualizado);
    }

    @GetMapping("/{id}/especialidades")
    public ResponseEntity<List<Especialidad>> findEspecialidades(@PathVariable Integer id) {
        List<Especialidad> especialidades = medicoService.findEspecialidades(id);
        if (especialidades == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(especialidades);
    }

    @PostMapping("/{id}/especialidades")
    public ResponseEntity<List<Especialidad>> asignarEspecialidades(@PathVariable Integer id, @RequestBody List<Integer> especialidadIds) {
        List<Especialidad> especialidades = medicoService.asignarEspecialidades(id, especialidadIds);
        if (especialidades == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(especialidades);
    }
}

package com.grupo5.doctorya.controllers;

import com.grupo5.doctorya.entities.Horario;
import com.grupo5.doctorya.services.IHorarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/horarios")
@RequiredArgsConstructor
public class HorarioController {

    private final IHorarioService horarioService;

    @GetMapping
    public List<Horario> findAll(@RequestParam(required = false) Integer medicoId) {
        if (medicoId == null) {
            return horarioService.findAll();
        }
        return horarioService.findByMedicoId(medicoId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Horario> findById(@PathVariable Integer id) {
        Horario horario = horarioService.findById(id);
        if (horario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(horario);
    }

    @PostMapping
    public ResponseEntity<Horario> save(@RequestBody Horario horario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(horarioService.save(horario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Horario> update(@PathVariable Integer id, @RequestBody Horario horario) {
        Horario horarioActualizado = horarioService.update(id, horario);
        if (horarioActualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(horarioActualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Integer id) {
        if (horarioService.findById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        horarioService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

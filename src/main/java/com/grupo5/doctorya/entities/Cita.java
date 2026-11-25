package com.grupo5.doctorya.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "citas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cita {

    @Schema(example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Schema(example = "1")
    @Column(name = "paciente_id")
    private Integer pacienteId;

    @Schema(example = "1")
    @Column(name = "medico_id")
    private Integer medicoId;

    @Schema(example = "3")
    @Column(name = "especialidad_id")
    private Integer especialidadId;

    @Schema(type = "string", format = "date", example = "2026-12-07")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "fecha")
    private LocalDate fecha;

    @Schema(type = "string", example = "08:30")
    @JsonFormat(pattern = "HH:mm")
    @Column(name = "hora")
    private LocalTime hora;

    @Schema(example = "AGENDADA", accessMode = Schema.AccessMode.READ_ONLY)
    @Column(name = "estado")
    private String estado;
}

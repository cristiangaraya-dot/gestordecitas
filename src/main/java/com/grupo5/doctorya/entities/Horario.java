package com.grupo5.doctorya.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Entity
@Table(name = "horarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Horario {

    @Schema(example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Schema(example = "1")
    @Column(name = "medico_id")
    private Integer medicoId;

    @Schema(example = "LUNES")
    @Column(name = "dia_semana")
    private String diaSemana;

    @Schema(type = "string", example = "08:00")
    @JsonFormat(pattern = "HH:mm")
    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Schema(type = "string", example = "12:00")
    @JsonFormat(pattern = "HH:mm")
    @Column(name = "hora_fin")
    private LocalTime horaFin;
}

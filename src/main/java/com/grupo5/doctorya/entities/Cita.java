package com.grupo5.doctorya.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "paciente_id")
    private Integer pacienteId;

    @Column(name = "medico_id")
    private Integer medicoId;

    @Column(name = "especialidad_id")
    private Integer especialidadId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "fecha")
    private LocalDate fecha;

    @JsonFormat(pattern = "HH:mm")
    @Column(name = "hora")
    private LocalTime hora;

    @Column(name = "estado")
    private String estado;
}

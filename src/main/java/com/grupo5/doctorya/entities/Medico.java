package com.grupo5.doctorya.entities;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "medicos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Medico {

    @Schema(example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Schema(example = "CC")
    @Column(name = "tipo_documento")
    private String tipoDocumento;

    @Schema(example = "1012345678")
    @Column(name = "numero_documento")
    private String numeroDocumento;

    @Schema(example = "Laura")
    @Column(name = "nombres")
    private String nombres;

    @Schema(example = "Gómez Ruiz")
    @Column(name = "apellidos")
    private String apellidos;

    @Schema(example = "RM-1001")
    @Column(name = "registro_medico")
    private String registroMedico;

    @Schema(example = "laura.gomez@correo.com")
    @Column(name = "correo")
    private String correo;

    @Schema(example = "3109876543")
    @Column(name = "celular")
    private String celular;
}

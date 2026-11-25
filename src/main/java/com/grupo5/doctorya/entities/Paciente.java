package com.grupo5.doctorya.entities;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pacientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Paciente {

    @Schema(example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Schema(example = "CC")
    @Column(name = "tipo_documento")
    private String tipoDocumento;

    @Schema(example = "1020304050")
    @Column(name = "numero_documento")
    private String numeroDocumento;

    @Schema(example = "Ana María")
    @Column(name = "nombres")
    private String nombres;

    @Schema(example = "López Torres")
    @Column(name = "apellidos")
    private String apellidos;

    @Schema(example = "ana.lopez@correo.com")
    @Column(name = "correo")
    private String correo;

    @Schema(example = "3001234567")
    @Column(name = "celular")
    private String celular;
}

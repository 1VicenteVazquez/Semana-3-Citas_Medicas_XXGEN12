package com.vicente.commons.dto.pacientes;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un paciente asociados a una cita")
public record DatosPaciente(

        @Schema(description = "Nombre completo del paciente", example = "Cristian García López")
        String nombre,

        @Schema(description = "Número de expediente del paciente", example = "EXP-2026-00145")
        String numExpediente,

        @Schema(description = "Edad del paciente", example = "28 años")
        String edad,

        @Schema(description = "Peso del paciente", example = "87.5 kg")
        String peso,

        @Schema(description = "Estatura del paciente", example = "1.70 m")
        String estatura,

        @Schema(description = "IMC del paciente", example = "22.2 Peso normal")
        String imc,

        @Schema(description = "Teléfono del paciente", example = "2412896478")
        String telefono

) {
}
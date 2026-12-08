package com.vicente.commons.dto.pacientes;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un paciente")
public record PacienteResponse(

        @Schema(description = "ID  del paciente", example = "1")
        Long id,

        @Schema(description = "Nombre completo del paciente", example = "Juan Pérez Gómez")
        String nombre,

        @Schema(description = "Edad en años", example = "30")
        Short edad,

        @Schema(description = "Peso en kilogramos", example = "75.5")
        Double peso,

        @Schema(description = "Estatura en metros", example = "1.75")
        Double estatura,

        @Schema(description = "Índice de masa corporal calculado", example = "24.653061224489797")
        Double imc,

        @Schema(description = "Correo electrónico", example = "juan.perez@gmail.com")
        String email,

        @Schema(description = "Teléfono", example = "5512345678")
        String telefono,

        @Schema(description = "Dirección", example = "Av. Reforma 123, Centro")
        String direccion,

        @Schema(description = "Número de expediente generado", example = "5X5X1X2X3X4X5X6X7X8X")
        String numExpediente
) {
}

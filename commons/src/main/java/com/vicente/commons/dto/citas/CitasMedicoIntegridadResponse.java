package com.vicente.commons.dto.citas;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumen de citas de un médico para validar reglas de integridad")
public record CitasMedicoIntegridadResponse(

        @Schema(description = "Indica si el médico tiene citas activas", example = "true")
        boolean tieneCitasActivas,

        @Schema(
                description = "Indica si tiene citas confirmadas o en curso",
                example = "true"
        )
        boolean tieneCitasBloqueantes
) {
}

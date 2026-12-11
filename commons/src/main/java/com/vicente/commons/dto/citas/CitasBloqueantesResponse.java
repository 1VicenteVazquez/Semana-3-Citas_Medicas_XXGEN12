package com.vicente.commons.dto.citas;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Indica si el paciente tiene citas que bloquean su actualización o baja")
public record CitasBloqueantesResponse(
        @Schema(description = "True si hay una cita confirmada o en curso", example = "true")
        boolean bloqueado
) {
}

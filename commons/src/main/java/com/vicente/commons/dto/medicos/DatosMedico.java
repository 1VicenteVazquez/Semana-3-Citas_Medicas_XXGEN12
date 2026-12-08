package com.vicente.commons.dto.medicos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un medico asociados a una cita")
public record DatosMedico(

        @Schema(description = "Nombre completo del medico", example = "Cristian Garcia Lopez")
        String nombre,

        @Schema(description = "Cedula profesional del medico", example = "126645789")
        String cedulaProfesional,

        @Schema(description = "Nombre de la especialidad medica", example = "Cardiologia")
        String especialidad

) {
}
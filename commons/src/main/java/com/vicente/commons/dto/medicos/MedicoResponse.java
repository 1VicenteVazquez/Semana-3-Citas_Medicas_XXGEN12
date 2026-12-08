package com.vicente.commons.dto.medicos;


import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de un medico")
public record MedicoResponse(
        @Schema(description = "Identificador unico del medico", example = "1")
        Long id,

        @Schema(description = "Nombre del medico", example = "Christian")
        String nombre,

        @Schema(description = "Edad del medico", example = "35")
        Short edad,

        @Schema(description = "Correo electronico de medico", example = "chistian.garcia@example.com")
        String email,

        @Schema(description = "Numero de telefonico de contacto del medico.", example = "2221234567")
        String telefono,

        @Schema(description = "Cedula profecional del medico.", example = "123456789012")
        String cedulaProfecional,

        @Schema(description = "Nombre de la especialidad medica del medico",
                example = "Cardiología")
        String especialidad,

        @Schema(description = "Descripcion de la disponiblidad del medico",
                example = "Disponibidad para atender citas")
        String disponibilidad,

        @Schema(description = "Identificador de la disponiblidad del medico", example = "1")
        Long idDisponibilidad
) {}

package com.vicente.commons.dto.medicos;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;


@Schema(description = "Datos necesarios para registrar o actualizar un medico")
public record MedicoRequest(
        @Schema(description = "Nombre del medico", example = "Christian")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 1, max = 50, message = "El nombre debe contener entre 1 y 50 caracteres")
        String nombre,

        @Schema(description = "Apllido Paterno del medico", example = "García")
        @NotBlank(message = "El apellido paterno es requerido")
        @Size(min = 1, max = 50, message = "El apellido paterno debe contener entre 1 y 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apllido Materno del medico", example = "López")
        @NotBlank(message = "El apellido materno es requerido")
        @Size(min = 1, max = 50, message = "El apellido materno debe contener entre 1 y 50 caracteres")
        String apellidoMaterno,

        @Schema(description = "Edad del medico", example = "35")
        @NotNull(message = "La edad es requerida")
        @Min(value = 18, message = "La edad minima es de 18")
        @Max(value = 100, message = "La edad maxima es de 100")
        Short edad,

        @Schema(description = "Correo electronico de medico", example = "chistian.garcia@example.com")
        @NotBlank(message = "El email es requerido")
        @Email(message = "El email debe tener el formato correcto (correo@dominio)")
        @Size(max = 100, message = "El email no puede exceder 100 caracteres")
        String email,

        @Schema(description = "Numero de telefonico de contacto. Debe contener exactamente 10 dijitos.",
                example = "2221234567",pattern = "^[0-9]{10}$")
        @NotBlank(message = "El telefono es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El telefono debe contener exactamente 10 digitos numericos")
        String telefono,

        @Schema(description = "Cedula profecional del medico. Debe contener exactamente 12 caracteres",
                example = "123456789012", minLength = 12, maxLength = 12)
        @NotBlank(message = "La cedula es requerida")
        @Size(min = 12, max = 12, message = "La cedula debe contener exactamente 12 caracteres")
        String cedulaProfesional,

        @Schema(description = "Identificador de la especialidad medica asociada al medico",
                example = "5", minimum = "1")
        @NotNull(message = "El id de la especialidad es requerido")
        @Positive(message = "El id de la especialidad debe ser positivo")
        Long idEspecialidad
) {
}

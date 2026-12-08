package com.vicente.commons.dto.pacientes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para registrar o actualizar un paciente")
public record PacienteRequest(

        @Schema(description = "Nombre del paciente", example = "Juan")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 1, max = 50, message = "El nombre debe contener entre 1 y 50 caracteres")
        String nombre,

        @Schema(description = "Apellido paterno del paciente", example = "Pérez")
        @NotBlank(message = "El apellido paterno es requerido")
        @Size(min = 1, max = 50, message = "El apellido paterno debe contener entre 1 y 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del paciente", example = "Gómez")
        @NotBlank(message = "El apellido materno es requerido")
        @Size(min = 1, max = 50, message = "El apellido materno debe contener entre 1 y 50 caracteres")
        String apellidoMaterno,

        @Schema(description = "Edad del paciente", example = "30")
        @NotNull(message = "La edad es requerida")
        @Min(value = 1, message = "La edad mínima es 1 año")
        @Max(value = 100, message = "La edad máxima es 100 años")
        Short edad,

        @Schema(description = "Peso en kilogramos", example = "75.5")
        @NotNull(message = "El peso es requerido")
        @DecimalMin(value = "0.1", message = "El peso mínimo es 0.1 kg")
        @DecimalMax(value = "200", message = "El peso máximo es 200 kg")
        Double peso,

        @Schema(description = "Estatura en metros", example = "1.75")
        @NotNull(message = "La estatura es requerida")
        @DecimalMin(value = "1.0", message = "La estatura mínima es 1.0 m")
        @DecimalMax(value = "2.0", message = "La estatura máxima es 2.0 m")
        Double estatura,

        @Schema(description = "Correo electrónico", example = "juan.perez@gmail.com")
        @NotBlank(message = "El email es requerido")
        @Email(message = "El email debe tener un formato válido")
        @Size(max = 100, message = "El email no puede exceder 100 caracteres")
        String email,

        @Schema(description = "Teléfono de 10 dígitos", example = "5512345678", pattern = "^[0-9]{10}$")
        @NotBlank(message = "El teléfono es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El teléfono debe contener exactamente 10 dígitos")
        String telefono,

        @Schema(description = "Dirección del paciente", example = "Av. Reforma 123, Centro")
        @NotBlank(message = "La dirección es requerida")
        @Size(min = 1, max = 150, message = "La dirección debe contener entre 1 y 150 caracteres")
        String direccion
) {
}

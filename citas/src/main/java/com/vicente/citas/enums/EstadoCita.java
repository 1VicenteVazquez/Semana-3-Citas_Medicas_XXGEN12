package com.vicente.citas.enums;

import com.vicente.commons.exceptions.DatoInvalidoException;
import com.vicente.commons.utils.ValoresNumericosUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
@Getter
public enum EstadoCita {

    PENDIENTE(1L, "Pendiente de confirmar"),
    CONFIRMADA(2L, "Confirmada por el paciente"),
    EN_CURSO(3L, "Paciente llegó a su cita"),
    FINALIZADA(4L, "Cita finalizada"),
    CANCELADA(5L, "Cita cancelada");

    private final Long codigo;
    private final String descripcion;

    public static EstadoCita obtenerEstadoCitaPorcodigo(Long codigo) {

        ValoresNumericosUtils.validarLongPositivo(codigo,
                "El código es requerido y debe ser positivo");

        for (EstadoCita e : values()) {
            if (Objects.equals(e.codigo, codigo)) {
                return e;
            }
        }

        throw new DatoInvalidoException("Código de cita no válido: " + codigo);
    }
}
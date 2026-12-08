package com.vicente.commons.utils;


import com.vicente.commons.exceptions.DatoInvalidoException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


public class StringCustomUtils {
    private static final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String localDateAString(LocalDate fecha) {
        return fecha == null ? null : fecha.format(formato);
    }

    public static <T> T validarNoVacioGenerico(T texto, String mensaje) {
        if (texto == null) {
            throw new DatoInvalidoException(mensaje);
        }
        return texto;
    }

    public static void validarNoVacio(String texto, String mensaje) {
        if (texto == null || texto.isBlank())
            throw new DatoInvalidoException(mensaje);
    }

    public static void validarTamanio(String texto, Integer min, Integer max, String mensaje) {
        validarNoVacio(texto, mensaje);

        if (texto.length() < min || texto.length() > max)
            throw new DatoInvalidoException(mensaje);
    }

    public static String normalizarTexto(String texto) {
        return texto.toLowerCase()
                .replace("á","a").replace("é", "e")
                .replace("í","i" ).replace("ó", "o")
                .replace("ú", "u").replace("Ü","u")
                .replace("ñ","n");

    }
}

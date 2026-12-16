package com.LUNA.commons.utils;


import com.LUNA.commons.exceptions.DatoInvalidoException;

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
                .replace("Ã¡","a").replace("Ã©", "e")
                .replace("Ã­","i" ).replace("Ã³", "o")
                .replace("Ãº", "u").replace("Ãœ","u")
                .replace("Ã±","n");

    }

    public static void validarEmail(String email, String mensaje) {

        validarTamanio(email, 5, 254, mensaje);

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarTelefono(String telefono, String mensaje) {

        validarNoVacio(telefono, mensaje);

        if (!telefono.matches("^[0-9]{10}$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }


}

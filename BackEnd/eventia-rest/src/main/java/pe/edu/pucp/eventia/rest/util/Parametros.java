package pe.edu.pucp.eventia.rest.util;

import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.model.enums.TipoEstado;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public final class Parametros {

    private Parametros() {
    }

    public static LocalDate fecha(String nombre, String valor) throws ValidacionException {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valor.trim());
        } catch (DateTimeParseException ex) {
            throw new ValidacionException("El parametro '" + nombre + "' debe tener el formato aaaa-mm-dd.");
        }
    }

    public static LocalDateTime fechaHora(String nombre, String valor, boolean finDeDia) throws ValidacionException {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String limpio = valor.trim();
        try {
            if (limpio.contains("T")) {
                return LocalDateTime.parse(limpio);
            }
            LocalDate dia = LocalDate.parse(limpio);
            return finDeDia ? dia.atTime(LocalTime.MAX) : dia.atStartOfDay();
        } catch (DateTimeParseException ex) {
            throw new ValidacionException("El parametro '" + nombre + "' debe tener el formato aaaa-mm-dd.");
        }
    }

    public static TipoEstado estado(String valor, TipoEstado porDefecto) throws ValidacionException {
        if (valor == null || valor.isBlank()) {
            return porDefecto;
        }
        try {
            return TipoEstado.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ValidacionException("Estado no valido: '" + valor + "' (use ACTIVO o INACTIVO).");
        }
    }

    public static <T extends Comparable<? super T>> void rango(T desde, T hasta) throws ValidacionException {
        if (desde != null && hasta != null && desde.compareTo(hasta) > 0) {
            throw new ValidacionException("La fecha 'desde' no puede ser posterior a 'hasta'.");
        }
    }
}

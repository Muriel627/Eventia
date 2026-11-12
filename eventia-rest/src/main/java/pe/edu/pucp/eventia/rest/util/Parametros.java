package pe.edu.pucp.eventia.rest.util;

import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.model.enums.TipoEstado;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Lectura estricta de parametros de la URL (?desde=, ?hasta=...). Un valor vacio significa
 * "sin filtro" (null); un valor mal escrito es un error del cliente (400), no se descarta en silencio.
 */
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

    /** Acepta "aaaa-mm-dd" (inicio o fin del dia segun finDeDia) o "aaaa-mm-ddThh:mm[:ss]". */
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

    /**
     * Estado ACTIVO/INACTIVO de un cuerpo JSON. Vacio = el valor indicado (ACTIVO al crear, el actual al
     * editar); un texto desconocido es 400. Antes cualquier valor distinto de "INACTIVO" se tomaba como
     * ACTIVO, asi que un PUT sin 'estado' reactivaba el registro sin avisar.
     */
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

    /** desde no puede ser posterior a hasta (cuando ambos vienen). */
    public static <T extends Comparable<? super T>> void rango(T desde, T hasta) throws ValidacionException {
        if (desde != null && hasta != null && desde.compareTo(hasta) > 0) {
            throw new ValidacionException("La fecha 'desde' no puede ser posterior a 'hasta'.");
        }
    }
}

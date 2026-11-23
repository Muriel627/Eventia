package pe.edu.pucp.eventia.reportes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record FiltroReporte(LocalDate desde, LocalDate hasta, String oficina, String generadoPor) {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.forLanguageTag("es-PE"));

    public String periodoTexto() {
        if (desde == null && hasta == null) {
            return "Todo el historial";
        }
        if (desde != null && hasta != null) {
            return FECHA.format(desde) + " al " + FECHA.format(hasta);
        }
        return desde != null ? "Desde el " + FECHA.format(desde) : "Hasta el " + FECHA.format(hasta);
    }

    public String oficinaTexto() {
        return oficina == null || oficina.isBlank() ? "Todas las oficinas" : oficina.trim();
    }

    public String generadoPorTexto() {
        return generadoPor == null || generadoPor.isBlank() ? "Sistema Eventia" : generadoPor.trim();
    }
}

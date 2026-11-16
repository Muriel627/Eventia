package pe.edu.pucp.eventia.bl.impl.evento;

import java.time.Duration;
import java.time.LocalTime;

/** Reglas del horario de una reserva de espacio. */
public final class ReglasReserva {

    /** Una reserva dura como maximo 4 horas. */
    public static final int DURACION_MAXIMA_HORAS = 4;

    public static final String MENSAJE_DURACION = "La reserva puede durar como máximo " + DURACION_MAXIMA_HORAS + " horas.";

    private ReglasReserva() {
    }

    public static boolean excedeDuracionMaxima(LocalTime inicio, LocalTime fin) {
        return Duration.between(inicio, fin).compareTo(Duration.ofHours(DURACION_MAXIMA_HORAS)) > 0;
    }
}

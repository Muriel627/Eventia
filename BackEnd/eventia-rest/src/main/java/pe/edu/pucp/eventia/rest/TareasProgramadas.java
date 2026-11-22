package pe.edu.pucp.eventia.rest;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import pe.edu.pucp.eventia.bl.impl.automatizacion.AutomatizacionBLImpl;

import java.util.TimeZone;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * Corre las automatizaciones (sp_ejecutar_automatizaciones) mientras el servidor esta arriba:
 * transicion a TERMINADO de eventos concluidos, borradores de actas de entrada y salida, recordatorios y encuestas.
 * Cada vuelta es idempotente (no repite avisos ni borradores), asi que reiniciar el servidor no duplica nada.
 *
 * Intervalo: -Deventia.automatizaciones.minutos=N (por defecto 2). Con 0 se desactivan.
 */
@WebListener
public class TareasProgramadas implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(TareasProgramadas.class.getName());

    private ScheduledExecutorService planificador;

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"));
        long minutos = minutos();
        if (minutos <= 0) {
            LOG.info("Automatizaciones desactivadas (eventia.automatizaciones.minutos = 0).");
            return;
        }
        AutomatizacionBLImpl automatizacion = new AutomatizacionBLImpl();
        planificador = Executors.newSingleThreadScheduledExecutor(tarea -> {
            Thread hilo = new Thread(tarea, "eventia-automatizaciones");
            hilo.setDaemon(true);
            return hilo;
        });
        // scheduleWithFixedDelay: se ejecuta a los 10 segundos de iniciar y luego cada 'minutos'.
        planificador.scheduleWithFixedDelay(automatizacion::ejecutar, 10, minutos * 60, TimeUnit.SECONDS);
        LOG.info("Automatizaciones programadas cada " + minutos + " minuto(s).");
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        if (planificador != null) {
            planificador.shutdownNow();
        }
    }

    private static long minutos() {
        try {
            return Long.parseLong(System.getProperty("eventia.automatizaciones.minutos", "2").trim());
        } catch (NumberFormatException ex) {
            return 2;
        }
    }
}

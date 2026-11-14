package pe.edu.pucp.eventia.rest;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import pe.edu.pucp.eventia.bl.impl.automatizacion.AutomatizacionBLImpl;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * Corre las automatizaciones (sp_ejecutar_automatizaciones) mientras el servidor esta arriba:
 * borradores de actas de entrada y de salida, recordatorios, avisos de acta sin firmar y encuestas.
 * Cada vuelta es idempotente (no repite avisos ni borradores), asi que reiniciar el servidor no duplica nada.
 *
 * Intervalo: -Deventia.automatizaciones.minutos=N (por defecto 5). Con 0 se desactivan.
 */
@WebListener
public class TareasProgramadas implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(TareasProgramadas.class.getName());

    private ScheduledExecutorService planificador;

    @Override
    public void contextInitialized(ServletContextEvent evento) {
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
        // scheduleWithFixedDelay: una vuelta lenta nunca se solapa con la siguiente.
        planificador.scheduleWithFixedDelay(automatizacion::ejecutar, 1, minutos, TimeUnit.MINUTES);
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
            return Long.parseLong(System.getProperty("eventia.automatizaciones.minutos", "5").trim());
        } catch (NumberFormatException ex) {
            return 5;
        }
    }
}

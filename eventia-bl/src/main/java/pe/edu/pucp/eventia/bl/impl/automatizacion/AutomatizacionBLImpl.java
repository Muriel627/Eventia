package pe.edu.pucp.eventia.bl.impl.automatizacion;

import pe.edu.pucp.eventia.dao.impl.automatizacion.AutomatizacionDAOImpl;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Tareas automaticas del sistema (borradores de actas, recordatorios, encuestas...).
 * Nunca lanza excepciones: una falla se registra en el log y se reintenta en la siguiente vuelta.
 */
public class AutomatizacionBLImpl {

    private static final Logger LOG = Logger.getLogger(AutomatizacionBLImpl.class.getName());

    private final AutomatizacionDAOImpl dao = new AutomatizacionDAOImpl();

    public void ejecutar() {
        try {
            dao.ejecutar();
        } catch (Exception ex) {
            LOG.log(Level.WARNING, "No se pudieron ejecutar las automatizaciones (se reintentará)", ex);
        }
    }
}

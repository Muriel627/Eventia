package pe.edu.pucp.eventia.bl.impl.automatizacion;

import pe.edu.pucp.eventia.dao.impl.automatizacion.AutomatizacionDAOImpl;

import java.util.logging.Level;
import java.util.logging.Logger;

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

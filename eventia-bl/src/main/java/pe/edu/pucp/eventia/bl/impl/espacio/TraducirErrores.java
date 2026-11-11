package pe.edu.pucp.eventia.bl.impl.espacio;

import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;

import java.sql.SQLException;
import java.util.function.Supplier;

/** Convierte los SIGNAL de los procedimientos: 45000 -> 400, 45001 -> 404. */
public final class TraducirErrores  {
    private TraducirErrores() {
    }

    public static <T> T ejecutar(Supplier<T> accion) {
        try {
            return accion.get();
        } catch (RuntimeException ex) {
            throw traducir(ex);
        }
    }

    public static void ejecutarVoid(Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException ex) {
            throw traducir(ex);
        }
    }

    private static RuntimeException traducir(RuntimeException ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof SQLException sql) {
                if ("45000".equals(sql.getSQLState())) {
                    return new ValidacionException(sql.getMessage());
                }
                if ("45001".equals(sql.getSQLState())) {
                    return new NoEncontradoException(sql.getMessage());
                }
            }
        }
        return ex;
    }
}
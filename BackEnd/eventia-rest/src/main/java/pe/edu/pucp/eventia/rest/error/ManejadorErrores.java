package pe.edu.pucp.eventia.rest.error;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import pe.edu.pucp.eventia.bl.error.BusinessLogicException;
import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.NoAutenticadoException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ServicioExternoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;

import java.sql.SQLException;
import java.time.DateTimeException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class ManejadorErrores implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(ManejadorErrores.class.getName());

    @Context
    private Request peticion;

    @Override
    public Response toResponse(Exception ex) {
        if (ex instanceof WebApplicationException wae) {
            return conCuerpoJson(wae);
        }
        if (ex instanceof NoAutenticadoException) {
            return error(Response.Status.UNAUTHORIZED, ex.getMessage());
        }
        if (ex instanceof AccesoDenegadoException) {
            return error(Response.Status.FORBIDDEN, ex.getMessage());
        }
        if (ex instanceof ServicioExternoException) {
            LOG.log(Level.WARNING, "Servicio externo no disponible", ex);
            return error(Response.Status.SERVICE_UNAVAILABLE, ex.getMessage());
        }
        if (ex instanceof NoEncontradoException) {
            return error(Response.Status.NOT_FOUND, ex.getMessage());
        }

        SQLException sql = causaSql(ex);
        if (sql != null) {
            LOG.log(Level.WARNING, "Error de base de datos (SQLState " + sql.getSQLState() + ")", ex);
            if ("45000".equals(sql.getSQLState()) && sql.getMessage() != null) {
                return error(Response.Status.BAD_REQUEST, sql.getMessage());
            }
            if (ex instanceof IllegalArgumentException) {
                return error(Response.Status.BAD_REQUEST, ex.getMessage());
            }
            return error(Response.Status.INTERNAL_SERVER_ERROR,
                    "No se pudo completar la operacion por un problema con la base de datos. Intente nuevamente.");
        }
        if (ex instanceof ValidacionException || ex instanceof BusinessLogicException
                || ex instanceof IllegalArgumentException) {
            String mensaje = ex.getMessage() == null ? "Solicitud invalida." : ex.getMessage();

            boolean noExiste = !(ex instanceof ValidacionException) && mensaje.startsWith("No existe");
            return error(noExiste ? Response.Status.NOT_FOUND : Response.Status.BAD_REQUEST, mensaje);
        }
        if (ex instanceof DateTimeException) {
            return error(Response.Status.BAD_REQUEST, "Fecha u hora invalida.");
        }
        if (esCuerpoMalFormado(ex)) {
            return error(Response.Status.BAD_REQUEST,
                    "El cuerpo de la peticion no es un JSON valido o tiene valores con tipo incorrecto.");
        }
        if (ex instanceof IllegalStateException) {
            LOG.log(Level.WARNING, "Error de persistencia", ex);
            return error(Response.Status.INTERNAL_SERVER_ERROR, ex.getMessage());
        }
        LOG.log(Level.SEVERE, "Error no controlado en la API", ex);
        return error(Response.Status.INTERNAL_SERVER_ERROR, "Ocurrio un error interno. Intente nuevamente.");
    }

    private static SQLException causaSql(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof SQLException s) {
                return s;
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return null;
    }

    private boolean esCuerpoMalFormado(Throwable ex) {
        String metodo = peticion == null ? "" : peticion.getMethod();
        if (!("POST".equals(metodo) || "PUT".equals(metodo) || "PATCH".equals(metodo))) {
            return false;
        }
        for (Throwable t = ex; t != null; t = t.getCause()) {
            String clase = t.getClass().getName();
            if (clase.startsWith("jakarta.json.") || clase.startsWith("org.eclipse.yasson")
                    || clase.contains("Jsonb") || clase.contains("JsonParsing")
                    || clase.startsWith("com.fasterxml.jackson") || clase.startsWith("org.glassfish.json")
                    || clase.startsWith("org.eclipse.parsson")) {
                return true;
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return false;
    }


    private static Response conCuerpoJson(WebApplicationException wae) {
        Response original = wae.getResponse();
        if (original.hasEntity()) {
            return original;
        }
        String mensaje = switch (original.getStatus()) {
            case 400 -> "Solicitud invalida.";
            case 404 -> "El recurso solicitado no existe.";
            case 405 -> "Metodo HTTP no permitido para este recurso.";
            case 406 -> "Formato de respuesta no soportado: la API responde application/json.";
            case 415 -> "Tipo de contenido no soportado: envie el cuerpo como application/json.";
            default -> wae.getMessage() == null ? "Error en la solicitud." : wae.getMessage();
        };
        return Response.fromResponse(original)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", mensaje))
                .build();
    }

    public static Response error(Response.Status estado, String mensaje) {
        return Response.status(estado)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", mensaje == null ? "" : mensaje))
                .build();
    }
}

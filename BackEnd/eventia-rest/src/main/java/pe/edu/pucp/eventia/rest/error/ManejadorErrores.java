package pe.edu.pucp.eventia.rest.error;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Traduce TODAS las excepciones de la API a una respuesta JSON {"error": "..."}
 * con el codigo HTTP correcto. Asi los recursos no repiten try/catch:
 *
 *   NoEncontradoException ................................ 404
 *   ValidacionException, BusinessLogicException,
 *   IllegalArgumentException (estilo historico de la BL) .. 400 (404 si dice "No existe")
 *   IllegalStateException ................................ 500 con su mensaje
 *   Cualquier otra ....................................... 500 generico (se registra en el log)
 */
@Provider
public class ManejadorErrores implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(ManejadorErrores.class.getName());

    @Override
    public Response toResponse(Exception ex) {
        if (ex instanceof WebApplicationException wae) {
            return wae.getResponse();                          // 404 de ruta, 405, etc.
        }
        if (ex instanceof NoEncontradoException) {
            return error(Response.Status.NOT_FOUND, ex.getMessage());
        }
        if (ex instanceof ValidacionException || ex instanceof BusinessLogicException
                || ex instanceof IllegalArgumentException) {
            String mensaje = ex.getMessage() == null ? "Solicitud invalida." : ex.getMessage();
            Response.Status estado = mensaje.startsWith("No existe") ? Response.Status.NOT_FOUND : Response.Status.BAD_REQUEST;
            return error(estado, mensaje);
        }
        if (ex instanceof IllegalStateException) {
            LOG.log(Level.WARNING, "Error de persistencia", ex);
            return error(Response.Status.INTERNAL_SERVER_ERROR, ex.getMessage());
        }
        LOG.log(Level.SEVERE, "Error no controlado en la API", ex);
        return error(Response.Status.INTERNAL_SERVER_ERROR, "Ocurrio un error interno. Intente nuevamente.");
    }

    public static Response error(Response.Status estado, String mensaje) {
        return Response.status(estado)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", mensaje == null ? "" : mensaje))
                .build();
    }
}
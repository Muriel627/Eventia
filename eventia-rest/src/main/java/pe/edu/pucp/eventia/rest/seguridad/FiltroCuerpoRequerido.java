package pe.edu.pucp.eventia.rest.seguridad;

import jakarta.annotation.Priority;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.MatrixParam;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import pe.edu.pucp.eventia.rest.error.ManejadorErrores;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.List;

/**
 * Si el metodo del recurso espera un cuerpo (un parametro sin @PathParam/@QueryParam/...) y la
 * peticion llega sin cuerpo, responde 400 en vez de dejar que el recurso reciba null y falle con
 * una NullPointerException (500). Aplica a TODOS los recursos: POST, PUT y PATCH con DTO.
 */
@Provider
@Priority(Priorities.USER)
public class FiltroCuerpoRequerido implements ContainerRequestFilter {

    private static final List<Class<? extends Annotation>> NO_ES_CUERPO = List.of(
            PathParam.class, QueryParam.class, HeaderParam.class, CookieParam.class,
            MatrixParam.class, FormParam.class, BeanParam.class, Context.class, DefaultValue.class);

    @Context
    private ResourceInfo recurso;

    @Override
    public void filter(ContainerRequestContext contexto) throws IOException {
        Method metodo = recurso == null ? null : recurso.getResourceMethod();
        if (metodo == null || !esperaCuerpo(metodo) || contexto.hasEntity()) {
            return;
        }
        contexto.abortWith(ManejadorErrores.error(Response.Status.BAD_REQUEST,
                "Falta el cuerpo de la peticion (JSON)."));
    }

    private static boolean esperaCuerpo(Method metodo) {
        for (Parameter p : metodo.getParameters()) {
            boolean anotado = false;
            for (Class<? extends Annotation> a : NO_ES_CUERPO) {
                if (p.isAnnotationPresent(a)) {
                    anotado = true;
                    break;
                }
            }
            if (!anotado) {
                return true;
            }
        }
        return false;
    }
}

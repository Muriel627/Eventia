package pe.edu.pucp.eventia.service;

import pe.edu.pucp.eventia.bl.UsuarioBL;
import pe.edu.pucp.eventia.bl.impl.UsuarioBLImpl;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.util.ArrayList;

/**
 * Sesion del usuario actual. Ya no guarda usuarios ni contrasenas en memoria:
 * el login lo valida la PUCP a traves de UsuarioBL.
 */
public class GestorAutenticacion {
    private final UsuarioBL usuarioBL;
    private Usuario usuarioLogueadoActual;

    public GestorAutenticacion() {
        this(new UsuarioBLImpl());
    }

    public GestorAutenticacion(UsuarioBL usuarioBL) {
        this.usuarioBL = usuarioBL;
    }

    public ArrayList<Usuario> getUsuariosRegistrados() {
        return new ArrayList<>(usuarioBL.listAll());
    }

    public Usuario getUsuarioLogueadoActual() {
        return usuarioLogueadoActual;
    }

    /** Devuelve true si la PUCP acepto las credenciales y el usuario existe en Eventia. */
    public boolean iniciarSesion(String usuarioPUCP, String contrasena) {
        try {
            this.usuarioLogueadoActual = usuarioBL.iniciarSesion(usuarioPUCP, contrasena);
            return true;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.err.println(ex.getMessage());
            return false;
        }
    }

    public void cerrarSesion() {
        if (this.usuarioLogueadoActual != null) {
            usuarioBL.cerrarSesion(usuarioLogueadoActual.getIdUsuario());
            this.usuarioLogueadoActual.invalidarSesion();
            this.usuarioLogueadoActual = null;
        }
    }

    public CategoriaUsuario obtenerRolActual() {
        if (validarSesionActiva()) {
            return usuarioLogueadoActual.getCategoriaUsuario();
        }
        return null;
    }

    /** Revisa en la BD que el token siga vigente (y renueva los 15 minutos). */
    public boolean validarSesionActiva() {
        if (usuarioLogueadoActual == null) {
            return false;
        }
        Usuario vigente = usuarioBL.validarSesion(usuarioLogueadoActual.getTokenSesion());
        if (vigente == null) {
            usuarioLogueadoActual = null;
            return false;
        }
        usuarioLogueadoActual = vigente;
        return true;
    }

    public void registrarUsuario(Usuario usuario) {
        usuarioBL.save(usuario);
    }
}



package pe.edu.pucp.eventia.controller;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;

import pe.edu.pucp.eventia.model.Usuario;
import pe.edu.pucp.eventia.model.TipoUsuario;
import java.util.ArrayList;

public class GestorAutenticacion {
    private ArrayList<Usuario> usuariosRegistrados;
    private Usuario usuarioLogueadoActual;

    public GestorAutenticacion() {
        this.usuariosRegistrados = new ArrayList<>();
    }

    public ArrayList<Usuario> getUsuariosRegistrados() {
        return usuariosRegistrados;
    }

    public void setUsuariosRegistrados(ArrayList<Usuario> usuariosRegistrados) {
        this.usuariosRegistrados = usuariosRegistrados;
    }

    public Usuario getUsuarioLogueadoActual() {
        return usuarioLogueadoActual;
    }

    public void setUsuarioLogueadoActual(Usuario usuarioLogueadoActual) {
        this.usuarioLogueadoActual = usuarioLogueadoActual;
    }

    public boolean iniciarSesion(String correoPUCP, String contrasena) {
        if (verificarCredencialesPUCP(correoPUCP, contrasena)) {
            for (Usuario u : usuariosRegistrados) {
                if (u.getCorreoPUCP().equals(correoPUCP)) {
                    u.actualizarToken(u.generarTokenSesion());
                    this.usuarioLogueadoActual = u;
                    return true;
                }
            }
        }
        return false;
    }

    public void cerrarSesion() {
        if (this.usuarioLogueadoActual != null) {
            this.usuarioLogueadoActual.invalidarSesion();
            this.usuarioLogueadoActual = null;
        }
    }

    public boolean verificarCredencialesPUCP(String correoPUCP, String contrasena) {
        for (Usuario u : usuariosRegistrados) {
            if (u.getCorreoPUCP().equals(correoPUCP)) {
                return u.validarContrasena(contrasena);
            }
        }
        return false;
    }

    public TipoUsuario obtenerRolActual() {
        if (usuarioLogueadoActual != null && validarSesionActiva()) {
            return usuarioLogueadoActual.getTipoUsuario();
        }
        return null;
    }

    public boolean validarSesionActiva() {
        if (usuarioLogueadoActual != null) {
            return !usuarioLogueadoActual.sesionExpirada();
        }
        return false;
    }

    public void registrarUsuario(Usuario usuario) {
        this.usuariosRegistrados.add(usuario);
    }
}



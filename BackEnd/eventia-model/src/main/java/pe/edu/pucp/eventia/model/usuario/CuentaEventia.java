package pe.edu.pucp.eventia.model.usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public record CuentaEventia(
        int idAsistente,
        String codigoPUCP,
        String correo,
        String nombres,
        String apellidoPaterno,
        String apellidoMaterno,
        String documentoIdentidad,
        String tipoCuenta,
        String cargo,
        String categoria,
        int nivelPrioridad,
        String estado,
        String organizacion,
        Integer idOficina,
        String oficina,
        boolean esAutoridad,
        boolean esOrganizador,
        LocalDateTime ultimoAcceso,
        String rolExterno) {

    public static final String ORGANIZACION_ESTUDIANTIL = "ORGANIZACION_ESTUDIANTIL";
    public static final String ROL_EXTERNO_ADMINISTRADOR = "ADMINISTRADOR";
    public static final String ROL_EXTERNO_AUTORIDAD = "AUTORIDAD";

    public boolean administraOficina() {
        return idOficina != null;
    }

    public boolean esOrganizacion() {
        return ORGANIZACION_ESTUDIANTIL.equals(tipoCuenta);
    }

    public boolean esEstudiante() {
        return "ESTUDIANTE".equals(categoria);
    }


    public boolean tieneRolAutoridad() {
        return !esEstudiante() && !esOrganizacion()
                && ("ALTAS_AUTORIDADES".equals(categoria) || "AUTORIDADES_UNIDAD_ACADEMICA".equals(categoria)
                    || ROL_EXTERNO_AUTORIDAD.equals(rolExterno));
    }


    public boolean tieneRolAdministrador() {
        return !esEstudiante() && !esOrganizacion()
                && (administraOficina() || ROL_EXTERNO_ADMINISTRADOR.equals(rolExterno));
    }

    public boolean puedeAsistir() {
        return !esOrganizacion();
    }

    public boolean puedeOrganizar() {
        return !esEstudiante();
    }

    public List<String> roles() {
        List<String> roles = new ArrayList<>();
        if (puedeAsistir()) roles.add("Asistente");
        if (puedeOrganizar()) roles.add("Organizador");
        if (tieneRolAutoridad()) roles.add("Autoridad");
        if (tieneRolAdministrador()) roles.add("Administrador");
        return roles;
    }

    public boolean estaActiva() {
        return "ACTIVO".equals(estado);
    }

    public String apellidos() {
        String materno = apellidoMaterno == null ? "" : apellidoMaterno.trim();
        return (apellidoPaterno == null ? "" : apellidoPaterno.trim()) + (materno.isEmpty() ? "" : " " + materno);
    }

    public String nombreCompleto() {
        return (nombres + " " + apellidos()).trim();
    }

    public String rolMasAlto() {

        if ("ESTUDIANTE".equals(categoria)) return "Asistente";
        if (tieneRolAdministrador()) return "Administrador";
        if (tieneRolAutoridad()) return "Autoridad";
        if (puedeOrganizar()) return "Organizador";
        return "Asistente";
    }
}
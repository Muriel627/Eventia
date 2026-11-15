package pe.edu.pucp.eventia.model.usuario;

import java.time.LocalDateTime;

/**
 * Vista de una persona tal como la necesita el inicio de sesion y la gestion
 * de usuarios: datos de ASISTENTE + su categoria + los roles que tiene en
 * Eventia (ADMINISTRADOR, AUTORIDAD, ORGANIZADOR). Se arma con la vista
 * vw_cuenta de la base de datos.
 */
public record CuentaEventia(
        int idAsistente,
        String codigoPUCP,
        String correo,
        String nombres,
        String apellidoPaterno,
        String apellidoMaterno,
        String documentoIdentidad,
        String tipoCuenta,          // PERSONA u ORGANIZACION_ESTUDIANTIL
        String cargo,
        String categoria,           // nombre de CATEGORIA_USUARIO
        int nivelPrioridad,
        String estado,              // ACTIVO o INACTIVO
        String organizacion,        // unidad u oficina a la que representa
        boolean femenino,
        Integer idOficina,          // no nulo si administra una oficina
        String oficina,
        boolean esAutoridad,
        boolean esOrganizador,
        LocalDateTime ultimoAcceso) {

    public static final String ORGANIZACION_ESTUDIANTIL = "ORGANIZACION_ESTUDIANTIL";

    public boolean administraOficina() {
        return idOficina != null;
    }

    public boolean esOrganizacion() {
        return ORGANIZACION_ESTUDIANTIL.equals(tipoCuenta);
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

    /**
     * Rol mas alto, con la misma regla que ReglasRoles.RolMasAlto del frontend:
     * administra una oficina > autoridad > puede reservar u organizacion > asistente.
     */
    public String rolMasAlto() {
        if (administraOficina()) return "Administrador";
        if (esAutoridad || "ALTAS_AUTORIDADES".equals(categoria)
                || "AUTORIDADES_UNIDAD_ACADEMICA".equals(categoria)) return "Autoridad";
        if (esOrganizacion() || !"ESTUDIANTE".equals(categoria)) return "Organizador";
        return "Asistente";
    }
}
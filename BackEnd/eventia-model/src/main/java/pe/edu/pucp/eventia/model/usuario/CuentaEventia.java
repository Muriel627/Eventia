package pe.edu.pucp.eventia.model.usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
        LocalDateTime ultimoAcceso,
        String rolExterno) {      // rol que declaro la API de la PUCP (ASISTENTE, ORGANIZADOR, AUTORIDAD, ADMINISTRADOR) o null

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

    /**
     * Reglas de roles:
     *  - Un ESTUDIANTE es solo Asistente (no organiza ni reserva).
     *  - Una ORGANIZACION estudiantil es solo Organizador (nunca asistente comun).
     *  - Administradores y Autoridades pueden ser tambien Asistentes y Organizadores.
     */
    public boolean tieneRolAutoridad() {
        return !esEstudiante() && !esOrganizacion()
                && ("ALTAS_AUTORIDADES".equals(categoria) || "AUTORIDADES_UNIDAD_ACADEMICA".equals(categoria)
                    || ROL_EXTERNO_AUTORIDAD.equals(rolExterno));
    }

    /**
     * Administrador: tiene una oficina asignada o la API de la PUCP lo declara ADMINISTRADOR. Sin oficina el rol
     * existe (puede entrar como Administrador) pero no tiene alcance: no aprueba espacios ni edita oficinas
     * hasta que una Autoridad lo asigne a una oficina.
     */
    public boolean tieneRolAdministrador() {
        return !esEstudiante() && !esOrganizacion()
                && (administraOficina() || ROL_EXTERNO_ADMINISTRADOR.equals(rolExterno));
    }

    /** Puede inscribirse a eventos como asistente: todos menos las organizaciones estudiantiles. */
    public boolean puedeAsistir() {
        return !esOrganizacion();
    }

    /** Puede organizar eventos y solicitar espacios: todos menos los estudiantes. */
    public boolean puedeOrganizar() {
        return !esEstudiante();
    }

    /** Roles que puede usar la cuenta, de menor a mayor peso. */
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

    /**
     * Rol mas alto (ESTUDIANTE siempre es Asistente), con la misma regla que ReglasRoles.RolMasAlto del frontend. Depende de la
     * CATEGORIA (no de filas sueltas en AUTORIDAD u ORGANIZADOR, que pueden quedar huerfanas):
     * administra una oficina (o la API de la PUCP lo declara ADMINISTRADOR) > categoria de autoridad
     * > organizacion estudiantil o categoria que puede reservar (todas menos ESTUDIANTE) > asistente.
     * Las banderas esAutoridad / esOrganizador solo describen las filas de subtipo y no influyen aqui.
     */
    public String rolMasAlto() {
        // Un ESTUDIANTE es solo estudiante: nunca es administrador, autoridad ni organizador,
        // aunque existan filas sueltas en ADMINISTRADOR/AUTORIDAD/ORGANIZADOR.
        if ("ESTUDIANTE".equals(categoria)) return "Asistente";
        if (tieneRolAdministrador()) return "Administrador";
        if (tieneRolAutoridad()) return "Autoridad";
        if (puedeOrganizar()) return "Organizador";
        return "Asistente";
    }
}
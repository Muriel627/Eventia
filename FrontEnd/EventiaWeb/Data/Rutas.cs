namespace EventiaWeb.Data;

public static class Rutas
{
    public const string IniciarSesion = "";
    public const string SeleccionRol = "roles";
    public const string Inicio = "inicio";

    public const string EventosListar = "eventos/listar";
    public static string EventoVer(string id) => $"eventos/ver/{id}";
    public static string EventoReprogramar(string id) => $"eventos/reprogramar/{id}";
    public static string EventoCancelar(string id) => $"eventos/cancelar/{id}";

    public static string EventosDeOrganizador(string organizador) =>
        $"{EventosListar}?organizador={Uri.EscapeDataString(organizador)}";
    public static string EventosDeFacultad(string facultad) =>
        $"{EventosListar}?facultad={Uri.EscapeDataString(facultad)}";

    public static string EventosEnLugar(string lugar) =>
        $"{EventosListar}?lugar={Uri.EscapeDataString(lugar)}";
    public static string OrganizadorPerfil(string organizador) =>
        $"organizadores/ver/{Uri.EscapeDataString(organizador)}";

    public const string InscripcionesListar = "inscripciones/listar";
    public const string EventosAsistidos = "inscripciones/asistidos";
    public static string InscripcionRegistrar(string idEvento) => $"inscripciones/registrar/{idEvento}";
    public static string EncuestaRegistrar(string idEvento) => $"encuestas/registrar/{idEvento}";

    public const string SolicitudesListar = "solicitudes/listar";
    public const string SolicitudRegistrar = "solicitudes/registrar";
    public static string SolicitudDuplicar(string idEvento) => $"solicitudes/registrar?copiar={idEvento}";
    public static string SolicitudEditar(string idEvento) => $"solicitudes/editar/{idEvento}";
    public static string SolicitudSeguimiento(string idEvento) => $"solicitudes/seguimiento/{idEvento}";
    public static string SolicitudComprobante(string idEvento) => $"solicitudes/comprobante/{idEvento}";
    public static string PonentesListar(string idEvento) => $"ponentes/listar/{idEvento}";

    public const string ArticulosListar = "articulos/listar";
    public const string ArticuloRegistrar = "articulos/registrar";
    public static string ArticuloEditar(int id) => $"articulos/editar/{id}";

    public const string EspaciosBuscar = "espacios/buscar";
    public const string EspaciosListar = "espacios/listar";
    public const string EspacioRegistrar = "espacios/registrar";
    public static string EspacioEditar(int id) => $"espacios/editar/{id}";

    public const string AprobacionesAutoridad = "aprobaciones/autoridad/listar";
    public const string AprobacionesAdministrador = "aprobaciones/administrador/listar";
    public static string AprobacionEvaluar(int id) => $"aprobaciones/evaluar/{id}";

    public const string Panel = "panel/ver";

    public const string DireccionesListar = "direcciones/listar";
    public const string DireccionRegistrar = "direcciones/registrar";
    public static string DireccionEditar(int id) => $"direcciones/editar/{id}";
    public const string OficinasListar = "oficinas/listar";
    public const string OficinaRegistrar = "oficinas/registrar";
    public static string OficinaEditar(int id) => $"oficinas/editar/{id}";
    public static string OficinasDeDireccion(int idDireccion) => $"oficinas/listar?direccion={idDireccion}";

    public const string AuditoriaListar = "auditoria/listar";
    public const string ReportesVer = "reportes/ver";

    public const string NotificacionesListar = "notificaciones/listar";

    public const string ActasListar = "actas/listar";
    public const string MisActasOrganizador = "organizador/mis-actas";
    public static string ActaRecepcionRegistrar(string idEvento) => $"actas/recepcion/registrar/{idEvento}";
    public static string ActaSalidaRegistrar(string idEvento) => $"actas/salida/registrar/{idEvento}";
    public static string ActaVer(string idActa) => $"actas/ver/{idActa}";
}


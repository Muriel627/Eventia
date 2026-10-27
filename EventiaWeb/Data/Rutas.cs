namespace EventiaWeb.Data;

// =====================================================================
// RUTAS DE LA APLICACIÓN
// Formato entidad/acción, como en clase (platos/listar, clientes/registrar).
// Todas las páginas usan estas constantes para enlazar entre sí, así un
// cambio de ruta se hace en un solo lugar.
// =====================================================================
public static class Rutas
{
    // Acceso
    public const string SeleccionUsuario = "";
    public static string Login(string rol) => $"login/{rol.ToLowerInvariant()}";
    public const string Inicio = "inicio";

    // Eventos
    public const string EventosListar = "eventos/listar";
    public static string EventoVer(string id) => $"eventos/ver/{id}";
    public static string EventoReprogramar(string id) => $"eventos/reprogramar/{id}";

    // Inscripciones y encuestas (asistente)
    public const string InscripcionesListar = "inscripciones/listar";
    public static string InscripcionRegistrar(string idEvento) => $"inscripciones/registrar/{idEvento}";
    public static string EncuestaRegistrar(string idEvento) => $"encuestas/registrar/{idEvento}";

    // Solicitudes de reserva (organizador)
    public const string SolicitudesListar = "solicitudes/listar";
    public const string MisEventosOrganizador = "organizador/mis-eventos";
    public const string SolicitudRegistrar = "solicitudes/registrar";
    public const string ReservaNueva = "reserva/nueva";
    public static string SolicitudEditar(string idEvento) => $"solicitudes/editar/{idEvento}";
    public static string SolicitudSeguimiento(string idEvento) => $"solicitudes/seguimiento/{idEvento}";
    public static string SolicitudComprobante(string idEvento) => $"solicitudes/comprobante/{idEvento}";
    public static string PonentesListar(string idEvento) => $"ponentes/listar/{idEvento}";
    public const string EventoReprogramarBase = "eventos/reprogramar";

    // Espacios
    public const string EspaciosBuscar = "espacios/buscar";
    public const string EspaciosListar = "espacios/listar";
    public const string EspacioRegistrar = "espacios/registrar";
    public static string EspacioEditar(int id) => $"espacios/editar/{id}";

    // Aprobaciones
    public const string AprobacionesAutoridad = "aprobaciones/autoridad/listar";
    public const string AprobacionesAdministrador = "aprobaciones/administrador/listar";
    public static string AprobacionEvaluar(int id) => $"aprobaciones/evaluar/{id}";

    // Administración
    public const string Panel = "panel/ver";
    public const string UsuariosListar = "usuarios/listar";
    public const string UsuarioRegistrar = "usuarios/registrar";
    public static string UsuarioEditar(int id) => $"usuarios/editar/{id}";

    // Notificaciones
    public const string NotificacionesListar = "notificaciones/listar";
}

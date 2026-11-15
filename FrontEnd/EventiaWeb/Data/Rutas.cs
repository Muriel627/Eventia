namespace EventiaWeb.Data;

// =====================================================================
// RUTAS DE LA APLICACIÓN
// Formato entidad/acción, como en clase (platos/listar, clientes/registrar).
// Todas las páginas usan estas constantes para enlazar entre sí, así un
// cambio de ruta se hace en un solo lugar.
// =====================================================================
public static class Rutas
{
    // Acceso: login general -> selección de rol -> inicio
    public const string IniciarSesion = "";
    public const string SeleccionRol = "roles";
    public const string Inicio = "inicio";

    // Eventos
    public const string EventosListar = "eventos/listar";
    public static string EventoVer(string id) => $"eventos/ver/{id}";
    public static string EventoReprogramar(string id) => $"eventos/reprogramar/{id}";
    public static string EventoCancelar(string id) => $"eventos/cancelar/{id}";

    // RF-06: catálogo filtrado por organizador mediante parámetro GET.
    public static string EventosDeOrganizador(string organizador) =>
        $"{EventosListar}?organizador={Uri.EscapeDataString(organizador)}";
    // RF-06: catálogo filtrado por facultad y por lugar, también por GET.
    public static string EventosDeFacultad(string facultad) =>
        $"{EventosListar}?facultad={Uri.EscapeDataString(facultad)}";

    public static string EventosEnLugar(string lugar) =>
        $"{EventosListar}?lugar={Uri.EscapeDataString(lugar)}";
    // RF-08: ficha pública con el historial y la reputación del organizador.
    public static string OrganizadorPerfil(string organizador) =>
        $"organizadores/ver/{Uri.EscapeDataString(organizador)}";

    // Inscripciones y encuestas (asistente)
    public const string InscripcionesListar = "inscripciones/listar";
    public const string EventosAsistidos = "inscripciones/asistidos";
    public static string InscripcionRegistrar(string idEvento) => $"inscripciones/registrar/{idEvento}";
    public static string EncuestaRegistrar(string idEvento) => $"encuestas/registrar/{idEvento}";

    // Solicitudes de reserva (organizador)
    public const string SolicitudesListar = "solicitudes/listar";
    public const string SolicitudRegistrar = "solicitudes/registrar";
    // Nueva solicitud con los datos de un evento anterior (solo se elige la fecha).
    public static string SolicitudDuplicar(string idEvento) => $"solicitudes/registrar?copiar={idEvento}";
    public static string SolicitudEditar(string idEvento) => $"solicitudes/editar/{idEvento}";
    public static string SolicitudSeguimiento(string idEvento) => $"solicitudes/seguimiento/{idEvento}";
    public static string SolicitudComprobante(string idEvento) => $"solicitudes/comprobante/{idEvento}";
    public static string PonentesListar(string idEvento) => $"ponentes/listar/{idEvento}";

    // Artículos: catálogo maestro de equipamiento (tabla ARTICULO)
    public const string ArticulosListar = "articulos/listar";
    public const string ArticuloRegistrar = "articulos/registrar";
    public static string ArticuloEditar(int id) => $"articulos/editar/{id}";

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

    // Estructura organizativa (direcciones y oficinas)
    public const string DireccionesListar = "direcciones/listar";
    public const string DireccionRegistrar = "direcciones/registrar";
    public static string DireccionEditar(int id) => $"direcciones/editar/{id}";
    public const string OficinasListar = "oficinas/listar";
    public const string OficinaRegistrar = "oficinas/registrar";
    public static string OficinaEditar(int id) => $"oficinas/editar/{id}";
    public static string OficinasDeDireccion(int idDireccion) => $"oficinas/listar?direccion={idDireccion}";

    // Auditoría y reportes (administrador)
    public const string AuditoriaListar = "auditoria/listar";
    public const string ReportesVer = "reportes/ver";

    // Notificaciones
    public const string NotificacionesListar = "notificaciones/listar";

    // Actas de Entrada (Recepción) y Salida (Devolución) de Espacios
    public const string ActasListar = "actas/listar";
    public const string MisActasOrganizador = "organizador/mis-actas";
    public const string AsistenciaRegistrar = "organizador/asistencia";
    public static string ActaRecepcionRegistrar(string idEvento) => $"actas/recepcion/registrar/{idEvento}";
    public static string ActaSalidaRegistrar(string idEvento) => $"actas/salida/registrar/{idEvento}";
    public static string ActaVer(string idActa) => $"actas/ver/{idActa}";
}


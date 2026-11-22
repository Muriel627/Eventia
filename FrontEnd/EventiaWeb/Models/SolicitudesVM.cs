namespace EventiaWeb.Models;

// =====================================================================
// MODELOS DE VISTA DEL INTEGRANTE 3 (RF-05 solicitud, RF-09 cancelación
// y reprogramación). Los llena el servicio REST a partir de los DTO; las
// páginas de Solicitudes, Eventos (reprogramar/cancelar) y Ponentes solo
// trabajan con estas clases, nunca con los datos de demostración.
// =====================================================================

public class SolicitudResumenVM
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string TipoEvento { get; set; } = "";
    public string Modalidad { get; set; } = "";
    public string Estado { get; set; } = "";
    public DateOnly Fecha { get; set; }
    public TimeOnly HoraInicio { get; set; }
    public TimeOnly HoraFin { get; set; }
    public int Capacidad { get; set; }
    public int IdEspacio { get; set; }
    public string Espacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public DateTime? FechaSolicitud { get; set; }
    public int Inscritos { get; set; }
    public bool EnConflicto { get; set; }

    public string Horario => $"{HoraInicio:HH\\:mm} - {HoraFin:HH\\:mm}";
}

public class PasoAprobacionVM
{
    public int IdAprobacion { get; set; }
    public string TipoAprobacion { get; set; } = "";   // AUTORIDAD | ADMINISTRADOR_ESPACIO
    public string Estado { get; set; } = "";           // PENDIENTE | APROBADO | RECHAZADO
    public DateTime? FechaEmision { get; set; }
    public DateTime? FechaRespuesta { get; set; }
    public string MotivoRechazo { get; set; } = "";
    public string Observacion { get; set; } = "";
    public string Responsable { get; set; } = "";
}

public class SeguimientoVM
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string Descripcion { get; set; } = "";
    public string TipoEvento { get; set; } = "";
    public string Modalidad { get; set; } = "";
    public string Estado { get; set; } = "";
    public DateOnly Fecha { get; set; }
    public TimeOnly HoraInicio { get; set; }
    public TimeOnly HoraFin { get; set; }
    public int Capacidad { get; set; }
    public string UrlTransmision { get; set; } = "";
    public string MotivoCancelacion { get; set; } = "";
    public int IdEspacio { get; set; }
    public string Espacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public int CapacidadMaximaEspacio { get; set; }
    public string Organizador { get; set; } = "";
    public string CodigoOrganizador { get; set; } = "";
    public string CorreoOrganizador { get; set; } = "";
    public DateTime? FechaSolicitud { get; set; }
    public int Inscritos { get; set; }
    public bool EnConflicto { get; set; }
    public List<string> Requisitos { get; set; } = new();
    public List<PasoAprobacionVM> Pasos { get; set; } = new();

    // Resumen de las actas (tablas de I5), solo lectura.
    public string IdActaRecepcion { get; set; } = "";
    public DateTime? FechaRecepcion { get; set; }
    public string EstadoEspacioRecepcion { get; set; } = "";
    public string IdActaSalida { get; set; } = "";
    public DateTime? FechaSalida { get; set; }
    public int? Puntaje { get; set; }
    public bool? Vistado { get; set; }
    public bool? HuboDanios { get; set; }
    public string DetalleDanios { get; set; } = "";

    public string Horario => $"{HoraInicio:HH\\:mm} - {HoraFin:HH\\:mm}";
    public DateTime Inicio => Fecha.ToDateTime(HoraInicio);

    // ¿La cuenta conectada es la dueña del evento? (código PUCP o correo)
    public bool EsDe(string identificador) =>
        !string.IsNullOrWhiteSpace(identificador) &&
        (string.Equals(CodigoOrganizador, identificador, StringComparison.OrdinalIgnoreCase) ||
         string.Equals(CorreoOrganizador, identificador, StringComparison.OrdinalIgnoreCase));
}

public class EspacioReservableVM
{
    public int IdEspacio { get; set; }
    public string Nombre { get; set; } = "";
    public string TipoEspacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public int CapacidadMaxima { get; set; }
    public string Estado { get; set; } = "";
    public string Oficina { get; set; } = "";
    public bool EnMantenimiento { get; set; }
    public List<string> Inventario { get; set; } = new();
}

// Cruce de horario según el contrato C1 (lo calcula I2).
public class ConflictoHorarioVM
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string Organizador { get; set; } = "";
    public TimeOnly HoraInicio { get; set; }
    public TimeOnly HoraFin { get; set; }
    public string Estado { get; set; } = "";
    public int NivelPrioridad { get; set; }          // prioridad del organizador de esa reserva (1 = la mas alta)

    public string Horario => $"{HoraInicio:HH\\:mm} - {HoraFin:HH\\:mm}";
}

// Resultado de consultar C1: si el endpoint de I2 aún no responde,
// Verificado = false y la pantalla lo avisa en vez de inventar datos.
public class RevisionConflictosVM
{
    public bool Verificado { get; set; }
    public string Aviso { get; set; } = "";
    public List<ConflictoHorarioVM> Conflictos { get; set; } = new();
}

public class ResultadoSolicitudVM
{
    public string IdEvento { get; set; } = "";
    public string TipoAprobacion { get; set; } = "";
    public bool EnConflicto { get; set; }
    public string Mensaje { get; set; } = "";
}

public class PonenteEventoVM
{
    public int IdPonente { get; set; }
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string Afiliacion { get; set; } = "";
    public string Biografia { get; set; } = "";
    public string? FotoBase64 { get; set; }
    public string? FotoTipo { get; set; }
    public bool QuitarFoto { get; set; }

    public bool TieneFoto => !string.IsNullOrEmpty(FotoBase64);
    public string FotoDataUrl => TieneFoto ? $"data:{FotoTipo ?? "image/jpeg"};base64,{FotoBase64}" : "";
}

// Textos y listas de los enum que usan las pantallas del I3.
// (Mismos textos que la versión de demostración, pero sin depender de ella.)
public static class TextosSolicitud
{
    public static readonly string[] TiposEvento = { "TALLER", "CHARLA", "CONGRESO", "FERIA", "HACKATON" };
    public static readonly string[] Modalidades = { "PRESENCIAL", "HIBRIDO", "VIRTUAL" };

    // Filtro de "Mis eventos": TERMINADO no se ofrece (lo maneja I6).
    public static readonly string[] EstadosFiltro = { "PENDIENTE", "APROBADO", "RECHAZADO", "CANCELADO", "REPROGRAMADO" };

    private static readonly Dictionary<string, string> textos = new()
    {
        ["TALLER"] = "Taller", ["CHARLA"] = "Charla", ["CONGRESO"] = "Congreso", ["FERIA"] = "Feria", ["HACKATON"] = "Hackatón",
        ["PRESENCIAL"] = "Presencial", ["HIBRIDO"] = "Híbrido", ["VIRTUAL"] = "Virtual",
        ["PENDIENTE"] = "Pendiente", ["APROBADO"] = "Aprobado", ["RECHAZADO"] = "Rechazado",
        ["CANCELADO"] = "Cancelado", ["REPROGRAMADO"] = "Reprogramado", ["TERMINADO"] = "Terminado",
        ["AUTORIDAD"] = "Autoridad", ["ADMINISTRADOR_ESPACIO"] = "Administrador de espacio",
        ["SALON"] = "Salón", ["LABORATORIO"] = "Laboratorio", ["AUDITORIO"] = "Auditorio",
        ["CANCHA_DEPORTIVA"] = "Cancha deportiva", ["SALA_USOS_MULTIPLES"] = "Sala de usos múltiples",
        ["AREA_VERDE"] = "Área verde", ["SALA_ESTUDIO"] = "Sala de estudio",
    };

    public static string Etiqueta(string? valor) =>
        string.IsNullOrEmpty(valor) ? "" :
        textos.TryGetValue(valor, out var texto) ? texto :
        char.ToUpper(valor[0]) + valor[1..].ToLower().Replace('_', ' ');
}

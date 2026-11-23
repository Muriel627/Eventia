namespace EventiaWeb.DTOs;

public class SolicitudDTO
{
    public string Organizador { get; set; } = "";
    public int IdEspacio { get; set; }
    public string Fecha { get; set; } = "";
    public string HoraInicio { get; set; } = "";
    public string HoraFin { get; set; } = "";
    public int Capacidad { get; set; }
    public string Nombre { get; set; } = "";
    public string Descripcion { get; set; } = "";
    public string TipoEvento { get; set; } = "";
    public string Modalidad { get; set; } = "";
    public string? UrlTransmision { get; set; }
    public List<string> Requisitos { get; set; } = new();
    public string? JustificacionConflicto { get; set; }
}

public class RespuestaSolicitudDTO
{
    public string IdEvento { get; set; } = "";
    public string TipoAprobacion { get; set; } = "";
    public int EnConflicto { get; set; }
    public string Mensaje { get; set; } = "";
}

public class SolicitudResumenDTO
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string TipoEvento { get; set; } = "";
    public string TipoModalidad { get; set; } = "";
    public string Estado { get; set; } = "";
    public string Fecha { get; set; } = "";
    public string HoraInicio { get; set; } = "";
    public string HoraFin { get; set; } = "";
    public int Capacidad { get; set; }
    public int IdEspacio { get; set; }
    public string Espacio { get; set; } = "";
    public string? Ubicacion { get; set; }
    public string? FechaSolicitud { get; set; }
    public int Inscritos { get; set; }
    public int EnConflicto { get; set; }
}

public class PasoAprobacionDTO
{
    public int IdAprobacion { get; set; }
    public string TipoAprobacion { get; set; } = "";
    public string Estado { get; set; } = "";
    public string? FechaEmision { get; set; }
    public string? FechaRespuesta { get; set; }
    public string? MotivoRechazo { get; set; }
    public string? Observacion { get; set; }
    public string? Responsable { get; set; }
}

public class SeguimientoDTO
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string? Descripcion { get; set; }
    public string TipoEvento { get; set; } = "";
    public string TipoModalidad { get; set; } = "";
    public string Estado { get; set; } = "";
    public string Fecha { get; set; } = "";
    public string HoraInicio { get; set; } = "";
    public string HoraFin { get; set; } = "";
    public int Capacidad { get; set; }
    public string? UrlTransmision { get; set; }
    public string? MotivoCancelacion { get; set; }
    public int IdEspacio { get; set; }
    public string Espacio { get; set; } = "";
    public string? Ubicacion { get; set; }
    public int CapacidadMaximaEspacio { get; set; }
    public int IdOrganizador { get; set; }
    public string Organizador { get; set; } = "";
    public string? CodigoOrganizador { get; set; }
    public string? CorreoOrganizador { get; set; }
    public string? FechaSolicitud { get; set; }
    public int Inscritos { get; set; }
    public int EnConflicto { get; set; }
    public string? IdActaRecepcion { get; set; }
    public string? FechaRecepcion { get; set; }
    public string? EstadoEspacioRecepcion { get; set; }
    public string? IdActaSalida { get; set; }
    public string? FechaSalida { get; set; }
    public int? Puntaje { get; set; }
    public bool? Vistado { get; set; }
    public bool? HuboDanios { get; set; }
    public string? DetalleDanios { get; set; }
    public List<string> Requisitos { get; set; } = new();
    public List<PasoAprobacionDTO> Pasos { get; set; } = new();
}

public class EspacioReservableDTO
{
    public int IdEspacio { get; set; }
    public string Nombre { get; set; } = "";
    public string TipoEspacio { get; set; } = "";
    public string? Ubicacion { get; set; }
    public int CapacidadMaxima { get; set; }
    public string Estado { get; set; } = "";
    public string? Oficina { get; set; }
    public bool EnMantenimiento { get; set; }
    public List<string> Inventario { get; set; } = new();
}

public class CancelacionDTO
{
    public string Usuario { get; set; } = "";
    public bool PorAdministrador { get; set; }
    public string Motivo { get; set; } = "";
}

public class ReprogramacionDTO
{
    public string Usuario { get; set; } = "";
    public bool PorAdministrador { get; set; }
    public int IdEspacio { get; set; }
    public string Fecha { get; set; } = "";
    public string HoraInicio { get; set; } = "";
    public string HoraFin { get; set; } = "";
    public string Motivo { get; set; } = "";
}

public class PonenteDTO
{
    public int IdPonente { get; set; }
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string? Afiliacion { get; set; }
    public string? Biografia { get; set; }
    public string? FotoBase64 { get; set; }
    public string? FotoTipo { get; set; }
    public bool QuitarFoto { get; set; }
}

public class ConflictoHorarioDTO
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string? Organizador { get; set; }
    public string HoraInicio { get; set; } = "";
    public string HoraFin { get; set; } = "";
    public string Estado { get; set; } = "";
    public int NivelPrioridad { get; set; }
}

public class HorarioSugeridoDTO
{
    public string HoraInicio { get; set; } = "";
}

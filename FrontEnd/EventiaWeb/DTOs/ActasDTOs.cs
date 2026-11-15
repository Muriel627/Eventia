namespace EventiaWeb.DTOs;

// =====================================================================
// DTO del Integrante 5 (RF-10 y RF-11). Espejo exacto de los DTO de Java
// (pe.edu.pucp.eventia.rest.dto). Fechas y horas viajan como texto ISO.
// =====================================================================

public class ItemActaDTO
{
    public int? IdArticulo { get; set; }
    public string NombreArticulo { get; set; } = "";
    public int CantidadEsperada { get; set; }
    public int CantidadVerificada { get; set; }
    public string Estado { get; set; } = "DISPONIBLE";
    public string? Observacion { get; set; }
}

public class FirmaActaDTO
{
    public string Firmante { get; set; } = "";
    public string Cargo { get; set; } = "";
    public string? FechaHora { get; set; }
    public string CodigoVerificacion { get; set; } = "";
    public string? Observacion { get; set; }
}

public class EventoParaActaDTO
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string? Fecha { get; set; }
    public string? HoraInicio { get; set; }
    public string? HoraFin { get; set; }
    public string Estado { get; set; } = "";
    public string Espacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public int IdOficina { get; set; }
    public string Oficina { get; set; } = "";
    public string Organizador { get; set; } = "";
    public int IdOrganizador { get; set; }
    public int Inscritos { get; set; }
    public string? IdActaRecepcion { get; set; }
    public bool RecepcionFirmadaOrganizador { get; set; }
    public string? IdActaSalida { get; set; }
}

public class ActaDTO
{
    public string IdActa { get; set; } = "";
    public string TipoActa { get; set; } = "";
    public string IdEvento { get; set; } = "";
    public string Evento { get; set; } = "";
    public string? FechaEvento { get; set; }
    public string? HoraInicio { get; set; }
    public string? HoraFin { get; set; }
    public string Espacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public string Organizador { get; set; } = "";
    public int IdOrganizador { get; set; }
    public string EstadoEspacio { get; set; } = "";
    public string? Observaciones { get; set; }
    public string? FechaHoraRegistro { get; set; }
    public bool MobiliarioCompleto { get; set; }
    public string? ObservacionesEntrega { get; set; }
    public string? EstadoEquipamientoFinal { get; set; }
    public bool HuboDanios { get; set; }
    public string? DetalleDanios { get; set; }
    public int Puntaje { get; set; }
    public bool Vistado { get; set; }
    public FirmaActaDTO? FirmaAdministrador { get; set; }
    public FirmaActaDTO? FirmaOrganizador { get; set; }
    public List<ItemActaDTO> Items { get; set; } = new();
}

public class NuevaActaDTO
{
    public string Usuario { get; set; } = "";
    public string IdEvento { get; set; } = "";
    public string EstadoEspacio { get; set; } = "BUENO";
    public string? Observaciones { get; set; }
    public bool MobiliarioCompleto { get; set; }
    public string? ObservacionesEntrega { get; set; }
    public string? EstadoEquipamientoFinal { get; set; }
    public bool HuboDanios { get; set; }
    public string? DetalleDanios { get; set; }
    public int Puntaje { get; set; }
    public bool Vistado { get; set; }
    public List<ItemActaDTO> Items { get; set; } = new();
}

public class FirmaSolicitudDTO
{
    public string Usuario { get; set; } = "";
    public string? Observacion { get; set; }
    public string? CodigoConfirmacion { get; set; }
}

public class NotificacionDTO
{
    public int IdNotificacion { get; set; }
    public string Asunto { get; set; } = "";
    public string Mensaje { get; set; } = "";
    public string? FechaEnvio { get; set; }
    public string Estado { get; set; } = "";
    public string? IdEvento { get; set; }
    public string? Enlace { get; set; }
    public string? Icono { get; set; }
    public string? FechaLectura { get; set; }
}

public class ResumenNotificacionesDTO
{
    public int NoLeidas { get; set; }
    public List<NotificacionDTO> Ultimas { get; set; } = new();
}

public class ContadorDTO
{
    public int Cantidad { get; set; }
}

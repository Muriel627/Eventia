namespace EventiaWeb.Services.Rest;

public class CatalogoEventoDTO
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string Descripcion { get; set; } = "";
    public string TipoEvento { get; set; } = "";
    public string TipoModalidad { get; set; } = "";
    public string Estado { get; set; } = "";
    public string Fecha { get; set; } = "";
    public string HoraInicio { get; set; } = "";
    public string HoraFin { get; set; } = "";
    public int IdEspacio { get; set; }
    public string Espacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public int IdOrganizador { get; set; }
    public string Organizador { get; set; } = "";
    public string Facultad { get; set; } = "";
    public int Capacidad { get; set; }
    public int CantidadInscritos { get; set; }
    public int VacantesDisponibles { get; set; }

    public DateOnly FechaDate => DateOnly.TryParse(Fecha, out var d) ? d : DateOnly.MinValue;
    public TimeOnly HoraInicioTime => TimeOnly.TryParse(HoraInicio, out var t) ? t : TimeOnly.MinValue;
    public TimeOnly HoraFinTime => TimeOnly.TryParse(HoraFin, out var t) ? t : TimeOnly.MinValue;
}

public class InscripcionDTO
{
    public int IdInscripcion { get; set; }
    public string IdEvento { get; set; } = "";
    public string NombreEvento { get; set; } = "";
    public string DescripcionEvento { get; set; } = "";
    public string TipoEvento { get; set; } = "";
    public string TipoModalidad { get; set; } = "";
    public string Fecha { get; set; } = "";
    public string HoraInicio { get; set; } = "";
    public string HoraFin { get; set; } = "";
    public string Espacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public string Organizador { get; set; } = "";
    public string FechaInscripcion { get; set; } = "";
    public string Estado { get; set; } = "";
    public bool AsistioAlEvento { get; set; }
    public string EstadoEncuesta { get; set; } = "PENDIENTE";
    public int? IdEncuesta { get; set; }
    public string? FechaEncuesta { get; set; }

    public DateOnly FechaDate => DateOnly.TryParse(Fecha, out var d) ? d : DateOnly.MinValue;
    public TimeOnly HoraInicioTime => TimeOnly.TryParse(HoraInicio, out var t) ? t : TimeOnly.MinValue;
    public TimeOnly HoraFinTime => TimeOnly.TryParse(HoraFin, out var t) ? t : TimeOnly.MinValue;
}

public class InscripcionRegistroDTO
{
    public string IdEvento { get; set; } = "";
    public string Usuario { get; set; } = "";
}

public class CodigoAsistenciaDTO
{
    public string Codigo { get; set; } = "";
}

public class ResultadoAsistenciaDTO
{
    public string Asistente { get; set; } = "";
    public string Evento { get; set; } = "";
    public bool YaRegistrada { get; set; }
}

public class RespuestaInscripcionDTO
{
    public int IdInscripcion { get; set; }
    public string IdEvento { get; set; } = "";
    public string? MensajeAviso { get; set; }
    public string Estado { get; set; } = "";
}

public class EncuestaDTO
{
    public int IdEncuesta { get; set; }
    public int IdInscripcion { get; set; }
    public string Usuario { get; set; } = "";
    public int PuntajeContenido { get; set; }
    public int PuntajePonentes { get; set; }
    public int PuntajeOrganizacion { get; set; }
    public int PuntajeEspacio { get; set; }
    public string? Comentario { get; set; }
    public string? FechaRegistro { get; set; }
}

public class BusquedaIaRequestDTO
{
    public string Consulta { get; set; } = "";
    public string Usuario { get; set; } = "";
}

public class BusquedaIaResponseDTO
{
    public string Interpretacion { get; set; } = "";
    public string? MensajeAviso { get; set; }
    public List<ItemRankeadoIaDTO> ResultadosPrincipales { get; set; } = new();
    public List<ItemRankeadoIaDTO> OtrosEventos { get; set; } = new();
}

public class ItemRankeadoIaDTO
{
    public string IdEvento { get; set; } = "";
    public int Afinidad { get; set; }
    public string Motivo { get; set; } = "";
}


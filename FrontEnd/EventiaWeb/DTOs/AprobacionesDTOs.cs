using System.Text.Json.Serialization;

namespace EventiaWeb.DTOs;

// =====================================================================
// DTOs del Integrante 4 (RF-08 y RF-12). Espejo de los DTOs de Java
// (pe.edu.pucp.eventia.rest.dto). Fechas y horas viajan como texto ISO.
// =====================================================================

public class AprobacionDTO
{
    [JsonPropertyName("idAprobacion")]
    public int IdAprobacion { get; set; }

    [JsonPropertyName("idEvento")]
    public string IdEvento { get; set; } = "";

    [JsonPropertyName("nombreEvento")]
    public string NombreEvento { get; set; } = "";

    [JsonPropertyName("tipoEvento")]
    public string TipoEvento { get; set; } = "";

    [JsonPropertyName("tipoModalidad")]
    public string TipoModalidad { get; set; } = "";

    [JsonPropertyName("fecha")]
    public string Fecha { get; set; } = "";

    [JsonPropertyName("horaInicio")]
    public string HoraInicio { get; set; } = "";

    [JsonPropertyName("horaFin")]
    public string HoraFin { get; set; } = "";

    [JsonPropertyName("horario")]
    public string Horario { get; set; } = "";

    [JsonPropertyName("espacio")]
    public string Espacio { get; set; } = "";

    [JsonPropertyName("idEspacio")]
    public int IdEspacio { get; set; }

    [JsonPropertyName("oficina")]
    public string Oficina { get; set; } = "";

    [JsonPropertyName("idOrganizador")]
    public int IdOrganizador { get; set; }

    [JsonPropertyName("organizador")]
    public string Organizador { get; set; } = "";

    [JsonPropertyName("categoria")]
    public string Categoria { get; set; } = "";

    [JsonPropertyName("nivelPrioridad")]
    public int NivelPrioridad { get; set; }

    [JsonPropertyName("ratingOrganizador")]
    public double RatingOrganizador { get; set; }

    [JsonPropertyName("actasEvaluadasOrganizador")]
    public int ActasEvaluadasOrganizador { get; set; }

    [JsonPropertyName("tieneOportunidad")]
    public bool TieneOportunidad { get; set; } = true;

    [JsonPropertyName("tipoAprobacion")]
    public string TipoAprobacion { get; set; } = "";

    [JsonPropertyName("estado")]
    public string Estado { get; set; } = "";

    [JsonPropertyName("fechaEmision")]
    public string FechaEmision { get; set; } = "";

    [JsonPropertyName("fechaRespuesta")]
    public string? FechaRespuesta { get; set; }

    [JsonPropertyName("idResponsable")]
    public int? IdResponsable { get; set; }

    [JsonPropertyName("responsable")]
    public string Responsable { get; set; } = "";

    [JsonPropertyName("motivoRechazo")]
    public string MotivoRechazo { get; set; } = "";

    [JsonPropertyName("observacion")]
    public string Observacion { get; set; } = "";

    [JsonPropertyName("tieneConflicto")]
    public bool TieneConflicto { get; set; }

    [JsonPropertyName("posicionListaEspera")]
    public int? PosicionListaEspera { get; set; }

    [JsonPropertyName("aforoEsperado")]
    public int AforoEsperado { get; set; } = 50;

    [JsonPropertyName("descripcionEvento")]
    public string DescripcionEvento { get; set; } = "";
}

public class DecisionDTO
{
    [JsonPropertyName("decision")]
    public string Decision { get; set; } = "";

    [JsonPropertyName("motivo")]
    public string? Motivo { get; set; }

    [JsonPropertyName("observacion")]
    public string? Observacion { get; set; }

    [JsonPropertyName("idResponsable")]
    public int? IdResponsable { get; set; }

    [JsonPropertyName("responsable")]
    public string? Responsable { get; set; }
}

public class HistorialOrganizadorDTO
{
    [JsonPropertyName("idOrganizador")]
    public int IdOrganizador { get; set; }

    [JsonPropertyName("nombre")]
    public string Nombre { get; set; } = "";

    [JsonPropertyName("cargo")]
    public string Cargo { get; set; } = "";

    [JsonPropertyName("correo")]
    public string Correo { get; set; } = "";

    [JsonPropertyName("descripcion")]
    public string Descripcion { get; set; } = "";

    [JsonPropertyName("categoria")]
    public string Categoria { get; set; } = "";

    [JsonPropertyName("nivelPrioridad")]
    public int NivelPrioridad { get; set; }

    [JsonPropertyName("tieneOportunidad")]
    public bool TieneOportunidad { get; set; } = true;

    [JsonPropertyName("eventosOrganizados")]
    public int EventosOrganizados { get; set; }

    [JsonPropertyName("eventosTerminados")]
    public int EventosTerminados { get; set; }

    [JsonPropertyName("actasEvaluadas")]
    public int ActasEvaluadas { get; set; }

    [JsonPropertyName("incidentesRegistrados")]
    public int IncidentesRegistrados { get; set; }

    [JsonPropertyName("ratingTotal")]
    public double RatingTotal { get; set; } = 5.0;

    [JsonPropertyName("eventos")]
    public List<EventoHistorialDTO> Eventos { get; set; } = new();

    [JsonIgnore]
    public double Rating => RatingTotal;

    [JsonIgnore]
    public int IncidentesConDanios => IncidentesRegistrados;

    [JsonIgnore]
    public List<EventoHistorialDTO> Historial => Eventos;
}

public class EventoHistorialDTO
{
    [JsonPropertyName("idEvento")]
    public string IdEvento { get; set; } = "";

    [JsonPropertyName("nombreEvento")]
    public string NombreEvento { get; set; } = "";

    [JsonPropertyName("tipoEvento")]
    public string TipoEvento { get; set; } = "";

    [JsonPropertyName("tipoModalidad")]
    public string TipoModalidad { get; set; } = "";

    [JsonPropertyName("estado")]
    public string Estado { get; set; } = "";

    [JsonPropertyName("fecha")]
    public string Fecha { get; set; } = "";

    [JsonPropertyName("horaInicio")]
    public string HoraInicio { get; set; } = "";

    [JsonPropertyName("horaFin")]
    public string HoraFin { get; set; } = "";

    [JsonPropertyName("horario")]
    public string Horario { get; set; } = "";

    [JsonPropertyName("espacio")]
    public string Espacio { get; set; } = "";

    [JsonPropertyName("idActa")]
    public string? IdActa { get; set; }

    [JsonPropertyName("puntaje")]
    public int Puntaje { get; set; }

    [JsonPropertyName("huboDanios")]
    public bool HuboDanios { get; set; }

    [JsonPropertyName("detalleDanios")]
    public string? DetalleDanios { get; set; }

    [JsonPropertyName("estadoEquipamientoFinal")]
    public string? EstadoEquipamientoFinal { get; set; }

    [JsonPropertyName("comentarios")]
    public string? Comentarios { get; set; }
}

public class ReporteAsistenciaDTO
{
    [JsonPropertyName("totalEventos")]
    public int TotalEventos { get; set; }

    [JsonPropertyName("totalInscritos")]
    public int TotalInscritos { get; set; }

    [JsonPropertyName("totalAsistentes")]
    public int TotalAsistentes { get; set; }

    [JsonPropertyName("tasaAsistencia")]
    public double TasaAsistencia { get; set; }

    [JsonPropertyName("aforoPromedio")]
    public int AforoPromedio { get; set; }

    [JsonPropertyName("grupos")]
    public List<GrupoTipoEventoDTO> Grupos { get; set; } = new();

    [JsonPropertyName("detalle")]
    public List<DetalleEventoReporteDTO> Detalle { get; set; } = new();
}

public class GrupoTipoEventoDTO
{
    [JsonPropertyName("tipoEvento")]
    public string TipoEvento { get; set; } = "";

    [JsonPropertyName("eventos")]
    public int Eventos { get; set; }

    [JsonPropertyName("inscritos")]
    public int Inscritos { get; set; }

    [JsonPropertyName("asistentes")]
    public int Asistentes { get; set; }

    [JsonPropertyName("tasaAsistencia")]
    public double TasaAsistencia { get; set; }
}

public class DetalleEventoReporteDTO
{
    [JsonPropertyName("idEvento")]
    public string IdEvento { get; set; } = "";

    [JsonPropertyName("nombreEvento")]
    public string NombreEvento { get; set; } = "";

    [JsonPropertyName("tipoEvento")]
    public string TipoEvento { get; set; } = "";

    [JsonPropertyName("fecha")]
    public string Fecha { get; set; } = "";

    [JsonPropertyName("espacio")]
    public string Espacio { get; set; } = "";

    [JsonPropertyName("oficina")]
    public string Oficina { get; set; } = "";

    [JsonPropertyName("inscritos")]
    public int Inscritos { get; set; }

    [JsonPropertyName("asistentes")]
    public int Asistentes { get; set; }

    [JsonPropertyName("tasaAsistencia")]
    public double TasaAsistencia { get; set; }
}

public class ReporteOcupacionDTO
{
    [JsonPropertyName("usoOficinas")]
    public List<UsoOficinaDTO> UsoOficinas { get; set; } = new();

    [JsonPropertyName("usoEspacios")]
    public List<UsoEspacioDTO> UsoEspacios { get; set; } = new();
}

public class UsoOficinaDTO
{
    [JsonPropertyName("idOficina")]
    public int IdOficina { get; set; }

    [JsonPropertyName("oficina")]
    public string Oficina { get; set; } = "";

    [JsonPropertyName("espacios")]
    public int Espacios { get; set; }

    [JsonPropertyName("eventos")]
    public int Eventos { get; set; }

    [JsonPropertyName("aforoPromedio")]
    public double AforoPromedio { get; set; }
}

public class UsoEspacioDTO
{
    [JsonPropertyName("idEspacio")]
    public int IdEspacio { get; set; }

    [JsonPropertyName("espacio")]
    public string Espacio { get; set; } = "";

    [JsonPropertyName("tipoEspacio")]
    public string TipoEspacio { get; set; } = "";

    [JsonPropertyName("oficina")]
    public string Oficina { get; set; } = "";

    [JsonPropertyName("capacidadMaxima")]
    public int CapacidadMaxima { get; set; }

    [JsonPropertyName("usos")]
    public int Usos { get; set; }

    [JsonPropertyName("asistentes")]
    public int Asistentes { get; set; }

    [JsonPropertyName("aforoPromedio")]
    public double AforoPromedio { get; set; }
}

public class ReporteVolumenDTO
{
    [JsonPropertyName("evolucionMensual")]
    public List<EvolucionMesDTO> EvolucionMensual { get; set; } = new();

    [JsonPropertyName("volumenFacultades")]
    public List<VolumenFacultadDTO> VolumenFacultades { get; set; } = new();
}

public class EvolucionMesDTO
{
    [JsonPropertyName("anio")]
    public int Anio { get; set; }

    [JsonPropertyName("mes")]
    public int Mes { get; set; }

    [JsonPropertyName("eventos")]
    public int Eventos { get; set; }

    [JsonPropertyName("inscritos")]
    public int Inscritos { get; set; }

    [JsonPropertyName("asistentes")]
    public int Asistentes { get; set; }
}

public class VolumenFacultadDTO
{
    [JsonPropertyName("facultad")]
    public string Facultad { get; set; } = "";

    [JsonPropertyName("eventos")]
    public int Eventos { get; set; }

    [JsonPropertyName("inscritos")]
    public int Inscritos { get; set; }

    [JsonPropertyName("asistentes")]
    public int Asistentes { get; set; }

    [JsonPropertyName("promedioPorEvento")]
    public double PromedioPorEvento { get; set; }
}

public class VerificacionAuditoriaDTO
{
    [JsonPropertyName("integra")]
    public bool Integra { get; set; }

    [JsonPropertyName("revisados")]
    public int Revisados { get; set; }

    [JsonPropertyName("sinSello")]
    public int SinSello { get; set; }

    [JsonPropertyName("primerAlterado")]
    public int PrimerAlterado { get; set; }
}

public class AuditoriaDTO
{
    [JsonPropertyName("idRegistro")]
    public int IdRegistro { get; set; }

    [JsonPropertyName("idUsuario")]
    public int? IdUsuario { get; set; }

    [JsonPropertyName("usuario")]
    public string Usuario { get; set; } = "";

    [JsonPropertyName("rol")]
    public string Rol { get; set; } = "";

    [JsonPropertyName("accion")]
    public string Accion { get; set; } = "";

    [JsonPropertyName("idEvento")]
    public string IdEvento { get; set; } = "";

    [JsonPropertyName("nombreEvento")]
    public string NombreEvento { get; set; } = "";

    [JsonPropertyName("estadoAnterior")]
    public string EstadoAnterior { get; set; } = "";

    [JsonPropertyName("estadoNuevo")]
    public string EstadoNuevo { get; set; } = "";

    [JsonPropertyName("motivo")]
    public string Motivo { get; set; } = "";

    [JsonPropertyName("fechaHora")]
    public string FechaHora { get; set; } = "";

    [JsonPropertyName("hashPrevio")]
    public string HashPrevio { get; set; } = "";

    [JsonPropertyName("hash")]
    public string Hash { get; set; } = "";
}

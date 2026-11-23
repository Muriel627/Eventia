using EventiaWeb.DTOs;

namespace EventiaWeb.Models;

// Convierte la aprobación que devuelve la API en el modelo de las pantallas de aprobación.
public static class SolicitudMapeo
{
    public static SolicitudVM Desde(AprobacionDTO d) => new()
    {
        IdAprobacion = d.IdAprobacion,
        IdEvento = d.IdEvento,
        Organizador = d.Organizador,
        Categoria = d.Categoria,
        NivelPrioridad = d.NivelPrioridad,
        FechaEmision = DateTime.TryParse(d.FechaEmision, out var fe) ? fe : DateTime.MinValue,
        Estado = d.Estado,
        TipoAprobacion = d.TipoAprobacion,
        TieneConflicto = d.TieneConflicto,
        PosicionListaEspera = d.PosicionListaEspera,
        FechaRespuesta = !string.IsNullOrEmpty(d.FechaRespuesta) && DateTime.TryParse(d.FechaRespuesta, out var fr) ? fr : null,
        Responsable = d.Responsable,
        MotivoRechazo = d.MotivoRechazo,
        Observacion = d.Observacion,
        NombreEvento = string.IsNullOrWhiteSpace(d.NombreEvento) ? d.IdEvento : d.NombreEvento,
        TipoEvento = d.TipoEvento,
        Descripcion = d.DescripcionEvento ?? "",
        Espacio = d.Espacio,
        IdEspacio = d.IdEspacio,
        Oficina = d.Oficina ?? "",
        IdOrganizador = d.IdOrganizador,
        Fecha = DateOnly.TryParse(d.Fecha, out var f) ? f : DateOnly.MinValue,
        HoraInicio = TimeOnly.TryParse(d.HoraInicio, out var hi) ? hi : TimeOnly.MinValue,
        HoraFin = TimeOnly.TryParse(d.HoraFin, out var hf) ? hf : TimeOnly.MinValue,
        AforoEsperado = d.AforoEsperado,
        RatingOrganizador = d.RatingOrganizador,
        ActasEvaluadasOrganizador = d.ActasEvaluadasOrganizador,
        TieneOportunidad = d.TieneOportunidad
    };
}

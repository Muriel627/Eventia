using System.Globalization;
using System.Net;
using System.Net.Http.Json;
using EventiaWeb.DTOs;
using EventiaWeb.Models;
using Microsoft.AspNetCore.WebUtilities;

namespace EventiaWeb.Services.Rest;

// I3 - RF-05. Consume /solicitudes (propio) y el contrato C1 de I2 (/espacios).
public class SolicitudService : ISolicitudService
{
    private const string FormatoFecha = "yyyy-MM-dd";
    private const string FormatoHora = "HH:mm";

    // Solo para /horario-sugerido, que responde 204 cuando no hay bloque libre
    // (HttpUtils trata una respuesta vacía como error).
    private static readonly HttpClient http = new() { Timeout = TimeSpan.FromSeconds(30) };

    private readonly string urlBase;
    private readonly string urlEspacios;

    public SolicitudService(IConfiguration configuracion)
    {
        var api = configuracion["RestApi:BaseUrl"]!;
        urlBase = $"{api}/solicitudes";
        urlEspacios = $"{api}/espacios";
    }

    public async Task<List<EspacioReservableVM>> ListarEspacios(DateOnly fecha)
    {
        var url = QueryHelpers.AddQueryString($"{urlBase}/espacios", "fecha", fecha.ToString(FormatoFecha));
        return (await HttpUtils.DoGet<List<EspacioReservableDTO>>(url)).Select(ToViewModel).ToList();
    }

    // Contrato C1: GET /espacios/{id}/conflictos?fecha=&inicio=&fin=&excluir=
    public async Task<RevisionConflictosVM> RevisarConflictos(int idEspacio, DateOnly fecha, TimeOnly inicio, TimeOnly fin, string? excluir = null)
    {
        var parametros = new Dictionary<string, string?>
        {
            ["fecha"] = fecha.ToString(FormatoFecha),
            ["inicio"] = inicio.ToString(FormatoHora),
            ["fin"] = fin.ToString(FormatoHora)
        };
        if (!string.IsNullOrWhiteSpace(excluir)) parametros["excluir"] = excluir;
        var url = QueryHelpers.AddQueryString($"{urlEspacios}/{idEspacio}/conflictos", parametros);

        try
        {
            var lista = await HttpUtils.DoGet<List<ConflictoHorarioDTO>>(url);
            return new RevisionConflictosVM { Verificado = true, Conflictos = lista.Select(ToViewModel).ToList() };
        }
        catch (ServicioException ex) when (ex.CodigoHttp is 404 or 405 or 501)
        {
            // El endpoint de I2 todavía no está desplegado: no se inventan conflictos.
            return new RevisionConflictosVM
            {
                Verificado = false,
                Aviso = "No se pudo verificar la ocupación del espacio (servicio de disponibilidad no disponible). " +
                        "Si hay un cruce, el administrador lo verá al evaluar tu solicitud."
            };
        }
    }

    // Contrato C1: 200 { "horaInicio": "18:30" } ó 204 si no hay bloque libre.
    public async Task<TimeOnly?> HorarioSugerido(int idEspacio, DateOnly fecha, TimeOnly inicio, TimeOnly fin)
    {
        var url = QueryHelpers.AddQueryString($"{urlEspacios}/{idEspacio}/horario-sugerido", new Dictionary<string, string?>
        {
            ["fecha"] = fecha.ToString(FormatoFecha),
            ["inicio"] = inicio.ToString(FormatoHora),
            ["fin"] = fin.ToString(FormatoHora)
        });
        try
        {
            var respuesta = await http.GetAsync(url);
            if (respuesta.StatusCode != HttpStatusCode.OK) return null;
            var dto = await respuesta.Content.ReadFromJsonAsync<HorarioSugeridoDTO>();
            return Hora(dto?.HoraInicio);
        }
        catch (Exception ex) when (ex is HttpRequestException or TaskCanceledException or System.Text.Json.JsonException)
        {
            return null;
        }
    }

    public async Task<ResultadoSolicitudVM> Registrar(SolicitudFormulario formulario, string organizador) =>
        ToViewModel(await HttpUtils.DoPost<SolicitudDTO, RespuestaSolicitudDTO>(urlBase, ToDto(formulario, organizador)));

    // PUT devuelve el seguimiento actualizado (SeguimientoDTO).
    public async Task<ResultadoSolicitudVM> Actualizar(string idEvento, SolicitudFormulario formulario, string organizador)
    {
        var d = await HttpUtils.DoPut<SolicitudDTO, SeguimientoDTO>(
            $"{urlBase}/{Uri.EscapeDataString(idEvento)}", ToDto(formulario, organizador));
        var pendiente = d.Pasos?.LastOrDefault(p => p.Estado == "PENDIENTE");
        return new ResultadoSolicitudVM
        {
            IdEvento = d.IdEvento,
            TipoAprobacion = pendiente?.TipoAprobacion ?? "",
            EnConflicto = d.EnConflicto > 0,
            Mensaje = $"Se guardaron los cambios de la solicitud {d.IdEvento}. Sigue pendiente de aprobación."
        };
    }

    public async Task<List<SolicitudResumenVM>> ListarMias(string organizador)
    {
        var url = QueryHelpers.AddQueryString($"{urlBase}/mias", "organizador", organizador);
        return (await HttpUtils.DoGet<List<SolicitudResumenDTO>>(url)).Select(ToViewModel).ToList();
    }

    public async Task<SeguimientoVM?> Seguimiento(string idEvento)
    {
        try
        {
            return ToViewModel(await HttpUtils.DoGet<SeguimientoDTO>($"{urlBase}/{Uri.EscapeDataString(idEvento)}/seguimiento"));
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return null;
        }
    }

    // ---------------- mapeo DTO <-> VM ----------------

    private static SolicitudDTO ToDto(SolicitudFormulario f, string organizador) => new()
    {
        Organizador = organizador,
        IdEspacio = f.IdEspacio,
        Fecha = f.Fecha.ToString(FormatoFecha),
        HoraInicio = f.HoraInicio.ToString(FormatoHora),
        HoraFin = f.HoraFin.ToString(FormatoHora),
        Capacidad = f.Capacidad,
        Nombre = f.Titulo.Trim(),
        Descripcion = f.Descripcion,
        TipoEvento = f.TipoEvento,
        Modalidad = f.Modalidad,
        UrlTransmision = string.IsNullOrWhiteSpace(f.Url) ? null : f.Url.Trim(),
        Requisitos = f.ListaRequisitos(),
        JustificacionConflicto = f.AccionConflicto == "ESPERA" && !string.IsNullOrWhiteSpace(f.JustificacionConflicto)
            ? f.JustificacionConflicto.Trim() : null
    };

    private static ResultadoSolicitudVM ToViewModel(RespuestaSolicitudDTO d) => new()
    {
        IdEvento = d.IdEvento, TipoAprobacion = d.TipoAprobacion, EnConflicto = d.EnConflicto > 0, Mensaje = d.Mensaje
    };

    private static EspacioReservableVM ToViewModel(EspacioReservableDTO d) => new()
    {
        IdEspacio = d.IdEspacio, Nombre = d.Nombre, TipoEspacio = d.TipoEspacio, Ubicacion = d.Ubicacion ?? "",
        CapacidadMaxima = d.CapacidadMaxima, Estado = d.Estado, Oficina = d.Oficina ?? "",
        EnMantenimiento = d.EnMantenimiento, Inventario = d.Inventario ?? new()
    };

    private static ConflictoHorarioVM ToViewModel(ConflictoHorarioDTO d) => new()
    {
        IdEvento = d.IdEvento, Nombre = d.Nombre, Organizador = d.Organizador ?? "",
        HoraInicio = Hora(d.HoraInicio) ?? default, HoraFin = Hora(d.HoraFin) ?? default, Estado = d.Estado
    };

    internal static SolicitudResumenVM ToViewModel(SolicitudResumenDTO d) => new()
    {
        IdEvento = d.IdEvento, Nombre = d.Nombre, TipoEvento = d.TipoEvento, Modalidad = d.TipoModalidad,
        Estado = d.Estado, Fecha = Fecha(d.Fecha), HoraInicio = Hora(d.HoraInicio) ?? default, HoraFin = Hora(d.HoraFin) ?? default,
        Capacidad = d.Capacidad, IdEspacio = d.IdEspacio, Espacio = d.Espacio, Ubicacion = d.Ubicacion ?? "",
        FechaSolicitud = FechaHora(d.FechaSolicitud), Inscritos = d.Inscritos, EnConflicto = d.EnConflicto > 0
    };

    internal static SeguimientoVM ToViewModel(SeguimientoDTO d) => new()
    {
        IdEvento = d.IdEvento, Nombre = d.Nombre, Descripcion = d.Descripcion ?? "", TipoEvento = d.TipoEvento,
        Modalidad = d.TipoModalidad, Estado = d.Estado, Fecha = Fecha(d.Fecha),
        HoraInicio = Hora(d.HoraInicio) ?? default, HoraFin = Hora(d.HoraFin) ?? default,
        Capacidad = d.Capacidad, UrlTransmision = d.UrlTransmision ?? "", MotivoCancelacion = d.MotivoCancelacion ?? "",
        IdEspacio = d.IdEspacio, Espacio = d.Espacio, Ubicacion = d.Ubicacion ?? "", CapacidadMaximaEspacio = d.CapacidadMaximaEspacio,
        Organizador = d.Organizador, CodigoOrganizador = d.CodigoOrganizador ?? "", CorreoOrganizador = d.CorreoOrganizador ?? "",
        FechaSolicitud = FechaHora(d.FechaSolicitud), Inscritos = d.Inscritos, EnConflicto = d.EnConflicto > 0,
        Requisitos = d.Requisitos ?? new(),
        Pasos = (d.Pasos ?? new()).Select(p => new PasoAprobacionVM
        {
            IdAprobacion = p.IdAprobacion, TipoAprobacion = p.TipoAprobacion, Estado = p.Estado,
            FechaEmision = FechaHora(p.FechaEmision), FechaRespuesta = FechaHora(p.FechaRespuesta),
            MotivoRechazo = p.MotivoRechazo ?? "", Responsable = p.Responsable ?? ""
        }).ToList(),
        IdActaRecepcion = d.IdActaRecepcion ?? "", FechaRecepcion = FechaHora(d.FechaRecepcion),
        EstadoEspacioRecepcion = d.EstadoEspacioRecepcion ?? "", IdActaSalida = d.IdActaSalida ?? "",
        FechaSalida = FechaHora(d.FechaSalida), Puntaje = d.Puntaje, Vistado = d.Vistado, HuboDanios = d.HuboDanios,
        DetalleDanios = d.DetalleDanios ?? ""
    };

    internal static DateOnly Fecha(string? texto) =>
        DateOnly.TryParseExact(texto, FormatoFecha, CultureInfo.InvariantCulture, DateTimeStyles.None, out var f) ? f : default;

    internal static TimeOnly? Hora(string? texto)
    {
        if (string.IsNullOrWhiteSpace(texto)) return null;
        return TimeOnly.TryParse(texto, CultureInfo.InvariantCulture, out var h) ? h : null;
    }

    internal static DateTime? FechaHora(string? texto) =>
        DateTime.TryParse(texto, CultureInfo.InvariantCulture, DateTimeStyles.None, out var f) ? f : null;
}

using System.Globalization;
using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Rest;

public class ActaService : IActaService
{
    private readonly string urlBase;
    private readonly ClienteSeguro api;
    private readonly SesionUsuario sesion;

    public ActaService(IConfiguration configuracion, ClienteSeguro api, SesionUsuario sesion)
    {
        this.api = api;
        this.sesion = sesion;
        urlBase = $"{configuracion["RestApi:BaseUrl"]!}/actas";
    }

    // Cada rol ve solo lo suyo: el servidor filtra según el rol con el que se navega.
    private string Rol => Uri.EscapeDataString(sesion.Rol);

    public async Task<List<EventoParaActaVM>> EventosParaActa() =>
        (await api.Get<List<EventoParaActaDTO>>($"{urlBase}/eventos?rol={Rol}")).Select(ToViewModel).ToList();

    public async Task<EventoParaActaVM?> EventoParaActa(string idEvento)
    {
        try
        {
            return ToViewModel(await api.Get<EventoParaActaDTO>($"{urlBase}/eventos/{Uri.EscapeDataString(idEvento)}"));
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return null;
        }
    }

    public async Task<List<ItemActaInventarioVM>> InventarioDeEvento(string idEvento) =>
        (await api.Get<List<ItemActaDTO>>($"{urlBase}/eventos/{Uri.EscapeDataString(idEvento)}/inventario"))
            .Select(ToViewModel).ToList();

    public async Task<(List<ActaRecepcionVM> Recepciones, List<ActaSalidaVM> Salidas)> Listar()
    {
        var actas = await api.Get<List<ActaDTO>>($"{urlBase}?rol={Rol}");
        return (actas.Where(a => a.TipoActa == "RECEPCION").Select(ToRecepcion).ToList(),
                actas.Where(a => a.TipoActa == "SALIDA").Select(ToSalida).ToList());
    }

    public async Task<(ActaRecepcionVM? Recepcion, ActaSalidaVM? Salida)> Obtener(string idActa)
    {
        try
        {
            var dto = await api.Get<ActaDTO>($"{urlBase}/{Uri.EscapeDataString(idActa)}");
            return dto.TipoActa == "RECEPCION" ? (ToRecepcion(dto), null) : (null, ToSalida(dto));
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return (null, null);
        }
    }

    public async Task<ActaRecepcionVM> RegistrarRecepcion(ActaRecepcionVM acta, string usuario)
    {
        var dto = new NuevaActaDTO
        {
            Usuario = usuario,
            IdEvento = acta.IdEvento,
            EstadoEspacio = acta.EstadoEspacio,
            Observaciones = acta.ObservacionesEntrega,
            MobiliarioCompleto = acta.MobiliarioCompleto,
            ObservacionesEntrega = acta.ObservacionesEntrega,
            Items = acta.Inventario.Select(ToDto).ToList()
        };
        return ToRecepcion(await api.Post<NuevaActaDTO, ActaDTO>($"{urlBase}/recepcion", dto));
    }

    public async Task<ActaSalidaVM> RegistrarSalida(ActaSalidaVM acta, string usuario)
    {
        var dto = new NuevaActaDTO
        {
            Usuario = usuario,
            IdEvento = acta.IdEvento,
            EstadoEspacio = acta.EstadoEspacio,
            Observaciones = acta.EstadoEquipamientoFinal,
            EstadoEquipamientoFinal = acta.EstadoEquipamientoFinal,
            HuboDanios = acta.HuboDanios,
            DetalleDanios = acta.HuboDanios ? acta.DetalleDanios : null,
            Puntaje = acta.Puntaje,
            Vistado = acta.Vistado,
            Items = acta.Inventario.Select(ToDto).ToList()
        };
        return ToSalida(await api.Post<NuevaActaDTO, ActaDTO>($"{urlBase}/salida", dto));
    }

    public async Task FirmarComoOrganizador(string idActa, string usuario, string? observacion, string? codigoConfirmacion = null)
    {
        var dto = new FirmaSolicitudDTO
        {
            Usuario = usuario,
            Observacion = string.IsNullOrWhiteSpace(observacion) ? null : observacion.Trim(),
            CodigoConfirmacion = string.IsNullOrWhiteSpace(codigoConfirmacion) ? null : codigoConfirmacion.Trim()
        };
        await api.Post<FirmaSolicitudDTO, ActaDTO>($"{urlBase}/{Uri.EscapeDataString(idActa)}/firmas", dto);
    }

    // ------------------------------------------------------------------
    // DTO <-> ViewModel
    // ------------------------------------------------------------------
    private static EventoParaActaVM ToViewModel(EventoParaActaDTO dto) => new()
    {
        Evento = new EventoVM
        {
            IdEvento = dto.IdEvento,
            Nombre = dto.Nombre,
            Estado = dto.Estado,
            Fecha = Fecha(dto.Fecha),
            HoraInicio = Hora(dto.HoraInicio),
            HoraFin = Hora(dto.HoraFin),
            Espacio = dto.Espacio,
            Ubicacion = dto.Ubicacion,
            Organizador = dto.Organizador,
            CantidadInscritos = dto.Inscritos
        },
        IdOficina = dto.IdOficina,
        Oficina = dto.Oficina,
        IdActaRecepcion = dto.IdActaRecepcion,
        RecepcionFirmadaOrganizador = dto.RecepcionFirmadaOrganizador,
        IdActaSalida = dto.IdActaSalida
    };

    private static ItemActaInventarioVM ToViewModel(ItemActaDTO dto) => new()
    {
        IdItem = dto.IdArticulo ?? 0,
        Nombre = dto.NombreArticulo,
        CantidadEsperada = dto.CantidadEsperada,
        CantidadVerificada = dto.CantidadVerificada,
        Estado = dto.Estado,
        Observacion = dto.Observacion ?? ""
    };

    private static ItemActaDTO ToDto(ItemActaInventarioVM vm) => new()
    {
        IdArticulo = vm.IdItem > 0 ? vm.IdItem : null,
        NombreArticulo = vm.Nombre.Trim(),
        CantidadEsperada = vm.CantidadEsperada,
        CantidadVerificada = vm.CantidadVerificada,
        Estado = vm.Estado,
        Observacion = string.IsNullOrWhiteSpace(vm.Observacion) ? null : vm.Observacion.Trim()
    };

    private static FirmaDigitalVM? ToViewModel(FirmaActaDTO? dto) => dto is null ? null : new FirmaDigitalVM
    {
        Firmante = dto.Firmante,
        Cargo = dto.Cargo,
        FechaHora = FechaHora(dto.FechaHora),
        CodigoVerificacion = dto.CodigoVerificacion,
        Observacion = dto.Observacion ?? ""
    };

    private static ActaRecepcionVM ToRecepcion(ActaDTO dto) => new()
    {
        IdActa = dto.IdActa,
        IdEvento = dto.IdEvento,
        Evento = dto.Evento,
        Espacio = dto.Espacio,
        Ubicacion = dto.Ubicacion,
        Organizador = dto.Organizador,
        IdOrganizador = dto.IdOrganizador,
        // En la entrada, el administrador ENTREGA y el organizador RECIBE.
        ResponsableEntrega = dto.FirmaAdministrador?.Firmante ?? "Administrador del espacio",
        ResponsableRecepcion = dto.FirmaOrganizador?.Firmante ?? dto.Organizador,
        FechaHoraRegistro = FechaHora(dto.FechaHoraRegistro),
        EstadoEspacio = dto.EstadoEspacio,
        MobiliarioCompleto = dto.MobiliarioCompleto,
        ObservacionesEntrega = dto.ObservacionesEntrega ?? dto.Observaciones ?? "",
        Inventario = dto.Items.Select(ToViewModel).ToList(),
        FirmaAdministrador = ToViewModel(dto.FirmaAdministrador),
        FirmaOrganizador = ToViewModel(dto.FirmaOrganizador)
    };

    private static ActaSalidaVM ToSalida(ActaDTO dto) => new()
    {
        IdActa = dto.IdActa,
        IdActaRecepcion = $"REC-{dto.IdEvento}",
        IdEvento = dto.IdEvento,
        Evento = dto.Evento,
        Espacio = dto.Espacio,
        Ubicacion = dto.Ubicacion,
        Organizador = dto.Organizador,
        IdOrganizador = dto.IdOrganizador,
        // En la salida, el organizador ENTREGA y el administrador RECIBE.
        ResponsableRecepcion = dto.FirmaAdministrador?.Firmante ?? "Administrador del espacio",
        ResponsableEntrega = dto.FirmaOrganizador?.Firmante ?? dto.Organizador,
        FechaHoraRegistro = FechaHora(dto.FechaHoraRegistro),
        EstadoEspacio = dto.EstadoEspacio,
        EstadoEquipamientoFinal = dto.EstadoEquipamientoFinal ?? "",
        HuboDanios = dto.HuboDanios,
        DetalleDanios = dto.DetalleDanios ?? "",
        Puntaje = dto.Puntaje,
        Vistado = dto.Vistado,
        Inventario = dto.Items.Select(ToViewModel).ToList(),
        FirmaAdministrador = ToViewModel(dto.FirmaAdministrador),
        FirmaOrganizador = ToViewModel(dto.FirmaOrganizador)
    };

    private static DateOnly Fecha(string? texto) =>
        DateOnly.TryParse(texto, CultureInfo.InvariantCulture, out var f) ? f : DateOnly.FromDateTime(DateTime.Today);

    private static TimeOnly Hora(string? texto) =>
        TimeOnly.TryParse(texto, CultureInfo.InvariantCulture, out var h) ? h : TimeOnly.MinValue;

    private static DateTime FechaHora(string? texto) =>
        DateTime.TryParse(texto, CultureInfo.InvariantCulture, DateTimeStyles.None, out var f) ? f : DateTime.MinValue;
}

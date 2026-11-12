using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Rest;

// I3 - RF-09. Consume /eventos/{id}/cancelar, /reprogramar y /ponentes.
public class EventoGestionService : IEventoGestionService
{
    private readonly ClienteSeguro api;   // envia el token de la sesion (ver ClienteSeguro)
    private readonly string urlBase;

    public EventoGestionService(IConfiguration configuracion, ClienteSeguro api)
    {
        this.api = api;
        urlBase = $"{configuracion["RestApi:BaseUrl"]!}/eventos";
    }

    private string Url(string idEvento) => $"{urlBase}/{Uri.EscapeDataString(idEvento)}";

    public async Task<SeguimientoVM> Cancelar(string idEvento, string usuario, bool porAdministrador, string motivo) =>
        SolicitudService.ToViewModel(await api.Patch<CancelacionDTO, SeguimientoDTO>(
            $"{Url(idEvento)}/cancelar",
            new CancelacionDTO { Usuario = usuario, PorAdministrador = porAdministrador, Motivo = motivo.Trim() }));

    public async Task<SeguimientoVM> Reprogramar(string idEvento, string usuario, bool porAdministrador,
                                                 int idEspacio, DateOnly fecha, TimeOnly inicio, TimeOnly fin, string motivo) =>
        SolicitudService.ToViewModel(await api.Patch<ReprogramacionDTO, SeguimientoDTO>(
            $"{Url(idEvento)}/reprogramar",
            new ReprogramacionDTO
            {
                Usuario = usuario, PorAdministrador = porAdministrador, IdEspacio = idEspacio,
                Fecha = fecha.ToString("yyyy-MM-dd"), HoraInicio = inicio.ToString("HH:mm"), HoraFin = fin.ToString("HH:mm"),
                Motivo = motivo.Trim()
            }));

    public async Task<List<PonenteEventoVM>> ListarPonentes(string idEvento) =>
        (await api.Get<List<PonenteDTO>>($"{Url(idEvento)}/ponentes")).Select(ToViewModel).ToList();

    public async Task<PonenteEventoVM> RegistrarPonente(PonenteEventoVM ponente) =>
        ToViewModel(await api.Post<PonenteDTO, PonenteDTO>($"{Url(ponente.IdEvento)}/ponentes", ToDto(ponente)));

    public async Task<PonenteEventoVM> ActualizarPonente(PonenteEventoVM ponente) =>
        ToViewModel(await api.Put<PonenteDTO, PonenteDTO>(
            $"{Url(ponente.IdEvento)}/ponentes/{ponente.IdPonente}", ToDto(ponente)));

    public Task EliminarPonente(string idEvento, int idPonente) =>
        api.Delete($"{Url(idEvento)}/ponentes/{idPonente}");

    private static PonenteDTO ToDto(PonenteEventoVM p) => new()
    {
        IdPonente = p.IdPonente, IdEvento = p.IdEvento, Nombre = p.Nombre.Trim(),
        Afiliacion = string.IsNullOrWhiteSpace(p.Afiliacion) ? null : p.Afiliacion.Trim(),
        Biografia = string.IsNullOrWhiteSpace(p.Biografia) ? null : p.Biografia.Trim(),
        FotoBase64 = p.FotoBase64, FotoTipo = p.FotoTipo, QuitarFoto = p.QuitarFoto
    };

    private static PonenteEventoVM ToViewModel(PonenteDTO d) => new()
    {
        IdPonente = d.IdPonente, IdEvento = d.IdEvento, Nombre = d.Nombre, Afiliacion = d.Afiliacion ?? "",
        Biografia = d.Biografia ?? "", FotoBase64 = d.FotoBase64, FotoTipo = d.FotoTipo
    };
}

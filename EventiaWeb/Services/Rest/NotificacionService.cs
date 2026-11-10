using System.Globalization;
using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Rest;

// Se registra como Scoped: una instancia por usuario conectado (circuito de
// Blazor), así el evento Cambiaron solo avisa a los componentes de ese usuario.
public class NotificacionService : INotificacionService
{
    private readonly string urlBase;

    public event Action? Cambiaron;

    public NotificacionService(IConfiguration configuracion)
    {
        urlBase = $"{configuracion["RestApi:BaseUrl"]!}/notificaciones";
    }

    public async Task<List<NotificacionVM>> Listar(string usuario) =>
        (await HttpUtils.DoGet<List<NotificacionDTO>>($"{urlBase}?usuario={Uri.EscapeDataString(usuario)}"))
            .Select(ToViewModel).ToList();

    public async Task<int> ContarNoLeidas(string usuario) =>
        (await HttpUtils.DoGet<ContadorDTO>($"{urlBase}/no-leidas?usuario={Uri.EscapeDataString(usuario)}")).Cantidad;

    public async Task MarcarLeida(int idNotificacion, string usuario)
    {
        await HttpUtils.DoPatch<object, ContadorDTO>(
            $"{urlBase}/{idNotificacion}/leida?usuario={Uri.EscapeDataString(usuario)}", new { });
        Cambiaron?.Invoke();
    }

    public async Task<int> MarcarTodasLeidas(string usuario)
    {
        var resultado = await HttpUtils.DoPatch<object, ContadorDTO>(
            $"{urlBase}/leidas?usuario={Uri.EscapeDataString(usuario)}", new { });
        Cambiaron?.Invoke();
        return resultado.Cantidad;
    }

    public async Task Eliminar(int idNotificacion, string usuario)
    {
        await HttpUtils.DoDelete($"{urlBase}/{idNotificacion}?usuario={Uri.EscapeDataString(usuario)}");
        Cambiaron?.Invoke();
    }

    private static NotificacionVM ToViewModel(NotificacionDTO dto) => new()
    {
        IdNotificacion = dto.IdNotificacion,
        Asunto = dto.Asunto,
        Mensaje = dto.Mensaje,
        FechaEnvio = DateTime.TryParse(dto.FechaEnvio, CultureInfo.InvariantCulture, DateTimeStyles.None, out var f) ? f : DateTime.MinValue,
        Estado = dto.Estado,
        Icono = string.IsNullOrWhiteSpace(dto.Icono) ? "bi-bell" : dto.Icono,
        IdEvento = dto.IdEvento,
        Enlace = dto.Enlace
    };
}

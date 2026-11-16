using System.Globalization;
using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Rest;

// Se registra como Scoped: una instancia por usuario conectado (circuito de
// Blazor), así el evento Cambiaron solo avisa a los componentes de ese usuario.
public class NotificacionService : INotificacionService
{
    private readonly string urlBase;
    private readonly ClienteSeguro api;
    private readonly SesionUsuario sesion;

    public event Action? Cambiaron;

    // Copia de la última respuesta (ver ObtenerResumen).
    private static readonly TimeSpan VigenciaResumen = TimeSpan.FromSeconds(3);
    private Task<ResumenNotificaciones>? resumenEnCurso;
    private DateTime resumenDesde;
    private string? rolDelResumen;
    private int? ultimoContador;
    private string rolConocido;

    // Cada rol tiene su propia bandeja: todas las llamadas llevan el rol activo de la sesión.
    private string Rol => Uri.EscapeDataString(sesion.Rol);

    public NotificacionService(IConfiguration configuracion, ClienteSeguro api, SesionUsuario sesion)
    {
        this.api = api;
        this.sesion = sesion;
        urlBase = $"{configuracion["RestApi:BaseUrl"]!}/notificaciones";
        rolConocido = sesion.Rol;
        sesion.OnCambio += AlCambiarSesion;
    }

    // Al cambiar de rol la campana, el contador y el historial deben mostrar la bandeja del rol nuevo.
    private void AlCambiarSesion()
    {
        if (rolConocido == sesion.Rol) return;
        rolConocido = sesion.Rol;
        resumenEnCurso = null;
        ultimoContador = null;
        Cambiaron?.Invoke();
    }

    public async Task<List<NotificacionVM>> Listar(string usuario) =>
        (await api.Get<List<NotificacionDTO>>($"{urlBase}?usuario={Uri.EscapeDataString(usuario)}&rol={Rol}"))
            .Select(ToViewModel).ToList();

    public Task<ResumenNotificaciones> ObtenerResumen(string usuario, int limite = 5)
    {
        if (resumenEnCurso is not null && DateTime.UtcNow - resumenDesde < VigenciaResumen && !resumenEnCurso.IsFaulted
            && rolDelResumen == sesion.Rol)
            return resumenEnCurso;

        resumenDesde = DateTime.UtcNow;
        rolDelResumen = sesion.Rol;
        resumenEnCurso = CargarResumen(usuario, limite);
        return resumenEnCurso;
    }

    private async Task<ResumenNotificaciones> CargarResumen(string usuario, int limite)
    {
        var dto = await api.Get<ResumenNotificacionesDTO>(
            $"{urlBase}/resumen?usuario={Uri.EscapeDataString(usuario)}&rol={Rol}&limite={limite}");
        var resumen = new ResumenNotificaciones(dto.NoLeidas, dto.Ultimas.Select(ToViewModel).ToList());

        // Si llegó algo nuevo mientras el usuario seguía en la misma pantalla, se avisa a los demás componentes.
        var cambio = ultimoContador is not null && ultimoContador != resumen.NoLeidas;
        ultimoContador = resumen.NoLeidas;
        if (cambio) Cambiaron?.Invoke();
        return resumen;
    }

    public async Task<int> ContarNoLeidas(string usuario) =>
        (await api.Get<ContadorDTO>($"{urlBase}/no-leidas?usuario={Uri.EscapeDataString(usuario)}&rol={Rol}")).Cantidad;

    public async Task MarcarLeida(int idNotificacion, string usuario)
    {
        await api.Patch<object, ContadorDTO>(
            $"{urlBase}/{idNotificacion}/leida?usuario={Uri.EscapeDataString(usuario)}", new { });
        resumenEnCurso = null;
        Cambiaron?.Invoke();
    }

    public async Task<int> MarcarTodasLeidas(string usuario)
    {
        var resultado = await api.Patch<object, ContadorDTO>(
            $"{urlBase}/leidas?usuario={Uri.EscapeDataString(usuario)}&rol={Rol}", new { });
        resumenEnCurso = null;
        Cambiaron?.Invoke();
        return resultado.Cantidad;
    }

    public async Task Eliminar(int idNotificacion, string usuario)
    {
        await api.Delete($"{urlBase}/{idNotificacion}?usuario={Uri.EscapeDataString(usuario)}");
        resumenEnCurso = null;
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

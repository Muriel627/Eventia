using EventiaWeb.Models;

namespace EventiaWeb.Services.Notificaciones;

public interface INotificacionService
{
    event Action? Cambiaron;

    Task<List<NotificacionVM>> Listar(string usuario);

    Task<ResumenNotificaciones> ObtenerResumen(string usuario, int limite = 5);
    Task<int> ContarNoLeidas(string usuario);
    Task MarcarLeida(int idNotificacion, string usuario);
    Task<int> MarcarTodasLeidas(string usuario);
    Task Eliminar(int idNotificacion, string usuario);
}

public sealed record ResumenNotificaciones(int NoLeidas, List<NotificacionVM> Ultimas);

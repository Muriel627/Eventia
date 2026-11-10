using EventiaWeb.Models;

namespace EventiaWeb.Services;

// RF-10: bandeja de notificaciones del usuario (/notificaciones).
// Cambiaron avisa a la campana, al contador del menú y al historial que
// algo cambió, para que los tres muestren lo mismo sin recargar la página.
public interface INotificacionService
{
    event Action? Cambiaron;

    Task<List<NotificacionVM>> Listar(string usuario);
    Task<int> ContarNoLeidas(string usuario);
    Task MarcarLeida(int idNotificacion, string usuario);
    Task<int> MarcarTodasLeidas(string usuario);
    Task Eliminar(int idNotificacion, string usuario);
}

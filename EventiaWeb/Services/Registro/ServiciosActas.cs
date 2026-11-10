using EventiaWeb.Services.Rest;

namespace EventiaWeb.Services.Registro;

// I5 - Actas, firmas y notificaciones (RF-11, RF-10)
// Solo su dueño edita este archivo: así nadie vuelve a tocar Program.cs.
public static class ServiciosActas
{
    public static IServiceCollection AddServiciosActas(this IServiceCollection servicios)
    {
        servicios.AddScoped<IActaService, ActaService>();
        servicios.AddScoped<INotificacionService, NotificacionService>();
        return servicios;
    }
}

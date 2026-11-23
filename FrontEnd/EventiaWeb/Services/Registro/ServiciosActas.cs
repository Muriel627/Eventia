
namespace EventiaWeb.Services.Registro;

public static class ServiciosActas
{
    public static IServiceCollection AddServiciosActas(this IServiceCollection servicios)
    {
        servicios.AddScoped<IActaService, ActaService>();
        servicios.AddScoped<INotificacionService, NotificacionService>();
        return servicios;
    }
}

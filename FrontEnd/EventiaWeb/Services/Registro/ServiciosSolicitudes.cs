
namespace EventiaWeb.Services.Registro;

public static class ServiciosSolicitudes
{
    public static IServiceCollection AddServiciosSolicitudes(this IServiceCollection servicios)
    {
        servicios.AddScoped<ISolicitudService, SolicitudService>();
        servicios.AddScoped<IEventoGestionService, EventoGestionService>();
        return servicios;
    }
}

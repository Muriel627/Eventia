
namespace EventiaWeb.Services.Registro;

public static class ServiciosEspacios
{
    public static IServiceCollection AddServiciosEspacios(this IServiceCollection servicios)
    {
        servicios.AddScoped<IEspacioService, EspacioRestService>();
        servicios.AddScoped<IArticuloService, ArticuloRestService>();
        return servicios;
    }
}
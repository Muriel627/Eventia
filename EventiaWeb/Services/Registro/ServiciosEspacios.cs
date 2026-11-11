using EventiaWeb.Services.Rest;

namespace EventiaWeb.Services.Registro;

// I2 - Espacios, inventario y disponibilidad (RF-03, RF-04)
public static class ServiciosEspacios
{
    public static IServiceCollection AddServiciosEspacios(this IServiceCollection servicios)
    {
        servicios.AddScoped<IEspacioService, EspacioRestService>();
        servicios.AddScoped<IArticuloService, ArticuloRestService>();
        return servicios;
    }
}
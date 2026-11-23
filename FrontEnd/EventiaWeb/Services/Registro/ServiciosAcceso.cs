
namespace EventiaWeb.Services.Registro;

public static class ServiciosAcceso
{
    public static IServiceCollection AddServiciosAcceso(this IServiceCollection servicios)
    {
         servicios.AddScoped<ClienteSeguro>();
         servicios.AddScoped<IAuthService, AuthService>();
         servicios.AddScoped<IDireccionService, DireccionService>();
         servicios.AddScoped<IOficinaService, OficinaService>();
        return servicios;
    }
}
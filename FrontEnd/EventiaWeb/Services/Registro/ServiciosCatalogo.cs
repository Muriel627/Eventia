
namespace EventiaWeb.Services.Registro;

public static class ServiciosCatalogo
{
    public static IServiceCollection AddServiciosCatalogo(this IServiceCollection servicios)
    {
        servicios.AddScoped<ICatalogoService, CatalogoRestService>();
        servicios.AddScoped<IInscripcionService, InscripcionRestService>();
        servicios.AddScoped<IEncuestaService, EncuestaRestService>();
        servicios.AddScoped<IBusquedaService, BusquedaRestService>();
        return servicios;
    }
}


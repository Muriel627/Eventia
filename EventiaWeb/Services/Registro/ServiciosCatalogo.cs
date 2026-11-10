using EventiaWeb.Services.Rest;

namespace EventiaWeb.Services.Registro;

// I6 - Catálogo, inscripciones, encuestas e IA (RF-06, RF-07, RF-13)
// Solo su dueño edita este archivo: así nadie vuelve a tocar Program.cs.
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


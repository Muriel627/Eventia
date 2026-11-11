using EventiaWeb.Services.Rest;

namespace EventiaWeb.Services.Registro;

// I3 - Solicitud de reserva, cancelación y reprogramación (RF-05, RF-09)
// Solo su dueño edita este archivo: así nadie vuelve a tocar Program.cs.
public static class ServiciosSolicitudes
{
    public static IServiceCollection AddServiciosSolicitudes(this IServiceCollection servicios)
    {
        servicios.AddScoped<ISolicitudService, SolicitudService>();
        servicios.AddScoped<IEventoGestionService, EventoGestionService>();
        return servicios;
    }
}

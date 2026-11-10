using EventiaWeb.Services.Rest;

namespace EventiaWeb.Services.Registro;

// I4 - Aprobaciones, evaluación del organizador, auditoría y reportes (RF-08, RF-12)
// Solo su dueño edita este archivo: así nadie vuelve a tocar Program.cs.
public static class ServiciosAprobaciones
{
    public static IServiceCollection AddServiciosAprobaciones(this IServiceCollection servicios)
    {
        servicios.AddScoped<IAprobacionService, AprobacionService>();
        servicios.AddScoped<IOrganizadorService, OrganizadorService>();
        servicios.AddScoped<IReporteService, ReporteService>();
        servicios.AddScoped<IAuditoriaService, AuditoriaService>();
        return servicios;
    }
}


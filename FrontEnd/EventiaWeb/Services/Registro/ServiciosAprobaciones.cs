
namespace EventiaWeb.Services.Registro;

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


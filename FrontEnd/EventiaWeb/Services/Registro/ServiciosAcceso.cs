using EventiaWeb.Services.Rest;

namespace EventiaWeb.Services.Registro;

// I1 - Acceso, roles y entidades maestras (RF-01, RF-02)
// Solo su dueño edita este archivo: así nadie vuelve a tocar Program.cs.
public static class ServiciosAcceso
{
    public static IServiceCollection AddServiciosAcceso(this IServiceCollection servicios)
    {
         servicios.AddScoped<ClienteSeguro>();   // envía el token y cierra la sesión ante un 401
         servicios.AddScoped<IAuthService, AuthService>();
         servicios.AddScoped<IUsuarioService, UsuarioService>();
         servicios.AddScoped<IDireccionService, DireccionService>();
         servicios.AddScoped<IOficinaService, OficinaService>();
        return servicios;
    }
}
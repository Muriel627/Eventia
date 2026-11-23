using EventiaWeb.Models;

namespace EventiaWeb.Services.Autenticacion;

public interface IAuthService
{
    Task<CuentaPucp?> Autenticar(string identificador, string clave);

    Task CerrarSesion(string token);
}
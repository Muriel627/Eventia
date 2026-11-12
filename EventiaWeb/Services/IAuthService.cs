using EventiaWeb.Models;

namespace EventiaWeb.Services;

// RF-01: inicio de sesión contra la API (POST /login).
public interface IAuthService
{
    /// Devuelve la cuenta, o null si el código/correo o la contraseña no son válidos.
    Task<CuentaPucp?> Autenticar(string identificador, string clave);

    /// Cierra la sesión en el servidor (invalida el token). Si falla no es grave: igual se limpia la sesión local.
    Task CerrarSesion(string token);
}
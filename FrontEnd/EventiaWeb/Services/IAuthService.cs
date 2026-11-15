using EventiaWeb.Models;

namespace EventiaWeb.Services;

// RF-01: inicio de sesión contra la API (POST /login).
public interface IAuthService
{
    /// Devuelve la cuenta, o null si el código/correo o la contraseña no son válidos.
    Task<CuentaPucp?> Autenticar(string identificador, string clave);
}
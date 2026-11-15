using EventiaWeb.Data;
using EventiaWeb.Models;

namespace EventiaWeb.Services;

// =====================================================================
// API DE AUTENTICACIÓN PUCP (SIMULADA - Laboratorio 9)
// La API real la brindará el jefe de práctica. Recibe el código o correo
// y la contraseña, y responde si son correctos según la base de datos de
// la universidad, junto con los datos de la cuenta (cargo y tipo de cuenta:
// persona u organización estudiantil).
//
// Eventia NO guarda la contraseña: solo la envía a la API.
// Aquí no se valida la contraseña (el Lab 9 es solo visual): basta con que
// el usuario exista entre las cuentas de demostración.
// =====================================================================
public static class AutenticadorPucp
{
    // Devuelve la cuenta si los datos son "correctos"; null si la API los rechaza.
    public static CuentaPucp? Autenticar(string usuario, string clave)
    {
        if (string.IsNullOrWhiteSpace(usuario) || string.IsNullOrWhiteSpace(clave))
        {
            return null;
        }

        var dato = usuario.Trim();
        return DatosDemo.Cuentas.FirstOrDefault(c =>
            (c.Codigo != "" && c.Codigo == dato) ||
            c.Correo.Equals(dato, StringComparison.OrdinalIgnoreCase));
    }
}

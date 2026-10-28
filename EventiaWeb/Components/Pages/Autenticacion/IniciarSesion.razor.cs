using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Autenticacion;

// Code-behind del login general (como Login.razor.cs de clase).
public partial class IniciarSesion
{
    [Inject] private NavigationManager Nav { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;

    private string usuario = "";
    private string clave = "";
    private string error = "";

    private void Ingresar()
    {
        if (string.IsNullOrWhiteSpace(usuario) || string.IsNullOrWhiteSpace(clave))
        {
            error = "*Ingrese su código o correo PUCP y su contraseña*";
            return;
        }

        // La API PUCP (simulada) valida los datos y devuelve la cuenta con su cargo.
        var cuenta = AutenticadorPucp.Autenticar(usuario, clave);
        if (cuenta is null)
        {
            error = "*Código, correo o contraseña incorrectos*";
            return;
        }

        error = "";
        Sesion.IniciarSesion(cuenta);
        Nav.NavigateTo(Rutas.SeleccionRol);
    }

    // Solo demo: llena el campo de usuario con una cuenta de prueba.
    private void Usar(CuentaPucp cuenta)
    {
        usuario = cuenta.Codigo != "" ? cuenta.Codigo : cuenta.Correo;
        error = "";
    }
}

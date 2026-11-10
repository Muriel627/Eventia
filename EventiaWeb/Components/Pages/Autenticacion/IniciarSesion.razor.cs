using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Autenticacion;

public partial class IniciarSesion
{
    [Inject] private NavigationManager Nav { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;
    [Inject] private IAuthService Auth { get; set; } = default!;

    private string usuario = "";
    private string clave = "";
    private string error = "";
    private bool ingresando;

    // RF-01: la cuenta se valida contra la API REST (POST /login), ya no contra DatosDemo.
    private async Task Ingresar()
    {
        if (string.IsNullOrWhiteSpace(usuario) || string.IsNullOrWhiteSpace(clave))
        {
            error = "*Ingrese su código o correo PUCP y su contraseña*";
            return;
        }

        ingresando = true;
        error = "";
        try
        {
            var cuenta = await Auth.Autenticar(usuario, clave);
            if (cuenta is null)
            {
                error = "*Código, correo o contraseña incorrectos*";
                return;
            }

            Sesion.IniciarSesion(cuenta);
            Nav.NavigateTo(Rutas.SeleccionRol);
        }
        catch (ServicioException ex)
        {
            error = $"*{ex.Message}*";
        }
        finally
        {
            ingresando = false;
        }
    }

    // Solo demo: llena el campo de usuario con una cuenta de prueba.
    private void Usar(CuentaPucp cuenta)
    {
        usuario = cuenta.Codigo != "" ? cuenta.Codigo : cuenta.Correo;
        error = "";
    }
}
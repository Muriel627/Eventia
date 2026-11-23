using EventiaWeb.Data;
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

    private async Task Ingresar()
    {
        if (ingresando) return;

        if (string.IsNullOrWhiteSpace(usuario) || string.IsNullOrEmpty(clave))
        {
            error = "Ingrese su código o correo PUCP y su contraseña.";
            return;
        }
        if (!ValidacionesUsuario.EsIdentificadorPucp(usuario))
        {
            error = "Use su código PUCP (8 dígitos) o su correo institucional (@pucp.edu.pe).";
            return;
        }

        ingresando = true;
        error = "";
        try
        {
            var cuenta = await Auth.Autenticar(usuario, clave);
            if (cuenta is null)
            {
                error = "Código, correo o contraseña incorrectos.";
                return;
            }

            clave = "";
            Sesion.IniciarSesion(cuenta);
            Nav.NavigateTo(Rutas.SeleccionRol);
        }
        catch (ServicioException ex)
        {
            error = ex.Message;
        }
        catch (Exception)
        {
            error = "Ocurrió un error inesperado al iniciar sesión. Intente nuevamente.";
        }
        finally
        {
            ingresando = false;
        }
    }
}

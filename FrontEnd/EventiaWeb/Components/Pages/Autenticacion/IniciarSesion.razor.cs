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

    // RF-01: la cuenta se valida contra la API REST (POST /login), que a su vez consulta la API real de la PUCP.
    private async Task Ingresar()
    {
        if (ingresando) return;   // evita el doble envío (Enter repetido o doble clic)

        // Validación previa: no se llama al servidor con datos vacíos o con un formato imposible.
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

            clave = "";   // la contraseña no se conserva en memoria del componente
            Sesion.IniciarSesion(cuenta);
            Nav.NavigateTo(Rutas.SeleccionRol);
        }
        catch (ServicioException ex)
        {
            // 403 (cuenta desactivada), 503 (API de la PUCP caída), sin conexión con el backend, timeout...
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

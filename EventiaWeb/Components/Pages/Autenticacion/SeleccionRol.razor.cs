using EventiaWeb.Data;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Autenticacion;

public partial class SeleccionRol
{
    [Inject] private NavigationManager Nav { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;

    // Entra con el rol elegido (solo acepta roles de la cuenta).
    private void Entrar(string rol)
    {
        if (Sesion.ElegirRol(rol)) Nav.NavigateTo(Rutas.Inicio);
    }
}

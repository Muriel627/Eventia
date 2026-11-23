using EventiaWeb.Data;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Autenticacion;

public partial class SeleccionRol
{
    [Inject] private NavigationManager Nav { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;

    protected override async Task OnAfterRenderAsync(bool firstRender)
    {
        if (!firstRender || Sesion.EstaAutenticada) return;
        await Sesion.RestaurarAsync();
        if (Sesion.EstaAutenticada) StateHasChanged();
        else Nav.NavigateTo(Rutas.IniciarSesion);
    }

    private void Entrar(string rol)
    {
        if (Sesion.ElegirRol(rol)) Nav.NavigateTo(Rutas.Inicio);
    }
}

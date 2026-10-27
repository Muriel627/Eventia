using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Autenticacion;

// Code-behind del login (como Login.razor.cs de clase).
public partial class Login
{
    [Parameter] public string Rol { get; set; } = "";

    [Inject] private NavigationManager Nav { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;

    private TemaRol tema = default!;
    private PersonaDemo persona = default!;
    private string codigo = "";
    private string clave = "";
    private bool mostrarError;

    protected override void OnParametersSet()
    {
        // "organizador" -> tema del Organizador (si el rol no existe, se usa Asistente)
        tema = DatosDemo.Temas.FirstOrDefault(t => t.Rol.Equals(Rol, StringComparison.OrdinalIgnoreCase))
               ?? DatosDemo.Temas[0];
        persona = DatosDemo.Persona(tema.Rol);
        codigo = persona.Codigo;
    }

    // Solo visual (Lab 9): no valida credenciales; entra con la cuenta de demostración del rol.
    private void Ingresar()
    {
        mostrarError = string.IsNullOrWhiteSpace(codigo) || string.IsNullOrWhiteSpace(clave);
        if (mostrarError) return;

        Sesion.IniciarComo(tema.Rol);
        Nav.NavigateTo(Rutas.Inicio);
    }
}

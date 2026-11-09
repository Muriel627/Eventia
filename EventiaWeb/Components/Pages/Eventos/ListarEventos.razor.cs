using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Eventos;

public partial class ListarEventos
{
    [Inject] private BuscadorInteligenteEventos BuscadorIa { get; set; } = default!;

    private bool vistaLista;

    // Filtros tradicionales
    private string texto = "";
    private string tipo = "";
    private string modalidad = "";
    private string facultad = "";
    private string lugar = "";

    // Búsqueda Inteligente estilo Canva / Notion AI
    private string promptIa = "";
    private bool buscandoIa;
    private bool filtroIaActivo;
    private string resumenIa = "";
    private bool mostrarSugerencias;
    private bool mostrarFiltrosAvanzados;
    private List<string> sugerenciasPredictivas = new();

    // Eventos publicados (se recalculan dinámicamente)
    private static List<EventoVM> Publicados =>
        DatosDemo.Eventos.Where(e => e.Estado is "APROBADO" or "REPROGRAMADO").ToList();

    private List<EventoVM> resultados = new();

    private IEnumerable<string> Lugares => Publicados.Select(e => e.Ubicacion).Distinct();

    protected override void OnInitialized()
    {
        resultados = Publicados.ToList();
        sugerenciasPredictivas = BuscadorIa.ObtenerSugerenciasPredictivas("");
    }

    private void OnInputPrompt(ChangeEventArgs e)
    {
        promptIa = e.Value?.ToString() ?? "";
        sugerenciasPredictivas = BuscadorIa.ObtenerSugerenciasPredictivas(promptIa);
        mostrarSugerencias = true;
    }

    private void MostrarDropdown()
    {
        sugerenciasPredictivas = BuscadorIa.ObtenerSugerenciasPredictivas(promptIa);
        mostrarSugerencias = true;
    }

    private void OcultarDropdown()
    {
        // Se deja abierto si interactúa, o se cierra al seleccionar
    }

    private async Task SeleccionarSugerencia(string sugerencia)
    {
        promptIa = sugerencia;
        mostrarSugerencias = false;
        await BuscarConIa();
    }

    private async Task EjecutarTendencia(string prompt)
    {
        promptIa = prompt;
        mostrarSugerencias = false;
        await BuscarConIa();
    }

    private async Task BuscarConIa()
    {
        if (string.IsNullOrWhiteSpace(promptIa))
        {
            LimpiarIa();
            return;
        }

        buscandoIa = true;
        mostrarSugerencias = false;
        StateHasChanged();

        var resultado = await BuscadorIa.AnalizarYFiltrarAsync(promptIa, Publicados);
        resultados = resultado.Eventos;
        resumenIa = resultado.ResumenInterpretacion;
        filtroIaActivo = true;
        buscandoIa = false;
    }

    private void LimpiarIa()
    {
        promptIa = "";
        filtroIaActivo = false;
        resumenIa = "";
        mostrarSugerencias = false;
        Buscar();
    }

    // Filtra los datos con los campos clásicos
    private void Buscar()
    {
        filtroIaActivo = false;
        resumenIa = "";

        resultados = Publicados
            .Where(e => texto == "" || e.Nombre.Contains(texto, StringComparison.OrdinalIgnoreCase)
                                    || e.Descripcion.Contains(texto, StringComparison.OrdinalIgnoreCase)
                                    || e.Organizador.Contains(texto, StringComparison.OrdinalIgnoreCase))
            .Where(e => tipo == "" || e.TipoEvento == tipo)
            .Where(e => modalidad == "" || e.TipoModalidad == modalidad)
            .Where(e => facultad == "" || e.Facultad == facultad)
            .Where(e => lugar == "" || e.Ubicacion == lugar)
            .ToList();
    }

    private void Limpiar()
    {
        texto = tipo = modalidad = facultad = lugar = "";
        promptIa = "";
        filtroIaActivo = false;
        resumenIa = "";
        mostrarSugerencias = false;
        resultados = Publicados.ToList();
    }
}

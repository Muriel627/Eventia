using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;
using Microsoft.AspNetCore.Components.Web;

namespace EventiaWeb.Components.Pages.Eventos;

public partial class ListarEventos
{
    [Inject] private BuscadorInteligenteEventos BuscadorIa { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;

    private bool vistaLista;

    // Filtros tradicionales
    private string texto = "";
    private string tipo = "";
    private string modalidad = "";
    private string facultad = "";
    private string lugar = "";

    // Búsqueda Inteligente con IA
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

    // Listas para búsqueda tradicional y separación de IA (>= 50% vs otros)
    private List<EventoVM> resultados = new();
    private List<EventoVM> resultadosPrincipales = new();
    private List<EventoVM> otrosEventosSugeridos = new();
    private List<EventoVM> eventosRecomendadosPerfil = new();

    private bool HayCoincidenciasDirectas => resultadosPrincipales.Count > 0;
    private bool EsVistaInicial => !filtroIaActivo && string.IsNullOrEmpty(texto) && string.IsNullOrEmpty(tipo) && string.IsNullOrEmpty(modalidad) && string.IsNullOrEmpty(facultad) && string.IsNullOrEmpty(lugar);

    private IEnumerable<string> Lugares => Publicados.Select(e => e.Ubicacion).Distinct();

    protected override void OnInitialized()
    {
        resultados = Publicados.ToList();
        sugerenciasPredictivas = BuscadorIa.ObtenerSugerenciasPredictivas("");
        eventosRecomendadosPerfil = BuscadorIa.ObtenerRecomendacionesPorPerfil(Sesion, Publicados);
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

    private async Task SeleccionarSugerencia(string sugerencia)
    {
        promptIa = sugerencia;
        mostrarSugerencias = false;
        await BuscarConIa();
    }

    private async Task OnKeyDownInput(KeyboardEventArgs e)
    {
        if (e.Key is "Enter" or "NumpadEnter")
        {
            mostrarSugerencias = false;
            await BuscarConIa();
        }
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
        resultadosPrincipales = resultado.EventosPrincipales;
        otrosEventosSugeridos = resultado.OtrosEventosSugeridos;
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
        resultadosPrincipales.Clear();
        otrosEventosSugeridos.Clear();
        Buscar();
    }

    // Filtra los datos con los campos clásicos
    private void Buscar()
    {
        filtroIaActivo = false;
        resumenIa = "";
        resultadosPrincipales.Clear();
        otrosEventosSugeridos.Clear();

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
        resultadosPrincipales.Clear();
        otrosEventosSugeridos.Clear();
        resultados = Publicados.ToList();
    }
}

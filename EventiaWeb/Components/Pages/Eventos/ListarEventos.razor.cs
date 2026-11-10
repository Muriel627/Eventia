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
    [Inject] private NavigationManager Nav { get; set; } = default!;

    // RF-06: el catálogo se puede abrir ya filtrado por organizador usando un
    // parámetro GET (eventos/listar?organizador=Circulo%20de%20IA%20PUCP).
    // Así el enlace del nombre del organizador lleva directo a sus eventos.
    [SupplyParameterFromQuery(Name = "organizador")] public string? OrganizadorQ { get; set; }

    // Otros criterios que también se pueden fijar desde la URL.
    [SupplyParameterFromQuery(Name = "tipo")] public string? TipoQ { get; set; }
    [SupplyParameterFromQuery(Name = "modalidad")] public string? ModalidadQ { get; set; }
    [SupplyParameterFromQuery(Name = "facultad")] public string? FacultadQ { get; set; }
    [SupplyParameterFromQuery(Name = "lugar")] public string? LugarQ { get; set; }
    [SupplyParameterFromQuery(Name = "q")] public string? TextoQ { get; set; }

    private bool vistaLista;

    // Filtros tradicionales
    private string texto = "";
    private string tipo = "";
    private string modalidad = "";
    private string facultad = "";
    private string lugar = "";
    private string organizador = "";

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

    private bool HayFiltroTradicional =>
        texto != "" || tipo != "" || modalidad != "" || facultad != "" || lugar != "" || organizador != "";

    private bool EsVistaInicial => !filtroIaActivo && !HayFiltroTradicional;

    // Ficha de reputación del organizador por el que se está filtrando (RF-08).
    private OrganizadorVM? OrganizadorFiltrado =>
        organizador == "" ? null : DatosDemo.BuscarOrganizador(organizador);

    private IEnumerable<string> Lugares => Publicados.Select(e => e.Ubicacion).Distinct();

    private IEnumerable<string> OrganizadoresDisponibles =>
        Publicados.Select(e => e.Organizador).Distinct().OrderBy(o => o);

    protected override void OnInitialized()
    {
        sugerenciasPredictivas = BuscadorIa.ObtenerSugerenciasPredictivas("");
        eventosRecomendadosPerfil = BuscadorIa.ObtenerRecomendacionesPorPerfil(Sesion, Publicados);
    }

    // Los parámetros GET se leen en cada navegación: así el enlace del
    // organizador funciona incluso estando ya en esta misma página.
    protected override void OnParametersSet()
    {
        organizador = string.IsNullOrWhiteSpace(OrganizadorQ) ? "" : OrganizadorQ.Trim();
        tipo = TipoQ ?? "";
        modalidad = ModalidadQ ?? "";
        facultad = FacultadQ ?? "";
        lugar = LugarQ ?? "";
        texto = TextoQ ?? "";

        // Si la URL trae filtros, se muestran abiertos para que se vean.
        if (HayFiltroTradicional) mostrarFiltrosAvanzados = true;

        Buscar();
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

    // La búsqueda con IA respeta el filtro por organizador si está activo:
    // "lo que el asistente necesita" dentro del ámbito que ya eligió.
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

        var ambito = organizador == ""
            ? Publicados
            : DatosDemo.EventosDeOrganizador(organizador);

        var resultado = await BuscadorIa.AnalizarYFiltrarAsync(promptIa, ambito);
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
            .Where(e => organizador == "" ||
                        string.Equals(e.Organizador, organizador, StringComparison.OrdinalIgnoreCase))
            .ToList();
    }

    // Al cambiar el organizador desde el desplegable se navega con el
    // parámetro GET, para que la URL siempre refleje lo que se está viendo.
    private void CambiarOrganizador(ChangeEventArgs e)
    {
        var elegido = e.Value?.ToString() ?? "";
        Nav.NavigateTo(elegido == "" ? Rutas.EventosListar : Rutas.EventosDeOrganizador(elegido));
    }

    private void QuitarFiltroOrganizador() => Nav.NavigateTo(Rutas.EventosListar);

    // Filtros por facultad o lugar que llegaron desde un hipervínculo.
    private bool HayFiltroPorEnlace => !string.IsNullOrWhiteSpace(FacultadQ) || !string.IsNullOrWhiteSpace(LugarQ);

    private void QuitarFiltrosDeEnlace() => Nav.NavigateTo(Rutas.EventosListar);

    private void Limpiar()
    {
        texto = tipo = modalidad = facultad = lugar = "";
        promptIa = "";
        filtroIaActivo = false;
        resumenIa = "";
        mostrarSugerencias = false;
        resultadosPrincipales.Clear();
        otrosEventosSugeridos.Clear();

        // Quitar también los filtros de la URL.
        if (organizador != "" || HayFiltroPorEnlace)
        {
            organizador = "";
            Nav.NavigateTo(Rutas.EventosListar);
            return;
        }

        resultados = Publicados.ToList();
    }
}
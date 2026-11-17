using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using EventiaWeb.Services.Rest;
using Microsoft.AspNetCore.Components;
using Microsoft.AspNetCore.Components.Web;

namespace EventiaWeb.Components.Pages.Eventos;

public partial class ListarEventos
{
    [Inject] private ICatalogoService CatalogoService { get; set; } = default!;
    [Inject] private IInscripcionService InscripcionService { get; set; } = default!;
    [Inject] private IBusquedaService BusquedaService { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;
    [Inject] private NavigationManager Nav { get; set; } = default!;

    [SupplyParameterFromQuery(Name = "organizador")] public string? OrganizadorQ { get; set; }
    [SupplyParameterFromQuery(Name = "tipo")] public string? TipoQ { get; set; }
    [SupplyParameterFromQuery(Name = "modalidad")] public string? ModalidadQ { get; set; }
    [SupplyParameterFromQuery(Name = "facultad")] public string? FacultadQ { get; set; }
    [SupplyParameterFromQuery(Name = "lugar")] public string? LugarQ { get; set; }
    [SupplyParameterFromQuery(Name = "q")] public string? TextoQ { get; set; }

    private bool vistaLista;
    // Eventos en los que el usuario ya tiene una inscripción vigente (el botón pasa a «Ya estás inscrito»).
    private HashSet<string> idsInscritos = new();
    private HashSet<string> idsEnEspera = new();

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

    // Eventos publicados obtenidos desde el backend REST
    private List<EventoVM> todosLosEventos = new();
    private List<EventoVM> resultados = new();
    private List<EventoVM> resultadosPrincipales = new();
    private List<EventoVM> otrosEventosSugeridos = new();
    private List<EventoVM> eventosRecomendadosPerfil = new();

    private bool HayCoincidenciasDirectas => resultadosPrincipales.Count > 0;

    private bool HayFiltroTradicional =>
        texto != "" || tipo != "" || modalidad != "" || facultad != "" || lugar != "" || organizador != "";

    private bool EsVistaInicial => !filtroIaActivo && !HayFiltroTradicional;

    private IEnumerable<string> Lugares => todosLosEventos.Select(e => e.Ubicacion).Where(u => !string.IsNullOrEmpty(u)).Distinct().OrderBy(l => l);

    private IEnumerable<string> OrganizadoresDisponibles =>
        todosLosEventos.Select(e => e.Organizador).Where(o => !string.IsNullOrEmpty(o)).Distinct().OrderBy(o => o);

    public static readonly string[] TiposEvento = ["TALLER", "CHARLA", "CONGRESO", "SEMINARIO", "FERIA", "HACKATON", "OTRO"];
    public static readonly string[] Modalidades = ["PRESENCIAL", "HIBRIDO", "VIRTUAL"];
    public static readonly string[] Facultades =
    [
        "Ciencias e Ingeniería", "Letras y Ciencias Humanas", "Gestión y Alta Dirección",
        "Arte y Diseño", "Derecho", "Ciencias Sociales", "Arquitectura y Urbanismo"
    ];

    public record SugerenciaPrompt(string Etiqueta, string Prompt, string Icono, string BadgeColor);

    public IReadOnlyList<SugerenciaPrompt> TendenciasComunidad { get; } = new List<SugerenciaPrompt>
    {
        new("☁️ AWS & Cloud Computing", "evento de AWS y arquitectura cloud con microservicios", "bi-cloud-check", "#ff9900"),
        new("⛓️ Blockchain & Web3", "evento de Blockchain, contratos inteligentes y Ethereum", "bi-link-45deg", "#627eea"),
        new("📈 Finanzas Cuantitativas", "evento de finanzas cuantitativas, trading algoritmico y modelos en Python", "bi-graph-up-arrow", "#10b981"),
        new("⚛️ Computación Cuántica", "evento de computación cuántica, física moderna y Qiskit", "bi-cpu", "#8b5cf6"),
        new("🤖 IA Generativa & Prompts", "taller práctico sobre inteligencia artificial y modelos de lenguaje", "bi-robot", "#0072ce"),
        new("💼 Prácticas y Empleabilidad", "feria de empleo, prácticas y conexión con empresas reclutadoras", "bi-briefcase", "#047857"),
        new("🎨 Experiencia de Usuario (UX)", "taller de diseño de interfaces, prototipado y pruebas de usabilidad", "bi-palette", "#be185d")
    };

    private static readonly List<string> FrasesPredictivas =
    [
        "evento de AWS y Arquitectura Cloud en la PUCP",
        "evento de Blockchain, Smart Contracts y Ethereum",
        "evento de Finanzas Cuantitativas y Algorithmic Trading",
        "evento de Computación Cuántica y simulación con Qiskit",
        "evento de Inteligencia Artificial Generativa y Prompts",
        "evento de Taller de Python para principiantes desde cero",
        "evento de Feria Laboral y Prácticas Preprofesionales",
        "evento de Diseño de Experiencia de Usuario (UX) virtual",
        "evento de Innovación y Hackatón Smart Campus",
        "evento de Seminario de Urbanismo Sostenible y Ciudades"
    ];

    public static string Etiqueta(string valor) => MapeadoresCatalogo.Etiqueta(valor);

    protected override async Task OnInitializedAsync()
    {
        sugerenciasPredictivas = ObtenerSugerenciasPredictivas("");
        await CargarCatalogoAsync();
    }

    protected override async Task OnParametersSetAsync()
    {
        organizador = string.IsNullOrWhiteSpace(OrganizadorQ) ? "" : OrganizadorQ.Trim();
        tipo = TipoQ ?? "";
        modalidad = ModalidadQ ?? "";
        facultad = FacultadQ ?? "";
        lugar = LugarQ ?? "";
        texto = TextoQ ?? "";

        if (HayFiltroTradicional) mostrarFiltrosAvanzados = true;

        await BuscarAsync();
    }

    private async Task CargarCatalogoAsync()
    {
        try
        {
            var dtos = await CatalogoService.ListarEventosAsync();
            todosLosEventos = dtos.Select(d => d.ToVM()).ToList();
            GenerarRecomendacionesPerfil();
        }
        catch (Exception)
        {
            todosLosEventos = new();
        }

        try
        {
            var mias = await InscripcionService.ListarMisInscripcionesAsync(Sesion.Identificador);
            idsInscritos = mias.Where(i => i.Estado is not ("CANCELADA" or "EN_ESPERA")).Select(i => i.IdEvento).ToHashSet();
            idsEnEspera = mias.Where(i => i.Estado == "EN_ESPERA").Select(i => i.IdEvento).ToHashSet();
        }
        catch (Exception)
        {
            idsInscritos = new();
            idsEnEspera = new();
        }
    }

    private void GenerarRecomendacionesPerfil()
    {
        eventosRecomendadosPerfil.Clear();
        // Solo se recomiendan eventos que aún no comienzan.
        var vigentes = todosLosEventos.Where(e => !e.YaComenzo).ToList();
        if (vigentes.Count == 0) return;

        var evCloud = vigentes.FirstOrDefault(e => e.Nombre.Contains("AWS", StringComparison.OrdinalIgnoreCase) || e.Nombre.Contains("Cloud", StringComparison.OrdinalIgnoreCase));
        var evIa = vigentes.FirstOrDefault(e => e.Nombre.Contains("Inteligencia Artificial", StringComparison.OrdinalIgnoreCase) || e.Nombre.Contains("IA", StringComparison.OrdinalIgnoreCase));
        var evOtro = vigentes.FirstOrDefault(e => e != evCloud && e != evIa);

        if (evCloud != null)
        {
            eventosRecomendadosPerfil.Add(ClonarConScore(evCloud, 97, $"Recomendado para {Sesion.PrimerNombre} por tu perfil y afinidad con tecnologías cloud de alta demanda."));
        }
        if (evIa != null && !eventosRecomendadosPerfil.Any(e => e.IdEvento == evIa.IdEvento))
        {
            eventosRecomendadosPerfil.Add(ClonarConScore(evIa, 94, "Ideal para experimentar con modelos de IA generativa y herramientas prácticas aplicadas."));
        }
        if (evOtro != null && !eventosRecomendadosPerfil.Any(e => e.IdEvento == evOtro.IdEvento))
        {
            eventosRecomendadosPerfil.Add(ClonarConScore(evOtro, 91, $"Seleccionado para tu perfil como actividad formativa destacada en el campus."));
        }

        while (eventosRecomendadosPerfil.Count < 3 && eventosRecomendadosPerfil.Count < vigentes.Count)
        {
            var faltante = vigentes.FirstOrDefault(e => !eventosRecomendadosPerfil.Any(r => r.IdEvento == e.IdEvento));
            if (faltante == null) break;
            eventosRecomendadosPerfil.Add(ClonarConScore(faltante, 88, "Sugerido para tu perfil como actividad recomendada de la comunidad PUCP."));
        }
    }

    private static EventoVM ClonarConScore(EventoVM baseEv, int? score, string? motivo)
    {
        return new EventoVM
        {
            IdEvento = baseEv.IdEvento,
            Nombre = baseEv.Nombre,
            Descripcion = baseEv.Descripcion,
            TipoEvento = baseEv.TipoEvento,
            TipoModalidad = baseEv.TipoModalidad,
            Estado = baseEv.Estado,
            Facultad = baseEv.Facultad,
            Espacio = baseEv.Espacio,
            Ubicacion = baseEv.Ubicacion,
            Organizador = baseEv.Organizador,
            Url = baseEv.Url,
            Fecha = baseEv.Fecha,
            HoraInicio = baseEv.HoraInicio,
            HoraFin = baseEv.HoraFin,
            Capacidad = baseEv.Capacidad,
            CantidadInscritos = baseEv.CantidadInscritos,
            Requisitos = baseEv.Requisitos,
            ColorBanner = baseEv.ColorBanner,
            MatchIa = score,
            MotivoIa = motivo
        };
    }

    private List<string> ObtenerSugerenciasPredictivas(string textoParcial)
    {
        if (string.IsNullOrWhiteSpace(textoParcial))
            return FrasesPredictivas.Take(5).ToList();

        var query = textoParcial.Trim();
        var matches = FrasesPredictivas
            .Where(f => f.Contains(query, StringComparison.OrdinalIgnoreCase))
            .ToList();

        if (matches.Count == 0)
        {
            matches.Add($"Buscar eventos de '{query}'");
            matches.Add($"Talleres prácticos de '{query}'");
        }

        return matches.Take(5).ToList();
    }

    private void OnInputPrompt(ChangeEventArgs e)
    {
        promptIa = e.Value?.ToString() ?? "";
        sugerenciasPredictivas = ObtenerSugerenciasPredictivas(promptIa);
        mostrarSugerencias = true;
    }

    private void MostrarDropdown()
    {
        sugerenciasPredictivas = ObtenerSugerenciasPredictivas(promptIa);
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

        try
        {
            var respuesta = await BusquedaService.BuscarEventosIaAsync(promptIa, Sesion.Identificador);
            resumenIa = respuesta.Interpretacion;

            resultadosPrincipales.Clear();
            foreach (var item in respuesta.ResultadosPrincipales)
            {
                var ev = todosLosEventos.FirstOrDefault(e => e.IdEvento.Equals(item.IdEvento, StringComparison.OrdinalIgnoreCase));
                if (ev != null)
                {
                    resultadosPrincipales.Add(ClonarConScore(ev, item.Afinidad, item.Motivo));
                }
            }

            otrosEventosSugeridos.Clear();
            foreach (var item in respuesta.OtrosEventos)
            {
                var ev = todosLosEventos.FirstOrDefault(e => e.IdEvento.Equals(item.IdEvento, StringComparison.OrdinalIgnoreCase));
                if (ev != null && !ev.YaComenzo)
                {
                    otrosEventosSugeridos.Add(ClonarConScore(ev, item.Afinidad, item.Motivo));
                }
            }

            if (otrosEventosSugeridos.Count == 0 && todosLosEventos.Count > resultadosPrincipales.Count)
            {
                foreach (var ev in todosLosEventos.Where(e => !e.YaComenzo && !resultadosPrincipales.Any(p => p.IdEvento == e.IdEvento)).Take(3))
                {
                    otrosEventosSugeridos.Add(ClonarConScore(ev, null, null));
                }
            }

            filtroIaActivo = true;
        }
        catch (Exception ex)
        {
            resumenIa = $"No se pudo completar la búsqueda inteligente: {ex.Message}";
            filtroIaActivo = true;
        }
        finally
        {
            buscandoIa = false;
            StateHasChanged();
        }
    }

    private void LimpiarIa()
    {
        promptIa = "";
        filtroIaActivo = false;
        resumenIa = "";
        mostrarSugerencias = false;
        resultadosPrincipales.Clear();
        otrosEventosSugeridos.Clear();
        _ = BuscarAsync();
    }

    private void Buscar() => _ = BuscarAsync();

    private async Task BuscarAsync()
    {
        filtroIaActivo = false;
        resumenIa = "";
        resultadosPrincipales.Clear();
        otrosEventosSugeridos.Clear();

        try
        {
            var dtos = await CatalogoService.ListarEventosAsync(
                organizador: string.IsNullOrWhiteSpace(organizador) ? null : organizador,
                facultad: string.IsNullOrWhiteSpace(facultad) ? null : facultad,
                lugar: string.IsNullOrWhiteSpace(lugar) ? null : lugar,
                tipo: string.IsNullOrWhiteSpace(tipo) ? null : tipo,
                modalidad: string.IsNullOrWhiteSpace(modalidad) ? null : modalidad,
                texto: string.IsNullOrWhiteSpace(texto) ? null : texto
            );
            resultados = dtos.Select(d => d.ToVM()).ToList();
            if (todosLosEventos.Count == 0)
            {
                todosLosEventos = resultados.ToList();
                GenerarRecomendacionesPerfil();
            }
        }
        catch (Exception)
        {
            resultados = new();
        }
    }

    private void CambiarOrganizador(ChangeEventArgs e)
    {
        var elegido = e.Value?.ToString() ?? "";
        Nav.NavigateTo(elegido == "" ? Rutas.EventosListar : Rutas.EventosDeOrganizador(elegido));
    }

    private void QuitarFiltroOrganizador() => Nav.NavigateTo(Rutas.EventosListar);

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

        if (organizador != "" || HayFiltroPorEnlace)
        {
            organizador = "";
            Nav.NavigateTo(Rutas.EventosListar);
            return;
        }

        _ = BuscarAsync();
    }
}

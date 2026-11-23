using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Solicitudes;

public partial class RegistrarSolicitud
{
    [Parameter] public string? Id { get; set; }

    [SupplyParameterFromQuery(Name = "espacio")] public int? EspacioId { get; set; }
    [SupplyParameterFromQuery(Name = "fecha")] public string? FechaQ { get; set; }
    [SupplyParameterFromQuery(Name = "inicio")] public string? InicioQ { get; set; }
    [SupplyParameterFromQuery(Name = "fin")] public string? FinQ { get; set; }
    [SupplyParameterFromQuery(Name = "espera")] public bool Espera { get; set; }
    [SupplyParameterFromQuery(Name = "copiar")] public string? Copiar { get; set; }

    [Inject] private NavigationManager Nav { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;
    [Inject] private BitacoraAuditoria Bitacora { get; set; } = default!;
    [Inject] private ISolicitudService Solicitudes { get; set; } = default!;
    [Inject] private IEspacioService EspacioService { get; set; } = default!;

    private readonly string[] nombresPasos = { "Espacio y horario", "Datos del evento", "Confirmación" };
    private int paso = 1;
    private SolicitudFormulario formulario = new();
    private bool cargando = true;
    private bool enviando;
    private bool noExiste;
    private bool mostrarModal;
    private string avisoPaso = "";
    private string error = "";
    private string avisoCopia = "";

    private List<EspacioReservableVM> espacios = new();
    private DateOnly fechaEspacios;
    private RevisionConflictosVM revision = new() { Verificado = true };
    private TimeOnly? horarioSugerido;
    private ResultadoSolicitudVM? resultado;

    private bool EsEdicion => !string.IsNullOrEmpty(Id);
    private EspacioReservableVM? EspacioElegido => espacios.FirstOrDefault(e => e.IdEspacio == formulario.IdEspacio);
    private string Volver => Rutas.SolicitudesListar;

    private List<ConflictoHorarioVM> Conflictos => revision.Conflictos;
    private bool HayConflicto => Conflictos.Count > 0;
    private bool BloqueadoPorMantenimiento => bloqueosCargados
        ? bloqueos.Any(b => b.Inicio < Dt(formulario.HoraFin) && Dt(formulario.HoraInicio) < b.Fin)
        : EspacioElegido?.EnMantenimiento == true;
    private TimeOnly? HorarioSugerido => horarioSugerido;

    private const int DuracionMaximaHoras = 4;
    private bool DuracionExcedida =>
        formulario.HoraFin > formulario.HoraInicio
        && formulario.HoraFin - formulario.HoraInicio > TimeSpan.FromHours(DuracionMaximaHoras);

    private List<BloqueoMantenimientoDTO> bloqueos = new();
    private bool bloqueosCargados;
    private int idEspacioBloqueos;

    private static DateOnly Hoy => DateOnly.FromDateTime(DateTime.Today);
    private DateTime Dt(TimeOnly hora) => formulario.Fecha.ToDateTime(hora);

    private async Task CargarBloqueos()
    {
        idEspacioBloqueos = formulario.IdEspacio;
        bloqueos = new();
        bloqueosCargados = false;
        if (formulario.IdEspacio <= 0) return;
        try
        {
            bloqueos = (await EspacioService.ListarBloqueos(formulario.IdEspacio))
                .Where(b => string.IsNullOrEmpty(b.Estado) || b.Estado == "ACTIVO").ToList();
            bloqueosCargados = true;
        }
        catch (ServicioException)
        {
        }
    }

    private bool DiaNoDisponible(DateOnly dia) => bloqueos.Any(b =>
        b.Inicio <= dia.ToDateTime(TimeOnly.MinValue) && b.Fin >= dia.AddDays(1).ToDateTime(TimeOnly.MinValue));

    private bool InicioNoDisponible(TimeOnly hora) =>
        (formulario.Fecha == Hoy && hora <= TimeOnly.FromDateTime(DateTime.Now))
        || bloqueos.Any(b => b.Inicio <= Dt(hora) && Dt(hora) < b.Fin);

    private bool FinNoDisponible(TimeOnly hora) =>
        hora <= formulario.HoraInicio
        || hora - formulario.HoraInicio > TimeSpan.FromHours(DuracionMaximaHoras)
        || bloqueos.Any(b => b.Inicio < Dt(hora) && Dt(formulario.HoraInicio) < b.Fin);

    private async Task AlElegirFecha(DateOnly fecha)
    {
        formulario.Fecha = fecha;
        await AlCambiarEspacio();
    }

    private async Task AlElegirInicio(TimeOnly inicio)
    {
        var duracion = formulario.HoraFin > formulario.HoraInicio ? formulario.HoraFin - formulario.HoraInicio : TimeSpan.FromHours(1);
        if (duracion > TimeSpan.FromHours(DuracionMaximaHoras)) duracion = TimeSpan.FromHours(DuracionMaximaHoras);
        formulario.HoraInicio = inicio;
        var fin = inicio.ToTimeSpan() + duracion;
        formulario.HoraFin = fin < TimeSpan.FromHours(24)
            ? TimeOnly.FromTimeSpan(fin)
            : new TimeOnly(23, 59);
        await AlCambiarEspacio();
    }

    private async Task AlElegirFin(TimeOnly fin)
    {
        formulario.HoraFin = fin;
        await AlCambiarEspacio();
    }

    private int PosicionEnCola
    {
        get
        {
            var mia = Sesion.NivelPrioridad;
            var delante = Conflictos.Count(c =>
                c.NivelPrioridad <= mia
                || (c.Estado is "APROBADO" or "REPROGRAMADO" && !ConflictoResolublePorPrioridad));
            return delante + 1;
        }
    }

    private double HorasParaElEvento => (formulario.Fecha.ToDateTime(formulario.HoraInicio) - DateTime.Now).TotalHours;
    private bool ConflictoResolublePorPrioridad => HorasParaElEvento >= 48;

    private int CapacidadDelEspacio => EspacioElegido?.CapacidadMaxima ?? 0;
    private bool CapacidadExcedida => EspacioElegido is not null && formulario.Capacidad > EspacioElegido.CapacidadMaxima;

    protected override async Task OnParametersSetAsync()
    {
        cargando = true;
        formulario = new SolicitudFormulario();
        paso = 1;
        avisoPaso = error = avisoCopia = "";
        noExiste = false;

        try
        {
            if (EsEdicion)
            {
                var ev = await Solicitudes.Seguimiento(Id!);
                noExiste = ev is null || ev.Estado != "PENDIENTE" || !ev.EsDe(Sesion.Identificador);
                if (noExiste || ev is null) return;

                formulario.Titulo = ev.Nombre;
                formulario.Descripcion = ev.Descripcion;
                formulario.TipoEvento = ev.TipoEvento;
                formulario.Modalidad = ev.Modalidad;
                formulario.Requisitos = string.Join("\n", ev.Requisitos);
                formulario.Url = ev.UrlTransmision;
                formulario.IdEspacio = ev.IdEspacio;
                formulario.Fecha = ev.Fecha;
                formulario.HoraInicio = ev.HoraInicio;
                formulario.HoraFin = ev.HoraFin;
                formulario.Capacidad = ev.Capacidad;
            }
            else
            {
                formulario.IdEspacio = EspacioId ?? 0;
                if (DateOnly.TryParseExact(FechaQ, "yyyy-MM-dd", out var fecha)) formulario.Fecha = fecha;
                if (TimeOnly.TryParseExact(InicioQ, "HH:mm", out var inicio)) formulario.HoraInicio = inicio;
                if (TimeOnly.TryParseExact(FinQ, "HH:mm", out var fin)) formulario.HoraFin = fin;
                if (Espera) formulario.AccionConflicto = "ESPERA";

                if (!string.IsNullOrWhiteSpace(Copiar))
                {
                    var origen = await Solicitudes.Seguimiento(Copiar.Trim());
                    if (origen is not null && origen.EsDe(Sesion.Identificador))
                    {
                        formulario.Titulo = origen.Nombre;
                        formulario.Descripcion = origen.Descripcion;
                        formulario.TipoEvento = origen.TipoEvento;
                        formulario.Modalidad = origen.Modalidad;
                        formulario.Requisitos = string.Join("\n", origen.Requisitos);
                        formulario.Url = origen.UrlTransmision;
                        formulario.IdEspacio = origen.IdEspacio;
                        formulario.HoraInicio = origen.HoraInicio;
                        formulario.HoraFin = origen.HoraFin;
                        formulario.Capacidad = origen.Capacidad;
                        var propuesta = origen.Fecha.AddDays(7);
                        var minimo = DateOnly.FromDateTime(DateTime.Today.AddDays(7));
                        formulario.Fecha = propuesta < minimo ? minimo : propuesta;
                        avisoCopia = $"Copiamos los datos de «{origen.Nombre}». Revisa la fecha, el horario y el espacio.";
                    }
                }
            }

            await CargarEspacios();
            await CargarBloqueos();
            if (!EsEdicion && EspacioElegido is { } espacio)
                formulario.Capacidad = Math.Min(formulario.Capacidad, espacio.CapacidadMaxima);
            await RevisarConflictos();
        }
        catch (ServicioException ex)
        {
            error = ex.Message;
        }
        finally
        {
            cargando = false;
        }
    }

    private async Task CargarEspacios()
    {
        espacios = await Solicitudes.ListarEspacios(formulario.Fecha);
        fechaEspacios = formulario.Fecha;
        formulario.CapacidadMaximaEspacio = CapacidadDelEspacio;
    }

    private async Task RevisarConflictos()
    {
        horarioSugerido = null;
        if (formulario.IdEspacio <= 0 || formulario.HoraFin <= formulario.HoraInicio || DuracionExcedida)
        {
            revision = new RevisionConflictosVM { Verificado = true };
            return;
        }

        revision = await Solicitudes.RevisarConflictos(formulario.IdEspacio, formulario.Fecha,
                                                       formulario.HoraInicio, formulario.HoraFin, Id);
        if (HayConflicto)
            horarioSugerido = await Solicitudes.HorarioSugerido(formulario.IdEspacio, formulario.Fecha,
                                                                formulario.HoraInicio, formulario.HoraFin);
        else
            formulario.AccionConflicto = "";
    }

    private async Task AlCambiarEspacio()
    {
        error = "";
        try
        {
            if (formulario.IdEspacio != idEspacioBloqueos) await CargarBloqueos();
            if (formulario.Fecha != fechaEspacios) await CargarEspacios();
            formulario.CapacidadMaximaEspacio = CapacidadDelEspacio;

            if (EspacioElegido is { } espacio && formulario.Capacidad > espacio.CapacidadMaxima)
            {
                formulario.Capacidad = espacio.CapacidadMaxima;
                avisoPaso = $"Ajustamos la capacidad del evento a {espacio.CapacidadMaxima}, " +
                            $"que es la capacidad máxima de {espacio.Nombre}.";
            }
            else
            {
                avisoPaso = "";
            }

            await RevisarConflictos();
        }
        catch (ServicioException ex)
        {
            error = ex.Message;
        }
    }

    private async Task UsarHorarioSugerido()
    {
        if (horarioSugerido is not TimeOnly sugerido) return;

        var duracion = formulario.HoraFin - formulario.HoraInicio;
        formulario.HoraInicio = sugerido;
        formulario.HoraFin = sugerido.Add(duracion);
        formulario.AccionConflicto = "";
        await RevisarConflictos();
        avisoPaso = HayConflicto
            ? "Movimos el horario, pero el nuevo bloque también se cruza. Revisa la ocupación."
            : $"Movimos el horario a las {sugerido:HH\\:mm}: ese bloque está libre.";
    }

    private void ElegirAccionConflicto(string accion)
    {
        formulario.AccionConflicto = accion;
        avisoPaso = "";
    }

    private void Avanzar()
    {
        avisoPaso = error = "";
        formulario.CapacidadMaximaEspacio = CapacidadDelEspacio;

        if (paso == 1)
        {
            if (formulario.IdEspacio <= 0 || EspacioElegido is null) { avisoPaso = "Selecciona un espacio antes de continuar."; return; }
            if (formulario.HoraFin <= formulario.HoraInicio) { avisoPaso = "La hora de fin debe ser posterior a la hora de inicio."; return; }
            if (DuracionExcedida) { avisoPaso = $"La reserva puede durar como máximo {DuracionMaximaHoras} horas."; return; }
            if (formulario.Fecha.ToDateTime(formulario.HoraInicio) <= DateTime.Now) { avisoPaso = "La fecha y hora del evento deben ser posteriores a este momento."; return; }
            if (BloqueadoPorMantenimiento) { avisoPaso = "El espacio está bloqueado por mantenimiento en esa fecha. Elige otra fecha u otro espacio."; return; }
            if (formulario.Capacidad <= 0) { avisoPaso = "La capacidad del evento debe ser mayor que cero."; return; }
            if (CapacidadExcedida) { avisoPaso = $"La capacidad del evento supera la capacidad máxima del espacio ({CapacidadDelEspacio} personas)."; return; }
            if (HayConflicto && formulario.AccionConflicto == "") { avisoPaso = "Ese horario ya está ocupado. Indica cómo quieres continuar antes de avanzar."; return; }
            if (HayConflicto && formulario.AccionConflicto == "OTRO_HORARIO") { avisoPaso = "Cambia el horario a un bloque libre o elige «Registrar en conflicto»."; return; }
            if (HayConflicto && formulario.AccionConflicto == "ESPERA" && !ConflictoResolublePorPrioridad
                && string.IsNullOrWhiteSpace(formulario.JustificacionConflicto))
            {
                avisoPaso = "Faltan menos de 48 horas: escribe la justificación para registrar en conflicto."; return;
            }
        }
        else if (paso == 2)
        {
            var titulo = (formulario.Titulo ?? "").Trim();
            if (titulo.Length == 0) { avisoPaso = "Ingresa el título del evento."; return; }
            if (titulo.Length < 5) { avisoPaso = "El título debe tener al menos 5 caracteres."; return; }
            if (titulo.Length > 150) { avisoPaso = "El título admite como máximo 150 caracteres."; return; }
            var texto = SolicitudFormulario.TextoPlano(formulario.Descripcion);
            if (texto.Length == 0) { avisoPaso = "Ingresa una descripción del evento."; return; }
            if (texto.Length < 10) { avisoPaso = "La descripción debe tener al menos 10 caracteres."; return; }
            if (formulario.Modalidad is "VIRTUAL" or "HIBRIDO" && string.IsNullOrWhiteSpace(formulario.Url))
            {
                avisoPaso = "Los eventos virtuales o híbridos necesitan la URL de la transmisión."; return;
            }
            if (!string.IsNullOrWhiteSpace(formulario.Url) && !formulario.Url.Trim().StartsWith("http://") && !formulario.Url.Trim().StartsWith("https://"))
            {
                avisoPaso = "La URL debe empezar con http:// o https://."; return;
            }
        }

        paso++;
    }

    private void Retroceder()
    {
        avisoPaso = error = "";
        if (paso > 1) paso--;
    }

    private async Task Registrar()
    {
        if (enviando || paso < nombresPasos.Length) return;
        enviando = true;
        error = "";
        try
        {
            resultado = EsEdicion
                ? await Solicitudes.Actualizar(Id!, formulario, Sesion.Identificador)
                : await Solicitudes.Registrar(formulario, Sesion.Identificador);

            Bitacora.Registrar(Sesion.NombreCorto, Sesion.Rol, EsEdicion ? "SOLICITUD_MODIFICADA" : "SOLICITUD_REGISTRADA",
                               resultado.IdEvento, "", "PENDIENTE",
                               $"{formulario.Titulo.Trim()} en {EspacioElegido?.Nombre}" + (resultado.EnConflicto ? " (en conflicto)" : ""));
            mostrarModal = true;
        }
        catch (ServicioException ex)
        {
            error = ex.Message;
        }
        finally
        {
            enviando = false;
        }
    }

    private void IrComprobante()
    {
        if (resultado is not null) Nav.NavigateTo(Rutas.SolicitudComprobante(resultado.IdEvento));
    }

    private void IrSeguimiento()
    {
        if (resultado is not null) Nav.NavigateTo(Rutas.SolicitudSeguimiento(resultado.IdEvento));
    }
}

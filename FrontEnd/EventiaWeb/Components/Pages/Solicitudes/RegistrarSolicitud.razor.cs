using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using EventiaWeb.Services.Rest;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Solicitudes;

// =====================================================================
// RESERVA EN 3 PASOS (RF-05) — Lab 11: conectada a la API REST.
//   Paso 1: espacio (GET /solicitudes/espacios), horario, capacidad y
//           conflictos (contrato C1 de I2: /espacios/{id}/conflictos).
//   Paso 2: título, tipo, modalidad, descripción, requisitos y URL
//           (título y descripción se validan aquí antes de avanzar).
//   Paso 3: confirmación → POST /solicitudes o PUT /solicitudes/{id}.
// =====================================================================
public partial class RegistrarSolicitud
{
    [Parameter] public string? Id { get; set; }

    // Datos que llegan desde "Buscar espacios"
    [SupplyParameterFromQuery(Name = "espacio")] public int? EspacioId { get; set; }
    [SupplyParameterFromQuery(Name = "fecha")] public string? FechaQ { get; set; }
    [SupplyParameterFromQuery(Name = "inicio")] public string? InicioQ { get; set; }
    [SupplyParameterFromQuery(Name = "fin")] public string? FinQ { get; set; }
    [SupplyParameterFromQuery(Name = "espera")] public bool Espera { get; set; }
    // Código de un evento propio del que se copian los datos ("Duplicar como nueva solicitud").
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
    private DateOnly fechaEspacios;                 // fecha con la que se cargó el mantenimiento
    private RevisionConflictosVM revision = new() { Verificado = true };
    private TimeOnly? horarioSugerido;
    private ResultadoSolicitudVM? resultado;

    private bool EsEdicion => !string.IsNullOrEmpty(Id);
    private EspacioReservableVM? EspacioElegido => espacios.FirstOrDefault(e => e.IdEspacio == formulario.IdEspacio);
    private string Volver => Rutas.SolicitudesListar;

    private List<ConflictoHorarioVM> Conflictos => revision.Conflictos;
    private bool HayConflicto => Conflictos.Count > 0;
    // Mantenimiento: se mira el horario elegido contra los bloqueos del espacio (no todo el día, como antes).
    // Si no se pudieron cargar los bloqueos, se usa el aviso del día que trae la lista de espacios.
    private bool BloqueadoPorMantenimiento => bloqueosCargados
        ? bloqueos.Any(b => b.Inicio < Dt(formulario.HoraFin) && Dt(formulario.HoraInicio) < b.Fin)
        : EspacioElegido?.EnMantenimiento == true;
    private TimeOnly? HorarioSugerido => horarioSugerido;

    // Una reserva dura como maximo 4 horas (el backend lo vuelve a comprobar).
    private const int DuracionMaximaHoras = 4;
    private bool DuracionExcedida =>
        formulario.HoraFin > formulario.HoraInicio
        && formulario.HoraFin - formulario.HoraInicio > TimeSpan.FromHours(DuracionMaximaHoras);

    // ------------------------------------------------------------------
    // Calendario y horas: lo que ya pasó o está en mantenimiento no se puede elegir.
    // ------------------------------------------------------------------
    private List<BloqueoMantenimientoDTO> bloqueos = new();
    private bool bloqueosCargados;
    private int idEspacioBloqueos;

    // Hora de Perú (America/Lima), no la del servidor: ver HoraPeru.
    private static DateOnly Hoy => HoraPeru.Hoy;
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
            // Sin los bloqueos no se ponen días en gris; el servidor igual rechaza una reserva en mantenimiento.
        }
    }

    // Un día sale en gris entero solo si un bloqueo lo cubre completo; si es parcial, salen en gris sus horas.
    private bool DiaNoDisponible(DateOnly dia) => bloqueos.Any(b =>
        b.Inicio <= dia.ToDateTime(TimeOnly.MinValue) && b.Fin >= dia.AddDays(1).ToDateTime(TimeOnly.MinValue));

    private bool InicioNoDisponible(TimeOnly hora) =>
        (formulario.Fecha == Hoy && hora <= HoraPeru.AhoraHora)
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
        // Se conserva la duración; si ya no cabe en el día, el fin queda lo más tarde posible.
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

    // Cola de espera: se ordena por prioridad del organizador (1 = la más alta) y, a igual prioridad, por orden de
    // llegada. Una reserva ya aprobada solo la desplaza una de mayor prioridad con 48 h o más de anticipación.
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

    private double HorasParaElEvento => (formulario.Fecha.ToDateTime(formulario.HoraInicio) - HoraPeru.Ahora).TotalHours;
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
                // Solo se editan solicitudes PENDIENTES del propio organizador.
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
                // Nueva solicitud: se completan los datos elegidos en "Buscar espacios".
                formulario.IdEspacio = EspacioId ?? 0;
                if (DateOnly.TryParseExact(FechaQ, "yyyy-MM-dd", out var fecha)) formulario.Fecha = fecha;
                if (TimeOnly.TryParseExact(InicioQ, "HH:mm", out var inicio)) formulario.HoraInicio = inicio;
                if (TimeOnly.TryParseExact(FinQ, "HH:mm", out var fin)) formulario.HoraFin = fin;
                if (Espera) formulario.AccionConflicto = "ESPERA";

                // Duplicar: se parte de un evento propio; el organizador solo cambia lo que haga falta (la fecha, sobre todo).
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
                        // Una semana después del original (o dentro de una semana, si ya pasó).
                        var propuesta = origen.Fecha.AddDays(7);
                        var minimo = HoraPeru.Hoy.AddDays(7);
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

    // Consulta C1 cada vez que cambia el espacio, la fecha o el horario.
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
            // Los bloqueos son del espacio elegido: se cargan al cambiar de espacio.
            if (formulario.IdEspacio != idEspacioBloqueos) await CargarBloqueos();
            // El bloqueo por mantenimiento depende de la fecha: se recarga si cambió.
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

    // Validación por paso: no se avanza con datos inconsistentes.
    private void Avanzar()
    {
        avisoPaso = error = "";
        formulario.CapacidadMaximaEspacio = CapacidadDelEspacio;

        if (paso == 1)
        {
            if (formulario.IdEspacio <= 0 || EspacioElegido is null) { avisoPaso = "Selecciona un espacio antes de continuar."; return; }
            if (formulario.HoraFin <= formulario.HoraInicio) { avisoPaso = "La hora de fin debe ser posterior a la hora de inicio."; return; }
            if (DuracionExcedida) { avisoPaso = $"La reserva puede durar como máximo {DuracionMaximaHoras} horas."; return; }
            if (formulario.Fecha.ToDateTime(formulario.HoraInicio) <= HoraPeru.Ahora) { avisoPaso = "La fecha y hora del evento deben ser posteriores a este momento."; return; }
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
            // Título y descripción se validan en este paso (Lab 11).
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
        // Un Enter en los pasos 1 o 2 no debe registrar la solicitud.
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

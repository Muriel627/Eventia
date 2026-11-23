using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.DTOs;
using EventiaWeb.Services;
using EventiaWeb.Services.Rest;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Aprobaciones;

public partial class EvaluarSolicitud
{
    [Parameter] public int Id { get; set; }

    [Inject] private NavigationManager Nav { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;
    [Inject] private IAprobacionService AprobacionService { get; set; } = default!;
    [Inject] private IOrganizadorService OrganizadorService { get; set; } = default!;
    [Inject] private ISolicitudService SolicitudService { get; set; } = default!;

    private SolicitudVM? solicitud;
    private EventoVM evento = default!;

    // Otras reservas del mismo espacio, fecha y horario que se cruzan con esta solicitud.
    private List<ConflictoHorarioVM> conflictos = new();

    // RF-08: reputación del organizador que pide el espacio.
    private OrganizadorVM? organizador;
    private bool rechazar;
    private string motivo = "";
    private string observacion = "";
    private bool mostrarError;
    private string errorServidor = "";
    private string errorCarga = "";
    private bool mostrarModal;
    private bool cargando = true;
    private bool guardando;

    private bool EsPasoAutoridad => solicitud?.TipoAprobacion == "AUTORIDAD";

    // La autoridad solo evalúa el paso 1; el administrador, el paso 2.
    private bool EsDeMiPaso => Sesion.Es("Autoridad") ? EsPasoAutoridad : !EsPasoAutoridad;

    private string Bandeja => Sesion.Es("Autoridad") ? Rutas.AprobacionesAutoridad : Rutas.AprobacionesAdministrador;

    // Paso que se marca en la barra según el tipo de solicitud y su estado.
    private int PasoActual => (EsPasoAutoridad, solicitud?.Estado) switch
    {
        (true, "APROBADO") => 3,
        (true, _) => 2,
        (false, "APROBADO") => 5,
        _ => 3
    };

    protected override async Task OnParametersSetAsync()
    {
        solicitud = null;
        organizador = null;
        conflictos = new();
        errorCarga = "";
        cargando = true;
        try
        {
            var dto = await AprobacionService.Obtener(Id);
            if (dto is null || dto.IdAprobacion <= 0) return;

            solicitud = SolicitudMapeo.Desde(dto);
            evento = new EventoVM
            {
                IdEvento = solicitud.IdEvento,
                Nombre = solicitud.NombreEvento,
                TipoEvento = solicitud.TipoEvento,
                Espacio = solicitud.Espacio,
                Facultad = string.IsNullOrWhiteSpace(solicitud.Oficina) ? "General" : solicitud.Oficina,
                Fecha = solicitud.Fecha,
                HoraInicio = solicitud.HoraInicio,
                HoraFin = solicitud.HoraFin,
                Capacidad = solicitud.AforoEsperado,
                Descripcion = solicitud.Descripcion
            };

            // Conflictos reales: las demás reservas (aprobadas o en espera) que se cruzan con este horario.
            if (solicitud.IdEspacio > 0)
            {
                var rev = await SolicitudService.RevisarConflictos(solicitud.IdEspacio, solicitud.Fecha,
                    solicitud.HoraInicio, solicitud.HoraFin, solicitud.IdEvento);
                conflictos = rev.Conflictos;
                if (TieneConflictoAprobado)
                {
                    rechazar = true;
                }
            }

            // Ficha de reputación: si el historial no responde se usa el puntaje que ya trae la solicitud.
            organizador = solicitud.FichaOrganizador;
            try
            {
                var hist = await OrganizadorService.ObtenerHistorial(dto.Organizador);
                if (hist is not null && hist.IdOrganizador > 0)
                {
                    organizador = new OrganizadorVM
                    {
                        IdOrganizador = hist.IdOrganizador,
                        Nombre = hist.Nombre,
                        Cargo = hist.Cargo,
                        Categoria = string.IsNullOrEmpty(hist.Categoria) ? dto.Categoria : hist.Categoria,
                        Rating = hist.Rating,
                        ActasEvaluadas = hist.ActasEvaluadas,
                        IncidentesRegistrados = hist.IncidentesConDanios,
                        TieneOportunidad = hist.TieneOportunidad,
                        EventosOrganizados = hist.EventosOrganizados,
                        EventosTerminados = hist.EventosTerminados,
                        Descripcion = hist.Descripcion
                    };
                }
            }
            catch (ServicioException)
            {
                // se queda con la ficha mínima
            }

        }
        catch (ServicioException ex) when (!ex.EsNoEncontrado)
        {
            errorCarga = ex.Message;
            solicitud = null;
        }
        catch (ServicioException)
        {
            solicitud = null;   // no existe: la pantalla muestra "no encontramos esta solicitud"
        }
        finally
        {
            cargando = false;
        }
    }

    // Conflictos que ya tienen aprobacion (RF-01 / RF-08: no se permite aprobar mas de uno).
    private bool TieneConflictoAprobado => conflictos.Any(c => c.Estado is "APROBADO" or "REPROGRAMADO" or "CONFIRMADA");

    // Conflictos que siguen en trámite: si se aprueba esta solicitud, quedarán rechazados (RF-08).
    private IEnumerable<ConflictoHorarioVM> ConflictosEnEspera => conflictos.Where(c => c.Estado == "PENDIENTE");

    // Horas que faltan para el inicio del evento (RF-09, regla de las 48 h).
    private int HorasRestantes =>
        evento is null ? 0 : (int)Math.Max(0, Math.Round((evento.Fecha.ToDateTime(evento.HoraInicio) - DateTime.Now).TotalHours));

    // Validación del formulario: al rechazar, el motivo es obligatorio.
    private void Confirmar()
    {
        if (!rechazar && TieneConflictoAprobado)
        {
            errorServidor = "No es posible aprobar esta solicitud porque ya existe otra reserva aprobada para el mismo espacio y horario.";
            return;
        }
        mostrarError = rechazar && string.IsNullOrWhiteSpace(motivo);
        if (!mostrarError) mostrarModal = true;
    }

    // Registra la decisión en el backend y bitácora.
    // Si el administrador aprueba, se va directamente a crear el Acta de Entrega del espacio (C3).
    private async Task RegistrarDecision()
    {
        if (solicitud is null || solicitud.Estado != "PENDIENTE" || guardando) return;

        var aprobar = !rechazar;
        var decisionStr = aprobar ? "APROBADO" : "RECHAZADO";

        // 1. Invocar REST backend (puede tardar unos segundos: se muestra "Registrando decision...")
        guardando = true;
        errorServidor = "";
        StateHasChanged();
        try
        {
            await AprobacionService.RegistrarDecision(solicitud.IdAprobacion, new DecisionDTO
            {
                Decision = decisionStr,
                Motivo = rechazar ? motivo.Trim() : null,
                Observacion = !rechazar ? observacion.Trim() : null,
                // IdResponsable no se envia: el servidor toma al responsable de la sesion (antes se mandaba el codigo PUCP).
                Responsable = $"{Sesion.Nombre} ({Sesion.Rol})"
            });
        }
        catch (ServicioException ex)
        {
            // Si el servidor no registró la decisión (ya evaluada, sin permiso, caída...) NO se simula en local
            // ni se audita: antes se guardaba igual y la pantalla mostraba una decisión que no existía.
            errorServidor = ex.Message;
            mostrarModal = false;
            guardando = false;
            return;
        }

        // 2. La auditoría y los avisos los registra el servidor al guardar la decisión (una sola vez, con la cuenta de la sesión).

        // El acta de entrada ya la dejó lista el sistema como borrador: el administrador la completa desde Actas.
        Nav.NavigateTo(Bandeja);
    }
}

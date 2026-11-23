using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.DTOs;
using EventiaWeb.Services;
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

    private List<ConflictoHorarioVM> conflictos = new();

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

    private bool EsDeMiPaso => Sesion.Es("Autoridad") ? EsPasoAutoridad : !EsPasoAutoridad;

    private string Bandeja => Sesion.Es("Autoridad") ? Rutas.AprobacionesAutoridad : Rutas.AprobacionesAdministrador;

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
            }

        }
        catch (ServicioException ex) when (!ex.EsNoEncontrado)
        {
            errorCarga = ex.Message;
            solicitud = null;
        }
        catch (ServicioException)
        {
            solicitud = null;
        }
        finally
        {
            cargando = false;
        }
    }

    private bool TieneConflictoAprobado => conflictos.Any(c => c.Estado is "APROBADO" or "REPROGRAMADO" or "CONFIRMADA");

    private IEnumerable<ConflictoHorarioVM> ConflictosEnEspera => conflictos.Where(c => c.Estado == "PENDIENTE");

    private int HorasRestantes =>
        evento is null ? 0 : (int)Math.Max(0, Math.Round((evento.Fecha.ToDateTime(evento.HoraInicio) - DateTime.Now).TotalHours));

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

    private async Task RegistrarDecision()
    {
        if (solicitud is null || solicitud.Estado != "PENDIENTE" || guardando) return;

        var aprobar = !rechazar;
        var decisionStr = aprobar ? "APROBADO" : "RECHAZADO";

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
                Responsable = $"{Sesion.Nombre} ({Sesion.Rol})"
            });
        }
        catch (ServicioException ex)
        {
            errorServidor = ex.Message;
            mostrarModal = false;
            guardando = false;
            return;
        }

        Nav.NavigateTo(Bandeja);
    }
}

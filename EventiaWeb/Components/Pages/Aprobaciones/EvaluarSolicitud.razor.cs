using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Models.Rest;
using EventiaWeb.Services;
using EventiaWeb.Services.Rest;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Aprobaciones;

public partial class EvaluarSolicitud
{
    [Parameter] public int Id { get; set; }

    [Inject] private NavigationManager Nav { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;
    [Inject] private BitacoraAuditoria Bitacora { get; set; } = default!;
    [Inject] private IAprobacionService AprobacionService { get; set; } = default!;
    [Inject] private IOrganizadorService OrganizadorService { get; set; } = default!;

    private SolicitudVM? solicitud;
    private EventoVM evento = default!;

    // RF-08: reputación del organizador que pide el espacio.
    private OrganizadorVM? organizador;
    private bool rechazar;
    private string motivo = "";
    private string observacion = "";
    private bool mostrarError;
    private bool mostrarModal;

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
        try
        {
            var dto = await AprobacionService.Obtener(Id);
            if (dto is not null && dto.IdAprobacion > 0)
            {
                solicitud = new SolicitudVM
                {
                    IdAprobacion = dto.IdAprobacion,
                    IdEvento = dto.IdEvento,
                    TipoAprobacion = dto.TipoAprobacion,
                    Estado = dto.Estado,
                    Organizador = dto.Organizador,
                    Categoria = dto.Categoria,
                    NivelPrioridad = dto.NivelPrioridad,
                    FechaEmision = DateTime.TryParse(dto.FechaEmision, out var fe) ? fe : DateTime.Now,
                    FechaRespuesta = DateTime.TryParse(dto.FechaRespuesta, out var fr) ? fr : null,
                    Responsable = dto.Responsable,
                    MotivoRechazo = dto.MotivoRechazo,
                    Observacion = dto.Observacion,
                    TieneConflicto = dto.TieneConflicto
                };

                evento = DatosDemo.BuscarEvento(dto.IdEvento) ?? new EventoVM
                {
                    IdEvento = dto.IdEvento,
                    Nombre = dto.NombreEvento,
                    TipoEvento = dto.TipoEvento,
                    Espacio = dto.Espacio,
                    Facultad = dto.Oficina ?? "General",
                    Fecha = DateOnly.TryParse(dto.Fecha, out var fEv) ? fEv : DateOnly.FromDateTime(DateTime.Today),
                    HoraInicio = TimeOnly.TryParse(dto.HoraInicio, out var hi) ? hi : new TimeOnly(9, 0),
                    HoraFin = TimeOnly.TryParse(dto.HoraFin, out var hf) ? hf : new TimeOnly(11, 0),
                    Capacidad = dto.AforoEsperado,
                    Descripcion = dto.DescripcionEvento ?? ""
                };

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
                        Descripcion = hist.Descripcion
                    };
                }
                else
                {
                    organizador = DatosDemo.BuscarOrganizador(solicitud.Organizador);
                }
                return;
            }
        }
        catch (Exception ex)
        {
            Console.WriteLine($"[EvaluarSolicitud] Error cargando via API: {ex.Message}");
        }

        // Fallback DatosDemo
        solicitud = DatosDemo.BuscarSolicitud(Id);
        if (solicitud is not null)
        {
            evento = DatosDemo.ObtenerEvento(solicitud.IdEvento);
            organizador = DatosDemo.BuscarOrganizador(solicitud.Organizador);
        }
    }

    // Horas que faltan para el inicio del evento (RF-09, regla de las 48 h).
    private int HorasRestantes =>
        evento is null ? 0 : (int)Math.Max(0, Math.Round(DatosDemo.HorasParaInicio(evento)));

    // Validación del formulario: al rechazar, el motivo es obligatorio.
    private void Confirmar()
    {
        mostrarError = rechazar && string.IsNullOrWhiteSpace(motivo);
        if (!mostrarError) mostrarModal = true;
    }

    // Registra la decisión en el backend y bitácora.
    // Si el administrador aprueba, se va directamente a crear el Acta de Entrega del espacio (C3).
    private async Task RegistrarDecision()
    {
        if (solicitud is null || solicitud.Estado != "PENDIENTE") return;

        var aprobar = !rechazar;
        var decisionStr = aprobar ? "APROBADO" : "RECHAZADO";
        var accion = (EsPasoAutoridad, rechazar) switch
        {
            (true, false) => "VISTO_BUENO_APROBADO",
            (true, true) => "VISTO_BUENO_RECHAZADO",
            (false, false) => "ESPACIO_APROBADO",
            (false, true) => "ESPACIO_RECHAZADO"
        };

        // 1. Invocar REST backend
        try
        {
            await AprobacionService.RegistrarDecision(solicitud.IdAprobacion, new DecisionDTO
            {
                Decision = decisionStr,
                Motivo = rechazar ? motivo.Trim() : null,
                Observacion = !rechazar ? observacion.Trim() : null,
                IdResponsable = int.TryParse(Sesion.Codigo, out var idResp) ? idResp : (int?)null,
                Responsable = $"{Sesion.Nombre} ({Sesion.Rol})"
            });
        }
        catch (Exception ex)
        {
            Console.WriteLine($"[EvaluarSolicitud] Error registrando decision en backend: {ex.Message}");
        }

        // 2. Mantener consistencia local
        DatosDemo.RegistrarDecision(solicitud, aprobar, motivo, observacion, $"{Sesion.Nombre} ({Sesion.Rol})");

        // 3. Registrar auditoría (C7: llama internamente al POST /api/v1/auditoria)
        Bitacora.Registrar(Sesion.NombreCorto, Sesion.Rol, accion, solicitud.IdEvento,
                           "PENDIENTE", decisionStr,
                           rechazar ? motivo.Trim() : observacion.Trim());

        // 4. Contrato C3: Si el administrador aprueba, ir directamente a crear el Acta de Entrega
        if (aprobar && !EsPasoAutoridad)
        {
            Nav.NavigateTo(Rutas.ActaRecepcionRegistrar(solicitud.IdEvento));
            return;
        }

        Nav.NavigateTo(Bandeja);
    }
}

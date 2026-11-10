using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Aprobaciones;

public partial class EvaluarSolicitud
{
    [Parameter] public int Id { get; set; }

    [Inject] private NavigationManager Nav { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;
    [Inject] private BitacoraAuditoria Bitacora { get; set; } = default!;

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

    protected override void OnParametersSet()
    {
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

    // Registra la decisión de verdad (antes solo escribía en la bitácora y la
    // solicitud seguía PENDIENTE). Si el administrador aprueba, se va
    // directamente a crear el Acta de Entrega del espacio.
    private void RegistrarDecision()
    {
        if (solicitud is null || solicitud.Estado != "PENDIENTE") return;

        var aprobar = !rechazar;
        var accion = (EsPasoAutoridad, rechazar) switch
        {
            (true, false) => "VISTO_BUENO_APROBADO",
            (true, true) => "VISTO_BUENO_RECHAZADO",
            (false, false) => "ESPACIO_APROBADO",
            (false, true) => "ESPACIO_RECHAZADO"
        };

        DatosDemo.RegistrarDecision(solicitud, aprobar, motivo, observacion, $"{Sesion.Nombre} ({Sesion.Rol})");

        Bitacora.Registrar(Sesion.NombreCorto, Sesion.Rol, accion, solicitud.IdEvento,
                           "PENDIENTE", aprobar ? "APROBADO" : "RECHAZADO",
                           rechazar ? motivo.Trim() : observacion.Trim());

        if (aprobar && !EsPasoAutoridad)
        {
            Nav.NavigateTo(Rutas.ActaRecepcionRegistrar(solicitud.IdEvento));
            return;
        }

        Nav.NavigateTo(Bandeja);
    }
}

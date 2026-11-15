using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Solicitudes;

// "Mis eventos" (RF-05/RF-09) — Lab 11: GET /solicitudes/mias?organizador=
// El tacho retira una solicitud PENDIENTE o cancela un evento APROBADO /
// REPROGRAMADO con PATCH /eventos/{id}/cancelar; si el backend rechaza la
// operación, su mensaje se muestra tal cual.
public partial class ListarSolicitudes
{
    [Inject] private SesionUsuario Sesion { get; set; } = default!;
    [Inject] private BitacoraAuditoria Bitacora { get; set; } = default!;
    [Inject] private ISolicitudService Solicitudes { get; set; } = default!;
    [Inject] private IEventoGestionService Eventos { get; set; } = default!;

    private string texto = "";
    private string estado = "";
    private bool cargando = true;
    private string errorCarga = "";
    private string aviso = "";

    private bool mostrarModal;
    private SolicitudResumenVM? seleccionado;
    private string motivo = "";
    private string errorCancelar = "";

    private List<SolicitudResumenVM> todos = new();
    private List<SolicitudResumenVM> lista = new();

    private bool EsRetiro => seleccionado?.Estado == "PENDIENTE";

    // Orden multicriterio sobre el resultado filtrado (ver Services/Ordenador.cs).
    private readonly Ordenador<SolicitudResumenVM> orden = new(new()
    {
        ["codigo"] = e => e.IdEvento,
        ["evento"] = e => e.Nombre,
        ["fecha"] = e => e.Fecha.ToDateTime(e.HoraInicio),
        ["espacio"] = e => e.Espacio,
        ["estado"] = e => Ordenador<SolicitudResumenVM>.PesoEstado(e.Estado)
    });

    private readonly Dictionary<string, string> etiquetasOrden = new()
    {
        ["codigo"] = "Código",
        ["evento"] = "Evento",
        ["fecha"] = "Fecha",
        ["espacio"] = "Espacio",
        ["estado"] = "Estado"
    };

    protected override Task OnInitializedAsync() => Cargar();

    private async Task Cargar()
    {
        cargando = true;
        errorCarga = "";
        try
        {
            todos = await Solicitudes.ListarMias(Sesion.Identificador);
            Buscar();
        }
        catch (ServicioException ex)
        {
            errorCarga = ex.Message;
        }
        finally
        {
            cargando = false;
        }
    }

    private void Buscar()
    {
        lista = todos
            .Where(e => texto == "" || e.Nombre.Contains(texto, StringComparison.OrdinalIgnoreCase))
            .Where(e => estado == "" || e.Estado == estado)
            .ToList();
    }

    private void Limpiar()
    {
        texto = estado = "";
        Buscar();
    }

    private static bool PuedeCancelar(SolicitudResumenVM ev) => ev.Estado is "PENDIENTE" or "APROBADO" or "REPROGRAMADO";

    private void AbrirCancelar(SolicitudResumenVM ev)
    {
        seleccionado = ev;
        motivo = "";
        errorCancelar = "";
        mostrarModal = true;
    }

    private async Task ConfirmarCancelacion()
    {
        if (seleccionado is null) return;
        var ev = seleccionado;
        var retiro = EsRetiro;
        errorCancelar = "";

        try
        {
            var resultado = await Eventos.Cancelar(ev.IdEvento, Sesion.Identificador, false, motivo);
            Bitacora.Registrar(Sesion.NombreCorto, Sesion.Rol, retiro ? "SOLICITUD_RETIRADA" : "EVENTO_CANCELADO",
                               ev.IdEvento, ev.Estado, resultado.Estado, motivo.Trim());
            aviso = retiro
                ? $"Se retiró la solicitud «{ev.Nombre}»."
                : $"Se canceló «{ev.Nombre}»" + (ev.Inscritos > 0 ? $" y se avisó a los {ev.Inscritos} inscritos." : ".");
            seleccionado = null;
            await Cargar();
        }
        catch (ServicioException ex)
        {
            // El modal ya se cerró: se reabre con el mensaje del backend.
            errorCancelar = ex.Message;
            mostrarModal = true;
        }
    }
}

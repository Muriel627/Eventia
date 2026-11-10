using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Solicitudes;

public partial class ListarSolicitudes
{
    [Inject] private SesionUsuario Sesion { get; set; } = default!;

    private string texto = "";
    private string estado = "";
    private bool mostrarModal;
    private EventoVM? seleccionado;
    private List<EventoVM> lista = new();

    // Orden multicriterio sobre el resultado filtrado (ver Services/Ordenador.cs).
    private readonly Ordenador<EventoVM> orden = new(new()
    {
        ["codigo"] = e => e.IdEvento,
        ["evento"] = e => e.Nombre,
        ["fecha"] = e => e.Fecha.ToDateTime(e.HoraInicio),
        ["espacio"] = e => e.Espacio,
        ["estado"] = e => Ordenador<EventoVM>.PesoEstado(e.Estado)
    });

    private readonly Dictionary<string, string> etiquetasOrden = new()
    {
        ["codigo"] = "Código",
        ["evento"] = "Evento",
        ["fecha"] = "Fecha",
        ["espacio"] = "Espacio",
        ["estado"] = "Estado"
    };
    // Solo los eventos de la organización del usuario conectado.
    private IEnumerable<EventoVM> EventosDeMiOrganizacion =>
        DatosDemo.Eventos.Where(e => e.Organizador == Sesion.Organizacion);

    protected override void OnInitialized() => lista = EventosDeMiOrganizacion.ToList();

    private void Buscar()
    {
        lista = EventosDeMiOrganizacion
            .Where(e => texto == "" || e.Nombre.Contains(texto, StringComparison.OrdinalIgnoreCase))
            .Where(e => estado == "" || e.Estado == estado)
            .ToList();
    }

    private void Limpiar()
    {
        texto = estado = "";
        lista = EventosDeMiOrganizacion.ToList();
    }

    private static bool PuedeCancelar(EventoVM ev) => ev.Estado is "PENDIENTE" or "APROBADO" or "REPROGRAMADO";

    private void AbrirCancelar(EventoVM ev)
    {
        seleccionado = ev;
        mostrarModal = true;
    }

    // Posición en la lista de espera, si la solicitud está esperando un espacio ocupado.
    private static int? PosicionEspera(string idEvento) => DatosDemo.Solicitudes
        .FirstOrDefault(s => s.IdEvento == idEvento && s.Estado == "PENDIENTE" && s.PosicionListaEspera.HasValue)?.PosicionListaEspera;
}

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

    // Solo los eventos de la organización del usuario conectado (o Círculo de IA si entra directamente a la URL).
    private IEnumerable<EventoVM> EventosDeMiOrganizacion
    {
        get
        {
            var org = !string.IsNullOrEmpty(Sesion.Organizacion) ? Sesion.Organizacion : DatosDemo.Persona("Organizador").Organizacion;
            return DatosDemo.Eventos.Where(e => e.Organizador == org || e.Organizador.Contains("IA PUCP"));
        }
    }

    protected override void OnInitialized()
    {
        if (string.IsNullOrEmpty(Sesion.Organizacion))
        {
            Sesion.IniciarComo("Organizador");
        }
        lista = EventosDeMiOrganizacion.ToList();
    }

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

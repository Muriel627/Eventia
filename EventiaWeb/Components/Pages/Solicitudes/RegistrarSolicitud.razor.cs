using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Solicitudes;

public partial class RegistrarSolicitud
{
    [Parameter] public string? Id { get; set; }

    // Datos que llegan desde "Buscar espacios"
    [SupplyParameterFromQuery(Name = "espacio")] public int? EspacioId { get; set; }
    [SupplyParameterFromQuery(Name = "fecha")] public string? FechaQ { get; set; }
    [SupplyParameterFromQuery(Name = "inicio")] public string? InicioQ { get; set; }
    [SupplyParameterFromQuery(Name = "fin")] public string? FinQ { get; set; }
    [SupplyParameterFromQuery(Name = "espera")] public bool Espera { get; set; }

    [Inject] private NavigationManager Nav { get; set; } = default!;
    [Inject] private SesionUsuario Sesion { get; set; } = default!;

    private readonly string[] nombresPasos = { "Espacio y horario", "Datos del evento", "Confirmación" };
    private int paso = 1;
    private SolicitudFormulario formulario = new();
    private bool noExiste;
    private bool mostrarModal;

    private bool EsEdicion => !string.IsNullOrEmpty(Id);
    private EspacioVM? EspacioElegido => DatosDemo.BuscarEspacio(formulario.IdEspacio);
    private string Volver => Sesion.Es("Administrador") ? Rutas.Panel : Rutas.SolicitudesListar;

    protected override void OnParametersSet()
    {
        formulario = new SolicitudFormulario();
        paso = 1;

        if (EsEdicion)
        {
            // Solo se editan solicitudes pendientes de la propia organización.
            var evento = DatosDemo.BuscarEvento(Id);
            noExiste = evento is null || evento.Estado != "PENDIENTE" || evento.Organizador != Sesion.Organizacion;
            if (noExiste || evento is null) return;

            formulario.Titulo = evento.Nombre;
            formulario.Descripcion = evento.Descripcion;
            formulario.TipoEvento = evento.TipoEvento;
            formulario.Modalidad = evento.TipoModalidad;
            formulario.Facultad = evento.Facultad;
            formulario.Requisitos = string.Join(", ", evento.Requisitos);
            formulario.Url = evento.Url;
            formulario.IdEspacio = DatosDemo.Espacios.FirstOrDefault(e => e.Nombre == evento.Espacio)?.IdEspacio ?? 0;
            formulario.Fecha = evento.Fecha;
            formulario.HoraInicio = evento.HoraInicio;
            formulario.HoraFin = evento.HoraFin;
            formulario.Capacidad = evento.Capacidad;
            return;
        }

        // Nueva solicitud: se completan los datos elegidos en "Buscar espacios".
        formulario.IdEspacio = EspacioId ?? 0;
        if (DateOnly.TryParseExact(FechaQ, "yyyy-MM-dd", out var fecha)) formulario.Fecha = fecha;
        if (TimeOnly.TryParseExact(InicioQ, "HH:mm", out var inicio)) formulario.HoraInicio = inicio;
        if (TimeOnly.TryParseExact(FinQ, "HH:mm", out var fin)) formulario.HoraFin = fin;
        if (EspacioElegido is { } espacio) formulario.Capacidad = Math.Min(formulario.Capacidad, espacio.CapacidadMaxima);
    }

    // Solo visual (Lab 9): no se registra nada, solo se muestra la confirmación.
    private void Registrar() => mostrarModal = true;

    private void IrComprobante() => Nav.NavigateTo(Rutas.SolicitudComprobante(Id ?? "EV-005"));
}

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
        if (string.IsNullOrEmpty(Sesion.Organizacion))
        {
            Sesion.IniciarComo("Organizador");
        }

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

    private string nuevoRequisitoTexto = "";
    private readonly List<string> sugerenciasRapidas = new()
    {
        "Proyector HDMI y pantalla",
        "2 Micrófonos inalámbricos",
        "Conexión a internet LAN cableada",
        "Permiso de acceso para ponentes externos",
        "Puntero láser",
        "Pizarra acrílica y plumones"
    };

    private void AgregarRequisito()
    {
        if (!string.IsNullOrWhiteSpace(nuevoRequisitoTexto))
        {
            var texto = nuevoRequisitoTexto.Trim();
            if (!formulario.ListaRequisitos.Contains(texto, StringComparer.OrdinalIgnoreCase))
            {
                formulario.ListaRequisitos.Add(texto);
                formulario.Requisitos = string.Join(", ", formulario.ListaRequisitos);
            }
            nuevoRequisitoTexto = "";
        }
    }

    private void HandleKeyDownRequisito(Microsoft.AspNetCore.Components.Web.KeyboardEventArgs e)
    {
        if (e.Key == "Enter") AgregarRequisito();
    }

    private void AgregarSugerencia(string sug)
    {
        if (!formulario.ListaRequisitos.Contains(sug, StringComparer.OrdinalIgnoreCase))
        {
            formulario.ListaRequisitos.Add(sug);
            formulario.Requisitos = string.Join(", ", formulario.ListaRequisitos);
        }
    }

    private void EliminarRequisito(string item)
    {
        formulario.ListaRequisitos.Remove(item);
        formulario.Requisitos = string.Join(", ", formulario.ListaRequisitos);
    }

    // Registra la solicitud de reserva en la lista estática de demostración
    private void Registrar()
    {
        if (!EsEdicion)
        {
            var nuevoId = $"EV-{DatosDemo.Eventos.Count + 1:D3}";
            var nuevoEvento = new EventoVM
            {
                IdEvento = nuevoId,
                Nombre = formulario.Titulo,
                Descripcion = formulario.Descripcion,
                TipoEvento = formulario.TipoEvento,
                TipoModalidad = formulario.Modalidad,
                Estado = "PENDIENTE",
                Facultad = formulario.Facultad,
                Espacio = EspacioElegido?.Nombre ?? "Por asignar",
                Ubicacion = EspacioElegido?.Ubicacion ?? "Campus PUCP",
                Organizador = Sesion.Organizacion,
                Fecha = formulario.Fecha,
                HoraInicio = formulario.HoraInicio,
                HoraFin = formulario.HoraFin,
                Capacidad = formulario.Capacidad,
                CantidadInscritos = 0,
                Requisitos = new List<string>(formulario.ListaRequisitos.Count > 0
                    ? formulario.ListaRequisitos
                    : (!string.IsNullOrWhiteSpace(formulario.Requisitos) ? new[] { formulario.Requisitos } : Array.Empty<string>())),
                Url = formulario.Url
            };
            DatosDemo.Eventos.Insert(0, nuevoEvento);
        }
        mostrarModal = true;
    }

    private void IrMisEventos() => Nav.NavigateTo(Rutas.SolicitudesListar);

    private void IrComprobante() => Nav.NavigateTo(Rutas.SolicitudComprobante(Id ?? "EV-005"));
}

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
    [Inject] private BitacoraAuditoria Bitacora { get; set; } = default!;

    private readonly string[] nombresPasos = { "Espacio y horario", "Datos del evento", "Confirmación" };
    private int paso = 1;
    private SolicitudFormulario formulario = new();
    private bool noExiste;
    private bool mostrarModal;
    private string avisoPaso = "";

    private bool EsEdicion => !string.IsNullOrEmpty(Id);
    private EspacioVM? EspacioElegido => DatosDemo.BuscarEspacio(formulario.IdEspacio);
    private string Volver => Sesion.Es("Administrador") ? Rutas.Panel : Rutas.SolicitudesListar;

    // =================================================================
    // RF-04: CONFLICTOS DE OCUPACIÓN DEL ESPACIO
    // El flujo ordenado es: (1) se detecta el cruce, (2) se muestra con
    // quién y a qué hora, (3) el organizador elige qué hacer y
    // (4) recién entonces puede avanzar al paso siguiente.
    // =================================================================

    private List<EventoVM> Conflictos =>
        formulario.IdEspacio <= 0
            ? new List<EventoVM>()
            : DatosDemo.EventosEnConflicto(formulario.IdEspacio, formulario.Fecha,
                                           formulario.HoraInicio, formulario.HoraFin, Id);

    private bool HayConflicto => Conflictos.Count > 0;

    // Bloqueo absoluto: con mantenimiento no se reserva de ninguna forma.
    private bool BloqueadoPorMantenimiento =>
        formulario.IdEspacio > 0 && DatosDemo.EnMantenimiento(formulario.IdEspacio, formulario.Fecha);

    private TimeOnly? HorarioSugerido =>
        !HayConflicto ? null
        : DatosDemo.SugerirHorarioLibre(formulario.IdEspacio, formulario.Fecha,
                                        formulario.HoraInicio, formulario.HoraFin, Id);

    // Cuántas horas faltan: define si el conflicto puede resolverse por prioridad.
    private double HorasParaElEvento =>
        (formulario.Fecha.ToDateTime(formulario.HoraInicio) - DateTime.Now).TotalHours;

    private bool ConflictoResolublePorPrioridad => HorasParaElEvento >= 48;

    private int CapacidadDelEspacio => EspacioElegido?.CapacidadMaxima ?? 0;

    private bool AforoExcedido =>
        EspacioElegido is not null && formulario.AforoEsperado > EspacioElegido.CapacidadMaxima;

    protected override void OnParametersSet()
    {
        formulario = new SolicitudFormulario();
        paso = 1;
        avisoPaso = "";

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
            formulario.AforoEsperado = evento.Capacidad;
            return;
        }

        // Nueva solicitud: se completan los datos elegidos en "Buscar espacios".
        formulario.IdEspacio = EspacioId ?? 0;
        if (DateOnly.TryParseExact(FechaQ, "yyyy-MM-dd", out var fecha)) formulario.Fecha = fecha;
        if (TimeOnly.TryParseExact(InicioQ, "HH:mm", out var inicio)) formulario.HoraInicio = inicio;
        if (TimeOnly.TryParseExact(FinQ, "HH:mm", out var fin)) formulario.HoraFin = fin;

        // El aforo esperado arranca ajustado a lo que realmente cabe en el espacio.
        if (EspacioElegido is { } espacio)
            formulario.AforoEsperado = Math.Min(formulario.AforoEsperado, espacio.CapacidadMaxima);

        // Si se llegó desde "unirme a la lista de espera", la decisión ya está tomada.
        if (Espera) formulario.AccionConflicto = "ESPERA";
    }

    // Al cambiar de espacio se reajusta el aforo para que nunca quede
    // por encima de la capacidad máxima (se acabó la redundancia de datos).
    private void AlCambiarEspacio()
    {
        if (EspacioElegido is { } espacio && formulario.AforoEsperado > espacio.CapacidadMaxima)
        {
            formulario.AforoEsperado = espacio.CapacidadMaxima;
            avisoPaso = $"Ajustamos el aforo esperado a {espacio.CapacidadMaxima}, " +
                        $"que es la capacidad máxima de {espacio.Nombre}.";
        }
        else
        {
            avisoPaso = "";
        }

        // Si ya no hay cruce, se descarta la decisión anterior sobre el conflicto.
        if (!HayConflicto) formulario.AccionConflicto = "";
    }

    private void UsarHorarioSugerido()
    {
        if (HorarioSugerido is not TimeOnly sugerido) return;

        var duracion = formulario.HoraFin - formulario.HoraInicio;
        formulario.HoraInicio = sugerido;
        formulario.HoraFin = sugerido.Add(duracion);
        formulario.AccionConflicto = "";
        avisoPaso = $"Movimos el horario a las {sugerido:HH\\:mm}: ese bloque está libre.";
    }

    private void ElegirAccionConflicto(string accion)
    {
        formulario.AccionConflicto = accion;
        avisoPaso = "";
    }

    // Validación por paso: no se avanza con datos inconsistentes.
    private void Avanzar()
    {
        avisoPaso = "";

        if (paso == 1)
        {
            if (formulario.IdEspacio <= 0)
            {
                avisoPaso = "Selecciona un espacio antes de continuar.";
                return;
            }
            if (formulario.HoraFin <= formulario.HoraInicio)
            {
                avisoPaso = "La hora de fin debe ser posterior a la hora de inicio.";
                return;
            }
            if (BloqueadoPorMantenimiento)
            {
                avisoPaso = "El espacio está bloqueado por mantenimiento en esa fecha. Elige otra fecha u otro espacio.";
                return;
            }
            if (AforoExcedido)
            {
                avisoPaso = $"El aforo esperado supera la capacidad del espacio ({CapacidadDelEspacio} personas).";
                return;
            }
            if (HayConflicto && formulario.AccionConflicto == "")
            {
                avisoPaso = "Ese horario ya está ocupado. Indica cómo quieres continuar antes de avanzar.";
                return;
            }
        }

        paso++;
    }

    private void Retroceder()
    {
        avisoPaso = "";
        if (paso > 1) paso--;
    }

    // Solo visual (Lab 9): deja constancia en la bitácora y muestra la confirmación.
    private void Registrar()
    {
        var detalle = HayConflicto
            ? $"Solicitud en conflicto ({formulario.AccionConflicto}) para {EspacioElegido?.Nombre}"
            : $"Solicitud de reserva para {EspacioElegido?.Nombre}";

        Bitacora.Registrar(Sesion.NombreCorto, Sesion.Rol, "SOLICITUD_REGISTRADA",
                           Id ?? "(nuevo)", "", "PENDIENTE", detalle);
        mostrarModal = true;
    }

    private void IrComprobante() => Nav.NavigateTo(Rutas.SolicitudComprobante(Id ?? "EV-005"));
}

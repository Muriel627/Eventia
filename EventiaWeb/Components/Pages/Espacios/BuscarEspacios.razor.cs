using EventiaWeb.Data;
using EventiaWeb.Models;

namespace EventiaWeb.Components.Pages.Espacios;

public partial class BuscarEspacios
{
    private record Criterio(DateOnly Fecha, TimeOnly Inicio, TimeOnly Fin, int Capacidad, string Tipo);
    private record Resultado(EspacioVM Espacio, string Texto, string Clase, EventoVM? Cruce);

    // Valores del formulario
    private DateOnly fecha;
    private TimeOnly horaInicio;
    private int horas;
    private int capacidad;
    private string tipo = "";

    // Criterio aplicado al presionar "Buscar"
    private Criterio criterio = default!;
    private List<Resultado> resultados = new();

    protected override void OnInitialized() => Limpiar();

    private void Limpiar()
    {
        fecha = new DateOnly(2026, 11, 20);
        horaInicio = new TimeOnly(15, 0);
        horas = 2;
        capacidad = 30;
        tipo = "";
        Buscar();
    }

    // Busca sobre los datos de ejemplo para que el flujo se entienda.
    // En la integración, estos criterios se enviarán al servicio web de Java.
    private void Buscar()
    {
        criterio = new Criterio(fecha, horaInicio, horaInicio.AddHours(horas), capacidad, tipo);

        resultados = DatosDemo.Espacios
            .Where(e => e.CapacidadMaxima >= criterio.Capacidad)
            .Where(e => criterio.Tipo == "" || e.TipoEspacio == criterio.Tipo)
            .Select(e =>
            {
                if (e.Estado != "DISPONIBLE")
                    return new Resultado(e, "En mantenimiento", "estado-neutro", null);

                // Un espacio no puede tener dos reservas que se crucen en el mismo horario.
                var cruce = DatosDemo.Eventos.FirstOrDefault(ev =>
                    ev.Espacio == e.Nombre && ev.Fecha == criterio.Fecha &&
                    ev.Estado is not ("RECHAZADO" or "CANCELADO") &&
                    ev.HoraInicio < criterio.Fin && criterio.Inicio < ev.HoraFin);

                return cruce is null
                    ? new Resultado(e, "Disponible", "estado-ok", null)
                    : new Resultado(e, "Ocupado", "estado-pendiente", cruce);
            })
            .OrderBy(r => r.Texto == "Disponible" ? 0 : r.Cruce is not null ? 1 : 2)
            .ToList();
    }

    // Lleva los datos elegidos al formulario de solicitud.
    private string UrlSolicitud(EspacioVM e, bool espera) =>
        $"{Rutas.SolicitudRegistrar}?espacio={e.IdEspacio}&fecha={criterio.Fecha:yyyy-MM-dd}" +
        $"&inicio={criterio.Inicio:HH\\:mm}&fin={criterio.Fin:HH\\:mm}" + (espera ? "&espera=true" : "");
}

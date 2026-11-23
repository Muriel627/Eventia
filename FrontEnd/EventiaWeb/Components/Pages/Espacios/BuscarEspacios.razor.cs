using EventiaWeb.Data;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Espacios;

public partial class BuscarEspacios
{
    private record Criterio(DateOnly Fecha, TimeOnly Inicio, TimeOnly Fin, int Capacidad, string Tipo);
    private record Resultado(EspacioDTO Espacio, string Texto, string Clase, BloqueoMantenimientoDTO? Bloqueo);

    [Inject] private IEspacioService EspacioService { get; set; } = default!;

    private DateOnly fecha;
    private TimeOnly horaInicio;
    private int horas;
    private int capacidad;
    private string tipo = "";

    private Criterio criterio = default!;
    private List<Resultado> resultados = new();
    private string error = "";
    private bool cargando;

    protected override async Task OnInitializedAsync() => await Limpiar();

    private void AlElegirFecha(DateOnly f) => fecha = f;
    private void AlElegirInicio(TimeOnly t) => horaInicio = t;

    private bool InicioPasado(TimeOnly t) =>
        fecha == DateOnly.FromDateTime(DateTime.Today) && t <= TimeOnly.FromDateTime(DateTime.Now);

    private async Task Limpiar()
    {
        fecha = DateOnly.FromDateTime(DateTime.Today.AddDays(1));
        horaInicio = new TimeOnly(15, 0);
        horas = 2;
        capacidad = 30;
        tipo = "";
        await Buscar();
    }

    private async Task Buscar()
    {
        error = "";
        var inicio = horaInicio;
        var fin = horaInicio.AddHours(horas);
        criterio = new Criterio(fecha, inicio, fin, capacidad, tipo);

        if (capacidad < 1) { error = "La capacidad mínima debe ser al menos 1."; resultados = new(); return; }
        if (fecha < DateOnly.FromDateTime(DateTime.Today)) { error = "La fecha no puede estar en el pasado."; resultados = new(); return; }
        if (fin <= inicio) { error = "El horario debe terminar el mismo día: reduce las horas o adelanta el inicio."; resultados = new(); return; }

        cargando = true;
        try
        {
            var candidatos = (await EspacioService.Listar(tipo: tipo))
                .Where(e => e.CapacidadMaxima >= capacidad).ToList();
            var libres = (await EspacioService.BuscarDisponibles(fecha, inicio, fin, capacidad))
                .Select(e => e.IdEspacio).ToHashSet();

            var lista = new List<Resultado>();
            foreach (var e in candidatos)
            {
                if (libres.Contains(e.IdEspacio))
                    lista.Add(new Resultado(e, "Disponible", "estado-ok", null));
                else if (e.Estado is "DANIADO" or "DE_BAJA")
                    lista.Add(new Resultado(e, "En mantenimiento", "estado-neutro", null));
                else
                {
                    var desde = fecha.ToDateTime(inicio);
                    var hasta = fecha.ToDateTime(fin);
                    var bloqueo = (await EspacioService.ListarBloqueos(e.IdEspacio))
                        .FirstOrDefault(b => b.Estado == "ACTIVO" && b.Inicio < hasta && desde < b.Fin);
                    lista.Add(bloqueo is not null
                        ? new Resultado(e, "En mantenimiento", "estado-neutro", bloqueo)
                        : new Resultado(e, "Ocupado", "estado-pendiente", null));
                }
            }
            resultados = lista
                .OrderBy(r => r.Texto == "Disponible" ? 0 : r.Texto == "Ocupado" ? 1 : 2)
                .ThenBy(r => r.Espacio.Nombre)
                .ToList();
        }
        catch (ServicioException ex)
        {
            error = ex.Message;
            resultados = new();
        }
        finally
        {
            cargando = false;
        }
    }

    private string UrlSolicitud(EspacioDTO e, bool espera) =>
        $"{Rutas.SolicitudRegistrar}?espacio={e.IdEspacio}&fecha={criterio.Fecha:yyyy-MM-dd}" +
        $"&inicio={criterio.Inicio:HH\\:mm}&fin={criterio.Fin:HH\\:mm}" + (espera ? "&espera=true" : "");
}

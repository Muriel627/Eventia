using EventiaWeb.Data;
using EventiaWeb.Models;

namespace EventiaWeb.Components.Pages.Eventos;

public partial class ListarEventos
{
    private bool vistaLista;

    // Filtros del formulario
    private string texto = "";
    private string tipo = "";
    private string modalidad = "";
    private string facultad = "";
    private string lugar = "";

    // Solo se muestran los eventos publicados (aprobados o reprogramados).
    private static readonly List<EventoVM> publicados =
        DatosDemo.Eventos.Where(e => e.Estado is "APROBADO" or "REPROGRAMADO").ToList();

    private List<EventoVM> resultados = new();

    private IEnumerable<string> Lugares => publicados.Select(e => e.Ubicacion).Distinct();

    protected override void OnInitialized()
    {
        resultados = publicados.ToList();
    }

    // Filtra los datos de ejemplo al presionar Buscar.
    // En la integración, estos criterios se enviarán al servicio web de Java.
    private void Buscar()
    {
        resultados = publicados
            .Where(e => texto == "" || e.Nombre.Contains(texto, StringComparison.OrdinalIgnoreCase)
                                    || e.Descripcion.Contains(texto, StringComparison.OrdinalIgnoreCase))
            .Where(e => tipo == "" || e.TipoEvento == tipo)
            .Where(e => modalidad == "" || e.TipoModalidad == modalidad)
            .Where(e => facultad == "" || e.Facultad == facultad)
            .Where(e => lugar == "" || e.Ubicacion == lugar)
            .ToList();
    }

    private void Limpiar()
    {
        texto = tipo = modalidad = facultad = lugar = "";
        resultados = publicados.ToList();
    }
}

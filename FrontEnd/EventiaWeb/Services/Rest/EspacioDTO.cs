using System.Text.Json.Serialization;

namespace EventiaWeb.Services.Rest;

public class EspacioDTO
{
    public int IdEspacio { get; set; }
    public string Nombre { get; set; } = "";
    public string TipoEspacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public int CapacidadMaxima { get; set; }
    public int IdOficina { get; set; }
    public string NombreOficina { get; set; } = "";
    public string Estado { get; set; } = "";
}

public class EspacioRequestDTO
{
    public string Nombre { get; set; } = "";
    public string TipoEspacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public int CapacidadMaxima { get; set; }
    public int IdOficina { get; set; }
}

public class EspacioEstadoRequestDTO
{
    public string Estado { get; set; } = "";
}

public class ItemInventarioDTO
{
    public int IdItem { get; set; }
    public string Nombre { get; set; } = "";
    public int Cantidad { get; set; }
    public string Estado { get; set; } = "DISPONIBLE";
}

public class ArticuloDTO
{
    public int IdArticulo { get; set; }
    public string Nombre { get; set; } = "";
    public string Categoria { get; set; } = "";
    public string Estado { get; set; } = "ACTIVO";
    public int EspaciosQueLoUsan { get; set; }
}

public class BloqueoMantenimientoDTO
{
    public int IdBloqueo { get; set; }
    public string Motivo { get; set; } = "";
    public string FechaHoraInicio { get; set; } = "";   // 2026-11-20T08:00
    public string FechaHoraFin { get; set; } = "";
    public string Estado { get; set; } = "";

    // Solo para mostrar. [JsonIgnore] evita que viajen al backend.
    [JsonIgnore] public DateTime Inicio => DateTime.TryParse(FechaHoraInicio, out var d) ? d : DateTime.MinValue;
    [JsonIgnore] public DateTime Fin => DateTime.TryParse(FechaHoraFin, out var d) ? d : DateTime.MinValue;

    public static string AFormatoApi(DateOnly fecha, TimeOnly hora) =>
        $"{fecha:yyyy-MM-dd}T{hora:HH\\:mm}";
}

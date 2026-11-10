using EventiaWeb.Models.Rest;

namespace EventiaWeb.Services.Rest;

public interface IReporteService
{
    Task<ReporteAsistenciaDTO> ObtenerAsistencia(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "");
    Task<ReporteOcupacionDTO> ObtenerOcupacion(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "");
    Task<ReporteVolumenDTO> ObtenerVolumen(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "");
}

public class ReporteService : IReporteService
{
    private readonly string baseUrl;

    public ReporteService(IConfiguration config)
    {
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
    }

    public async Task<ReporteAsistenciaDTO> ObtenerAsistencia(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "")
    {
        var fDesde = desde.HasValue ? desde.Value.ToString("yyyy-MM-dd") : "";
        var fHasta = hasta.HasValue ? hasta.Value.ToString("yyyy-MM-dd") : "";
        var url = $"{baseUrl}/reportes/asistencia?desde={fDesde}&hasta={fHasta}&oficina={Uri.EscapeDataString(oficina ?? "")}";
        return await HttpUtils.DoGet<ReporteAsistenciaDTO>(url);
    }

    public async Task<ReporteOcupacionDTO> ObtenerOcupacion(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "")
    {
        var fDesde = desde.HasValue ? desde.Value.ToString("yyyy-MM-dd") : "";
        var fHasta = hasta.HasValue ? hasta.Value.ToString("yyyy-MM-dd") : "";
        var url = $"{baseUrl}/reportes/ocupacion?desde={fDesde}&hasta={fHasta}&oficina={Uri.EscapeDataString(oficina ?? "")}";
        return await HttpUtils.DoGet<ReporteOcupacionDTO>(url);
    }

    public async Task<ReporteVolumenDTO> ObtenerVolumen(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "")
    {
        var fDesde = desde.HasValue ? desde.Value.ToString("yyyy-MM-dd") : "";
        var fHasta = hasta.HasValue ? hasta.Value.ToString("yyyy-MM-dd") : "";
        var url = $"{baseUrl}/reportes/volumen?desde={fDesde}&hasta={fHasta}&oficina={Uri.EscapeDataString(oficina ?? "")}";
        return await HttpUtils.DoGet<ReporteVolumenDTO>(url);
    }
}


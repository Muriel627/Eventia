using EventiaWeb.DTOs;

namespace EventiaWeb.Services.Rest;

public interface IReporteService
{
    Task<ReporteAsistenciaDTO> ObtenerAsistencia(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "");
    Task<ReporteOcupacionDTO> ObtenerOcupacion(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "");
    Task<ReporteVolumenDTO> ObtenerVolumen(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "");
}

public class ReporteService : IReporteService
{
    private readonly ClienteSeguro api;   // envia el token de la sesion (ver ClienteSeguro)
    private readonly string baseUrl;

    public ReporteService(IConfiguration config, ClienteSeguro api)
    {
        this.api = api;
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
    }

    public async Task<ReporteAsistenciaDTO> ObtenerAsistencia(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "")
    {
        var fDesde = desde.HasValue ? desde.Value.ToString("yyyy-MM-dd") : "";
        var fHasta = hasta.HasValue ? hasta.Value.ToString("yyyy-MM-dd") : "";
        var url = $"{baseUrl}/reportes/asistencia?desde={fDesde}&hasta={fHasta}&oficina={Uri.EscapeDataString(oficina ?? "")}";
        return await api.Get<ReporteAsistenciaDTO>(url);
    }

    public async Task<ReporteOcupacionDTO> ObtenerOcupacion(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "")
    {
        var fDesde = desde.HasValue ? desde.Value.ToString("yyyy-MM-dd") : "";
        var fHasta = hasta.HasValue ? hasta.Value.ToString("yyyy-MM-dd") : "";
        var url = $"{baseUrl}/reportes/ocupacion?desde={fDesde}&hasta={fHasta}&oficina={Uri.EscapeDataString(oficina ?? "")}";
        return await api.Get<ReporteOcupacionDTO>(url);
    }

    public async Task<ReporteVolumenDTO> ObtenerVolumen(DateOnly? desde = null, DateOnly? hasta = null, string oficina = "")
    {
        var fDesde = desde.HasValue ? desde.Value.ToString("yyyy-MM-dd") : "";
        var fHasta = hasta.HasValue ? hasta.Value.ToString("yyyy-MM-dd") : "";
        var url = $"{baseUrl}/reportes/volumen?desde={fDesde}&hasta={fHasta}&oficina={Uri.EscapeDataString(oficina ?? "")}";
        return await api.Get<ReporteVolumenDTO>(url);
    }
}


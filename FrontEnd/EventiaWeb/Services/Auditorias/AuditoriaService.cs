using EventiaWeb.DTOs;

namespace EventiaWeb.Services.Auditorias;

public interface IAuditoriaService
{
    Task<List<AuditoriaDTO>> Listar(string texto = "", string accion = "", DateOnly? desde = null, DateOnly? hasta = null);
    Task<AuditoriaDTO> Registrar(AuditoriaDTO registro);
}

public class AuditoriaService : IAuditoriaService
{
    private readonly ClienteSeguro api;
    private readonly string baseUrl;

    public AuditoriaService(IConfiguration config, ClienteSeguro api)
    {
        this.api = api;
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
    }

    public async Task<List<AuditoriaDTO>> Listar(string texto = "", string accion = "", DateOnly? desde = null, DateOnly? hasta = null)
    {
        var fDesde = desde.HasValue ? desde.Value.ToString("yyyy-MM-dd") : "";
        var fHasta = hasta.HasValue ? hasta.Value.ToString("yyyy-MM-dd") : "";
        var url = $"{baseUrl}/auditoria?texto={Uri.EscapeDataString(texto ?? "")}&accion={Uri.EscapeDataString(accion ?? "")}&desde={fDesde}&hasta={fHasta}";
        return await api.Get<List<AuditoriaDTO>>(url);
    }

    public async Task<AuditoriaDTO> Registrar(AuditoriaDTO registro)
    {
        var url = $"{baseUrl}/auditoria";
        return await HttpUtils.DoPost<AuditoriaDTO, AuditoriaDTO>(url, registro);
    }
}


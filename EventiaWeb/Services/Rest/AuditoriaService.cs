using EventiaWeb.Models.Rest;

namespace EventiaWeb.Services.Rest;

public interface IAuditoriaService
{
    Task<List<AuditoriaDTO>> Listar(string texto = "", string accion = "", DateOnly? desde = null, DateOnly? hasta = null);
    Task<AuditoriaDTO> Registrar(AuditoriaDTO registro);
}

public class AuditoriaService : IAuditoriaService
{
    private readonly string baseUrl;

    public AuditoriaService(IConfiguration config)
    {
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
    }

    public async Task<List<AuditoriaDTO>> Listar(string texto = "", string accion = "", DateOnly? desde = null, DateOnly? hasta = null)
    {
        var fDesde = desde.HasValue ? desde.Value.ToString("yyyy-MM-dd") : "";
        var fHasta = hasta.HasValue ? hasta.Value.ToString("yyyy-MM-dd") : "";
        var url = $"{baseUrl}/auditoria?texto={Uri.EscapeDataString(texto ?? "")}&accion={Uri.EscapeDataString(accion ?? "")}&desde={fDesde}&hasta={fHasta}";
        return await HttpUtils.DoGet<List<AuditoriaDTO>>(url);
    }

    public async Task<AuditoriaDTO> Registrar(AuditoriaDTO registro)
    {
        var url = $"{baseUrl}/auditoria";
        return await HttpUtils.DoPost<AuditoriaDTO, AuditoriaDTO>(url, registro);
    }
}


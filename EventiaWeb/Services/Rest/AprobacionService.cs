using EventiaWeb.Models.Rest;

namespace EventiaWeb.Services.Rest;

public interface IAprobacionService
{
    Task<List<AprobacionDTO>> Listar(string tipo = "", string estado = "");
    Task<AprobacionDTO> Obtener(int id);
    Task<AprobacionDTO> RegistrarDecision(int id, DecisionDTO decision);
}

public class AprobacionService : IAprobacionService
{
    private readonly string baseUrl;

    public AprobacionService(IConfiguration config)
    {
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
    }

    public async Task<List<AprobacionDTO>> Listar(string tipo = "", string estado = "")
    {
        var url = $"{baseUrl}/aprobaciones?tipo={Uri.EscapeDataString(tipo ?? "")}&estado={Uri.EscapeDataString(estado ?? "")}";
        return await HttpUtils.DoGet<List<AprobacionDTO>>(url);
    }

    public async Task<AprobacionDTO> Obtener(int id)
    {
        var url = $"{baseUrl}/aprobaciones/{id}";
        return await HttpUtils.DoGet<AprobacionDTO>(url);
    }

    public async Task<AprobacionDTO> RegistrarDecision(int id, DecisionDTO decision)
    {
        var url = $"{baseUrl}/aprobaciones/{id}/decision";
        return await HttpUtils.DoPost<DecisionDTO, AprobacionDTO>(url, decision);
    }
}


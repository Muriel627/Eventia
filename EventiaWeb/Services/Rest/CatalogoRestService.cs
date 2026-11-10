using Microsoft.Extensions.Configuration;

namespace EventiaWeb.Services.Rest;

public class CatalogoRestService : ICatalogoService
{
    private readonly string _baseUrl;

    public CatalogoRestService(IConfiguration config)
    {
        _baseUrl = (config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1").TrimEnd('/');
    }

    public async Task<List<CatalogoEventoDTO>> ListarEventosAsync(string? organizador = null, string? facultad = null,
                                                               string? lugar = null, string? tipo = null,
                                                               string? modalidad = null, string? texto = null)
    {
        var parametros = new List<string>();
        if (!string.IsNullOrWhiteSpace(organizador)) parametros.Add($"organizador={Uri.EscapeDataString(organizador)}");
        if (!string.IsNullOrWhiteSpace(facultad)) parametros.Add($"facultad={Uri.EscapeDataString(facultad)}");
        if (!string.IsNullOrWhiteSpace(lugar)) parametros.Add($"lugar={Uri.EscapeDataString(lugar)}");
        if (!string.IsNullOrWhiteSpace(tipo)) parametros.Add($"tipo={Uri.EscapeDataString(tipo)}");
        if (!string.IsNullOrWhiteSpace(modalidad)) parametros.Add($"modalidad={Uri.EscapeDataString(modalidad)}");
        if (!string.IsNullOrWhiteSpace(texto)) parametros.Add($"texto={Uri.EscapeDataString(texto)}");

        var queryString = parametros.Count > 0 ? "?" + string.Join("&", parametros) : "";
        var url = $"{_baseUrl}/eventos-publicados{queryString}";

        return await HttpUtils.DoGet<List<CatalogoEventoDTO>>(url);
    }

    public async Task<CatalogoEventoDTO?> ObtenerEventoAsync(string idEvento)
    {
        if (string.IsNullOrWhiteSpace(idEvento)) return null;
        var url = $"{_baseUrl}/eventos-publicados/{Uri.EscapeDataString(idEvento)}";
        return await HttpUtils.DoGet<CatalogoEventoDTO>(url);
    }
}


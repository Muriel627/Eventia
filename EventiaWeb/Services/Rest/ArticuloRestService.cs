namespace EventiaWeb.Services.Rest;

public class ArticuloRestService : IArticuloService
{
    private readonly string _url;

    public ArticuloRestService(IConfiguration config)
    {
        var baseUrl = (config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1").TrimEnd('/');
        _url = $"{baseUrl}/articulos";
    }

    public Task<List<ArticuloDTO>> Listar(string? texto = null)
    {
        var query = string.IsNullOrWhiteSpace(texto) ? "" : $"?texto={Uri.EscapeDataString(texto)}";
        return HttpUtils.DoGet<List<ArticuloDTO>>($"{_url}{query}");
    }

    public async Task<ArticuloDTO?> Obtener(int id)
    {
        try
        {
            return await HttpUtils.DoGet<ArticuloDTO>($"{_url}/{id}");
        }
        catch (ServicioException ex) when (ex.EsNoEncontrado)
        {
            return null;
        }
    }

    public Task<ArticuloDTO> Registrar(ArticuloDTO articulo) =>
        HttpUtils.DoPost<ArticuloDTO, ArticuloDTO>(_url, articulo);

    public Task<ArticuloDTO> Actualizar(ArticuloDTO articulo) =>
        HttpUtils.DoPut<ArticuloDTO, ArticuloDTO>($"{_url}/{articulo.IdArticulo}", articulo);

    public Task Eliminar(int id) => HttpUtils.DoDelete($"{_url}/{id}");
}
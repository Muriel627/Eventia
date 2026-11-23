namespace EventiaWeb.Services.Comunes;

public class ClienteSeguro
{
    private readonly SesionUsuario sesion;

    public ClienteSeguro(SesionUsuario sesion)
    {
        this.sesion = sesion;
    }

    public Task<T> Get<T>(string url) =>
        Ejecutar(token => HttpUtils.DoGet<T>(url, token));

    public Task<byte[]> GetBytes(string url) =>
        Ejecutar(token => HttpUtils.DoGetBytes(url, token));

    public Task<T?> GetOpcional<T>(string url) where T : class =>
        Ejecutar(token => HttpUtils.DoGetOpcional<T>(url, token));

    public Task<TRespuesta> Post<TCuerpo, TRespuesta>(string url, TCuerpo cuerpo) =>
        Ejecutar(token => HttpUtils.DoPost<TCuerpo, TRespuesta>(url, cuerpo, token));

    public Task<TRespuesta> Put<TCuerpo, TRespuesta>(string url, TCuerpo cuerpo) =>
        Ejecutar(token => HttpUtils.DoPut<TCuerpo, TRespuesta>(url, cuerpo, token));

    public Task<TRespuesta> Patch<TCuerpo, TRespuesta>(string url, TCuerpo cuerpo) =>
        Ejecutar(token => HttpUtils.DoPatch<TCuerpo, TRespuesta>(url, cuerpo, token));

    public Task Delete(string url) =>
        Ejecutar<object?>(async token =>
        {
            await HttpUtils.DoDelete(url, token);
            return null;
        });

    private async Task<T> Ejecutar<T>(Func<string, Task<T>> llamada)
    {
        var token = sesion.Token;
        if (string.IsNullOrEmpty(token))
        {
            throw new ServicioException("Su sesión no es válida o expiró. Inicie sesión nuevamente.", 401);
        }
        try
        {
            return await llamada(token);
        }
        catch (ServicioException ex) when (ex.EsNoAutorizado)
        {
            sesion.CerrarSesion();
            throw;
        }
    }
}

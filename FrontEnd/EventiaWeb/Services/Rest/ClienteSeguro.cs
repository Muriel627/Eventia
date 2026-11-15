namespace EventiaWeb.Services.Rest;

// Cliente HTTP para los endpoints protegidos de la API (/usuarios, /notificaciones, /inscripciones,
// /encuestas, /actas). Hace dos cosas que ningún servicio debe olvidar:
//   1. Enviar el token de la sesión ("Authorization: Bearer ...").
//   2. Si el servidor responde 401 (el token venció o el backend se reinició), cerrar la sesión local;
//      MainLayout detecta el cambio y lleva al login, en lugar de dejar la pantalla con errores sueltos.
// Es Scoped (uno por usuario conectado), igual que SesionUsuario.
public class ClienteSeguro
{
    private readonly SesionUsuario sesion;

    public ClienteSeguro(SesionUsuario sesion)
    {
        this.sesion = sesion;
    }

    public Task<T> Get<T>(string url) =>
        Ejecutar(token => HttpUtils.DoGet<T>(url, token));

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
            // Sin sesión no se llama al servidor: se evita una petición que sabemos que será 401.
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

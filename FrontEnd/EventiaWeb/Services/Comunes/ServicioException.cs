namespace EventiaWeb.Services.Comunes;

public class ServicioException : Exception
{
    public int? CodigoHttp { get; }

    public ServicioException(string mensaje, int? codigoHttp = null) : base(mensaje)
    {
        CodigoHttp = codigoHttp;
    }

    public ServicioException(string mensaje, Exception causa) : base(mensaje, causa) { }

    public bool EsNoEncontrado => CodigoHttp == 404;
    public bool EsNoAutorizado => CodigoHttp == 401;
    public bool EsProhibido => CodigoHttp == 403;
    public bool EsErrorDelServidor => CodigoHttp >= 500;
}
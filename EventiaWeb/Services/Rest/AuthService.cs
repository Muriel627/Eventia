using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Rest;

public class AuthService : IAuthService
{
    private readonly string urlLogin;

    public AuthService(IConfiguration configuracion)
    {
        urlLogin = $"{configuracion["RestApi:BaseUrl"]!}/login";
    }

    public async Task<CuentaPucp?> Autenticar(string identificador, string clave)
    {
        try
        {
            var credenciales = new CredencialesDTO { Identificador = identificador.Trim(), Contrasena = clave };
            var dto = await HttpUtils.DoPost<CredencialesDTO, CuentaDTO>(urlLogin, credenciales);
            return new CuentaPucp(dto.Codigo, dto.Correo, dto.Nombre, dto.NombreCorto, dto.TipoCuenta, dto.Cargo,
                                  dto.Categoria, dto.Organizacion, dto.Femenino, dto.AdministraOficina, dto.Oficina);
        }
        catch (ServicioException ex) when (ex.EsNoAutorizado)
        {
            return null;   // credenciales no válidas: la pantalla muestra su propio mensaje
        }
    }
}
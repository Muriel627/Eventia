using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Autenticacion;

public class AuthService : IAuthService
{
    private readonly string urlLogin;
    private readonly string urlCerrar;

    public AuthService(IConfiguration configuracion)
    {
        urlLogin = $"{configuracion["RestApi:BaseUrl"]!}/login";
        urlCerrar = $"{urlLogin}/cerrar";
    }

    public async Task<CuentaPucp?> Autenticar(string identificador, string clave)
    {
        try
        {
            var credenciales = new CredencialesDTO { Identificador = identificador.Trim(), Contrasena = clave };
            var dto = await HttpUtils.DoPost<CredencialesDTO, CuentaDTO>(urlLogin, credenciales);
            return new CuentaPucp(dto.Codigo, dto.Correo, dto.Nombre, dto.NombreCorto, dto.TipoCuenta, dto.Cargo,
                                  dto.Categoria, dto.Organizacion, dto.AdministraOficina, dto.Oficina,
                                  dto.IdAsistente, dto.RolMasAlto, dto.Token, dto.Roles);
        }
        catch (ServicioException ex) when (ex.EsNoAutorizado)
        {
            return null;
        }
    }

    public async Task CerrarSesion(string token)
    {
        if (string.IsNullOrEmpty(token)) return;
        try
        {
            await HttpUtils.DoPostSinRespuesta(urlCerrar, token);
        }
        catch (ServicioException)
        {
        }
    }
}
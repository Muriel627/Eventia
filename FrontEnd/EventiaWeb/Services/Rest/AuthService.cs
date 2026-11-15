using EventiaWeb.DTOs;
using EventiaWeb.Models;

namespace EventiaWeb.Services.Rest;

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
                                  dto.Categoria, dto.Organizacion, dto.Femenino, dto.AdministraOficina, dto.Oficina,
                                  dto.IdAsistente, dto.RolMasAlto, dto.Token, dto.Roles);
        }
        catch (ServicioException ex) when (ex.EsNoAutorizado)
        {
            return null;   // credenciales no válidas: la pantalla muestra su propio mensaje
        }
        // 403 (cuenta desactivada), 503 (API de la PUCP caída) y errores de red suben como ServicioException
        // con su mensaje real, para que la pantalla lo muestre.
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
            // El token vence solo en el servidor; cerrar localmente es suficiente.
        }
    }
}
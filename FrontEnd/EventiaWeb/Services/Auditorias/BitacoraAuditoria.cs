using System.Security.Cryptography;
using System.Text;
using EventiaWeb.Models;
using EventiaWeb.DTOs;

namespace EventiaWeb.Services.Auditorias;

public class BitacoraAuditoria
{
    private readonly List<RegistroAuditoriaVM> registros = new();
    private readonly object candado = new();
    private readonly string baseUrl;
    private readonly SesionUsuario sesion;

    public BitacoraAuditoria(IConfiguration config, SesionUsuario sesion)
    {
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
        this.sesion = sesion;
    }

    public IReadOnlyList<RegistroAuditoriaVM> Registros
    {
        get { lock (candado) return registros.ToArray(); }
    }

    public RegistroAuditoriaVM Registrar(string usuario, string rol, string accion, string idEvento,
                                         string estadoAnterior, string estadoNuevo, string motivo = "")
    {
        var registro = Agregar(DateTime.Now, usuario, rol, accion, idEvento, estadoAnterior, estadoNuevo, motivo);

        _ = EnviarRestAsync(sesion.Token, usuario, rol, accion, idEvento, estadoAnterior, estadoNuevo, motivo);

        return registro;
    }

    private async Task EnviarRestAsync(string token, string usuario, string rol, string accion, string idEvento,
                                       string estadoAnterior, string estadoNuevo, string motivo)
    {
        if (string.IsNullOrEmpty(token)) return;
        try
        {
            var dto = new AuditoriaDTO
            {
                Usuario = usuario,
                Rol = rol,
                Accion = accion,
                IdEvento = idEvento,
                EstadoAnterior = estadoAnterior,
                EstadoNuevo = estadoNuevo,
                Motivo = motivo
            };
            await HttpUtils.DoPost<AuditoriaDTO, AuditoriaDTO>($"{baseUrl}/auditoria", dto, token);
        }
        catch
        {
        }
    }

    public sealed record BitacoraCargada(List<RegistroAuditoriaVM> Registros, bool Integra, bool Verificada = true);

    public async Task<BitacoraCargada?> CargarDesdeApiAsync(string texto = "", string accion = "",
                                                           DateOnly? desde = null, DateOnly? hasta = null,
                                                           string? token = null)
    {
        try
        {
            var parametros = new Dictionary<string, string?>();
            if (!string.IsNullOrWhiteSpace(texto)) parametros["texto"] = texto.Trim();
            if (!string.IsNullOrWhiteSpace(accion)) parametros["accion"] = accion;
            if (desde.HasValue) parametros["desde"] = desde.Value.ToString("yyyy-MM-dd");
            if (hasta.HasValue) parametros["hasta"] = hasta.Value.ToString("yyyy-MM-dd");
            var url = Microsoft.AspNetCore.WebUtilities.QueryHelpers.AddQueryString($"{baseUrl}/auditoria", parametros);
            var remotos = await HttpUtils.DoGet<List<AuditoriaDTO>>(url, token);

            bool integra = true, verificada = true;
            try
            {
                var v = await HttpUtils.DoGet<VerificacionAuditoriaDTO>($"{baseUrl}/auditoria/verificar", token);
                integra = v.Integra;
            }
            catch (ServicioException ex) when (!ex.EsNoAutorizado && !ex.EsProhibido)
            {
                verificada = false;
            }
            var registros = remotos.Select(r => new RegistroAuditoriaVM(
                r.IdRegistro,
                DateTime.TryParse(r.FechaHora, out var dt) ? dt : DateTime.MinValue,
                r.Usuario, r.Rol, r.Accion, r.IdEvento, r.EstadoAnterior, r.EstadoNuevo, r.Motivo,
                r.HashPrevio, r.Hash, r.NombreEvento)).ToList();
            return new BitacoraCargada(registros, integra, verificada);
        }
        catch (ServicioException ex) when (!ex.EsNoAutorizado && !ex.EsProhibido)
        {
            return null;
        }
    }

    public bool VerificarIntegridad()
    {
        lock (candado)
        {
            var previo = "";
            foreach (var r in registros)
            {
                if (r.HashPrevio != previo || r.Hash != Sellar(r, previo)) return false;
                previo = r.Hash;
            }
            return true;
        }
    }

    private RegistroAuditoriaVM Agregar(DateTime fecha, string usuario, string rol, string accion, string idEvento,
                                        string estadoAnterior, string estadoNuevo, string motivo)
    {
        lock (candado)
        {
            var previo = registros.Count == 0 ? "" : registros[^1].Hash;
            var sinSello = new RegistroAuditoriaVM(registros.Count + 1, fecha, usuario, rol, accion, idEvento,
                                                   estadoAnterior, estadoNuevo, motivo, previo, "");
            var registro = sinSello with { Hash = Sellar(sinSello, previo) };
            registros.Add(registro);
            return registro;
        }
    }

    private static string Sellar(RegistroAuditoriaVM r, string previo)
    {
        var texto = string.Join("|", r.IdRegistro, r.FechaHora.ToString("O"), r.Usuario, r.Rol, r.Accion,
                                r.IdEvento, r.EstadoAnterior, r.EstadoNuevo, r.Motivo, previo);
        return Convert.ToHexString(SHA256.HashData(Encoding.UTF8.GetBytes(texto)));
    }
}

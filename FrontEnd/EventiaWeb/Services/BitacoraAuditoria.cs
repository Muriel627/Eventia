using System.Security.Cryptography;
using System.Text;
using EventiaWeb.Models;
using EventiaWeb.DTOs;
using EventiaWeb.Services.Rest;

namespace EventiaWeb.Services;

// C7: Bitácora de auditoría inmutable (I4 ofrece, todos consumen)
// Mantiene su firma pública intacta y persiste a través de la API REST /api/v1/auditoria.
// La copia en memoria solo contiene lo registrado en esta sesión (ya no se siembran datos de ejemplo).
public class BitacoraAuditoria
{
    private readonly List<RegistroAuditoriaVM> registros = new();
    private readonly object candado = new();
    private readonly string baseUrl;
    private readonly SesionUsuario sesion;

    // Se registra como Scoped (una instancia por usuario conectado) para poder enviar al servidor el token
    // de ESA sesión: el servidor ya no acepta registros anónimos y toma el autor del token.
    public BitacoraAuditoria(IConfiguration config, SesionUsuario sesion)
    {
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
        this.sesion = sesion;
    }

    // Copia de solo lectura, de la más antigua a la más reciente.
    public IReadOnlyList<RegistroAuditoriaVM> Registros
    {
        get { lock (candado) return registros.ToArray(); }
    }

    // C7: Firma pública requerida por el contrato, inalterada.
    // Realiza el POST a /api/v1/auditoria manteniendo la coherencia inmediata en memoria.
    public RegistroAuditoriaVM Registrar(string usuario, string rol, string accion, string idEvento,
                                         string estadoAnterior, string estadoNuevo, string motivo = "")
    {
        var registro = Agregar(DateTime.Now, usuario, rol, accion, idEvento, estadoAnterior, estadoNuevo, motivo);

        // Envío asincrónico al backend REST sin bloquear la interfaz.
        // El token se lee AHORA: si la sesión se cierra antes de que termine, igual va con el suyo.
        _ = EnviarRestAsync(sesion.Token, usuario, rol, accion, idEvento, estadoAnterior, estadoNuevo, motivo);

        return registro;
    }

    private async Task EnviarRestAsync(string token, string usuario, string rol, string accion, string idEvento,
                                       string estadoAnterior, string estadoNuevo, string motivo)
    {
        if (string.IsNullOrEmpty(token)) return;   // sin sesión el servidor respondería 401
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
            // Si el backend no está disponible o falla la red, el registro permanece seguro en memoria.
        }
    }

    // Resultado de consultar la API: los registros y si sus sellos son correctos.
    // Verificada = false si el servidor no pudo recalcular la cadena (no se afirma que este integra).
    public sealed record BitacoraCargada(List<RegistroAuditoriaVM> Registros, bool Integra, bool Verificada = true);

    // Consulta la bitácora en la API REST (para ListarAuditoria).
    //   null  -> la API no respondió (la pantalla usa la bitácora local y lo avisa).
    //   lista -> la API respondió; vacía si de verdad no hay registros con esos filtros.
    // No toca la bitácora local: antes la reemplazaba (incluso con resultados filtrados) y mezclaba datos.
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

            // El sello de cada registro se guarda en la base de datos al insertarlo; el servidor recalcula la cadena
            // COMPLETA (no solo lo que se está viendo) y dice si algún registro fue alterado.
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
            return null;   // sin conexión, 5xx o respuesta ilegible: se usa la bitácora local
            // (401 y 403 NO caen aquí: la pantalla debe saber que la sesión venció o que no tiene permiso)
        }
    }

    // Cadena de la copia LOCAL (solo se usa si el servidor no responde). False si algún registro fue alterado.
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

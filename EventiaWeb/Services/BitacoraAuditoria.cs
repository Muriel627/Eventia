using System.Security.Cryptography;
using System.Text;
using EventiaWeb.Models;
using EventiaWeb.Models.Rest;
using EventiaWeb.Services.Rest;

namespace EventiaWeb.Services;

// C7: Bitácora de auditoría inmutable (I4 ofrece, todos consumen)
// Mantiene su firma pública intacta y persiste a través de la API REST /api/v1/auditoria
public class BitacoraAuditoria
{
    private readonly List<RegistroAuditoriaVM> registros = new();
    private readonly object candado = new();
    private readonly string baseUrl;

    public BitacoraAuditoria(IConfiguration config)
    {
        baseUrl = config["RestApi:BaseUrl"] ?? "http://localhost:8080/eventia-rest/api/v1";
        CargarHistorial();
    }

    // Constructor sin parámetros para compatibilidad o pruebas locales
    public BitacoraAuditoria()
    {
        baseUrl = "http://localhost:8080/eventia-rest/api/v1";
        CargarHistorial();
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

        // Envío asincrónico al backend REST sin bloquear la interfaz
        _ = EnviarRestAsync(usuario, rol, accion, idEvento, estadoAnterior, estadoNuevo, motivo);

        return registro;
    }

    private async Task EnviarRestAsync(string usuario, string rol, string accion, string idEvento,
                                       string estadoAnterior, string estadoNuevo, string motivo)
    {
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
            await HttpUtils.DoPost<AuditoriaDTO, AuditoriaDTO>($"{baseUrl}/auditoria", dto);
        }
        catch
        {
            // Si el backend no está disponible o falla la red, el registro permanece seguro en memoria.
        }
    }

    // Carga los registros desde la API REST (para ListarAuditoria)
    public async Task<List<RegistroAuditoriaVM>> CargarDesdeApiAsync(string texto = "", string accion = "",
                                                                    DateOnly? desde = null, DateOnly? hasta = null)
    {
        try
        {
            var fDesde = desde.HasValue ? desde.Value.ToString("yyyy-MM-dd") : "";
            var fHasta = hasta.HasValue ? hasta.Value.ToString("yyyy-MM-dd") : "";
            var url = $"{baseUrl}/auditoria?texto={Uri.EscapeDataString(texto ?? "")}&accion={Uri.EscapeDataString(accion ?? "")}&desde={fDesde}&hasta={fHasta}";
            var remotos = await HttpUtils.DoGet<List<AuditoriaDTO>>(url);

            if (remotos is not null && remotos.Count > 0)
            {
                var listaMapeada = new List<RegistroAuditoriaVM>();
                var previo = "";
                foreach (var r in remotos)
                {
                    DateTime fecha = DateTime.TryParse(r.FechaHora, out var dt) ? dt : DateTime.Now;
                    var sinSello = new RegistroAuditoriaVM(r.IdRegistro, fecha, r.Usuario, r.Rol, r.Accion,
                                                           r.IdEvento, r.EstadoAnterior, r.EstadoNuevo, r.Motivo,
                                                           previo, "");
                    var sellado = sinSello with { Hash = string.IsNullOrEmpty(r.Hash) ? Sellar(sinSello, previo) : r.Hash };
                    listaMapeada.Add(sellado);
                    previo = sellado.Hash;
                }

                lock (candado)
                {
                    registros.Clear();
                    registros.AddRange(listaMapeada);
                }
                return listaMapeada;
            }
        }
        catch
        {
            // Si la API falla, devolver lo que haya en memoria
        }
        lock (candado) return registros.ToList();
    }

    // Recalcula toda la cadena de sellos. False si algún registro fue alterado.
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

    // Historial base inicial para disponibilidad offline
    private void CargarHistorial()
    {
        const string org = "Organizador", aut = "Autoridad", adm = "Administrador";
        const string luciana = "Luciana Pastor", valentino = "Valentino Ramírez", jorge = "Jorge Paredes";

        var historial = new (DateTime Fecha, string Usuario, string Rol, string Accion, string Evento, string Antes, string Despues, string Motivo)[]
        {
            (new(2026, 10, 10, 10, 0, 0), luciana, org, "SOLICITUD_ENVIADA", "EV-001", "", "PENDIENTE", ""),
            (new(2026, 10, 11, 12, 30, 0), valentino, aut, "VISTO_BUENO_APROBADO", "EV-001", "PENDIENTE", "APROBADO", ""),
            (new(2026, 10, 12, 16, 0, 0), jorge, adm, "ESPACIO_APROBADO", "EV-001", "PENDIENTE", "APROBADO", ""),
            (new(2026, 10, 1, 8, 30, 0), "Facultad de Derecho", org, "SOLICITUD_ENVIADA", "EV-002", "", "PENDIENTE", ""),
            (new(2026, 10, 2, 9, 12, 0), jorge, adm, "ESPACIO_APROBADO", "EV-002", "PENDIENTE", "APROBADO", ""),
            (new(2026, 10, 5, 9, 0, 0), luciana, org, "SOLICITUD_ENVIADA", "EV-012", "", "PENDIENTE", ""),
            (new(2026, 10, 6, 10, 0, 0), valentino, aut, "VISTO_BUENO_APROBADO", "EV-012", "PENDIENTE", "APROBADO", ""),
            (new(2026, 10, 7, 15, 0, 0), jorge, adm, "ESPACIO_APROBADO", "EV-012", "PENDIENTE", "APROBADO", ""),
            (new(2026, 10, 17, 8, 0, 0), "Sistema", "Sistema", "RESERVA_DESPLAZADA", "EV-012", "APROBADO", "PENDIENTE", "Desplazada por mayor prioridad."),
            (new(2026, 10, 19, 9, 30, 0), luciana, org, "EVENTO_REPROGRAMADO", "EV-012", "PENDIENTE", "REPROGRAMADO", "Desplazado por un evento de mayor prioridad"),
            (new(2026, 10, 15, 14, 0, 0), luciana, org, "SOLICITUD_ENVIADA", "EV-008", "", "PENDIENTE", ""),
            (new(2026, 10, 18, 11, 58, 0), valentino, aut, "VISTO_BUENO_RECHAZADO", "EV-008", "PENDIENTE", "RECHAZADO",
                "El espacio solicitado no cuenta con el equipamiento requerido."),
            (new(2026, 10, 21, 11, 0, 0), "Centro Federado de Arte", org, "SOLICITUD_ENVIADA", "EV-004", "", "PENDIENTE", ""),
            (new(2026, 10, 23, 16, 20, 0), luciana, org, "SOLICITUD_ENVIADA", "EV-005", "", "PENDIENTE", ""),
            (new(2026, 10, 24, 9, 0, 0), valentino, aut, "VISTO_BUENO_APROBADO", "EV-005", "PENDIENTE", "APROBADO", ""),
            (new(2026, 10, 26, 20, 15, 0), luciana, org, "SOLICITUD_ENVIADA", "EV-013", "", "PENDIENTE", ""),
            (new(2026, 10, 24, 18, 0, 0), "Grupo Literario Palabra", org, "EVENTO_CANCELADO", "EV-007", "APROBADO", "CANCELADO", "Motivos propios"),
            (new(2026, 10, 25, 10, 0, 0), "Facultad de Arquitectura", org, "EVENTO_REPROGRAMADO", "EV-006", "APROBADO", "REPROGRAMADO", "Motivos propios")
        };

        foreach (var h in historial)
        {
            Agregar(h.Fecha, h.Usuario, h.Rol, h.Accion, h.Evento, h.Antes, h.Despues, h.Motivo);
        }
    }
}

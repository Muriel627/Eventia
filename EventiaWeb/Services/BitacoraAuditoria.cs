using System.Security.Cryptography;
using System.Text;
using EventiaWeb.Models;

namespace EventiaWeb.Services;

public class BitacoraAuditoria
{
    private readonly List<RegistroAuditoriaVM> registros = new();
    private readonly object candado = new();

    public BitacoraAuditoria() => CargarHistorial();

    // Copia de solo lectura, de la más antigua a la más reciente.
    public IReadOnlyList<RegistroAuditoriaVM> Registros
    {
        get { lock (candado) return registros.ToArray(); }
    }

    // Única forma de escribir en la bitácora: agrega un registro al final.
    public RegistroAuditoriaVM Registrar(string usuario, string rol, string accion, string idEvento,
                                         string estadoAnterior, string estadoNuevo, string motivo = "")
        => Agregar(DateTime.Now, usuario, rol, accion, idEvento, estadoAnterior, estadoNuevo, motivo);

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

    // Historial de ejemplo, coherente con las solicitudes y eventos de DatosDemo.
    private void CargarHistorial()
    {
        const string org = "Organizador", aut = "Autoridad", adm = "Administrador";
        const string luciana = "Luciana Pastor", valentino = "Valentino Ramírez", jorge = "Jorge Paredes";

        var historial = new (DateTime Fecha, string Usuario, string Rol, string Accion, string Evento, string Antes, string Despues, string Motivo)[]
        {
            // EV-001: aprobado en ambos pasos
            (new(2026, 10, 10, 10, 0, 0), luciana, org, "SOLICITUD_ENVIADA", "EV-001", "", "PENDIENTE", ""),
            (new(2026, 10, 11, 12, 30, 0), valentino, aut, "VISTO_BUENO_APROBADO", "EV-001", "PENDIENTE", "APROBADO", ""),
            (new(2026, 10, 12, 16, 0, 0), jorge, adm, "ESPACIO_APROBADO", "EV-001", "PENDIENTE", "APROBADO", ""),

            // EV-002: aprobado y publicado
            (new(2026, 10, 1, 8, 30, 0), "Facultad de Derecho", org, "SOLICITUD_ENVIADA", "EV-002", "", "PENDIENTE", ""),
            (new(2026, 10, 2, 9, 12, 0), jorge, adm, "ESPACIO_APROBADO", "EV-002", "PENDIENTE", "APROBADO", ""),

            // EV-012: aprobado, desplazado por mayor prioridad y reprogramado
            (new(2026, 10, 5, 9, 0, 0), luciana, org, "SOLICITUD_ENVIADA", "EV-012", "", "PENDIENTE", ""),
            (new(2026, 10, 6, 10, 0, 0), valentino, aut, "VISTO_BUENO_APROBADO", "EV-012", "PENDIENTE", "APROBADO", ""),
            (new(2026, 10, 7, 15, 0, 0), jorge, adm, "ESPACIO_APROBADO", "EV-012", "PENDIENTE", "APROBADO", ""),
            (new(2026, 10, 17, 8, 0, 0), "Sistema", "Sistema", "RESERVA_DESPLAZADA", "EV-012", "APROBADO", "PENDIENTE", "Desplazada por una solicitud de una unidad académica de mayor prioridad."),
            (new(2026, 10, 19, 9, 30, 0), luciana, org, "EVENTO_REPROGRAMADO", "EV-012", "PENDIENTE", "REPROGRAMADO", "Desplazado por un evento de mayor prioridad"),

            // EV-008: rechazado en el visto bueno
            (new(2026, 10, 15, 14, 0, 0), luciana, org, "SOLICITUD_ENVIADA", "EV-008", "", "PENDIENTE", ""),
            (new(2026, 10, 18, 11, 58, 0), valentino, aut, "VISTO_BUENO_RECHAZADO", "EV-008", "PENDIENTE", "RECHAZADO",
                "El espacio solicitado no cuenta con el equipamiento requerido para la modalidad híbrida."),

            // EV-004, EV-005, EV-013: en curso
            (new(2026, 10, 21, 11, 0, 0), "Centro Federado de Arte", org, "SOLICITUD_ENVIADA", "EV-004", "", "PENDIENTE", ""),
            (new(2026, 10, 23, 16, 20, 0), luciana, org, "SOLICITUD_ENVIADA", "EV-005", "", "PENDIENTE", ""),
            (new(2026, 10, 24, 9, 0, 0), valentino, aut, "VISTO_BUENO_APROBADO", "EV-005", "PENDIENTE", "APROBADO", ""),
            (new(2026, 10, 26, 20, 15, 0), luciana, org, "SOLICITUD_ENVIADA", "EV-013", "", "PENDIENTE", ""),

            // EV-007: cancelado por el organizador
            (new(2026, 10, 24, 18, 0, 0), "Grupo Literario Palabra", org, "EVENTO_CANCELADO", "EV-007", "APROBADO", "CANCELADO", "Motivos propios del organizador"),

            // EV-006: reprogramado
            (new(2026, 10, 25, 10, 0, 0), "Facultad de Arquitectura", org, "EVENTO_REPROGRAMADO", "EV-006", "APROBADO", "REPROGRAMADO", "Motivos propios del organizador"),
        };

        foreach (var h in historial.OrderBy(x => x.Fecha))
            Agregar(h.Fecha, h.Usuario, h.Rol, h.Accion, h.Evento, h.Antes, h.Despues, h.Motivo);
    }
}

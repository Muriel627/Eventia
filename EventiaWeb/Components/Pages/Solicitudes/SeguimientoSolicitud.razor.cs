using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Solicitudes;

public partial class SeguimientoSolicitud
{
    [Parameter] public string Id { get; set; } = "";
    [Inject] private SesionUsuario Sesion { get; set; } = default!;

    private record Etapa(string Titulo, string Detalle, string Estado, string Nota = "");

    private EventoVM evento = default!;
    private bool noExiste;
    private List<Etapa> etapas = new();

    private string Volver => Sesion.Es("Administrador") ? Rutas.Panel : Rutas.SolicitudesListar;

    protected override void OnParametersSet()
    {
        evento = DatosDemo.BuscarEvento(Id)!;
        noExiste = evento is null || !Sesion.Es("Administrador", "Organizador") || (Sesion.Es("Organizador") && evento.Organizador != Sesion.Organizacion);
        if (!noExiste) etapas = ArmarEtapas();
    }

    // Arma la línea de tiempo con las solicitudes de ejemplo del evento.
    // En la integración, estos datos vendrán de RegistroAprobacion en el backend Java.
    private List<Etapa> ArmarEtapas()
    {
        var aut = DatosDemo.Solicitudes.FirstOrDefault(s => s.IdEvento == evento.IdEvento && s.TipoAprobacion == "AUTORIDAD");
        var adm = DatosDemo.Solicitudes.FirstOrDefault(s => s.IdEvento == evento.IdEvento && s.TipoAprobacion == "ADMINISTRADOR_ESPACIO");
        var lista = new List<Etapa>();

        // 1. Solicitud enviada
        lista.Add(new Etapa("Solicitud enviada", $"{Fecha((aut ?? adm)?.FechaEmision)} · {evento.Organizador}", "hecho"));

        // 2. Visto bueno de la autoridad (si ya existe el paso 2, el visto bueno fue aprobado)
        var estadoAut = aut?.Estado ?? (adm is not null ? "APROBADO" : "PENDIENTE");
        lista.Add(estadoAut switch
        {
            "APROBADO" => new Etapa("Visto bueno de la autoridad", $"{Fecha(aut?.FechaRespuesta)} · {Quien(aut)}", "hecho"),
            "RECHAZADO" => new Etapa("Visto bueno de la autoridad", $"Rechazado el {Fecha(aut?.FechaRespuesta)} · {Quien(aut)}", "rechazado", $"Motivo: {aut?.MotivoRechazo}"),
            _ => new Etapa("Visto bueno de la autoridad", "En revisión por la autoridad", "en-curso")
        });

        // 3. Aprobación del espacio
        if (estadoAut == "RECHAZADO")
            lista.Add(new Etapa("Aprobación del espacio", "No aplica: la solicitud fue rechazada", "pendiente"));
        else if (estadoAut != "APROBADO" || adm is null)
            lista.Add(new Etapa("Aprobación del espacio", "Se habilita después del visto bueno", "pendiente"));
        else
            lista.Add(adm.Estado switch
            {
                "APROBADO" => new Etapa("Aprobación del espacio", $"{Fecha(adm.FechaRespuesta)} · {Quien(adm)}", "hecho"),
                "RECHAZADO" => new Etapa("Aprobación del espacio", $"Rechazado el {Fecha(adm.FechaRespuesta)} · {Quien(adm)}", "rechazado", $"Motivo: {adm.MotivoRechazo}"),
                _ => new Etapa("Aprobación del espacio", "En revisión por el administrador del espacio", "en-curso",
                               adm.PosicionListaEspera is int pos ? $"El horario está reservado: estás en la lista de espera, posición {pos}." : "")
            });

        // 4. Publicado
        var publicado = adm?.Estado == "APROBADO";
        var nota = evento.Estado switch
        {
            "REPROGRAMADO" => "El evento fue reprogramado; los inscritos fueron notificados.",
            "CANCELADO" => "El evento fue cancelado.",
            _ => ""
        };
        lista.Add(new Etapa("Publicado en el catálogo",
            publicado ? "Visible para la comunidad PUCP" : "Pendiente",
            publicado ? "hecho" : "pendiente", nota));

        // 5. Entrega física del espacio (Acta de Recepción)
        var rec = DatosDemo.BuscarActaRecepcionPorEvento(evento.IdEvento);
        if (rec is not null)
        {
            lista.Add(new Etapa("Acta de Entrega (Recepción)",
                $"{Fecha(rec.FechaHoraRegistro)} · Espacio entregado ({rec.EstadoEspacio}) · Acta {rec.IdActa}",
                "hecho"));
        }
        else if (publicado)
        {
            lista.Add(new Etapa("Acta de Entrega (Recepción)",
                "Se verificará el inventario e instalaciones antes de iniciar la actividad",
                "en-curso"));
        }

        // 6. Devolución del espacio (Acta de Salida)
        var sal = DatosDemo.BuscarActaSalidaPorEvento(evento.IdEvento);
        if (sal is not null)
        {
            lista.Add(new Etapa("Acta de Devolución (Salida)",
                $"{Fecha(sal.FechaHoraRegistro)} · Puntaje: {sal.Puntaje}/5 · Visto Bueno: {(sal.Vistado ? "Concedido" : "Suspendido")}",
                sal.Vistado ? "hecho" : "rechazado",
                sal.HuboDanios ? $"Incidencias reportadas: {sal.DetalleDanios}" : "Recinto devuelto conforme sin daños."));
        }
        else if (rec is not null)
        {
            lista.Add(new Etapa("Acta de Devolución (Salida)",
                "Se registrará al concluir el evento con la inspección final y calificación",
                "en-curso"));
        }

        return lista;
    }


    private static string IconoEtapa(string estado) => estado switch
    {
        "hecho" => "bi-check-lg",
        "rechazado" => "bi-x-lg",
        "en-curso" => "bi-hourglass-split",
        _ => "bi-circle"
    };

    private static string Fecha(DateTime? f) => f?.ToString("dd/MM/yyyy HH:mm") ?? "—";
    private static string Quien(SolicitudVM? s) => string.IsNullOrEmpty(s?.Responsable) ? "—" : s.Responsable;
}

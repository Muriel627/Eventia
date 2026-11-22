using EventiaWeb.Data;
using EventiaWeb.Models;
using EventiaWeb.Services;
using Microsoft.AspNetCore.Components;

namespace EventiaWeb.Components.Pages.Solicitudes;

// Seguimiento de la solicitud (RF-05) — Lab 11: GET /solicitudes/{id}/seguimiento.
// La línea de tiempo sale de REGISTRO_APROBACION (pasos) y del resumen de actas.
// Si el primer paso fue ADMINISTRADOR_ESPACIO (nivel 1 a 3) no se muestra la etapa
// de la autoridad, porque esa solicitud no la necesita.
public partial class SeguimientoSolicitud
{
    [Parameter] public string Id { get; set; } = "";
    [Inject] private SesionUsuario Sesion { get; set; } = default!;
    [Inject] private ISolicitudService Solicitudes { get; set; } = default!;

    private record Etapa(string Titulo, string Detalle, string Estado, string Nota = "");

    private SeguimientoVM evento = new();
    private bool cargando = true;
    private bool noExiste;
    private string error = "";
    private List<Etapa> etapas = new();

    private string Volver => Sesion.Es("Administrador") ? Rutas.Panel : Rutas.SolicitudesListar;

    protected override async Task OnParametersSetAsync()
    {
        cargando = true;
        error = "";
        try
        {
            var ev = await Solicitudes.Seguimiento(Id);
            // El organizador solo ve los suyos; administrador y autoridad pueden consultarlo.
            noExiste = ev is null || (Sesion.Es("Organizador") && !ev.EsDe(Sesion.Identificador));
            if (!noExiste && ev is not null)
            {
                evento = ev;
                etapas = ArmarEtapas();
            }
        }
        catch (ServicioException ex)
        {
            error = ex.Message;
        }
        finally
        {
            cargando = false;
        }
    }

    private List<Etapa> ArmarEtapas()
    {
        var aut = evento.Pasos.LastOrDefault(p => p.TipoAprobacion == "AUTORIDAD");
        var adm = evento.Pasos.LastOrDefault(p => p.TipoAprobacion == "ADMINISTRADOR_ESPACIO");
        var necesitaAutoridad = aut is not null;
        var lista = new List<Etapa>();

        // 1. Solicitud enviada
        lista.Add(new Etapa("Solicitud enviada",
            $"{Fecha(evento.FechaSolicitud ?? evento.Pasos.FirstOrDefault()?.FechaEmision)} · {evento.Organizador}", "hecho",
            evento.EnConflicto && evento.Estado == "PENDIENTE" ? "Registrada como solicitud en conflicto de horario." : ""));

        if (evento.Pasos.Count == 0 && evento.Estado == "CANCELADO")
        {
            lista.Add(new Etapa("Solicitud retirada", "Se anularon los pasos de aprobación pendientes", "rechazado",
                                string.IsNullOrEmpty(evento.MotivoCancelacion) ? "" : $"Motivo: {evento.MotivoCancelacion}"));
            return lista;
        }

        // 2. Visto bueno de la autoridad (solo nivel de prioridad 4)
        var estadoAut = aut?.Estado ?? "APROBADO";
        if (necesitaAutoridad)
        {
            lista.Add(estadoAut switch
            {
                "APROBADO" => new Etapa("Visto bueno de la autoridad", $"{Fecha(aut!.FechaRespuesta)} · {Quien(aut)}", "hecho",
                                        string.IsNullOrWhiteSpace(aut.Observacion) ? "" : $"Observaciones: {aut.Observacion}"),
                "RECHAZADO" => new Etapa("Visto bueno de la autoridad", $"Rechazado el {Fecha(aut!.FechaRespuesta)} · {Quien(aut)}", "rechazado", $"Motivo: {aut.MotivoRechazo}"),
                _ => new Etapa("Visto bueno de la autoridad", "En revisión por la autoridad", "en-curso")
            });
        }

        // 3. Aprobación del administrador del espacio
        if (estadoAut == "RECHAZADO")
            lista.Add(new Etapa("Aprobación del espacio", "No aplica: la solicitud fue rechazada", "pendiente"));
        else if (adm is null)
            lista.Add(new Etapa("Aprobación del espacio", "Se habilita después del visto bueno", "pendiente"));
        else
            lista.Add(adm.Estado switch
            {
                "APROBADO" => new Etapa("Aprobación del espacio", $"{Fecha(adm.FechaRespuesta)} · {Quien(adm)}", "hecho",
                                        string.IsNullOrWhiteSpace(adm.Observacion) ? "" : $"Observaciones: {adm.Observacion}"),
                "RECHAZADO" => new Etapa("Aprobación del espacio", $"Rechazado el {Fecha(adm.FechaRespuesta)} · {Quien(adm)}", "rechazado", $"Motivo: {adm.MotivoRechazo}"),
                _ => new Etapa("Aprobación del espacio",
                               necesitaAutoridad ? "En revisión por el administrador del espacio"
                                                 : "En revisión por el administrador del espacio (tu nivel de prioridad no requiere visto bueno de la autoridad)",
                               "en-curso")
            });

        // 4. Publicado
        var publicado = adm?.Estado == "APROBADO" && evento.Estado is "APROBADO" or "REPROGRAMADO" or "TERMINADO";
        var nota = evento.Estado switch
        {
            "REPROGRAMADO" => "El evento fue reprogramado; los inscritos fueron notificados.",
            "CANCELADO" => string.IsNullOrEmpty(evento.MotivoCancelacion) ? "El evento fue cancelado." : $"El evento fue cancelado. Motivo: {evento.MotivoCancelacion}",
            _ => ""
        };
        lista.Add(new Etapa("Publicado en el catálogo",
            publicado ? "Visible para la comunidad PUCP" : evento.Estado == "CANCELADO" ? "Retirado del catálogo" : "Pendiente",
            publicado ? "hecho" : evento.Estado == "CANCELADO" ? "rechazado" : "pendiente", nota));

        // 5. Entrega física del espacio (Acta de Recepción, tabla de I5)
        if (!string.IsNullOrEmpty(evento.IdActaRecepcion))
            lista.Add(new Etapa("Acta de Entrega (Recepción)",
                $"{Fecha(evento.FechaRecepcion)} · Espacio entregado ({TextosSolicitud.Etiqueta(evento.EstadoEspacioRecepcion)}) · Acta {evento.IdActaRecepcion}",
                "hecho"));
        else if (publicado)
            lista.Add(new Etapa("Acta de Entrega (Recepción)",
                "Se verificará el inventario e instalaciones antes de iniciar la actividad", "en-curso"));

        // 6. Devolución del espacio (Acta de Salida)
        if (!string.IsNullOrEmpty(evento.IdActaSalida))
        {
            var vistado = evento.Vistado == true;
            lista.Add(new Etapa("Acta de Devolución (Salida)",
                $"{Fecha(evento.FechaSalida)} · Puntaje: {evento.Puntaje?.ToString() ?? "—"}/5 · Visto Bueno: {(vistado ? "Concedido" : "Suspendido")}",
                vistado ? "hecho" : "rechazado",
                evento.HuboDanios == true ? $"Incidencias reportadas: {evento.DetalleDanios}" : "Recinto devuelto conforme sin daños."));
        }
        else if (!string.IsNullOrEmpty(evento.IdActaRecepcion))
        {
            lista.Add(new Etapa("Acta de Devolución (Salida)",
                "Se registrará al concluir el evento con la inspección final y calificación", "en-curso"));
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
    private static string Quien(PasoAprobacionVM? p) => string.IsNullOrEmpty(p?.Responsable) ? "—" : p.Responsable;
}

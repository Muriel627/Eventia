using EventiaWeb.Data;

namespace EventiaWeb.Models;

public class EventoVM
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string Descripcion { get; set; } = "";
    public string TipoEvento { get; set; } = "";
    public string TipoModalidad { get; set; } = "";
    public string Estado { get; set; } = "";
    public string Facultad { get; set; } = "";
    public string Espacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public string Organizador { get; set; } = "";
    public string Url { get; set; } = "";
    public DateOnly Fecha { get; set; }
    public TimeOnly HoraInicio { get; set; }
    public TimeOnly HoraFin { get; set; }
    public int Capacidad { get; set; }
    public int CantidadInscritos { get; set; }
    public List<string> Requisitos { get; set; } = new();
    public string ColorBanner { get; set; } = "#042354";

    public int? MatchIa { get; set; }
    public string? MotivoIa { get; set; }

    public int PorcentajeOcupacion => Capacidad == 0 ? 0 : CantidadInscritos * 100 / Capacidad;
    public string Horario => $"{HoraInicio:HH\\:mm} - {HoraFin:HH\\:mm}";

    public bool YaComenzo => Fecha.ToDateTime(HoraInicio) <= DateTime.Now;
}

public class EspacioVM
{
    public int IdEspacio { get; set; }
    public string Nombre { get; set; } = "";
    public string TipoEspacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public int CapacidadMaxima { get; set; }
    public string Oficina { get; set; } = "";
    public string Estado { get; set; } = "";
    public List<ItemInventarioVM> Inventario { get; set; } = new();
    public DateOnly? FechaInicioMant { get; set; }
    public DateOnly? FechaFinMant { get; set; }
    public TimeOnly? HoraInicioMant { get; set; }
    public TimeOnly? HoraFinMant { get; set; }
}

public class ItemInventarioVM
{
    public int IdItem { get; set; }
    public string Nombre { get; set; } = "";
    public int Cantidad { get; set; }
    public string Estado { get; set; } = "";
}


public class InscripcionVM
{
    public int IdInscripcion { get; set; }
    public string IdEvento { get; set; } = "";
    public DateTime FechaInscripcion { get; set; }
    public string Estado { get; set; } = "";
    public bool AsistioAlEvento { get; set; }
}

public class SolicitudVM
{
    public int IdAprobacion { get; set; }
    public string IdEvento { get; set; } = "";
    public string Organizador { get; set; } = "";
    public string Categoria { get; set; } = "";
    public int NivelPrioridad { get; set; }
    public DateTime FechaEmision { get; set; }
    public string Estado { get; set; } = "";
    public string TipoAprobacion { get; set; } = "";
    public bool TieneConflicto { get; set; }
    public int? PosicionListaEspera { get; set; }
    public DateTime? FechaRespuesta { get; set; }
    public string Responsable { get; set; } = "";
    public string MotivoRechazo { get; set; } = "";
    public string Observacion { get; set; } = "";

    public string NombreEvento { get; set; } = "";
    public string TipoEvento { get; set; } = "";
    public string Descripcion { get; set; } = "";
    public string Espacio { get; set; } = "";
    public int IdEspacio { get; set; }
    public string Oficina { get; set; } = "";
    public int IdOrganizador { get; set; }
    public DateOnly Fecha { get; set; }
    public TimeOnly HoraInicio { get; set; }
    public TimeOnly HoraFin { get; set; }
    public int AforoEsperado { get; set; }
    public double RatingOrganizador { get; set; } = 5.0;
    public int ActasEvaluadasOrganizador { get; set; }
    public bool TieneOportunidad { get; set; } = true;

    public string Horario => $"{HoraInicio:HH\\:mm} - {HoraFin:HH\\:mm}";
    public DateTime FechaHoraInicio => Fecha.ToDateTime(HoraInicio);

    public OrganizadorVM FichaOrganizador => new()
    {
        IdOrganizador = IdOrganizador,
        Nombre = Organizador,
        Categoria = Categoria,
        Rating = RatingOrganizador,
        ActasEvaluadas = ActasEvaluadasOrganizador,
        TieneOportunidad = TieneOportunidad
    };
}

public class NotificacionVM
{
    public int IdNotificacion { get; set; }
    public string Asunto { get; set; } = "";
    public string Mensaje { get; set; } = "";
    public DateTime FechaEnvio { get; set; }
    public string Estado { get; set; } = "";
    public string Icono { get; set; } = "bi-bell";
    public string? IdEvento { get; set; }
    public string? Enlace { get; set; }
    public string Destino { get; set; } = "Asistente";
}

public class UsuarioVM
{
    public int IdUsuario { get; set; }
    public string CodigoPUCP { get; set; } = "";
    public string DocumentoIdentidad { get; set; } = "";
    public string Nombres { get; set; } = "";
    public string ApellidoPaterno { get; set; } = "";
    public string ApellidoMaterno { get; set; } = "";
    public string Oficina { get; set; } = "";
    public string Apellidos { get; set; } = "";
    public string Correo { get; set; } = "";
    public string Rol { get; set; } = "";
    public string TipoCuenta { get; set; } = "";
    public string Categoria { get; set; } = "";
    public string Estado { get; set; } = "";
    public DateTime UltimoAcceso { get; set; }
}






public class PonenteVM
{
    public int IdPonente { get; set; }
    public string Nombre { get; set; } = "";
    public string Afiliacion { get; set; } = "";
    public string Biografia { get; set; } = "";
}

public class ArticuloVM
{
    public int IdArticulo { get; set; }
    public string Nombre { get; set; } = "";
    public string Categoria { get; set; } = "";
    public string Estado { get; set; } = "ACTIVO";
}

public class OrganizadorVM
{
    public int IdOrganizador { get; set; }
    public string Nombre { get; set; } = "";
    public string Categoria { get; set; } = "";
    public string Cargo { get; set; } = "";
    public string Correo { get; set; } = "";
    public string Descripcion { get; set; } = "";
    public double Rating { get; set; } = 5.0;
    public int ActasEvaluadas { get; set; }
    public bool TieneOportunidad { get; set; } = true;
    public int EventosOrganizados { get; set; }
    public int EventosTerminados { get; set; }
    public int IncidentesRegistrados { get; set; }

    public int NivelPrioridad => Catalogos.NivelPrioridad(Categoria);

    public bool SinPuntaje => ActasEvaluadas == 0;
    public string TextoSinPuntaje => EventosTerminados == 0
        ? "Aún no tiene eventos terminados"
        : "Aún sin calificación de sus eventos";

    public string ClaseRating => Rating >= 4.0 ? "text-success" : Rating >= 3.0 ? "text-warning" : "text-danger";

    public string TextoRating => ActasEvaluadas == 0
        ? "Sin historial de actas"
        : $"{Rating:0.0} / 5.0 ({ActasEvaluadas} acta{(ActasEvaluadas == 1 ? "" : "s")})";

    public int EstrellasLlenas => (int)Math.Floor(Rating);
    public bool TieneMediaEstrella => Rating - Math.Floor(Rating) >= 0.5;
    public int EstrellasVacias => 5 - EstrellasLlenas - (TieneMediaEstrella ? 1 : 0);
}

public record CuentaPucp(string Codigo, string Correo, string Nombre, string NombreCorto,
                         string TipoCuenta, string Cargo, string Categoria,
                         string Organizacion = "",
                         bool AdministraOficina = false, string Oficina = "",
                         int IdAsistente = 0, string RolMasAlto = "", string Token = "",
                         IReadOnlyList<string>? Roles = null)
{
    public bool EsOrganizacion => TipoCuenta == "ORGANIZACION_ESTUDIANTIL";
}

public record TemaRol(string Rol, string Clase, string Icono, string Titulo, string Descripcion,
                      string TextoBoton, string Saludo, string SubSaludo);


public sealed record RegistroAuditoriaVM(
    int IdRegistro, DateTime FechaHora, string Usuario, string Rol, string Accion,
    string IdEvento, string EstadoAnterior, string EstadoNuevo, string Motivo,
    string HashPrevio, string Hash, string NombreEvento = "");

public class EventoRealizadoVM
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string TipoEvento { get; set; } = "";
    public string Facultad { get; set; } = "";
    public string Espacio { get; set; } = "";
    public DateOnly Fecha { get; set; }
    public int Inscritos { get; set; }
    public int Asistentes { get; set; }

    public int TasaAsistencia => Inscritos == 0 ? 0 : (int)Math.Round(Asistentes * 100.0 / Inscritos);
}

public class ItemActaInventarioVM
{
    public int IdItem { get; set; }
    public string Nombre { get; set; } = "";
    public int CantidadEsperada { get; set; }
    public int CantidadVerificada { get; set; }
    public string Estado { get; set; } = "DISPONIBLE";
    public string Observacion { get; set; } = "";
}
public class FirmaDigitalVM
{
    public string Firmante { get; set; } = "";
    public string Cargo { get; set; } = "";
    public DateTime FechaHora { get; set; }
    public string CodigoVerificacion { get; set; } = "";
    public string Observacion { get; set; } = "";

    public static FirmaDigitalVM Generar(string idActa, string firmante, string cargo,
                                         DateTime fechaHora, string observacion = "")
    {
        var texto = $"{idActa}|{firmante}|{cargo}|{fechaHora:O}";
        var bytes = System.Security.Cryptography.SHA256.HashData(System.Text.Encoding.UTF8.GetBytes(texto));
        return new FirmaDigitalVM
        {
            Firmante = firmante,
            Cargo = cargo,
            FechaHora = fechaHora,
            CodigoVerificacion = Convert.ToHexString(bytes)[..12],
            Observacion = observacion
        };
    }
}
public class ActaRecepcionVM
{
    public int IdOrganizador { get; set; }
    public string IdActa { get; set; } = "";
    public string IdEvento { get; set; } = "";
    public string Evento { get; set; } = "";
    public string Espacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public string Organizador { get; set; } = "";
    public string ResponsableEntrega { get; set; } = "Jorge Paredes (Infraestructura / Admin)";
    public string ResponsableRecepcion { get; set; } = "";
    public DateTime FechaHoraRegistro { get; set; } = DateTime.Now;
    public string EstadoEspacio { get; set; } = "BUENO";
    public bool MobiliarioCompleto { get; set; } = true;
    public string ObservacionesEntrega { get; set; } = "";
    public List<ItemActaInventarioVM> Inventario { get; set; } = new();

    public FirmaDigitalVM? FirmaAdministrador { get; set; }
    public FirmaDigitalVM? FirmaOrganizador { get; set; }

    public bool FirmadaPorAdministrador => FirmaAdministrador is not null;
    public bool FirmadaPorOrganizador => FirmaOrganizador is not null;
    public bool PendienteFirmaOrganizador => FirmadaPorAdministrador && !FirmadaPorOrganizador;

    public string EstadoFirma => !FirmadaPorAdministrador ? "BORRADOR"
                               : !FirmadaPorOrganizador ? "PENDIENTE_FIRMA_ORGANIZADOR"
                               : "FIRMADA";
    public string TipoActa => "RECEPCION";
}

public class ActaSalidaVM
{
    public int IdOrganizador { get; set; }
    public string IdActa { get; set; } = "";
    public string IdActaRecepcion { get; set; } = "";
    public string IdEvento { get; set; } = "";
    public string Evento { get; set; } = "";
    public string Espacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public string Organizador { get; set; } = "";
    public string ResponsableRecepcion { get; set; } = "Jorge Paredes (Infraestructura / Admin)";
    public string ResponsableEntrega { get; set; } = "";
    public DateTime FechaHoraRegistro { get; set; } = DateTime.Now;
    public string EstadoEspacio { get; set; } = "BUENO";
    public string EstadoEquipamientoFinal { get; set; } = "Mobiliario y equipos devueltos en orden";
    public bool HuboDanios { get; set; } = false;
    public string DetalleDanios { get; set; } = "";
    public int Puntaje { get; set; } = 5;
    public bool Vistado { get; set; } = true;
    public List<ItemActaInventarioVM> Inventario { get; set; } = new();
    public FirmaDigitalVM? FirmaAdministrador { get; set; }
    public FirmaDigitalVM? FirmaOrganizador { get; set; }

    public bool FirmadaPorAdministrador => FirmaAdministrador is not null;
    public bool FirmadaPorOrganizador => FirmaOrganizador is not null;
    public bool PendienteFirmaOrganizador => FirmadaPorAdministrador && !FirmadaPorOrganizador;

    public string EstadoFirma => !FirmadaPorAdministrador ? "BORRADOR"
                               : !FirmadaPorOrganizador ? "PENDIENTE_FIRMA_ORGANIZADOR"
                               : "FIRMADA";
    public string TipoActa => "SALIDA";
    public bool Conforme => !HuboDanios && Vistado;
}

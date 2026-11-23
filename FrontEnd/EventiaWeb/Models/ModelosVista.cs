using EventiaWeb.Data;

namespace EventiaWeb.Models;

// =====================================================================
// MODELOS DE VISTA (solo presentación - Laboratorio 9)
// Reflejan las entidades del backend Java (eventia-model) únicamente
// para poder mostrar datos de ejemplo en las pantallas. No contienen
// lógica de negocio: cuando se integren los servicios web, estos datos
// vendrán del backend.
// =====================================================================

public class EventoVM
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string Descripcion { get; set; } = "";
    public string TipoEvento { get; set; } = "";       // TipoEvento
    public string TipoModalidad { get; set; } = "";    // TipoModalidad
    public string Estado { get; set; } = "";           // TipoEstadoEvento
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

    // Campos para el Asistente IA de Búsqueda Semántica
    public int? MatchIa { get; set; }
    public string? MotivoIa { get; set; }

    public int PorcentajeOcupacion => Capacidad == 0 ? 0 : CantidadInscritos * 100 / Capacidad;
    public string Horario => $"{HoraInicio:HH\\:mm} - {HoraFin:HH\\:mm}";

    // Mismo criterio que sp_inscribir_evento: desde la hora de inicio ya no se puede inscribir.
    public bool YaComenzo => Fecha.ToDateTime(HoraInicio) <= DateTime.Now;
}

public class EspacioVM
{
    public int IdEspacio { get; set; }
    public string Nombre { get; set; } = "";
    public string TipoEspacio { get; set; } = "";      // TipoEspacio
    public string Ubicacion { get; set; } = "";
    public int CapacidadMaxima { get; set; }
    public string Oficina { get; set; } = "";
    public string Estado { get; set; } = "";           // TipoEstadoRecurso
    public List<ItemInventarioVM> Inventario { get; set; } = new();
    // Datos del bloqueo cuando Estado == "EN_MANTENIMIENTO"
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
    public string Estado { get; set; } = "";           // TipoEstadoRecurso
}


public class InscripcionVM
{
    public int IdInscripcion { get; set; }
    public string IdEvento { get; set; } = "";
    public DateTime FechaInscripcion { get; set; }
    public string Estado { get; set; } = "";           // TipoEstadoInscripcion
    public bool AsistioAlEvento { get; set; }
}

public class SolicitudVM
{
    public int IdAprobacion { get; set; }
    public string IdEvento { get; set; } = "";
    public string Organizador { get; set; } = "";
    public string Categoria { get; set; } = "";        // CategoriaUsuario
    public int NivelPrioridad { get; set; }
    public DateTime FechaEmision { get; set; }
    public string Estado { get; set; } = "";           // EstadoAprobacion
    public string TipoAprobacion { get; set; } = "";   // TipoAprobacion
    public bool TieneConflicto { get; set; }
    public int? PosicionListaEspera { get; set; }
    public DateTime? FechaRespuesta { get; set; }       // cuándo se aprobó o rechazó
    public string Responsable { get; set; } = "";      // quién decidió
    public string MotivoRechazo { get; set; } = "";
    public string Observacion { get; set; } = "";      // comentario opcional al aprobar

    // Datos del evento y del organizador tal como los devuelve la API (antes se buscaban en datos de ejemplo).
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

    // Ficha mínima del organizador para mostrar su puntaje en las bandejas.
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
    public string Estado { get; set; } = "";           // EstadoNotificacion
    public string Icono { get; set; } = "bi-bell";
    public string? IdEvento { get; set; }
    public string? Enlace { get; set; }
    public string Destino { get; set; } = "Asistente";  // perfil que la recibe
}

public class UsuarioVM
{
    public int IdUsuario { get; set; }
    public string CodigoPUCP { get; set; } = "";
    public string DocumentoIdentidad { get; set; } = "";
    public string Nombres { get; set; } = "";
    public string ApellidoPaterno { get; set; } = "";
    public string ApellidoMaterno { get; set; } = "";
    public string Oficina { get; set; } = "";          // solo si administra una
    public string Apellidos { get; set; } = "";
    public string Correo { get; set; } = "";
    public string Rol { get; set; } = "";
    public string TipoCuenta { get; set; } = "";       // PERSONA / ORGANIZACION_ESTUDIANTIL (la define el codigo: ORG#####)
    public string Categoria { get; set; } = "";        // CategoriaUsuario
    public string Estado { get; set; } = "";           // TipoEstado
    public DateTime UltimoAcceso { get; set; }
}






public class PonenteVM
{
    public int IdPonente { get; set; }
    public string Nombre { get; set; } = "";
    public string Afiliacion { get; set; } = "";
    public string Biografia { get; set; } = "";
}

// Artículo del catálogo maestro de equipamiento (tabla ARTICULO del script SQL).
// Alimenta el autocompletado del inventario de los espacios (RF-03).
public class ArticuloVM
{
    public int IdArticulo { get; set; }
    public string Nombre { get; set; } = "";
    public string Categoria { get; set; } = "";   // Audiovisual, Mobiliario, Cómputo, Climatización...
    public string Estado { get; set; } = "ACTIVO"; // TipoEstado
}

// Reputación del organizador (Organizador.rating y Organizador.tieneOportunidad del backend Java).
// La autoridad y el administrador la consultan antes de aprobar una solicitud (RF-08).
public class OrganizadorVM
{
    public int IdOrganizador { get; set; }
    public string Nombre { get; set; } = "";
    public string Categoria { get; set; } = "";       // CategoriaUsuario
    public string Cargo { get; set; } = "";
    public string Correo { get; set; } = "";
    public string Descripcion { get; set; } = "";
    public double Rating { get; set; } = 5.0;         // promedio 0 a 5 de las actas de salida
    public int ActasEvaluadas { get; set; }
    public bool TieneOportunidad { get; set; } = true; // visto bueno para volver a reservar
    public int EventosOrganizados { get; set; }
    public int EventosTerminados { get; set; }
    public int IncidentesRegistrados { get; set; }

    public int NivelPrioridad => Catalogos.NivelPrioridad(Categoria);

    // Casuística del puntaje cuando aún no hay actas de salida calificadas.
    public bool SinPuntaje => ActasEvaluadas == 0;
    public string TextoSinPuntaje => EventosTerminados == 0
        ? "Aún no tiene eventos terminados"
        : "Aún sin calificación de sus eventos";

    // Semáforo de reputación para que la decisión sea visual.
    public string ClaseRating => Rating >= 4.0 ? "text-success" : Rating >= 3.0 ? "text-warning" : "text-danger";

    public string TextoRating => ActasEvaluadas == 0
        ? "Sin historial de actas"
        : $"{Rating:0.0} / 5.0 ({ActasEvaluadas} acta{(ActasEvaluadas == 1 ? "" : "s")})";

    // Estrellas llenas, media y vacías para pintarlas en la interfaz.
    public int EstrellasLlenas => (int)Math.Floor(Rating);
    public bool TieneMediaEstrella => Rating - Math.Floor(Rating) >= 0.5;
    public int EstrellasVacias => 5 - EstrellasLlenas - (TieneMediaEstrella ? 1 : 0);
}

// Cuenta institucional PUCP tal como la devuelve el servidor al iniciar sesión.
// TipoCuenta: "PERSONA" o "ORGANIZACION_ESTUDIANTIL" (las agrupaciones tienen su propio correo @pucp.edu.pe).
// Cargo: texto que devuelve la API ("Alumna de pregrado", "Rector"...). Categoria: su equivalente en Eventia.
// AdministraOficina: dato de la BD de Eventia (no de la API): la persona está asignada a una oficina.
public record CuentaPucp(string Codigo, string Correo, string Nombre, string NombreCorto,
                         string TipoCuenta, string Cargo, string Categoria,
                         string Organizacion = "",
                         bool AdministraOficina = false, string Oficina = "",
                         int IdAsistente = 0, string RolMasAlto = "", string Token = "",
                         IReadOnlyList<string>? Roles = null)
{
    public bool EsOrganizacion => TipoCuenta == "ORGANIZACION_ESTUDIANTIL";
}

// Apariencia de cada rol (color, ícono y textos), como los tipos de usuario de PazCitas.
public record TemaRol(string Rol, string Clase, string Icono, string Titulo, string Descripcion,
                      string TextoBoton, string Saludo, string SubSaludo);


public sealed record RegistroAuditoriaVM(
    int IdRegistro, DateTime FechaHora, string Usuario, string Rol, string Accion,
    string IdEvento, string EstadoAnterior, string EstadoNuevo, string Motivo,
    string HashPrevio, string Hash, string NombreEvento = "");

// Evento ya realizado, con la asistencia real. Alimenta los reportes estadísticos
// (tasa de asistencia y ocupación de espacios). El aforo se calcula contra la
// capacidad máxima del espacio donde se realizó.
public class EventoRealizadoVM
{
    public string IdEvento { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string TipoEvento { get; set; } = "";       // TipoEvento
    public string Facultad { get; set; } = "";
    public string Espacio { get; set; } = "";
    public DateOnly Fecha { get; set; }
    public int Inscritos { get; set; }
    public int Asistentes { get; set; }

    public int TasaAsistencia => Inscritos == 0 ? 0 : (int)Math.Round(Asistentes * 100.0 / Inscritos);
}

// =====================================================================
// MODELOS PARA ACTAS DE ESPACIOS (Recepción / Entrada y Devolución / Salida)
// Reflejan pe.edu.pucp.eventia.model.acta (Acta, ActaDeRecepcion, ActaDeSalida)
// =====================================================================

public class ItemActaInventarioVM
{
    public int IdItem { get; set; }
    public string Nombre { get; set; } = "";
    public int CantidadEsperada { get; set; }
    public int CantidadVerificada { get; set; }
    public string Estado { get; set; } = "DISPONIBLE"; // DISPONIBLE, DANIADO, EN_MANTENIMIENTO
    public string Observacion { get; set; } = "";
}
// =====================================================================
// FIRMA DIGITAL DE UNA ACTA (RF-10 y RF-11)
// Cada acta lleva dos firmas: la del Administrador del espacio, que la
// genera y llena, y la del Organizador, que la revisa y firma en señal de
// conformidad. El código de verificación es un resumen SHA-256 del acta,
// el firmante y la fecha: si cambia cualquiera de ellos, cambia el código.
// =====================================================================
public class FirmaDigitalVM
{
    public string Firmante { get; set; } = "";
    public string Cargo { get; set; } = "";
    public DateTime FechaHora { get; set; }
    public string CodigoVerificacion { get; set; } = "";
    public string Observacion { get; set; } = ""; // descargo opcional del organizador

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
    public int IdOrganizador { get; set; }   // id del organizador (propiedad por id, no por nombre)
    public string IdActa { get; set; } = ""; // e.g. REC-EV-001
    public string IdEvento { get; set; } = "";
    public string Evento { get; set; } = "";
    public string Espacio { get; set; } = "";
    public string Ubicacion { get; set; } = "";
    public string Organizador { get; set; } = "";
    public string ResponsableEntrega { get; set; } = "Jorge Paredes (Infraestructura / Admin)";
    public string ResponsableRecepcion { get; set; } = "";
    public DateTime FechaHoraRegistro { get; set; } = DateTime.Now;
    public string EstadoEspacio { get; set; } = "BUENO"; // BUENO, REGULAR, MALO
    public bool MobiliarioCompleto { get; set; } = true;
    public string ObservacionesEntrega { get; set; } = "";
    public List<ItemActaInventarioVM> Inventario { get; set; } = new();

    // Firmas digitales: primero el Administrador, después el Organizador.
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
    public int IdOrganizador { get; set; }   // id del organizador (propiedad por id, no por nombre)
    public string IdActa { get; set; } = ""; // e.g. SAL-EV-001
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
    public int Puntaje { get; set; } = 5; // Calificación 0 a 5 al Organizador
    public bool Vistado { get; set; } = true; // Visto bueno para futuras reservas
    public List<ItemActaInventarioVM> Inventario { get; set; } = new();
    // Firmas digitales: primero el Administrador, después el Organizador.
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

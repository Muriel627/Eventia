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
    public string Nombres { get; set; } = "";
    public string Apellidos { get; set; } = "";
    public string Correo { get; set; } = "";
    public string Rol { get; set; } = "";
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

// Cuenta institucional PUCP tal como la devolvería la API de autenticación (simulada en el Lab 9).
// TipoCuenta: "PERSONA" o "ORGANIZACION_ESTUDIANTIL" (las agrupaciones tienen su propio correo @pucp.edu.pe).
// Cargo: texto que devuelve la API ("Alumna de pregrado", "Rector"...). Categoria: su equivalente en Eventia.
// AdministraOficina: dato de la BD de Eventia (no de la API): la persona está asignada a una oficina.
public record CuentaPucp(string Codigo, string Correo, string Nombre, string NombreCorto,
                         string TipoCuenta, string Cargo, string Categoria,
                         string Organizacion = "", bool Femenino = false,
                         bool AdministraOficina = false, string Oficina = "")
{
    public bool EsOrganizacion => TipoCuenta == "ORGANIZACION_ESTUDIANTIL";
}

// Apariencia de cada rol (color, ícono y textos), como los tipos de usuario de PazCitas.
public record TemaRol(string Rol, string Clase, string Icono, string Titulo, string Descripcion,
                      string TextoBoton, string Saludo, string SubSaludo);


public sealed record RegistroAuditoriaVM(
    int IdRegistro, DateTime FechaHora, string Usuario, string Rol, string Accion,
    string IdEvento, string EstadoAnterior, string EstadoNuevo, string Motivo,
    string HashPrevio, string Hash);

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

public class ActaRecepcionVM
{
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

    public string TipoActa => "RECEPCION";
}

public class ActaSalidaVM
{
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

    public string TipoActa => "SALIDA";
    public bool Conforme => !HuboDanios && Vistado;
}


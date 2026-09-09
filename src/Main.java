import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;

public class Main {
    public static void main(String[] args) {
//        System.out.println("=== INICIANDO PRUEBAS DE EVENTIA ===");
//
//        // 1. Crear Espacio
//        Espacio auditorio = new Espacio("ESP01", "Auditorio Principal", TipoEspacio.AUDITORIO, "Pabellón V", 200, "Proyector, Sistema de Sonido");
//
//        // 2. Crear Administrador, Organizador y Asistente
//        Administrador admin = new Administrador("12345678", "20201234", "Carlos", "Perez", "Gomez", "carlos@pucp.edu.pe", TipoEstado.ACTIVO, TipoUsuario.CARGOS_ADMINISTRATIVOS, "Jefe de Eventos", null, null);
//        Organizador orgDocente = new Organizador("87654321", "20195678", "Ana", "Torres", "Lopez", "ana@pucp.edu.pe", TipoEstado.ACTIVO, TipoUsuario.AUTORIDADES_UNIDAD_ACADEMICA, "Decana");
//        Organizador orgEstudiante = new Organizador("11223344", "20229988", "Luis", "Ruiz", "Diaz", "luis@pucp.edu.pe", TipoEstado.ACTIVO, TipoUsuario.ESTUDIANTE, "Presidente CF");
//        Asistente asistente = new Asistente("99887766", "20230001", "Maria", "Ramos", "Vega", "maria@pucp.edu.pe", TipoEstado.ACTIVO, TipoUsuario.ESTUDIANTE);
//
//        // 3. Crear Facultad y Unidad Académica
//        ArrayList<Espacio> listaEspaciosFacultad = new ArrayList<>();
//        listaEspaciosFacultad.add(auditorio);
//        Facultad facultadCiencias = new Facultad("FAC01", "Facultad de Ciencias e Ingeniería", admin, listaEspaciosFacultad, "555-1234", "https://facultad.pucp.edu.pe", "ciencias@pucp.edu.pe");
//
//        ArrayList<Facultad> listaFacultades = new ArrayList<>();
//        listaFacultades.add(facultadCiencias);
//        UnidadAcademica unidadAcademica = new UnidadAcademica(1, "Estudios Generales Ciencias", TipoUnidad.ESTUDIOS_GENERALES, TipoEstado.ACTIVO, listaFacultades, listaEspaciosFacultad, admin, "555-4321", "https://eeggcc.pucp.edu.pe", "eeggcc@pucp.edu.pe");
//
//        admin.setFacultadRelacionada(facultadCiencias);
//        admin.setUnidadRelacionada(unidadAcademica);
//
//        // 4. Crear Evento
//        Evento evento = new Evento("EVT01", "Feria de Ciencias 2026", "Exposición anual de proyectos", TipoEvento.FERIA, TipoModalidad.PRESENCIAL, TipoEstadoEvento.PENDIENTE,
//                new Date(), LocalTime.of(9, 0), LocalTime.of(18, 0), unidadAcademica, facultadCiencias, 0,
//                new ArrayList<>(), null, "https://feria.pucp.edu.pe", auditorio, orgDocente, new ArrayList<>());
//
//        // 5. Registrar Inscripción
//        Inscripcion inscripcion = new Inscripcion(new Date(), asistente);
//
//        // 6. Probar GestorEventos
//        GestorEventos gestorEventos = new GestorEventos();
//        gestorEventos.anadirEvento(evento);
//        gestorEventos.registrarInscripcion(evento, inscripcion);
//        gestorEventos.mostrarEventos();
//        gestorEventos.mostrarAsistentes("EVT01");
//
//        // 7. Probar GestorEspacios
//        GestorEspacios gestorEspacios = new GestorEspacios();
//        gestorEspacios.anadirEspacio(auditorio);
//        gestorEspacios.mostrarEspacios();
//
//        // 8. Probar resolución de conflicto de prioridad
//        ArrayList<Organizador> competidores = new ArrayList<>();
//        competidores.add(orgEstudiante);
//        competidores.add(orgDocente);
//        Organizador ganador = gestorEspacios.resolverConflictoPrioridad(competidores);
//        System.out.println("Ganador de conflicto por espacio: " + ganador.getNombres() + " " + ganador.getApellidoPaterno() + " (" + ganador.getTipoUsuario() + ")");
//
//        System.out.println("=== TODAS LAS PRUEBAS FINALIZADAS CON ÉXITO ===");
//    }
    }
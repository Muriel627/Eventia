package pe.edu.pucp.eventia.pruebas;

import pe.edu.pucp.eventia.bl.acta.ActaBL;
import pe.edu.pucp.eventia.bl.usuario.AdministradorBL;
import pe.edu.pucp.eventia.bl.usuario.AsistenteBL;
import pe.edu.pucp.eventia.bl.auditoria.AuditoriaBL;
import pe.edu.pucp.eventia.bl.usuario.AutoridadBL;
import pe.edu.pucp.eventia.bl.espacio.DireccionBL;
import pe.edu.pucp.eventia.bl.espacio.EspacioBL;
import pe.edu.pucp.eventia.bl.evento.EventoBL;
import pe.edu.pucp.eventia.bl.evento.InscripcionBL;
import pe.edu.pucp.eventia.bl.notificacion.NotificacionBL;
import pe.edu.pucp.eventia.bl.espacio.OficinaBL;
import pe.edu.pucp.eventia.bl.usuario.OrganizadorBL;
import pe.edu.pucp.eventia.bl.evento.SolicitudEventoBL;
import pe.edu.pucp.eventia.bl.usuario.UsuarioBL;
import pe.edu.pucp.eventia.bl.impl.acta.ActaBLImpl;
import pe.edu.pucp.eventia.bl.impl.usuario.AdministradorBLImpl;
import pe.edu.pucp.eventia.bl.impl.usuario.AsistenteBLImpl;
import pe.edu.pucp.eventia.bl.impl.auditoria.AuditoriaBLImpl;
import pe.edu.pucp.eventia.bl.impl.usuario.AutoridadBLImpl;
import pe.edu.pucp.eventia.bl.impl.espacio.DireccionBLImpl;
import pe.edu.pucp.eventia.bl.impl.espacio.EspacioBLImpl;
import pe.edu.pucp.eventia.bl.impl.evento.EventoBLImpl;
import pe.edu.pucp.eventia.bl.impl.evento.InscripcionBLImpl;
import pe.edu.pucp.eventia.bl.impl.notificacion.NotificacionBLImpl;
import pe.edu.pucp.eventia.bl.impl.espacio.OficinaBLImpl;
import pe.edu.pucp.eventia.bl.impl.usuario.OrganizadorBLImpl;
import pe.edu.pucp.eventia.bl.impl.evento.SolicitudEventoBLImpl;
import pe.edu.pucp.eventia.bl.impl.usuario.UsuarioBLImpl;
import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoEspacio;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.enums.TipoEvento;
import pe.edu.pucp.eventia.model.enums.TipoModalidad;
import pe.edu.pucp.eventia.model.espacio.Direccion;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.notificacion.Notificacion;
import pe.edu.pucp.eventia.model.usuario.Administrador;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.model.usuario.Autoridad;
import pe.edu.pucp.eventia.model.usuario.Organizador;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Recorrido completo de Eventia con datos de ejemplo, contra la base de datos real.
 *
 *  1. Estructura: direccion, oficina y espacio (con aforo 2).
 *  2. Perfiles: administrador de la oficina, autoridad, agrupacion estudiantil,
 *     un estudiante (no puede reservar) y dos asistentes.
 *  3. Login PUCP del organizador.
 *  4. Solicitud de evento -> PENDIENTE (aun no acepta inscripciones).
 *  5. Doble visto bueno: AUTORIDAD y luego ADMINISTRADOR del espacio -> APROBADO.
 *     5B. Profesor (nivel 3): un solo visto bueno, directo al ADMINISTRADOR del espacio -> APROBADO.
 *  6. Inscripciones: duplicado y aforo lleno rechazados.
 *  7. Casos de rechazo: estudiante sin permiso y autoridad que rechaza con motivo.
 *  8. Dia del evento: acta de recepcion y acta de salida con calificacion (0-5).
 *  9. Consecuencias: rating del organizador y perdida del visto bueno para reservar.
 * 10. Trazabilidad: auditoria y notificaciones.
 *
 * Se puede ejecutar varias veces: cada corrida usa codigos y correos nuevos.
 */
public class PruebaFlujoEventia {

    private static final String SUFIJO = String.valueOf(1000 + new Random().nextInt(9000));
    private static int pasos = 0;
    private static int fallos = 0;

    public static void main(String[] args) {
        ejecutar();
    }

    public static void ejecutar() {
        titulo("EVENTIA - FLUJO COMPLETO (corrida " + SUFIJO + ")");
        try {
            recorrido();
        } catch (Exception e) {
            fallos++;
            System.out.println("\n  [ERROR INESPERADO] " + e.getMessage());
            e.printStackTrace();
        }
        titulo("RESULTADO: " + pasos + " comprobaciones, " + fallos + " fallos");
    }

    private static void recorrido() throws Exception {
        DireccionBL direccionBL = new DireccionBLImpl();
        OficinaBL oficinaBL = new OficinaBLImpl();
        EspacioBL espacioBL = new EspacioBLImpl();
        AdministradorBL administradorBL = new AdministradorBLImpl();
        AutoridadBL autoridadBL = new AutoridadBLImpl();
        OrganizadorBL organizadorBL = new OrganizadorBLImpl();
        AsistenteBL asistenteBL = new AsistenteBLImpl();
        UsuarioBL usuarioBL = new UsuarioBLImpl();
        SolicitudEventoBL solicitudBL = new SolicitudEventoBLImpl();
        EventoBL eventoBL = new EventoBLImpl();
        InscripcionBL inscripcionBL = new InscripcionBLImpl();
        ActaBL actaBL = new ActaBLImpl();
        AuditoriaBL auditoriaBL = new AuditoriaBLImpl();
        NotificacionBL notificacionBL = new NotificacionBLImpl();

        // ------------------------------------------------------------------
        seccion("1. ESTRUCTURA: direccion, oficina y espacio");
        Direccion dae = direccionBL.save(new Direccion().setNombre("Direccion de Asuntos Estudiantiles " + SUFIJO));
        Oficina oficina = oficinaBL.save(new Oficina().setNombre("Oficina de Infraestructura " + SUFIJO)
                .setTelefonoAnexo("4512").setCorreoElectronico("infraestructura@pucp.edu.pe"));
        direccionBL.asignarOficina(dae.getIdDireccion(), oficina.getIdOficina());
        ok("Direccion '" + dae.getNombre() + "' con la oficina '" + oficina.getNombre() + "'");

        Espacio nuevoEspacio = new Espacio();
        nuevoEspacio.setNombre("Auditorio de Ingenieria " + SUFIJO);
        nuevoEspacio.setTipoEspacio(TipoEspacio.AUDITORIO);
        nuevoEspacio.setUbicacion("Pabellon V - 1er piso");
        nuevoEspacio.setCapacidadMaxima(2);                       // aforo pequeno para probar el limite
        nuevoEspacio.setOficinaResponsable(oficina);
        nuevoEspacio.setEstado(TipoEstadoRecurso.DISPONIBLE);
        Espacio auditorio = espacioBL.save(nuevoEspacio);
        verificar(auditorio != null && auditorio.getIdEspacio() > 0,
                "Espacio '" + auditorio.getNombre() + "' (aforo 2) de la oficina " + oficina.getIdOficina());

        // ------------------------------------------------------------------
        seccion("2. PERFILES");
        Administrador admin = administradorBL.crear(new Administrador(0, doc(1), codigo(1), "Rosa", "Quispe", "Luna",
                correo("rquispe"), TipoEstado.ACTIVO, CategoriaUsuario.CARGOS_ADMINISTRATIVOS,
                "Jefa de Infraestructura", oficina));
        ok("Administrador " + nombre(admin) + " -> encargado de la oficina duena del espacio");

        Autoridad autoridad = autoridadBL.crear(new Autoridad(0, doc(2), codigo(2), "Carlos", "Mendoza", "Rios",
                correo("cmendoza"), TipoEstado.ACTIVO, CategoriaUsuario.AUTORIDADES_UNIDAD_ACADEMICA));
        ok("Autoridad " + nombre(autoridad) + " -> da el primer visto bueno");

        Organizador agrupacion = organizadorBL.crear(new Organizador(0, doc(3), codigo(3), "Lucia", "Torres", "Vega",
                correo("ltorres"), TipoEstado.ACTIVO, CategoriaUsuario.AGRUPACION_ESTUDIANTIL,
                "Presidenta del Club de Programacion", 987654321, "Agrupacion estudiantil de la FCI"));
        ok("Organizador " + nombre(agrupacion) + " (AGRUPACION_ESTUDIANTIL: puede reservar)");

        Organizador estudiante = organizadorBL.crear(new Organizador(0, doc(4), codigo(4), "Diego", "Salas", "Paz",
                correo("dsalas"), TipoEstado.ACTIVO, CategoriaUsuario.ESTUDIANTE,
                "Estudiante", 912345678, "Estudiante sin permiso de reserva"));
        ok("Organizador " + nombre(estudiante) + " (ESTUDIANTE: NO puede reservar)");

        Organizador profesor = organizadorBL.crear(new Organizador(0, doc(8), codigo(8), "Jorge", "Huaman", "Leon",
                correo("jhuaman"), TipoEstado.ACTIVO, CategoriaUsuario.CARGOS_ACADEMICOS,
                "Profesor del curso de Programacion 3", 945612378, "Docente de la FCI"));
        ok("Organizador " + nombre(profesor) + " (CARGOS_ACADEMICOS, nivel 3: solo necesita al administrador)");

        Asistente ana = asistenteBL.crear(new Asistente(0, doc(5), codigo(5), "Ana", "Flores", "Rojas",
                correo("aflores"), TipoEstado.ACTIVO, CategoriaUsuario.ESTUDIANTE));
        Asistente bruno = asistenteBL.crear(new Asistente(0, doc(6), codigo(6), "Bruno", "Diaz", "Soto",
                correo("bdiaz"), TipoEstado.ACTIVO, CategoriaUsuario.ESTUDIANTE));
        Asistente carla = asistenteBL.crear(new Asistente(0, doc(7), codigo(7), "Carla", "Ramos", "Gil",
                correo("cramos"), TipoEstado.ACTIVO, CategoriaUsuario.ESTUDIANTE));
        ok("Asistentes: " + nombre(ana) + ", " + nombre(bruno) + ", " + nombre(carla));

        // ------------------------------------------------------------------
        seccion("3. LOGIN PUCP (la clave la valida la PUCP; Eventia guarda solo el hash del token)");
        Usuario sesion = usuarioBL.iniciarSesion(agrupacion.getCorreoElectronico(), "clave-PUCP");
        verificar(sesion.getTokenSesion() != null, "Sesion de " + sesion.getCorreoPUCP()
                + " | rol " + sesion.getCategoriaUsuario() + " | vence " + sesion.getFechaExpiracionSesion().toLocalTime());
        verificar(usuarioBL.validarSesion(sesion.getTokenSesion()) != null, "El token enviado por el front es valido");

        // ------------------------------------------------------------------
        seccion("4. SOLICITUD DE EVENTO");
        Evento solicitud = nuevoEvento("EV-" + SUFIJO + "-A", "Taller de Java con BD", TipoEvento.TALLER,
                auditorio, agrupacion, 10);
        solicitud.setRequisitos(new ArrayList<>(List.of("Traer laptop", "Conocimientos basicos de SQL")));
        Evento taller = solicitudBL.solicitarEvento(solicitud, autoridad.getIdAsistente());
        verificar(estado(eventoBL, taller) == TipoEstadoEvento.PENDIENTE,
                "Evento " + taller.getIdEvento() + " registrado en PENDIENTE y enviado a la autoridad");
        esperaError(() -> inscripcionBL.registrarInscripcion(ana, eventoBL.obtenerEventoPorId(taller.getIdEvento())),
                "Inscribirse a un evento PENDIENTE");

        // ------------------------------------------------------------------
        seccion("5. DOBLE VISTO BUENO (Autoridad -> Administrador del espacio)");
        List<RegistroAprobacion> bandejaAutoridad = solicitudBL.listarPendientesDe(autoridad.getIdAsistente());
        verificar(bandejaAutoridad.size() == 1, "Bandeja de la autoridad: " + bandejaAutoridad.size() + " solicitud(es)");
        int paso1 = bandejaAutoridad.get(0).getIdAprobacion();

        esperaError(() -> solicitudBL.aprobar(paso1, admin.getIdAsistente()),
                "Que el administrador apruebe una solicitud que le toca a la autoridad");
        solicitudBL.aprobar(paso1, autoridad.getIdAsistente());
        ok("Paso 1: la autoridad APROBO");
        verificar(estado(eventoBL, taller) == TipoEstadoEvento.PENDIENTE, "El evento sigue PENDIENTE (falta el paso 2)");

        List<RegistroAprobacion> bandejaAdmin = solicitudBL.listarPendientesDe(admin.getIdAsistente());
        verificar(bandejaAdmin.size() == 1, "El sistema envio el paso 2 al administrador de la oficina del espacio");
        solicitudBL.aprobar(bandejaAdmin.get(0).getIdAprobacion(), admin.getIdAsistente());
        verificar(estado(eventoBL, taller) == TipoEstadoEvento.APROBADO, "Paso 2: el administrador APROBO -> evento APROBADO");
        for (RegistroAprobacion ap : solicitudBL.listarAprobacionesDelEvento(taller.getIdEvento())) {
            System.out.println("        - " + ap.getTipoAprobacion() + ": " + ap.getEstadoAprobacion()
                    + " (responsable " + ap.getIdResponsable() + ")");
        }

        // ------------------------------------------------------------------
        seccion("5B. PROFESOR (nivel 3): un solo visto bueno, directo al Administrador del espacio");
        int pendientesAutoridadAntes = solicitudBL.listarPendientesDe(autoridad.getIdAsistente()).size();
        Evento clase = solicitudBL.solicitarEvento(nuevoEvento("EV-" + SUFIJO + "-P", "Clase magistral de BD",
                TipoEvento.CHARLA, auditorio, profesor, 11));
        verificar(estado(eventoBL, clase) == TipoEstadoEvento.PENDIENTE, "Evento " + clase.getIdEvento() + " del profesor en PENDIENTE");
        verificar(solicitudBL.listarPendientesDe(autoridad.getIdAsistente()).size() == pendientesAutoridadAntes,
                "La autoridad NO recibio la solicitud del profesor");
        List<RegistroAprobacion> bandejaAdminProfesor = solicitudBL.listarPendientesDe(admin.getIdAsistente());
        verificar(bandejaAdminProfesor.size() == 1, "La solicitud fue directo al administrador del espacio");
        solicitudBL.aprobar(bandejaAdminProfesor.get(0).getIdAprobacion(), admin.getIdAsistente());
        verificar(estado(eventoBL, clase) == TipoEstadoEvento.APROBADO, "El administrador APROBO -> evento del profesor APROBADO");
        verificar(solicitudBL.listarAprobacionesDelEvento(clase.getIdEvento()).size() == 1,
                "El evento del profesor tuvo un solo paso de aprobacion");

        // ------------------------------------------------------------------
        seccion("6. INSCRIPCIONES (aforo del auditorio: 2)");
        Evento tallerAprobado = eventoBL.obtenerEventoPorId(taller.getIdEvento());
        tallerAprobado.setEspacioEvento(auditorio);                // con su aforo cargado
        inscripcionBL.registrarInscripcion(ana, tallerAprobado);
        ok(nombre(ana) + " inscrita");
        esperaError(() -> inscripcionBL.registrarInscripcion(ana, tallerAprobado), "Inscribir dos veces a la misma persona");
        inscripcionBL.registrarInscripcion(bruno, tallerAprobado);
        ok(nombre(bruno) + " inscrito (aforo completo)");
        esperaError(() -> inscripcionBL.registrarInscripcion(carla, tallerAprobado), "Inscribirse con el aforo lleno");

        // ------------------------------------------------------------------
        seccion("7. CASOS DE RECHAZO");
        Evento charlaEstudiante = nuevoEvento("EV-" + SUFIJO + "-B", "Charla informal", TipoEvento.CHARLA,
                auditorio, estudiante, 12);
        esperaError(() -> solicitudBL.solicitarEvento(charlaEstudiante, autoridad.getIdAsistente()),
                "Que un ESTUDIANTE (sin permiso) reserve un espacio");

        Evento hackaton = solicitudBL.solicitarEvento(nuevoEvento("EV-" + SUFIJO + "-C", "Hackaton nocturna",
                TipoEvento.HACKATON, auditorio, agrupacion, 15), autoridad.getIdAsistente());
        int pasoHackaton = solicitudBL.listarPendientesDe(autoridad.getIdAsistente()).get(0).getIdAprobacion();
        esperaError(() -> solicitudBL.rechazar(pasoHackaton, autoridad.getIdAsistente(), " "), "Rechazar sin motivo");
        solicitudBL.rechazar(pasoHackaton, autoridad.getIdAsistente(), "El horario excede el permitido en el campus");
        verificar(estado(eventoBL, hackaton) == TipoEstadoEvento.RECHAZADO,
                "La autoridad rechazo con motivo -> evento " + hackaton.getIdEvento() + " RECHAZADO");

        // ------------------------------------------------------------------
        seccion("8. DIA DEL EVENTO: actas de recepcion y de salida");
        ActaDeRecepcion recepcion = new ActaDeRecepcion();
        recepcion.setIdActa("REC-" + taller.getIdEvento());
        recepcion.setEvento(tallerAprobado);
        recepcion.setEstadoEspacio("BUENO");
        recepcion.setMobiliarioCompleto(true);
        recepcion.setObservacionesEntrega("Se entrega con proyector y 40 sillas");
        actaBL.registrarActaRecepcion(recepcion);
        ok("Acta de recepcion " + recepcion.getIdActa() + " (espacio entregado en buen estado)");

        tallerAprobado.setOrganizador(agrupacion);
        ActaDeSalida salida = new ActaDeSalida();
        salida.setIdActa("SAL-" + taller.getIdEvento());
        salida.setEvento(tallerAprobado);
        salida.setEstadoEspacio("REGULAR");
        salida.setEstadoEquipamientoFinal("Proyector con el cable danado");
        salida.setHuboDanios(true);
        salida.setDetalleDanios("Cable HDMI roto y 2 sillas rayadas");
        salida.setPuntaje(2);
        salida.setVistado(false);                                  // sin visto bueno por los danos
        ActaDeSalida actaInvalida = new ActaDeSalida();
        actaInvalida.setIdActa("SAL-INVALIDA-" + SUFIJO);
        actaInvalida.setEvento(tallerAprobado);
        actaInvalida.setPuntaje(9);
        esperaError(() -> actaBL.registrarActaSalida(actaInvalida), "Calificar con 9 (la escala es de 0 a 5)");
        actaBL.registrarActaSalida(salida);
        ok("Acta de salida " + salida.getIdActa() + ": puntaje 2/5, con danos, SIN visto bueno");

        // ------------------------------------------------------------------
        seccion("9. CONSECUENCIAS PARA EL ORGANIZADOR");
        double rating = actaBL.obtenerRatingOrganizador(agrupacion.getIdAsistente());
        verificar(rating == 2.0, "Rating del organizador (promedio de sus actas de salida): " + rating);
        verificar(!organizadorBL.obtenerPorId(agrupacion.getIdAsistente()).isTieneOportunidad(),
                "El organizador perdio el visto bueno para reservar");
        esperaError(() -> solicitudBL.solicitarEvento(nuevoEvento("EV-" + SUFIJO + "-D", "Feria de clubes",
                        TipoEvento.FERIA, auditorio, agrupacion, 20), autoridad.getIdAsistente()),
                "Que un organizador sin visto bueno solicite otro evento");

        // ------------------------------------------------------------------
        seccion("10. TRAZABILIDAD");
        List<RegistroAuditoria> bitacora = auditoriaBL.listarAuditorias();
        System.out.println("    Acciones registradas en la bitacora de auditoria:");
        for (int i = 0; i < Math.min(6, bitacora.size()); i++) {
            RegistroAuditoria r = bitacora.get(i);
            System.out.println("        - " + r.getAccionRealizada() + " | " + r.getMotivo());
        }
        List<Notificacion> avisos = notificacionBL.listarPorUsuario(agrupacion.getIdAsistente());
        System.out.println("    Notificaciones recibidas por " + nombre(agrupacion) + ":");
        for (Notificacion n : avisos) {
            System.out.println("        - " + n.getAsunto() + ": " + n.getMensaje());
        }
        verificar(avisos.size() >= 3, "El organizador recibio " + avisos.size() + " notificaciones");

        usuarioBL.cerrarSesion(sesion.getIdUsuario());
        verificar(usuarioBL.validarSesion(sesion.getTokenSesion()) == null, "Cierre de sesion: el token ya no sirve");
    }

    // ------------------------------------------------------------------
    // Datos de ejemplo (unicos por corrida)
    // ------------------------------------------------------------------
    private static String doc(int n) {
        return "7" + SUFIJO + String.format("%03d", n);
    }

    private static String codigo(int n) {
        return "2" + SUFIJO + String.format("%03d", n);    // 8 caracteres, como el codigo PUCP
    }

    private static String correo(String usuario) {
        return usuario + "." + SUFIJO + "@pucp.edu.pe";
    }

    private static Evento nuevoEvento(String id, String nombre, TipoEvento tipo, Espacio espacio,
                                      Organizador organizador, int diasDesdeHoy) {
        return new Evento(id, nombre, "Evento de prueba de Eventia", tipo, TipoModalidad.PRESENCIAL,
                LocalDate.now().plusDays(diasDesdeHoy), LocalTime.of(16, 0), LocalTime.of(18, 0),
                0, new ArrayList<>(), espacio, organizador);
    }

    /** Estado del evento leido de la BD (no del objeto en memoria). */
    private static TipoEstadoEvento estado(EventoBL eventoBL, Evento evento) throws Exception {
        return eventoBL.obtenerEventoPorId(evento.getIdEvento()).getTipoEstadoEvento();
    }

    private static String nombre(Asistente a) {
        return a.getNombres() + " " + a.getApellidoPaterno() + " (id " + a.getIdAsistente() + ")";
    }

    // ------------------------------------------------------------------
    // Salida por consola
    // ------------------------------------------------------------------
    private interface Accion {
        void ejecutar() throws Exception;
    }

    private static void esperaError(Accion accion, String intento) {
        pasos++;
        try {
            accion.ejecutar();
            fallos++;
            System.out.println("  [FALLO]  Se permitio: " + intento);
        } catch (Exception e) {
            System.out.println("  [OK]     Bloqueado: " + intento + "\n             -> " + e.getMessage());
        }
    }

    private static void verificar(boolean condicion, String mensaje) {
        pasos++;
        if (condicion) {
            System.out.println("  [OK]     " + mensaje);
        } else {
            fallos++;
            System.out.println("  [FALLO]  " + mensaje);
        }
    }

    private static void ok(String mensaje) {
        verificar(true, mensaje);
    }

    private static void seccion(String texto) {
        System.out.println("\n>> " + texto);
    }

    private static void titulo(String texto) {
        System.out.println("\n==================================================================");
        System.out.println("  " + texto);
        System.out.println("==================================================================");
    }
}
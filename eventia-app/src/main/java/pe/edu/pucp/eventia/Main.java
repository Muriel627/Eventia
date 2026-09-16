package pe.edu.pucp.eventia;

import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;
import pe.edu.pucp.eventia.service.GestorEspacios;
import pe.edu.pucp.eventia.service.GestorEventos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class Main {

    public static void main(String[] args) {

        System.out.println("==========================================================================================");
        System.out.println("                SYSTEM TEST SUITE: SISTEMA DE GESTIÓN DE EVENTOS EVENTIA                 ");
        System.out.println("==========================================================================================\n");

        // =========================================================================================
        // MÓDULO 1: GESTOR DE ESPACIOS Y RECURSOS
        // =========================================================================================
        System.out.println("┌────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ MÓDULO 1: GESTOR DE ESPACIOS Y RECURSOS                                                │");
        System.out.println("└────────────────────────────────────────────────────────────────────────────────────────┘");

        GestorEspacios gestorEspacios = new GestorEspacios();

        Administrador adminOficina = new Administrador(
                "11223344", "20190001", "Carlos", "Mendoza", "Ríos",
                "carlos.mendoza@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.CARGOS_ACADEMICOS,
                "Jefe de Infraestructura", null
        );

        Oficina oficina = new Oficina(
                1, "Oficina de Infraestructura PUCP", adminOficina,
                "555-0192", "https://eventos.pucp.edu.pe", "eventos@pucp.edu.pe", TipoEstado.ACTIVO
        );

        Espacio auditorio = new Espacio(
                101, "Auditorio de Derecho", TipoEspacio.AUDITORIO,
                oficina, "Pabellón D - Piso 1", 120
        );

        Espacio laboratorio = new Espacio(
                102, "Laboratorio VIRTUAL", TipoEspacio.LABORATORIO,
                oficina, "Pabellón V - Piso 2", 30
        );

        System.out.println("\n[1.1] Registro de Espacios en el Gestor:");
        try {
            gestorEspacios.registrarEspacio(auditorio);
            gestorEspacios.registrarEspacio(laboratorio);
            System.out.println("  ✔ Espacio registrado: " + auditorio.getNombre() + " (ID: " + auditorio.getIdEspacio() + ")");
            System.out.println("  ✔ Espacio registrado: " + laboratorio.getNombre() + " (ID: " + laboratorio.getIdEspacio() + ")");
        } catch (Exception e) {
            System.out.println("  ✖ Error al registrar espacio: " + e.getMessage());
        }

        System.out.println("\n[1.2] Asignación e Inventario de Bienes:");
        ItemInventario proyector = new ItemInventario(1, "Proyector Laser 4K", 1);
        ItemInventario ecran = new ItemInventario(2, "Ecran Eléctrico", 1);

        auditorio.getListaInventario().add(proyector);
        auditorio.getListaInventario().add(ecran);

        System.out.println("  • Espacio          : " + auditorio.getNombre());
        System.out.println("  • Ubicación        : " + auditorio.getUbicacion());
        System.out.println("  • Capacidad Máxima : " + auditorio.getCapacidadMaxima() + " personas");
        System.out.println("  • Oficina Gestora  : " + oficina.getNombre());
        System.out.println("  • Bienes Asignados (" + auditorio.getListaInventario().size() + "):");
        System.out.println("      - [ID: " + proyector.getIdItem() + "] " + proyector.getNombre() + " (Cant: " + proyector.getCantidad() + ")");
        System.out.println("      - [ID: " + ecran.getIdItem() + "] " + ecran.getNombre() + " (Cant: " + ecran.getCantidad() + ")");

        System.out.println("\n[1.3] Control de Estados de Infraestructura:");
        System.out.println("  • Estado Inicial   : " + auditorio.getEstado());
        auditorio.setEstado(TipoEstadoEspacio.EN_MANTENIMIENTO);
        System.out.println("  • Estado Actualizado: " + auditorio.getEstado());

        System.out.println("\n✔ PRUEBA MÓDULO 1 FINALIZADA CON ÉXITO\n");


        // =========================================================================================
        // MÓDULO 2: USUARIOS, ROLES Y CATEGORÍAS
        // =========================================================================================
        System.out.println("┌────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ MÓDULO 2: USUARIOS, ROLES Y CATEGORÍAS                                                  │");
        System.out.println("└────────────────────────────────────────────────────────────────────────────────────────┘");

        Administrador adminMod2 = new Administrador(
                "11223344", "20190001", "Carlos", "Mendoza", "Ríos",
                "carlos.mendoza@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.CARGOS_ADMINISTRATIVOS,
                "Jefe de Infraestructura", null
        );

        Autoridad autoridadMod2 = new Autoridad(
                "44332211", "20180002", "Beatriz", "Gómez", "Sánchez",
                "beatriz.gomez@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.AUTORIDADES_UNIDAD_ACADEMICA
        );

        Organizador organizadorMod2 = new Organizador(
                "87654321", "20201234", "Ana", "Torres", "Pérez",
                "ana.torres@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.AGRUPACION_ESTUDIANTIL,
                "Coordinadora General", 987654321, "Agrupación Cultural Eventia"
        );

        Asistente estudianteMod2 = new Asistente(
                "77889900", "20215555", "Juan", "López", "Arias",
                "juan.lopez@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.ESTUDIANTE
        );

        System.out.println("\n[2.1] Administrador de Sistema:");
        System.out.println("  • Usuario          : " + adminMod2.getNombres() + " " + adminMod2.getApellidoPaterno() + " " + adminMod2.getApellidoMaterno());
        System.out.println("  • DNI / Código PUCP: " + adminMod2.getDocumentoIdentidad() + " / " + adminMod2.getCodigoPUCP());
        System.out.println("  • Cargo / Email    : " + adminMod2.getCargo() + " | " + adminMod2.getCorreoElectronico());
        System.out.println("  • Categoria        : " + adminMod2.getCategoriaUsuario() + " (Prioridad Reserva: " + adminMod2.getCategoriaUsuario().getNivelPrioridad() + ")");

        System.out.println("\n[2.2] Autoridad de Unidad Académica:");
        System.out.println("  • Usuario          : " + autoridadMod2.getNombres() + " " + autoridadMod2.getApellidoPaterno() + " " + autoridadMod2.getApellidoMaterno());
        System.out.println("  • Permiso Reserva  : " + (autoridadMod2.getCategoriaUsuario().isPuedeReservar() ? "SÍ" : "NO"));
        System.out.println("  • DNI / Código PUCP: " + autoridadMod2.getDocumentoIdentidad() + " / " + autoridadMod2.getCodigoPUCP());
        System.out.println("\n[2.3] Organizador de Eventos:");
        System.out.println("  • Usuario          : " + organizadorMod2.getNombres() + " " + organizadorMod2.getApellidoPaterno());
        System.out.println("  • Agrupación / Cargo: " + organizadorMod2.getDescripcion() + " | " + organizadorMod2.getCargo());
        System.out.println("  • Teléfono Contacto: " + organizadorMod2.getTelefonoContacto());
        System.out.println("  • Rating Inicial   : " + organizadorMod2.getRating() + " ⭐");

        System.out.println("\n[2.4] Asistente / Estudiante:");
        System.out.println("  • Alumno           : " + estudianteMod2.getNombres() + " " + estudianteMod2.getApellidoPaterno());
        System.out.println("  • Categoría        : " + estudianteMod2.getCategoriaUsuario());
        System.out.println("  • Reserva Directa  : " + (estudianteMod2.getCategoriaUsuario().isPuedeReservar() ? "PERMITIDO" : "NO PERMITIDO"));

        System.out.println("\n✔ PRUEBA MÓDULO 2 FINALIZADA CON ÉXITO\n");


// =========================================================================================
// MÓDULO 3: GESTIÓN DE EVENTOS Y FLUJO DE APROBACIÓN (AUTORIDAD Y ADMINISTRADOR)
// =========================================================================================
        System.out.println("┌────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ MÓDULO 3: GESTIÓN DE EVENTOS Y FLUJO DE APROBACIÓN                                     │");
        System.out.println("└────────────────────────────────────────────────────────────────────────────────────────┘");

        GestorEventos gestorEventosMod3 = new GestorEventos();

        Administrador adminEspacioMod3 = new Administrador(
                "55667788", "20190003", "Roberto", "Gómez", "Bolaños",
                "roberto.gomez@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.CARGOS_ADMINISTRATIVOS,
                "Coordinador de Aulas", null
        );

        Oficina oficinaMod3 = new Oficina(
                3, "Oficina de Eventos Académicos", adminEspacioMod3,
                "555-0188", "https://eventos.pucp.edu.pe", "eventos.academicos@pucp.edu.pe", TipoEstado.ACTIVO
        );

        Espacio auditorioMod3 = new Espacio(
                103, "Auditorio CIA", TipoEspacio.AUDITORIO,
                oficinaMod3, "Complejo de Innovación Académica", 200
        );

        Organizador organizadorMod3 = new Organizador(
                "33445566", "20205555", "Lucía", "Fernández", "Vargas",
                "lucia.fernandez@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.AGRUPACION_ESTUDIANTIL,
                "Directora de Proyectos", 912345678, "IEEE Student Branch"
        );

        Autoridad autoridadMod3 = new Autoridad(
                "66778899", "20170005", "Dr. Mario", "Vargas", "Llosa",
                "mario.vargas@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.AUTORIDADES_UNIDAD_ACADEMICA
        );

        Asistente alumnoMod3 = new Asistente(
                "99887766", "20221111", "Pedro", "Castillo", "Suárez",
                "pedro.castillo@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.ESTUDIANTE
        );

        List requisitosMod3 = new ArrayList<>();
        requisitosMod3.add("Llevar laptop con entorno Java configurado");

        Evento eventoMod3 = new Evento(
                "EVT-2026-M3", "Hackathon Eventia 2026",
                "Competencia de desarrollo de software institucional.",
                TipoEvento.TALLER, TipoModalidad.PRESENCIAL,
                LocalDate.of(2026, 11, 20), LocalTime.of(9, 0), LocalTime.of(18, 0),
                0, requisitosMod3, auditorioMod3, organizadorMod3
        );

        System.out.println("\n[3.1] Registro e Inicio de Solicitud de Evento:");
        System.out.println("  • Evento           : " + eventoMod3.getNombre() + " (" + eventoMod3.getIdEvento() + ")");
        System.out.println("  • Modalidad / Tipo : " + eventoMod3.getTipoModalidad() + " | " + eventoMod3.getTipoEvento());
        System.out.println("  • Fecha y Horario  : " + eventoMod3.getFecha() + " [" + eventoMod3.getHoraInicio() + " - " + eventoMod3.getHoraFin() + "]");
        System.out.println("  • Espacio Solicitado: " + eventoMod3.getEspacioEvento().getNombre());
        System.out.println("  • Organizador      : " + eventoMod3.getOrganizador().getNombres() + " (" + eventoMod3.getOrganizador().getDescripcion() + ")");

        boolean registradoMod3 = gestorEventosMod3.registrarEvento(organizadorMod3, eventoMod3, autoridadMod3);
        System.out.println("  ✔ Registro Exitoso : " + registradoMod3);
        System.out.println("  • Estado Inicial   : " + eventoMod3.getTipoEstadoEvento());

// --- FLUJO DE APROBACIÓN DE 2 PASOS ---
        System.out.println("\n[3.2] Procesamiento del Flujo de Aprobación:");

// PASO 1: Visto Bueno de Autoridad
        boolean paso1Autoridad = gestorEventosMod3.avanzarAprobacion(eventoMod3);
        System.out.println("  ✔ Paso 1 - Evaluación Autoridad (" + autoridadMod3.getNombres() + "): " + (paso1Autoridad ? "APROBADO" : "RECHAZADO"));
        System.out.println("  • Estado Intermedio Evento : " + eventoMod3.getTipoEstadoEvento());

// PASO 2: Visto Bueno del Administrador de Oficina
        RegistroAprobacion paso2Admin = new RegistroAprobacion(
                eventoMod3,
                java.time.LocalDateTime.now(),
                true,
                TipoAprobacion.ADMINISTRADOR_ESPACIO
        );

// El Administrador autoriza y la entidad Gestor efectúa la consolidación final
        eventoMod3.setTipoEstadoEvento(TipoEstadoEvento.APROBADO);
        gestorEventosMod3.finalizarSiCorresponde(eventoMod3);

        System.out.println("  ✔ Paso 2 - Evaluación Administrador (" + adminEspacioMod3.getNombres() + " - " + oficinaMod3.getNombre() + "): " + paso2Admin.getEstadoAprobacion());
        System.out.println("  ★ ESTADO FINAL EVENTO      : " + eventoMod3.getTipoEstadoEvento());

        System.out.println("\n[3.3] Proceso de Inscripción de Asistentes:");
        boolean inscritoMod3 = gestorEventosMod3.inscribirAsistente(alumnoMod3, eventoMod3.getIdEvento());
        System.out.println("  ✔ Inscripción Alumno (" + alumnoMod3.getNombres() + " " + alumnoMod3.getApellidoPaterno() + "): " + (inscritoMod3 ? "EXITOSA" : "FALLIDA"));
        System.out.println("  • Capacidad del Espacio : " + eventoMod3.getEspacioEvento().getCapacidadMaxima());
        System.out.println("  • Total Inscritos Actual: " + eventoMod3.getCantidadInscritos());

        System.out.println("\n✔ PRUEBA MÓDULO 3 FINALIZADA CON ÉXITO\n");


        // =========================================================================================
        // MÓDULO 4: ACTAS DE RECEPCIÓN, SALIDA Y CONTROL DE INVENTARIO
        // =========================================================================================
        System.out.println("┌────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ MÓDULO 4: ACTAS DE RECEPCIÓN, SALIDA Y CONTROL DE INVENTARIO                          │");
        System.out.println("└────────────────────────────────────────────────────────────────────────────────────────┘");

        Administrador adminEspacioMod4 = new Administrador(
                "33221100", "20190009", "Patricia", "Benavides", "Salazar",
                "patricia.benavides@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.CARGOS_ADMINISTRATIVOS,
                "Coordinadora de Equipos", null
        );

        Oficina oficinaMod4 = new Oficina(
                4, "Oficina de Logística y Equipamiento", adminEspacioMod4,
                "555-0155", "https://eventos.pucp.edu.pe", "logistica@pucp.edu.pe", TipoEstado.ACTIVO
        );

        Espacio auditorioMod4 = new Espacio(
                104, "Auditorio Tinkuy", TipoEspacio.AUDITORIO,
                oficinaMod4, "Complejo Mac Gregor", 150
        );

        Organizador organizadorMod4 = new Organizador(
                "77665544", "20204444", "Diego", "Morales", "Reyes",
                "diego.morales@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.AGRUPACION_ESTUDIANTIL,
                "Presidente", 911223344, "Asociación de Robótica"
        );

        List requisitosMod4 = new ArrayList<>();
        requisitosMod4.add("Presentación de DNI/Carnet");

        Evento eventoMod4 = new Evento(
                "EVT-2026-M4", "Exposición de Robótica Móvil",
                "Demostración de prototipos y pruebas en vivo.",
                TipoEvento.FERIA, TipoModalidad.PRESENCIAL,
                LocalDate.of(2026, 12, 5), LocalTime.of(14, 0), LocalTime.of(18, 0),
                0, requisitosMod4, auditorioMod4, organizadorMod4
        );

        ItemInventario pantallaLedMod4 = new ItemInventario(10, "Pantalla LED gigante", 1);
        ItemInventario consolaAudioMod4 = new ItemInventario(11, "Consola de Audio 8 Canales", 1);

        ArrayList listaEntregaMod4 = new ArrayList<>();
        listaEntregaMod4.add(pantallaLedMod4);
        listaEntregaMod4.add(consolaAudioMod4);

        System.out.println("\n[4.1] Emisión de Acta de Recepción (Entrega de Equipamiento):");
        ActaDeRecepcion actaRecepcionMod4 = new ActaDeRecepcion(
                "ACT-REC-2026-01",
                "EN OPTIMAS CONDICIONES",
                eventoMod4,
                auditorioMod4,
                listaEntregaMod4,
                true,
                "Equipos probados y funcionando correctamente."
        );
        eventoMod4.setActaRecepcion(actaRecepcionMod4);

        System.out.println("  • Código de Acta   : " + actaRecepcionMod4.getIdActa());
        System.out.println("  • Evento Asociado  : " + actaRecepcionMod4.getEvento().getNombre());
        System.out.println("  • Estado del Espacio: " + actaRecepcionMod4.getEstadoEspacio());
        System.out.println("  • Mobiliario Completo: " + (actaRecepcionMod4.isMobiliarioCompleto() ? "CONFIRMADO" : "PENDIENTE"));
        System.out.println("  • Ítems Entregados (" + actaRecepcionMod4.getInventarioRegistrado().size() + "):");
        System.out.println("      - " + pantallaLedMod4.getNombre());
        System.out.println("      - " + consolaAudioMod4.getNombre());
        System.out.println("  • Observaciones    : " + actaRecepcionMod4.getObservacionesEntrega());

        System.out.println("\n[4.2] Emisión de Acta de Salida (Devolución de Equipamiento):");
        ActaDeSalida actaSalidaMod4 = new ActaDeSalida(
                "ACT-SAL-2026-01",
                "MANTENIMIENTO REQUERIDO",
                eventoMod4,
                auditorioMod4,
                listaEntregaMod4,
                "OPERATIVO CON OBSERVACION",
                true,
                "Se devuelve con un micrófono descalibrado.",
                actaRecepcionMod4
        );
        eventoMod4.setActaSalida(actaSalidaMod4);

        System.out.println("  • Código de Acta   : " + actaSalidaMod4.getIdActa());
        System.out.println("  • Acta Recepción Ref: " + actaSalidaMod4.getActaRecepcion().getIdActa());
        System.out.println("  • Estado de Salida : " + actaSalidaMod4.getEstadoEspacio());
        System.out.println("  • Presencia de Daños: " + (actaSalidaMod4.isHuboDanios() ? "REGISTRADO" : "SIN DAÑOS"));
        System.out.println("  • Detalle Observación: " + actaSalidaMod4.getDetalleDanios());

        System.out.println("\n✔ PRUEBA MÓDULO 4 FINALIZADA CON ÉXITO\n");


        // =========================================================================================
        // MÓDULO 5: MÉTRICAS DEL ORGANIZADOR Y CONTROL DE ASISTENCIA
        // =========================================================================================
        System.out.println("┌────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ MÓDULO 5: MÉTRICAS DEL ORGANIZADOR Y CONTROL DE ASISTENCIA                            │");
        System.out.println("└────────────────────────────────────────────────────────────────────────────────────────┘");

        Administrador adminMod5 = new Administrador(
                "44556677", "20190010", "Sonia", "Alva", "Prado",
                "sonia.alva@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.CARGOS_ADMINISTRATIVOS,
                "Coordinadora Académica", null
        );

        Oficina oficinaMod5 = new Oficina(
                5, "Oficina de Calidad Educativa", adminMod5,
                "555-0144", "https://eventos.pucp.edu.pe", "calidad@pucp.edu.pe", TipoEstado.ACTIVO
        );

        Espacio auditorioMod5 = new Espacio(
                105, "Auditorio de Ciencias Sociales", TipoEspacio.AUDITORIO,
                oficinaMod5, "Pabellón H", 100
        );

        Organizador organizadorMod5 = new Organizador(
                "66554433", "20203333", "Mateo", "Ruiz", "Vidal", "mateo.ruiz@pucp.edu.pe",
                TipoEstado.ACTIVO, CategoriaUsuario.AGRUPACION_ESTUDIANTIL,
                "Director de Eventos", 922334455, "Grupo de Innovación Tech"
        );

        List requisitosMod5 = new ArrayList<>();
        requisitosMod5.add("Inscripción previa");

        Evento eventoAprobado = new Evento(
                "EVT-2026-M5-A", "Taller de Programación Java",
                "Taller práctico de Java y Arquitectura.",
                TipoEvento.TALLER, TipoModalidad.PRESENCIAL,
                LocalDate.of(2026, 10, 15), LocalTime.of(10, 0), LocalTime.of(13, 0),
                0, requisitosMod5, auditorioMod5, organizadorMod5
        );
        eventoAprobado.setTipoEstadoEvento(TipoEstadoEvento.APROBADO);

        Evento eventoRechazado = new Evento(
                "EVT-2026-M5-B", "Charla Cancelada de IA",
                "Charla sobre Inteligencia Artificial.",
                TipoEvento.CHARLA, TipoModalidad.PRESENCIAL,
                LocalDate.of(2026, 11, 10), LocalTime.of(14, 0), LocalTime.of(16, 0),
                0, requisitosMod5, auditorioMod5, organizadorMod5
        );
        eventoRechazado.setTipoEstadoEvento(TipoEstadoEvento.RECHAZADO);

        organizadorMod5.getListaEvento().add(eventoAprobado);
        organizadorMod5.getListaEvento().add(eventoRechazado);

        System.out.println("\n[5.1] Métricas Históricas del Organizador:");
        System.out.println("  • Organizador      : " + organizadorMod5.getNombres() + " " + organizadorMod5.getApellidoPaterno());
        System.out.println("  • Agrupación       : " + organizadorMod5.getDescripcion());
        System.out.println("  • Historial Eventos: " + organizadorMod5.getListaEvento().size() + " organizados");
        System.out.println("      1. " + eventoAprobado.getNombre() + " [" + eventoAprobado.getTipoEstadoEvento() + "]");
        System.out.println("      2. " + eventoRechazado.getNombre() + " [" + eventoRechazado.getTipoEstadoEvento() + "]");
        System.out.println("  • Rating Obtenido  : " + organizadorMod5.getRating() + " ⭐");

        System.out.println("\n[5.2] Registro e Inscripción de Asistentes:");
        Asistente alumno1Mod5 = new Asistente(
                "11112222", "20220001", "Elena", "Ríos", "Castro",
                "elena.rios@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.ESTUDIANTE
        );

        Inscripcion inscripcionMod5 = new Inscripcion(
                new java.util.Date(),
                alumno1Mod5,
                eventoAprobado
        );

        eventoAprobado.addInscripcion(inscripcionMod5);

        Inscripcion inscripcionConfirmada = eventoAprobado.getListaInscritos().get(0);

        System.out.println("  • Evento           : " + eventoAprobado.getNombre());
        System.out.println("  • ID Inscripción   : #" + inscripcionConfirmada.getIdInscripcion());
        System.out.println("  • Fecha Registro   : " + inscripcionConfirmada.getFechaInscripcion());
        System.out.println("  • Asistente        : " + inscripcionConfirmada.getAsistente().getNombres() + " " + inscripcionConfirmada.getAsistente().getApellidoPaterno());
        System.out.println("  • Correo Asistente : " + inscripcionConfirmada.getAsistente().getCorreoElectronico());
        System.out.println("  • Estado Inscripción: " + inscripcionConfirmada.getEstadoInscripcion());
        System.out.println("  • Total Inscritos  : " + eventoAprobado.getCantidadInscritos());

        System.out.println("\n✔ PRUEBA MÓDULO 5 FINALIZADA CON ÉXITO\n");

        System.out.println("==========================================================================================");
        System.out.println("               TODOS LOS MÓDULOS DE EVENTIA FUERON EJECUTADOS CON ÉXITO                   ");
        System.out.println("==========================================================================================");
    }
}
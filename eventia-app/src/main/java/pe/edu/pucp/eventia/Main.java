package pe.edu.pucp.eventia;

import pe.edu.pucp.eventia.bl.ActaBL;
import pe.edu.pucp.eventia.bl.AuditoriaBL;
import pe.edu.pucp.eventia.bl.RegistroAprobacionBL;
import pe.edu.pucp.eventia.bl.impl.ActaBLImpl;
import pe.edu.pucp.eventia.bl.impl.AuditoriaBLImpl;
import pe.edu.pucp.eventia.bl.impl.RegistroAprobacionBLImpl;
import pe.edu.pucp.eventia.model.Usuario;
import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import pe.edu.pucp.eventia.model.enums.*;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.usuario.Administrador;
import pe.edu.pucp.eventia.model.usuario.Organizador;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        imprimirEncabezadoGeneral();

        // Instanciación de las capas de Lógica de Negocio (*BL)
        ActaBL actaBL = new ActaBLImpl();
        RegistroAprobacionBL aprobacionBL = new RegistroAprobacionBLImpl();
        AuditoriaBL auditoriaBL = new AuditoriaBLImpl();

        // =========================================================================================
        // PREPARACIÓN DE ENTIDADES DE SOPORTE PARA EL FLUJO TRANSVERSAL
        // =========================================================================================
        Administrador adminEncargado = new Administrador(
                1, "44556677", "20190010", "Sonia", "Alva", "Prado",
                "sonia.alva@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.CARGOS_ADMINISTRATIVOS,
                "Jefa de Infraestructura y Mantenimiento", null
        );

        Oficina oficinaGestion = new Oficina(
                1, "Oficina de Administración de Espacios y Aulas", adminEncargado,
                "01-6262000", "https://infraestructura.pucp.edu.pe", "infraestructura@pucp.edu.pe", TipoEstado.ACTIVO
        );

        Espacio auditorioMagno = new Espacio(
                101, "Auditorio de Ciencias e Ingeniería", TipoEspacio.AUDITORIO,
                oficinaGestion, "Pabellón V - Primer Piso", 150
        );

        Organizador organizadorLider = new Organizador(
                1, "77889900", "20205566", "Mateo", "Ruiz", "Vidal",
                "mateo.ruiz@pucp.edu.pe", TipoEstado.ACTIVO, CategoriaUsuario.AGRUPACION_ESTUDIANTIL,
                "Presidente de Rama Estudiantil", 987654321, "Comunidad de Inteligencia Artificial PUCP"
        );
        organizadorLider.setTieneOportunidad(true);

        List<String> requisitosEvento = new ArrayList<>();
        requisitosEvento.add("Carnet PUCP vigente");
        requisitosEvento.add("Registro previo en plataforma Eventia");

        Evento eventoPrincipal = new Evento(
                "EVT-2026-P6",
                "Congreso Internacional de Inteligencia Artificial y Robótica 2026",
                "Evento académico con ponencias internacionales y demostración práctica de robótica.",
                TipoEvento.CONGRESO,
                TipoModalidad.PRESENCIAL,
                LocalDate.of(2026, 11, 20),
                LocalTime.of(9, 0),
                LocalTime.of(18, 0),
                0,
                requisitosEvento,
                auditorioMagno,
                organizadorLider
        );

        ArrayList<ItemInventario> inventarioEntregado = new ArrayList<>();
        inventarioEntregado.add(new ItemInventario(10, "Pantalla LED Gigante 4K", 1));
        inventarioEntregado.add(new ItemInventario(11, "Consola de Sonido Digital 16 Canales", 1));
        inventarioEntregado.add(new ItemInventario(12, "Micrófonos Inalámbricos Shure", 4));
        inventarioEntregado.add(new ItemInventario(13, "Podio Presidencial con Micrófono Cuello de Ganso", 1));

        // =========================================================================================
        // FLUJO TRANSVERSAL DE INTEGRACIÓN: LAS 6 ENTIDADES DEL MODELO Y CRUD COMPLETO
        // ENTIDAD PRINCIPAL DEL MAIN: ActaDeSalida (Persona 6 - Coordinador General)
        // =========================================================================================

        System.out.println("┌────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ FASE 1: EMISIÓN Y GESTIÓN DE SOLICITUDES DE APROBACIÓN (RegistroAprobacionBL)          │");
        System.out.println("└────────────────────────────────────────────────────────────────────────────────────────┘");

        // 1.1 Registrar Aprobación (CREATE)
        System.out.println("\n[1.1] Creación de Solicitud de Aprobación para el Evento:");
        RegistroAprobacion solicitudAprobacion = new RegistroAprobacion(
                eventoPrincipal,
                LocalDateTime.now(),
                true,
                TipoAprobacion.ADMINISTRADOR_ESPACIO
        );
        RegistroAprobacion aprobacionRegistrada = aprobacionBL.registrarAprobacion(solicitudAprobacion);
        System.out.println("  ✔ Solicitud registrada con ID: #" + aprobacionRegistrada.getIdAprobacion());
        System.out.println("  • Evento Asociado : " + aprobacionRegistrada.getEventoRelacionado().getNombre());
        System.out.println("  • Tipo Aprobación : " + aprobacionRegistrada.getTipoAprobacion());
        System.out.println("  • Estado Inicial  : " + aprobacionRegistrada.getEstadoAprobacion());

        // 1.2 Listar Aprobaciones por Evento (READ)
        System.out.println("\n[1.2] Consulta de Aprobaciones del Evento (sp_listar_aprobaciones_por_evento):");
        List<RegistroAprobacion> listaAprobaciones = aprobacionBL.listarPorEvento(eventoPrincipal.getIdEvento());
        for (RegistroAprobacion ra : listaAprobaciones) {
            System.out.println("  • Aprobación #" + ra.getIdAprobacion() + " | Estado: " + ra.getEstadoAprobacion() + " | Fecha: " + ra.getFechaEmision());
        }

        // 1.3 Resolver Aprobación (UPDATE)
        System.out.println("\n[1.3] Actualización del Estado de Aprobación (sp_actualizar_estado_aprobacion):");
        boolean aprobada = aprobacionBL.aprobarSolicitud(aprobacionRegistrada.getIdAprobacion());
        System.out.println("  ✔ ¿Aprobación otorgada por el Administrador?: " + (aprobada ? "SÍ (APROBADO)" : "NO"));
        RegistroAprobacion aprobacionActualizada = aprobacionBL.obtenerPorId(aprobacionRegistrada.getIdAprobacion());
        if (aprobacionActualizada != null) {
            System.out.println("  • Nuevo Estado: " + aprobacionActualizada.getEstadoAprobacion());
            System.out.println("  • Detalle     : " + aprobacionActualizada.obtenerDetalleDecision());
        }

        System.out.println("\n┌────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ FASE 2: EMISIÓN DEL ACTA DE RECEPCIÓN (PRECONDICIÓN DE ESPACIO FÍSICO)                │");
        System.out.println("└────────────────────────────────────────────────────────────────────────────────────────┘");

        // 2.1 Registrar Acta de Recepción (CREATE)
        ActaDeRecepcion actaRecepcion = new ActaDeRecepcion(
                "ACT-REC-2026-001",
                "OPERATIVO Y LIMPIO",
                eventoPrincipal,
                auditorioMagno,
                inventarioEntregado,
                true,
                "Se entrega el auditorio con equipos de audio y video verificados al 100%."
        );
        ActaDeRecepcion recGuardada = actaBL.registrarActaRecepcion(actaRecepcion);
        System.out.println("  ✔ Acta de Recepción Registrada: " + recGuardada.getIdActa());
        System.out.println("  • Mobiliario Completo : " + (recGuardada.isMobiliarioCompleto() ? "CONFIRMADO" : "FALTANTE"));
        System.out.println("  • Equipos Inventario  : " + recGuardada.getInventarioRegistrado().size() + " ítems asignados");
        System.out.println("  • Observaciones       : " + recGuardada.getObservacionesEntrega());

        // 2.2 Consultar Acta de Recepción (READ - sp_obtener_acta_recepcion_por_evento)
        ActaDeRecepcion recConsultada = actaBL.obtenerActaRecepcionPorEvento(eventoPrincipal.getIdEvento());
        System.out.println("  ✔ Verificación de Acta de Recepción por Evento: " + (recConsultada != null ? recConsultada.generarConstancia() : "No encontrada"));

        System.out.println("\n┌────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ FASE 3: FLUJO CRUD COMPLETO DE LA ENTIDAD ASIGNADA (ActaDeSalida)                     │");
        System.out.println("└────────────────────────────────────────────────────────────────────────────────────────┘");

        // -----------------------------------------------------------------------------------------
        // 3.1 CREATE: Validación de Puntaje 0-5 y Actualización de Oportunidad
        // -----------------------------------------------------------------------------------------
        System.out.println("\n[3.1.A] Prueba de Validación de Negocio: Puntaje fuera de rango [0-5]");
        try {
            ActaDeSalida actaInvalida = new ActaDeSalida(
                    "ACT-SAL-INVALIDA",
                    "BUENO",
                    eventoPrincipal,
                    auditorioMagno,
                    inventarioEntregado,
                    "INTACTO",
                    false,
                    "Sin observaciones",
                    recGuardada,
                    7, // Puntaje inválido (> 5)
                    true
            );
            actaBL.registrarActaSalida(actaInvalida);
            System.out.println("  ✖ ERROR: No debió permitir puntaje = 7");
        } catch (IllegalArgumentException e) {
            System.out.println("  ✔ Validación exitosa detectada por ActaBLImpl: \"" + e.getMessage() + "\"");
        }

        System.out.println("\n[3.1.B] Registro Exitoso de ActaDeSalida (CREATE - sp_insertar_acta_salida):");
        ActaDeSalida actaSalida = new ActaDeSalida(
                "ACT-SAL-2026-001",
                "MANTENIMIENTO MENOR REQUERIDO",
                eventoPrincipal,
                auditorioMagno,
                inventarioEntregado,
                "OPERATIVO CON OBSERVACIÓN",
                true, // Hubo daños leves
                "Micrófono inalámbrico #3 presenta daño en la cápsula receptora.",
                recGuardada,
                3, // Puntaje válido de 0 a 5
                false // Vistado en false (le retira temporalmente la oportunidad para reservar)
        );

        System.out.println("  • Estado inicial del Organizador:");
        System.out.println("      - ¿Tiene oportunidad para reservar? : " + organizadorLider.isTieneOportunidad());
        System.out.println("      - Rating actual del organizador     : " + organizadorLider.getRating() + " ⭐");

        ActaDeSalida salidaRegistrada = actaBL.registrarActaSalida(actaSalida);
        System.out.println("\n  ✔ Acta de Salida registrada exitosamente con código: " + salidaRegistrada.getIdActa());
        System.out.println("  • Estado del Espacio      : " + salidaRegistrada.getEstadoEspacio());
        System.out.println("  • Equipamiento Final      : " + salidaRegistrada.getEstadoEquipamientoFinal());
        System.out.println("  • Presencia de Daños      : " + (salidaRegistrada.isHuboDanios() ? "REGISTRADO (SÍ)" : "SIN DAÑOS"));
        System.out.println("  • Detalle de Daños        : " + salidaRegistrada.getDetalleDanios());
        System.out.println("  • Calificación / Puntaje  : " + salidaRegistrada.getPuntaje() + " / 5 puntos");
        System.out.println("  • Visto Bueno (Vistado)   : " + (salidaRegistrada.isVistado() ? "OTORGADO" : "DENEGADO"));

        System.out.println("\n  • Actualización automática de Oportunidad aplicada por ActaBLImpl:");
        System.out.println("      - ¿Tiene oportunidad tras Acta Salida? : " + organizadorLider.isTieneOportunidad() + " (BLOQUEADO POR DAÑOS)");
        System.out.println("      - Rating recalculado del organizador   : " + organizadorLider.getRating() + " ⭐");

        // -----------------------------------------------------------------------------------------
        // 3.2 READ: Obtener Acta de Salida por Evento y por ID
        // -----------------------------------------------------------------------------------------
        System.out.println("\n[3.2] Consulta de Acta de Salida (READ - sp_obtener_acta_salida_por_evento):");
        ActaDeSalida salidaConsultada = actaBL.obtenerActaSalidaPorEvento(eventoPrincipal.getIdEvento());
        if (salidaConsultada != null) {
            System.out.println("  ✔ Constancia obtenida:");
            System.out.println("      " + salidaConsultada.generarConstancia());
            System.out.println("  • Acta de Recepción vinculada: " + (salidaConsultada.getActaRecepcion() != null ? salidaConsultada.getActaRecepcion().getIdActa() : "N/A"));
            System.out.println("  • Conformidad de Devolución   : " + (salidaConsultada.verificarConformidadDevolucion() ? "CONFORME" : "NO CONFORME"));
        }

        // -----------------------------------------------------------------------------------------
        // 3.3 UPDATE: Reparación de Daños, Calificación 5/5 y Concesión de Oportunidad
        // -----------------------------------------------------------------------------------------
        System.out.println("\n[3.3] Modificación y Conformidad de Acta de Salida (UPDATE - sp_actualizar_acta_salida):");
        System.out.println("  -> El organizador subsanó el daño del micrófono y se procede a cerrar el acta con conformidad.");
        salidaConsultada.setHuboDanios(false);
        salidaConsultada.setDetalleDanios("Equipo reparado y calibrado a conformidad del administrador.");
        salidaConsultada.setEstadoEquipamientoFinal("OPERATIVO AL 100%");
        salidaConsultada.setEstadoEspacio("EXCELENTE ESTADO");
        salidaConsultada.setPuntaje(5);      // Puntaje perfecto
        salidaConsultada.setVistado(true);   // Se le devuelve la oportunidad para reservar

        ActaDeSalida salidaActualizada = actaBL.actualizarActaSalida(salidaConsultada);
        System.out.println("  ✔ Acta de Salida actualizada correctamente:");
        System.out.println("  • Nuevo Puntaje          : " + salidaActualizada.getPuntaje() + " / 5 puntos");
        System.out.println("  • Nuevo Estado de Daños  : " + (salidaActualizada.isHuboDanios() ? "CON DAÑOS" : "SUBSANADO Y CONFORME"));
        System.out.println("  • Visto Bueno Otorgado   : " + salidaActualizada.isVistado());
        System.out.println("  • Conformidad Devolución : " + (salidaActualizada.verificarConformidadDevolucion() ? "CONFORME (EQUIPOS COMPLETOS)" : "NO CONFORME"));

        System.out.println("\n  • Estado post-actualización del Organizador en ActaBLImpl:");
        System.out.println("      - ¿Tiene oportunidad para futuras reservas? : " + organizadorLider.isTieneOportunidad() + " (HABILITADO)");
        System.out.println("      - Rating actualizado del organizador        : " + organizadorLider.getRating() + " ⭐");

        // -----------------------------------------------------------------------------------------
        // 3.4 DELETE: Eliminación Lógica del Acta de Salida
        // -----------------------------------------------------------------------------------------
        System.out.println("\n[3.4] Eliminación Lógica de Prueba del Acta (DELETE - sp_eliminar_acta_salida):");
        boolean eliminada = actaBL.eliminarActaSalida("ACT-SAL-2026-001");
        System.out.println("  ✔ ¿Acta de Salida dada de baja en persistencia?: " + (eliminada ? "SÍ (DESACTIVADA)" : "NO"));

        System.out.println("\n┌────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│ FASE 4: CONSULTA Y VERIFICACIÓN DE AUDITORÍA (AuditoriaBL - sp_listar_auditorias)     │");
        System.out.println("└────────────────────────────────────────────────────────────────────────────────────────┘");

        List<RegistroAuditoria> auditorias = auditoriaBL.listarAuditorias();
        System.out.println("  • Total de eventos registrados en la bitácora de auditoría: " + auditorias.size());
        int count = 1;
        for (RegistroAuditoria aud : auditorias) {
            System.out.println("  [" + (count++) + "] " + aud.obtenerDetalle());
        }

        imprimirPieGeneral();

        try {
            Class<?> cleanup = Class.forName("com.mysql.cj.jdbc.AbandonedConnectionCleanupThread");
            cleanup.getMethod("checkedShutdown").invoke(null);
        } catch (Throwable ignored) {}
    }

    private static void imprimirEncabezadoGeneral() {
        System.out.println("==========================================================================================");
        System.out.println("                  EVENTIA - SISTEMA DE GESTIÓN INTEGRAL DE EVENTOS PUCP                  ");
        System.out.println("                     CURSO: PROGRAMACIÓN 3 - PONTIFICIA UNIVERSIDAD CATÓLICA DEL PERÚ     ");
        System.out.println("==========================================================================================");
        System.out.println("  • Rol Asignado       : PERSONA 6 (Coordinador General - Dificultad Alta)");
        System.out.println("  • Entidades Modelo   : Acta, ActaDeRecepcion, ActaDeSalida, RegistroAprobacion, RegistroAuditoria");
        System.out.println("  • Entidad para Main  : ActaDeSalida (Validación de Puntaje 0-5 y Actualización de Oportunidad)");
        System.out.println("  • Módulo Ejecutable  : eventia-app / Main.java");
        System.out.println("==========================================================================================\n");
    }

    private static void imprimirPieGeneral() {
        System.out.println("\n==========================================================================================");
        System.out.println("    ✔ FLUJO CRUD COMPLETO E INTEGRACIÓN DE CAPAS EJECUTADOS CON ÉXITO EN EVENTIA          ");
        System.out.println("==========================================================================================");
    }
}
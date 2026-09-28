package pe.edu.pucp.eventia.bl.impl;

import pe.edu.pucp.eventia.bl.ActaBL;
import pe.edu.pucp.eventia.bl.AuditoriaBL;
import pe.edu.pucp.eventia.dao.ActaRecepcionDAO;
import pe.edu.pucp.eventia.dao.ActaSalidaDAO;
import pe.edu.pucp.eventia.dao.impl.ActaRecepcionDAOImpl;
import pe.edu.pucp.eventia.dao.impl.ActaSalidaDAOImpl;
import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.usuario.Organizador;

import java.time.LocalDateTime;
import java.util.List;

public class ActaBLImpl implements ActaBL {

    private final ActaRecepcionDAO actaRecepcionDAO;
    private final ActaSalidaDAO actaSalidaDAO;
    private final AuditoriaBL auditoriaBL;

    public ActaBLImpl() {
        this.actaRecepcionDAO = new ActaRecepcionDAOImpl();
        this.actaSalidaDAO = new ActaSalidaDAOImpl();
        this.auditoriaBL = new AuditoriaBLImpl();
    }

    public ActaBLImpl(ActaRecepcionDAO actaRecepcionDAO, ActaSalidaDAO actaSalidaDAO, AuditoriaBL auditoriaBL) {
        this.actaRecepcionDAO = actaRecepcionDAO;
        this.actaSalidaDAO = actaSalidaDAO;
        this.auditoriaBL = auditoriaBL;
    }

    // =========================================================================================
    // ACTA DE RECEPCIÓN
    // =========================================================================================

    @Override
    public ActaDeRecepcion registrarActaRecepcion(ActaDeRecepcion acta) {
        if (acta == null) {
            throw new IllegalArgumentException("El acta de recepción no puede ser nula.");
        }
        if (acta.getIdActa() == null || acta.getIdActa().trim().isEmpty()) {
            throw new IllegalArgumentException("El código del acta de recepción es requerido.");
        }
        if (acta.getFechaHoraRegistro() == null) {
            acta.setFechaHoraRegistro(LocalDateTime.now());
        }

        ActaDeRecepcion guardada = actaRecepcionDAO.save(acta);

        if (acta.getEvento() != null) {
            acta.getEvento().setActaRecepcion(guardada);
        }

        if (auditoriaBL != null && guardada != null) {
            auditoriaBL.registrarAccion(
                    1,
                    "REGISTRAR_ACTA_RECEPCION",
                    "ActaDeRecepcion",
                    1,
                    "INICIAL",
                    guardada.getEstadoEspacio(),
                    "Acta de recepción emitida: " + guardada.getIdActa()
            );
        }
        return guardada;
    }

    @Override
    public ActaDeRecepcion obtenerActaRecepcionPorEvento(String idEvento) {
        return actaRecepcionDAO.obtenerActaRecepcionPorEvento(idEvento);
    }

    @Override
    public ActaDeRecepcion obtenerActaRecepcionPorId(String idActa) {
        return actaRecepcionDAO.load(idActa);
    }

    // =========================================================================================
    // ACTA DE SALIDA
    // =========================================================================================

    @Override
    public ActaDeSalida registrarActaSalida(ActaDeSalida acta) {
        if (acta == null) {
            throw new IllegalArgumentException("El acta de salida no puede ser nula.");
        }
        if (acta.getIdActa() == null || acta.getIdActa().trim().isEmpty()) {
            throw new IllegalArgumentException("El código del acta de salida es requerido.");
        }

        // 1. REGLA DE NEGOCIO: Valida puntaje de salida 0-5
        if (!validarPuntajeSalida(acta.getPuntaje())) {
            throw new IllegalArgumentException("Error de validación: El puntaje de salida debe estar entre 0 y 5. Valor recibido: " + acta.getPuntaje());
        }

        if (acta.getFechaHoraRegistro() == null) {
            acta.setFechaHoraRegistro(LocalDateTime.now());
        }

        // 2. REGLA DE NEGOCIO: Actualiza oportunidad del organizador
        actualizarOportunidadOrganizador(acta);

        // Guardar en la capa de persistencia
        ActaDeSalida guardada = actaSalidaDAO.save(acta);

        if (acta.getEvento() != null) {
            acta.getEvento().setActaSalida(guardada);
        }

        // Auditoría
        if (auditoriaBL != null && guardada != null) {
            auditoriaBL.registrarAccion(
                    1,
                    "REGISTRAR_ACTA_SALIDA",
                    "ActaDeSalida",
                    guardada.getPuntaje(),
                    "INICIAL",
                    guardada.getEstadoEspacio(),
                    "Acta de salida emitida: " + guardada.getIdActa() + " | Puntaje: " + guardada.getPuntaje() + " | Vistado: " + guardada.isVistado()
            );
        }
        return guardada;
    }

    @Override
    public ActaDeSalida actualizarActaSalida(ActaDeSalida acta) {
        if (acta == null) {
            throw new IllegalArgumentException("El acta de salida no puede ser nula.");
        }

        // 1. REGLA DE NEGOCIO: Valida puntaje de salida 0-5
        if (!validarPuntajeSalida(acta.getPuntaje())) {
            throw new IllegalArgumentException("Error de validación: El puntaje de salida debe estar entre 0 y 5. Valor recibido: " + acta.getPuntaje());
        }

        // 2. REGLA DE NEGOCIO: Actualiza oportunidad del organizador
        actualizarOportunidadOrganizador(acta);

        ActaDeSalida actualizada = actaSalidaDAO.update(acta);

        if (auditoriaBL != null && actualizada != null) {
            auditoriaBL.registrarAccion(
                    1,
                    "ACTUALIZAR_ACTA_SALIDA",
                    "ActaDeSalida",
                    actualizada.getPuntaje(),
                    "MODIFICADO",
                    actualizada.getEstadoEspacio(),
                    "Actualización de Acta de Salida #" + actualizada.getIdActa() + " con puntaje: " + actualizada.getPuntaje()
            );
        }
        return actualizada;
    }

    @Override
    public boolean eliminarActaSalida(String idActa) {
        if (idActa == null || idActa.trim().isEmpty()) {
            return false;
        }
        boolean exito = actaSalidaDAO.remove(idActa);
        if (exito && auditoriaBL != null) {
            auditoriaBL.registrarAccion(
                    1,
                    "ELIMINAR_ACTA_SALIDA",
                    "ActaDeSalida",
                    0,
                    "ACTIVO",
                    "INACTIVO",
                    "Eliminación lógica de acta de salida: " + idActa
            );
        }
        return exito;
    }

    @Override
    public ActaDeSalida obtenerActaSalidaPorEvento(String idEvento) {
        return actaSalidaDAO.obtenerActaSalidaPorEvento(idEvento);
    }

    @Override
    public ActaDeSalida obtenerActaSalidaPorId(String idActa) {
        return actaSalidaDAO.load(idActa);
    }

    @Override
    public List<ActaDeSalida> listarActasSalida() {
        return actaSalidaDAO.listAll();
    }

    // =========================================================================================
    // VALIDACIONES Y REGLAS DE NEGOCIO
    // =========================================================================================

    @Override
    public boolean validarPuntajeSalida(int puntaje) {
        return puntaje >= 0 && puntaje <= 5;
    }

    @Override
    public void actualizarOportunidadOrganizador(ActaDeSalida acta) {
        if (acta == null) return;
        Evento evento = acta.getEvento();
        if (evento != null && evento.getOrganizador() != null) {
            Organizador organizador = evento.getOrganizador();
            // Llama a la lógica del modelo para actualizar vistado y recalcular rating
            organizador.procesarResultadoActaSalida(acta);
            organizador.setTieneOportunidad(acta.isVistado());
        }
    }
}

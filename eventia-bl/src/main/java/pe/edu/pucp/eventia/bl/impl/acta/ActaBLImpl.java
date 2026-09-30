package pe.edu.pucp.eventia.bl.impl.acta;

import pe.edu.pucp.eventia.bl.acta.ActaBL;
import pe.edu.pucp.eventia.bl.auditoria.AuditoriaBL;
import pe.edu.pucp.eventia.bl.impl.auditoria.AuditoriaBLImpl;
import pe.edu.pucp.eventia.dao.acta.ActaRecepcionDAO;
import pe.edu.pucp.eventia.dao.acta.ActaSalidaDAO;
import pe.edu.pucp.eventia.dao.impl.acta.ActaRecepcionDAOImpl;
import pe.edu.pucp.eventia.dao.impl.acta.ActaSalidaDAOImpl;
import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.usuario.Organizador;
import pe.edu.pucp.eventia.service.TransaccionalContext;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Actas de recepcion y salida (RF-11).
 * Cada registro/cambio de acta + su auditoria se guarda en UNA transaccion:
 * si algo falla se hace rollback y no queda nada a medias.
 */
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

    // ------------------------------------------------------------------
    // Acta de recepcion
    // ------------------------------------------------------------------
    @Override
    public ActaDeRecepcion registrarActaRecepcion(ActaDeRecepcion acta) {
        if (acta == null) {
            throw new IllegalArgumentException("El acta de recepcion no puede ser nula.");
        }
        validarCodigo(acta.getIdActa());
        validarEvento(acta.getEvento());
        if (acta.getFechaHoraRegistro() == null) {
            acta.setFechaHoraRegistro(LocalDateTime.now());
        }

        TransaccionalContext tx = new TransaccionalContext();
        try {
            tx.iniciarTransaccion();
            actaRecepcionDAO.save(acta, tx.getConexion());              // ACTA + ACTA_RECEPCION
            auditoriaBL.registrarAccion(AuditoriaBL.USUARIO_SISTEMA, "REGISTRAR_ACTA_RECEPCION",
                    "ActaDeRecepcion", 0, null, acta.getEstadoEspacio(),
                    "Acta " + acta.getIdActa() + " del evento " + acta.getEvento().getIdEvento(),
                    tx.getConexion());                                   // REGISTRO_AUDITORIA
            tx.confirmarTransaccion();
        } catch (Exception e) {
            tx.deshacerTransaccion();
            throw new IllegalStateException("No se pudo registrar el acta de recepcion: " + e.getMessage(), e);
        } finally {
            tx.cerrarConexion();
        }

        acta.getEvento().setActaRecepcion(acta);
        return acta;
    }

    @Override
    public ActaDeRecepcion obtenerActaRecepcionPorEvento(String idEvento) {
        return actaRecepcionDAO.obtenerActaRecepcionPorEvento(idEvento);
    }

    @Override
    public ActaDeRecepcion obtenerActaRecepcionPorId(String idActa) {
        return actaRecepcionDAO.load(idActa);
    }

    // ------------------------------------------------------------------
    // Acta de salida
    // ------------------------------------------------------------------
    @Override
    public ActaDeSalida registrarActaSalida(ActaDeSalida acta) {
        if (acta == null) {
            throw new IllegalArgumentException("El acta de salida no puede ser nula.");
        }
        validarCodigo(acta.getIdActa());
        validarEvento(acta.getEvento());
        validarPuntaje(acta.getPuntaje());
        if (acta.getFechaHoraRegistro() == null) {
            acta.setFechaHoraRegistro(LocalDateTime.now());
        }

        TransaccionalContext tx = new TransaccionalContext();
        try {
            tx.iniciarTransaccion();
            // El SP inserta ACTA + ACTA_SALIDA y actualiza ORGANIZADOR.tieneOportunidad
            actaSalidaDAO.save(acta, tx.getConexion());
            auditoriaBL.registrarAccion(AuditoriaBL.USUARIO_SISTEMA, "REGISTRAR_ACTA_SALIDA",
                    "ActaDeSalida", 0, null, "puntaje=" + acta.getPuntaje() + ", vistado=" + acta.isVistado(),
                    "Acta " + acta.getIdActa() + " del evento " + acta.getEvento().getIdEvento(),
                    tx.getConexion());
            tx.confirmarTransaccion();
        } catch (Exception e) {
            tx.deshacerTransaccion();
            throw new IllegalStateException("No se pudo registrar el acta de salida: " + e.getMessage(), e);
        } finally {
            tx.cerrarConexion();
        }

        // Solo despues del commit se refleja en los objetos en memoria
        acta.getEvento().setActaSalida(acta);
        actualizarOportunidadOrganizador(acta);
        return acta;
    }

    @Override
    public ActaDeSalida actualizarActaSalida(ActaDeSalida acta) {
        if (acta == null) {
            throw new IllegalArgumentException("El acta de salida no puede ser nula.");
        }
        validarCodigo(acta.getIdActa());
        validarPuntaje(acta.getPuntaje());
        ActaDeSalida anterior = actaSalidaDAO.load(acta.getIdActa());
        if (anterior == null) {
            throw new IllegalArgumentException("No existe el acta de salida " + acta.getIdActa() + ".");
        }

        TransaccionalContext tx = new TransaccionalContext();
        try {
            tx.iniciarTransaccion();
            actaSalidaDAO.update(acta, tx.getConexion());   // ACTA + ACTA_SALIDA + ORGANIZADOR
            auditoriaBL.registrarAccion(AuditoriaBL.USUARIO_SISTEMA, "ACTUALIZAR_ACTA_SALIDA", "ActaDeSalida", 0,
                    "puntaje=" + anterior.getPuntaje() + ", vistado=" + anterior.isVistado(),
                    "puntaje=" + acta.getPuntaje() + ", vistado=" + acta.isVistado(),
                    "Acta " + acta.getIdActa(), tx.getConexion());
            tx.confirmarTransaccion();
        } catch (Exception e) {
            tx.deshacerTransaccion();
            throw new IllegalStateException("No se pudo actualizar el acta de salida: " + e.getMessage(), e);
        } finally {
            tx.cerrarConexion();
        }

        actualizarOportunidadOrganizador(acta);
        return acta;
    }

    @Override
    public boolean eliminarActaSalida(String idActa) {
        validarCodigo(idActa);
        TransaccionalContext tx = new TransaccionalContext();
        try {
            tx.iniciarTransaccion();
            boolean borrada = actaSalidaDAO.remove(idActa, tx.getConexion());
            if (!borrada) {
                tx.deshacerTransaccion();
                return false;
            }
            auditoriaBL.registrarAccion(AuditoriaBL.USUARIO_SISTEMA, "ELIMINAR_ACTA_SALIDA", "ActaDeSalida", 0,
                    "EXISTE", "ELIMINADA", "Acta " + idActa, tx.getConexion());
            tx.confirmarTransaccion();
            return true;
        } catch (Exception e) {
            tx.deshacerTransaccion();
            throw new IllegalStateException("No se pudo eliminar el acta de salida: " + e.getMessage(), e);
        } finally {
            tx.cerrarConexion();
        }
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

    // ------------------------------------------------------------------
    // Reglas de negocio
    // ------------------------------------------------------------------
    @Override
    public boolean validarPuntajeSalida(int puntaje) {
        return puntaje >= 0 && puntaje <= 5;
    }

    /**
     * Refleja el acta en el objeto Organizador en memoria.
     * En la BD ya lo hizo el SP (ORGANIZADOR.tieneOportunidad) dentro de la transaccion.
     */
    @Override
    public void actualizarOportunidadOrganizador(ActaDeSalida acta) {
        if (acta == null) return;
        Evento evento = acta.getEvento();
        if (evento != null && evento.getOrganizador() != null) {
            Organizador organizador = evento.getOrganizador();
            organizador.procesarResultadoActaSalida(acta);   // tieneOportunidad = vistado y recalcula rating
        }
    }

    @Override
    public double obtenerRatingOrganizador(int idOrganizador) {
        if (idOrganizador <= 0) {
            throw new IllegalArgumentException("El ID del organizador debe ser mayor a 0.");
        }
        return actaSalidaDAO.obtenerRatingOrganizador(idOrganizador);
    }

    // ------------------------------------------------------------------
    // Validaciones
    // ------------------------------------------------------------------
    private void validarCodigo(String idActa) {
        if (idActa == null || idActa.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo del acta es obligatorio.");
        }
        if (idActa.length() > 30) {
            throw new IllegalArgumentException("El codigo del acta no puede superar 30 caracteres.");
        }
    }

    private void validarEvento(Evento evento) {
        if (evento == null || evento.getIdEvento() == null || evento.getIdEvento().isBlank()) {
            throw new IllegalArgumentException("El acta debe estar asociada a un evento.");
        }
    }

    private void validarPuntaje(int puntaje) {
        if (!validarPuntajeSalida(puntaje)) {
            throw new IllegalArgumentException("El puntaje de salida debe estar entre 0 y 5. Valor recibido: " + puntaje);
        }
    }
}

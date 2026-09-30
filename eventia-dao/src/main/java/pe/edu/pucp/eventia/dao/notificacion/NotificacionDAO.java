package pe.edu.pucp.eventia.dao.notificacion;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.notificacion.Notificacion;

import java.util.List;

/**
 * Contrato de persistencia para Notificacion.
 * Extiende BaseDAO para cumplir el CRUD genérico del proyecto:
 *   save    -> sp_insertar_notificacion
 *   update  -> sp_modificar_notificacion
 *   remove  -> sp_eliminar_notificacion (baja física)
 *   load    -> sp_obtener_notificacion_por_id
 *   listAll -> sp_listar_notificaciones
 *
 * Métodos adicionales de negocio específicos de Notificacion.
 */
public interface NotificacionDAO extends BaseDAO<Notificacion, Integer> {

    /** Marca la notificación como leída (sp_marcar_notificacion_leida). */
    boolean marcarLeida(int idNotificacion);

    /** Lista todas las notificaciones de un destinatario (sp_listar_notificaciones_por_usuario). */
    List<Notificacion> listarPorUsuario(int idAsistente);
}

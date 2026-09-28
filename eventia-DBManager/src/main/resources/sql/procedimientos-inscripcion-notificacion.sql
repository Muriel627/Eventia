-- =====================================================================
-- EVENTIA - Persona 5: Inscripcion y Notificacion
-- Motor: MySQL 8.0
-- Corregido para usar las tablas REALES creadas por el equipo
-- (sqlEventiaCorregido.sql): INSCRIPCION, NOTIFICACION.
-- Este script asume que ya se ejecuto sqlEventiaCorregido.sql primero.
-- =====================================================================

USE eventia;

-- ---------------------------------------------------------------------
-- AJUSTE AL ENUM DE NOTIFICACION
-- La tabla original solo tenia PENDIENTE/ENVIADA/FALLIDA. Se agrega
-- LEIDA porque sp_marcar_notificacion_leida (pedido en Clases.pdf) lo
-- necesita. No se toca ninguna otra columna ni constraint de la tabla.
-- ---------------------------------------------------------------------
ALTER TABLE NOTIFICACION
    MODIFY estadoNotificacion ENUM('PENDIENTE','ENVIADA','LEIDA','FALLIDA')
    NOT NULL DEFAULT 'PENDIENTE';

-- ---------------------------------------------------------------------
-- PROCEDIMIENTOS ALMACENADOS: INSCRIPCION
-- Columnas reales: idInscripcion, idAsistente, idEvento,
--                  fechaInscripcion, estadoInscripcion
-- ---------------------------------------------------------------------

DELIMITER $$

DROP PROCEDURE IF EXISTS sp_insertar_inscripcion $$
CREATE PROCEDURE sp_insertar_inscripcion(
    IN p_fechaInscripcion DATETIME,
    IN p_estadoInscripcion VARCHAR(20),
    IN p_idAsistente INT UNSIGNED,
    IN p_idEvento VARCHAR(20)
)
BEGIN
    INSERT INTO INSCRIPCION (fechaInscripcion, estadoInscripcion, idAsistente, idEvento)
    VALUES (p_fechaInscripcion, p_estadoInscripcion, p_idAsistente, p_idEvento);

    SELECT * FROM INSCRIPCION WHERE idInscripcion = LAST_INSERT_ID();
END $$

DROP PROCEDURE IF EXISTS sp_modificar_inscripcion $$
CREATE PROCEDURE sp_modificar_inscripcion(
    IN p_idInscripcion INT UNSIGNED,
    IN p_estadoInscripcion VARCHAR(20)
)
BEGIN
    UPDATE INSCRIPCION
       SET estadoInscripcion = p_estadoInscripcion
     WHERE idInscripcion = p_idInscripcion;

    SELECT * FROM INSCRIPCION WHERE idInscripcion = p_idInscripcion;
END $$

DROP PROCEDURE IF EXISTS sp_cancelar_inscripcion $$
CREATE PROCEDURE sp_cancelar_inscripcion(
    IN p_idInscripcion INT UNSIGNED
)
BEGIN
    UPDATE INSCRIPCION
       SET estadoInscripcion = 'CANCELADA'
     WHERE idInscripcion = p_idInscripcion;
END $$

DROP PROCEDURE IF EXISTS sp_marcar_asistencia_evento $$
CREATE PROCEDURE sp_marcar_asistencia_evento(
    IN p_idInscripcion INT UNSIGNED
)
BEGIN
    -- OJO: la tabla INSCRIPCION real NO tiene columna asistioAlEvento.
    -- Se deja este SP como marcador de la transicion de negocio; de
    -- momento reutiliza CONFIRMADA como "asistencia confirmada".
    -- Si el equipo agrega la columna despues, aqui se actualiza.
    UPDATE INSCRIPCION
       SET estadoInscripcion = 'CONFIRMADA'
     WHERE idInscripcion = p_idInscripcion;
END $$

DROP PROCEDURE IF EXISTS sp_listar_inscripciones_por_evento $$
CREATE PROCEDURE sp_listar_inscripciones_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT * FROM INSCRIPCION WHERE idEvento = p_idEvento;
END $$

DROP PROCEDURE IF EXISTS sp_obtener_inscripcion_por_id $$
CREATE PROCEDURE sp_obtener_inscripcion_por_id(
    IN p_idInscripcion INT UNSIGNED
)
BEGIN
    SELECT * FROM INSCRIPCION WHERE idInscripcion = p_idInscripcion;
END $$

DROP PROCEDURE IF EXISTS sp_listar_inscripciones $$
CREATE PROCEDURE sp_listar_inscripciones()
BEGIN
    SELECT * FROM INSCRIPCION;
END $$

DROP PROCEDURE IF EXISTS sp_eliminar_inscripcion $$
CREATE PROCEDURE sp_eliminar_inscripcion(
    IN p_idInscripcion INT UNSIGNED
)
BEGIN
    DELETE FROM INSCRIPCION WHERE idInscripcion = p_idInscripcion;
END $$

-- ---------------------------------------------------------------------
-- PROCEDIMIENTOS ALMACENADOS: NOTIFICACION
-- Columnas reales: idNotificacion, asunto, mensaje, fechaEnvio,
--                  estadoNotificacion, idDestinatario, idEvento
-- ---------------------------------------------------------------------

DROP PROCEDURE IF EXISTS sp_insertar_notificacion $$
CREATE PROCEDURE sp_insertar_notificacion(
    IN p_asunto VARCHAR(150),
    IN p_mensaje TEXT,
    IN p_fechaEnvio DATETIME,
    IN p_estadoNotificacion VARCHAR(20),
    IN p_idDestinatario INT UNSIGNED,
    IN p_idEvento VARCHAR(20)
)
BEGIN
    INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento)
    VALUES (p_asunto, p_mensaje, p_fechaEnvio, p_estadoNotificacion, p_idDestinatario, p_idEvento);

    SELECT * FROM NOTIFICACION WHERE idNotificacion = LAST_INSERT_ID();
END $$

DROP PROCEDURE IF EXISTS sp_modificar_notificacion $$
CREATE PROCEDURE sp_modificar_notificacion(
    IN p_idNotificacion INT UNSIGNED,
    IN p_asunto VARCHAR(150),
    IN p_mensaje TEXT,
    IN p_estadoNotificacion VARCHAR(20)
)
BEGIN
    UPDATE NOTIFICACION
       SET asunto = p_asunto,
           mensaje = p_mensaje,
           estadoNotificacion = p_estadoNotificacion
     WHERE idNotificacion = p_idNotificacion;

    SELECT * FROM NOTIFICACION WHERE idNotificacion = p_idNotificacion;
END $$

DROP PROCEDURE IF EXISTS sp_marcar_notificacion_leida $$
CREATE PROCEDURE sp_marcar_notificacion_leida(
    IN p_idNotificacion INT UNSIGNED
)
BEGIN
    UPDATE NOTIFICACION
       SET estadoNotificacion = 'LEIDA'
     WHERE idNotificacion = p_idNotificacion;
END $$

DROP PROCEDURE IF EXISTS sp_listar_notificaciones_por_usuario $$
CREATE PROCEDURE sp_listar_notificaciones_por_usuario(
    IN p_idDestinatario INT UNSIGNED
)
BEGIN
    SELECT * FROM NOTIFICACION WHERE idDestinatario = p_idDestinatario;
END $$

DROP PROCEDURE IF EXISTS sp_obtener_notificacion_por_id $$
CREATE PROCEDURE sp_obtener_notificacion_por_id(
    IN p_idNotificacion INT UNSIGNED
)
BEGIN
    SELECT * FROM NOTIFICACION WHERE idNotificacion = p_idNotificacion;
END $$

DROP PROCEDURE IF EXISTS sp_listar_notificaciones $$
CREATE PROCEDURE sp_listar_notificaciones()
BEGIN
    SELECT * FROM NOTIFICACION;
END $$

DROP PROCEDURE IF EXISTS sp_eliminar_notificacion $$
CREATE PROCEDURE sp_eliminar_notificacion(
    IN p_idNotificacion INT UNSIGNED
)
BEGIN
    DELETE FROM NOTIFICACION WHERE idNotificacion = p_idNotificacion;
END $$

DELIMITER ;

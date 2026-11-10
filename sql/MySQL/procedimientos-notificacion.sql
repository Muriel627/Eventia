-- =====================================================================
-- EVENTIA - procedimientos-notificacion.sql       (Integrante 5: RF-10)
-- Bandeja de notificaciones de cada usuario: listar, contar no leidas,
-- marcar como leida, marcar todas y eliminar.
--
-- Las notificaciones son POR PERSONA (idDestinatario). El usuario se
-- identifica con su codigo PUCP o su correo (vw_cuenta de I1).
-- Ejecutar DESPUES de procedimientos-usuario.sql.
-- =====================================================================
USE eventia;
-- Las tildes (Círculo, Ramírez...) se guardan bien aunque el cliente use otra codificación.
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. Columnas nuevas (ejecutar una sola vez)
--    fechaLectura: cuando se leyo.  enlace / icono: para la campana.
-- ---------------------------------------------------------------------
ALTER TABLE NOTIFICACION
    ADD COLUMN fechaLectura DATETIME     NULL,
    ADD COLUMN enlace       VARCHAR(200) NULL,
    ADD COLUMN icono        VARCHAR(40)  NULL;

-- ---------------------------------------------------------------------
-- 2. Procedimientos
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_listar_notificaciones_de;
DROP PROCEDURE IF EXISTS sp_contar_notificaciones_no_leidas;
DROP PROCEDURE IF EXISTS sp_marcar_notificacion_leida_de;
DROP PROCEDURE IF EXISTS sp_marcar_todas_notificaciones_leidas;
DROP PROCEDURE IF EXISTS sp_eliminar_notificacion_de;
DROP PROCEDURE IF EXISTS sp_notificar;

DELIMITER $$

-- Bandeja completa del usuario, mas recientes primero.
CREATE PROCEDURE sp_listar_notificaciones_de(
    IN p_identificador VARCHAR(100)
)
BEGIN
    SELECT n.idNotificacion, n.asunto, n.mensaje, n.fechaEnvio, n.estadoNotificacion,
           n.idEvento, n.enlace, n.icono, n.fechaLectura
      FROM NOTIFICACION n
      JOIN vw_cuenta c ON c.idAsistente = n.idDestinatario
     WHERE (c.codigoPUCP = p_identificador OR LOWER(c.correoElectronico) = LOWER(p_identificador))
       AND n.estadoNotificacion <> 'PENDIENTE'
     ORDER BY n.fechaEnvio DESC, n.idNotificacion DESC;
END$$

CREATE PROCEDURE sp_contar_notificaciones_no_leidas(
    IN p_identificador VARCHAR(100)
)
BEGIN
    SELECT COUNT(*) AS cantidad
      FROM NOTIFICACION n
      JOIN vw_cuenta c ON c.idAsistente = n.idDestinatario
     WHERE (c.codigoPUCP = p_identificador OR LOWER(c.correoElectronico) = LOWER(p_identificador))
       AND n.estadoNotificacion = 'ENVIADA';
END$$

-- Solo el destinatario puede marcar o eliminar su notificacion:
-- por eso todas las operaciones reciben tambien el identificador.
CREATE PROCEDURE sp_marcar_notificacion_leida_de(
    IN p_idNotificacion INT UNSIGNED,
    IN p_identificador  VARCHAR(100)
)
BEGIN
    DECLARE v_id INT UNSIGNED;
    SELECT idAsistente INTO v_id FROM ASISTENTE
     WHERE codigoPUCP = p_identificador OR LOWER(correoElectronico) = LOWER(p_identificador)
     LIMIT 1;

    UPDATE NOTIFICACION
       SET estadoNotificacion = 'LEIDA',
           fechaLectura       = COALESCE(fechaLectura, NOW())
     WHERE idNotificacion = p_idNotificacion
       AND idDestinatario = v_id;

    -- Se cuenta por EXISTENCIA: marcar dos veces la misma no es un error.
    SELECT COUNT(*) AS filas
      FROM NOTIFICACION
     WHERE idNotificacion = p_idNotificacion
       AND idDestinatario = v_id;
END$$

CREATE PROCEDURE sp_marcar_todas_notificaciones_leidas(
    IN p_identificador VARCHAR(100)
)
BEGIN
    DECLARE v_id INT UNSIGNED;
    SELECT idAsistente INTO v_id FROM ASISTENTE
     WHERE codigoPUCP = p_identificador OR LOWER(correoElectronico) = LOWER(p_identificador)
     LIMIT 1;

    UPDATE NOTIFICACION
       SET estadoNotificacion = 'LEIDA',
           fechaLectura       = NOW()
     WHERE estadoNotificacion = 'ENVIADA'
       AND idDestinatario = v_id;
    SELECT ROW_COUNT() AS filas;
END$$

CREATE PROCEDURE sp_eliminar_notificacion_de(
    IN p_idNotificacion INT UNSIGNED,
    IN p_identificador  VARCHAR(100)
)
BEGIN
    DECLARE v_id INT UNSIGNED;
    SELECT idAsistente INTO v_id FROM ASISTENTE
     WHERE codigoPUCP = p_identificador OR LOWER(correoElectronico) = LOWER(p_identificador)
     LIMIT 1;

    DELETE FROM NOTIFICACION
     WHERE idNotificacion = p_idNotificacion
       AND idDestinatario = v_id;
    SELECT ROW_COUNT() AS filas;
END$$

-- Envia una notificacion a una persona. Pensado para que TODOS los
-- integrantes avisen desde su BL (aprobaciones, cancelaciones, etc.).
CREATE PROCEDURE sp_notificar(
    IN p_idDestinatario INT UNSIGNED,
    IN p_asunto         VARCHAR(150),
    IN p_mensaje        TEXT,
    IN p_idEvento       VARCHAR(20),
    IN p_enlace         VARCHAR(200),
    IN p_icono          VARCHAR(40)
)
BEGIN
    INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono)
    VALUES (p_asunto, p_mensaje, NOW(), 'ENVIADA', p_idDestinatario, p_idEvento, p_enlace, COALESCE(p_icono, 'bi-bell'));
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- 3. Notificaciones de prueba para las actas pendientes de firma
-- ---------------------------------------------------------------------
CALL sp_notificar(11, 'Acta de salida pendiente de tu firma',
     'El administrador registró la devolución del Laboratorio V-201 (Taller de Inteligencia Artificial Generativa). Revísala y fírmala digitalmente.',
     'EV-501', 'actas/ver/SAL-EV-501', 'bi-pen');
CALL sp_notificar(12, 'Acta de entrada pendiente de tu firma',
     'El administrador generó el acta de entrada del Auditorio de Ingeniería para el Congreso de Derecho Constitucional 2026.',
     'EV-503', 'actas/ver/REC-EV-503', 'bi-pen');
CALL sp_notificar(2, 'Bienvenido a la bandeja de notificaciones',
     'Desde aquí verás los avisos de actas firmadas y de nuevas solicitudes.', NULL, NULL, 'bi-bell');

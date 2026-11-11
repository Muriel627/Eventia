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
-- 1. Columnas nuevas (se pueden ejecutar varias veces)
--    fechaLectura: cuando se leyo.  enlace / icono: para la campana.
--    "Leida" ya existe como estadoNotificacion = 'LEIDA'.
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_tmp_agregar_columna;
DELIMITER $$
CREATE PROCEDURE sp_tmp_agregar_columna(
    IN p_tabla      VARCHAR(64),
    IN p_columna    VARCHAR(64),
    IN p_definicion VARCHAR(200)
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                    WHERE TABLE_SCHEMA = DATABASE()
                      AND TABLE_NAME   = p_tabla
                      AND COLUMN_NAME  = p_columna) THEN
        SET @sql_alter = CONCAT('ALTER TABLE ', p_tabla, ' ADD COLUMN ', p_columna, ' ', p_definicion);
        PREPARE stmt_alter FROM @sql_alter;
        EXECUTE stmt_alter;
        DEALLOCATE PREPARE stmt_alter;
    END IF;
END$$
DELIMITER ;

CALL sp_tmp_agregar_columna('NOTIFICACION', 'fechaLectura', 'DATETIME NULL');
CALL sp_tmp_agregar_columna('NOTIFICACION', 'enlace',       'VARCHAR(200) NULL');
CALL sp_tmp_agregar_columna('NOTIFICACION', 'icono',        'VARCHAR(40) NULL');
DROP PROCEDURE IF EXISTS sp_tmp_agregar_columna;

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
-- Cada aviso se inserta solo si aun no existe, para poder repetir el script.
INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono)
SELECT 'Acta de salida pendiente de tu firma',
       'El administrador registró la devolución del Laboratorio V-201 (Taller de Inteligencia Artificial Generativa). Revísala y fírmala digitalmente.',
       NOW(), 'ENVIADA', 11, 'EV-501', 'actas/ver/SAL-EV-501', 'bi-pen'
  FROM DUAL
 WHERE NOT EXISTS (SELECT 1 FROM NOTIFICACION
                    WHERE idDestinatario = 11 AND asunto = 'Acta de salida pendiente de tu firma' AND idEvento = 'EV-501');

INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono)
SELECT 'Acta de entrada pendiente de tu firma',
       'El administrador generó el acta de entrada del Auditorio de Ingeniería para el Congreso de Derecho Constitucional 2026.',
       NOW(), 'ENVIADA', 12, 'EV-503', 'actas/ver/REC-EV-503', 'bi-pen'
  FROM DUAL
 WHERE NOT EXISTS (SELECT 1 FROM NOTIFICACION
                    WHERE idDestinatario = 12 AND asunto = 'Acta de entrada pendiente de tu firma' AND idEvento = 'EV-503');

INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono)
SELECT 'Bienvenido a la bandeja de notificaciones',
       'Desde aquí verás los avisos de actas firmadas y de nuevas solicitudes.',
       NOW(), 'ENVIADA', 2, NULL, NULL, 'bi-bell'
  FROM DUAL
 WHERE NOT EXISTS (SELECT 1 FROM NOTIFICACION
                    WHERE idDestinatario = 2 AND asunto = 'Bienvenido a la bandeja de notificaciones');

-- ---------------------------------------------------------------------
-- 4. Mas notificaciones de prueba: casos para la campana y el historial
--    Ejecutar DESPUES de procedimientos-acta.sql (usa los eventos EV-504 a EV-509).
--    Cubre: no leidas y leidas, con enlace y sin enlace, de distintos iconos.
--      Jorge Paredes (2): 4 no leidas (con la de bienvenida) y 1 leida
--      Circulo de IA (11): 2 no leidas (firmas pendientes) y 1 leida
--      Valentino Ramirez (12): 1 no leida sin enlace y 1 leida
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_tmp_sembrar_notificacion;
DELIMITER $$
CREATE PROCEDURE sp_tmp_sembrar_notificacion(
    IN p_idDestinatario INT UNSIGNED,
    IN p_asunto         VARCHAR(150),
    IN p_mensaje        TEXT,
    IN p_idEvento       VARCHAR(20),
    IN p_enlace         VARCHAR(200),
    IN p_icono          VARCHAR(40),
    IN p_leida          BOOLEAN,
    IN p_horasAtras     INT
)
BEGIN
    -- Solo se inserta si aun no existe: el script se puede repetir.
    IF NOT EXISTS (SELECT 1 FROM NOTIFICACION
                    WHERE idDestinatario = p_idDestinatario
                      AND asunto = p_asunto
                      AND (idEvento <=> p_idEvento)) THEN
        INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario,
                                  idEvento, enlace, icono, fechaLectura)
        VALUES (p_asunto, p_mensaje, NOW() - INTERVAL p_horasAtras HOUR,
                IF(p_leida, 'LEIDA', 'ENVIADA'), p_idDestinatario,
                p_idEvento, p_enlace, p_icono,
                IF(p_leida, NOW() - INTERVAL GREATEST(p_horasAtras - 1, 0) HOUR, NULL));
    END IF;
END$$
DELIMITER ;

-- Jorge Paredes (Administrador): acciones que le tocan y una ya leida.
CALL sp_tmp_sembrar_notificacion(2, 'Nueva acta de entrada por registrar',
     'El evento Charla de Ciberseguridad para Estudiantes fue aprobado. Registra el acta de entrada de Laboratorio V-201 y fírmala como administrador.',
     'EV-504', 'actas/recepcion/registrar/EV-504', 'bi-box-arrow-in-right', FALSE, 2);
CALL sp_tmp_sembrar_notificacion(2, 'Acta de salida por registrar',
     'El Taller de Python para Ciencia de Datos ya se realizó y el organizador firmó la entrada. Registra la devolución de Laboratorio V-201.',
     'EV-506', 'actas/salida/registrar/EV-506', 'bi-box-arrow-right', FALSE, 5);
CALL sp_tmp_sembrar_notificacion(2, 'Devolución pendiente de registro',
     'El Seminario de Derecho Digital terminó ayer. Registra el acta de salida con el conteo del inventario.',
     'EV-507', 'actas/salida/registrar/EV-507', 'bi-box-arrow-right', FALSE, 20);
CALL sp_tmp_sembrar_notificacion(2, 'Acta firmada por el organizador',
     'Círculo de IA PUCP firmó el acta de entrada del Taller de Inteligencia Artificial Generativa en conformidad.',
     'EV-501', 'actas/ver/REC-EV-501', 'bi-pen', TRUE, 72);

-- Circulo de IA (Organizador): dos firmas pendientes y una confirmacion ya leida.
CALL sp_tmp_sembrar_notificacion(11, 'Acta de entrada pendiente de tu firma',
     'El administrador generó el acta de entrada de Laboratorio V-201 para el Workshop de Robótica Educativa. Revísala y fírmala digitalmente.',
     'EV-508', 'actas/ver/REC-EV-508', 'bi-pen', FALSE, 3);
CALL sp_tmp_sembrar_notificacion(11, 'Acta de salida pendiente de tu firma',
     'El administrador registró la devolución de Laboratorio V-201 (Feria de Emprendimiento TI) con daños reportados. Revísala y fírmala digitalmente.',
     'EV-509', 'actas/ver/SAL-EV-509', 'bi-pen', FALSE, 30);
CALL sp_tmp_sembrar_notificacion(11, 'Acta de entrada firmada correctamente',
     'Tu firma quedó registrada en el acta de entrada del Taller de Python para Ciencia de Datos.',
     'EV-506', 'actas/ver/REC-EV-506', 'bi-patch-check', TRUE, 48);

-- Valentino Ramirez (Autoridad): un aviso informativo SIN enlace y una confirmacion leida.
CALL sp_tmp_sembrar_notificacion(12, 'Tu evento fue aprobado',
     'La Hackaton de Datos Abiertos fue aprobada. El administrador del espacio generará el acta de entrada antes del evento.',
     'EV-505', NULL, 'bi-calendar-check', FALSE, 6);
CALL sp_tmp_sembrar_notificacion(12, 'Acta de entrada firmada correctamente',
     'Tu firma como autoridad responsable quedó registrada en el acta de entrada del Seminario de Derecho Digital.',
     'EV-507', 'actas/ver/REC-EV-507', 'bi-patch-check', TRUE, 24);

DROP PROCEDURE IF EXISTS sp_tmp_sembrar_notificacion;

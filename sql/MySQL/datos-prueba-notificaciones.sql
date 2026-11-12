-- =====================================================================
-- EVENTIA - datos-prueba-notificaciones.sql      (SOLO DESARROLLO / DEMO)
-- Notificaciones de ejemplo para los usuarios de prueba (ids 2, 11 y 12).
-- NO ejecutar en produccion: crearia avisos falsos. Se separo de
-- procedimientos-notificacion.sql, que ahora solo define columnas y
-- procedimientos.
--
-- Ejecutar DESPUES de procedimientos-notificacion.sql y, para la seccion 4,
-- de procedimientos-acta.sql (usa los eventos EV-504 a EV-509).
-- =====================================================================
USE eventia;
SET NAMES utf8mb4;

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

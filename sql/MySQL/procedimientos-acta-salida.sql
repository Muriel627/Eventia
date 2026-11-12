-- =====================================================================
-- EVENTIA - procedimientos-acta-salida.sql          (RF-11)
-- sp_insertar_acta_salida y sp_actualizar_acta_salida ya NO inventan el
-- detalle de danos: si hubo danos y el detalle viene vacio, rechazan con
-- SQLSTATE 45000 (la API lo devuelve como 400). Antes ponian el texto
-- 'Se registraron danos durante el evento.' y la base daba por bueno un
-- acta sin detalle real.
-- Se puede ejecutar varias veces. Ejecutar sobre una base ya creada con eventiaFinal.sql.
-- =====================================================================
USE eventia;
SET NAMES utf8mb4;

DROP PROCEDURE IF EXISTS sp_insertar_acta_salida;
DROP PROCEDURE IF EXISTS sp_actualizar_acta_salida;

DELIMITER $$

CREATE PROCEDURE sp_insertar_acta_salida(
    IN p_idActa                  VARCHAR(30),
    IN p_idEvento                VARCHAR(20),
    IN p_estadoEspacio           VARCHAR(50),
    IN p_observaciones           TEXT,
    IN p_fechaHoraRegistro       DATETIME,
    IN p_estadoEquipamientoFinal VARCHAR(100),
    IN p_huboDanios              BOOLEAN,
    IN p_detalleDanios           TEXT,
    IN p_puntaje                 TINYINT UNSIGNED,
    IN p_vistado                 BOOLEAN
)
BEGIN
    DECLARE v_detalleDanios TEXT;

    IF p_huboDanios = FALSE THEN
        SET v_detalleDanios = NULL;
    ELSEIF p_detalleDanios IS NULL OR TRIM(p_detalleDanios) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Si hubo danios, describa el detalle.';
    ELSE
        SET v_detalleDanios = TRIM(p_detalleDanios);
    END IF;

INSERT INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro)
VALUES (p_idActa, 'SALIDA', p_idEvento, p_estadoEspacio,
        IFNULL(p_observaciones, ''), IFNULL(p_fechaHoraRegistro, NOW()))
    ON DUPLICATE KEY UPDATE
                         estadoEspacio     = p_estadoEspacio,
                         observaciones     = IFNULL(p_observaciones, observaciones),
                         fechaHoraRegistro = IFNULL(p_fechaHoraRegistro, fechaHoraRegistro);

INSERT INTO ACTA_SALIDA (idActa, estadoEquipamientoFinal, huboDanios, detalleDanios, puntaje, vistado)
VALUES (p_idActa, p_estadoEquipamientoFinal, p_huboDanios, v_detalleDanios, p_puntaje, p_vistado)
    ON DUPLICATE KEY UPDATE
                         estadoEquipamientoFinal = p_estadoEquipamientoFinal,
                         huboDanios              = p_huboDanios,
                         detalleDanios           = v_detalleDanios,
                         puntaje                 = p_puntaje,
                         vistado                 = p_vistado;

-- RF-11: el visto bueno del acta decide si el organizador puede volver a reservar
UPDATE ORGANIZADOR o
    JOIN EVENTO e ON e.idOrganizador = o.idAsistente
    SET o.tieneOportunidad = p_vistado
WHERE e.idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_actualizar_acta_salida(
    IN p_idActa                  VARCHAR(30),
    IN p_estadoEspacio           VARCHAR(50),
    IN p_observaciones           TEXT,
    IN p_estadoEquipamientoFinal VARCHAR(100),
    IN p_huboDanios              BOOLEAN,
    IN p_detalleDanios           TEXT,
    IN p_puntaje                 TINYINT UNSIGNED,
    IN p_vistado                 BOOLEAN
)
BEGIN
    DECLARE v_detalleDanios TEXT;

    IF p_huboDanios = FALSE THEN
        SET v_detalleDanios = NULL;
    ELSEIF p_detalleDanios IS NULL OR TRIM(p_detalleDanios) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Si hubo danios, describa el detalle.';
    ELSE
        SET v_detalleDanios = TRIM(p_detalleDanios);
    END IF;

UPDATE ACTA
SET estadoEspacio = p_estadoEspacio,
    observaciones = IFNULL(p_observaciones, observaciones)
WHERE idActa = p_idActa;

UPDATE ACTA_SALIDA
SET estadoEquipamientoFinal = p_estadoEquipamientoFinal,
    huboDanios              = p_huboDanios,
    detalleDanios           = v_detalleDanios,
    puntaje                 = p_puntaje,
    vistado                 = p_vistado
WHERE idActa = p_idActa;

UPDATE ORGANIZADOR o
    JOIN EVENTO e ON e.idOrganizador = o.idAsistente
    JOIN ACTA a   ON a.idEvento = e.idEvento
    SET o.tieneOportunidad = p_vistado
WHERE a.idActa = p_idActa;
END$$

DELIMITER ;

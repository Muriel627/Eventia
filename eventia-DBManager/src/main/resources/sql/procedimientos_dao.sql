-- =====================================================================
-- EVENTIA - Correccion de ACTAS y AUDITORIA (RF-11, RF-12)
--
-- Ejecutar DESPUES de procedimientos_dao.sql: reemplaza los SP de actas
-- con la misma firma que ya usa Java y agrega lo que faltaba.
--
-- Que corrige:
--  1. Crea la tabla REGISTRO_AUDITORIA (sp_insertar_auditoria la usaba pero no existia).
--  2. sp_insertar_acta_salida y sp_actualizar_acta_salida ahora tambien actualizan
--     ORGANIZADOR.tieneOportunidad = vistado (antes solo se cambiaba en memoria).
--  3. Nuevo sp_eliminar_acta_recepcion (el DAO usaba un UPDATE a columnas que no existen).
--  4. Nuevo sp_obtener_rating_organizador: promedio de puntajes de sus actas de salida.
--
-- Todos estos SP hacen varias escrituras: el BL los llama dentro de una
-- transaccion (TransaccionalContext), asi que se guardan completos o no se guardan.
-- =====================================================================
USE eventia;

-- ---------------------------------------------------------------------
-- 1. Tabla de auditoria (si ya existe no la toca)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS REGISTRO_AUDITORIA (
                                                  idRegistro        INT UNSIGNED NOT NULL AUTO_INCREMENT,
                                                  idUsuario         INT UNSIGNED NULL,          -- NULL = accion del sistema
                                                  accionRealizada   VARCHAR(100) NOT NULL,
    entidadAfectada   VARCHAR(100) NOT NULL,
    idEntidadAfectada INT          NULL,
    estadoAnterior    VARCHAR(200) NULL,
    estadoNuevo       VARCHAR(200) NULL,
    motivo            TEXT         NULL,
    fechaHora         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (idRegistro),
    KEY idx_auditoria_fecha (fechaHora),
    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (idUsuario)
    REFERENCES USUARIO (idUsuario) ON DELETE SET NULL
    ) ENGINE=InnoDB;

DROP PROCEDURE IF EXISTS sp_insertar_acta_recepcion;
DROP PROCEDURE IF EXISTS sp_eliminar_acta_recepcion;
DROP PROCEDURE IF EXISTS sp_insertar_acta_salida;
DROP PROCEDURE IF EXISTS sp_actualizar_acta_salida;
DROP PROCEDURE IF EXISTS sp_eliminar_acta_salida;
DROP PROCEDURE IF EXISTS sp_obtener_rating_organizador;

DELIMITER //

-- ---------------------------------------------------------------------
-- ACTA DE RECEPCION (ACTA + ACTA_RECEPCION)
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_acta_recepcion(
    IN p_idActa               VARCHAR(30),
    IN p_idEvento             VARCHAR(20),
    IN p_estadoEspacio        VARCHAR(50),
    IN p_observaciones        TEXT,
    IN p_fechaHoraRegistro    DATETIME,
    IN p_mobiliarioCompleto   BOOLEAN,
    IN p_observacionesEntrega TEXT
)
BEGIN
INSERT INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro)
VALUES (p_idActa, 'RECEPCION', p_idEvento, p_estadoEspacio, IFNULL(p_observaciones, ''), IFNULL(p_fechaHoraRegistro, NOW()))
    ON DUPLICATE KEY UPDATE
                         estadoEspacio     = p_estadoEspacio,
                         observaciones     = IFNULL(p_observaciones, observaciones),
                         fechaHoraRegistro = IFNULL(p_fechaHoraRegistro, fechaHoraRegistro);

INSERT INTO ACTA_RECEPCION (idActa, mobiliarioCompleto, observacionesEntrega)
VALUES (p_idActa, p_mobiliarioCompleto, p_observacionesEntrega)
    ON DUPLICATE KEY UPDATE
                         mobiliarioCompleto   = p_mobiliarioCompleto,
                         observacionesEntrega = p_observacionesEntrega;
END //

-- Borra el acta; ACTA_RECEPCION se borra sola por ON DELETE CASCADE
CREATE PROCEDURE sp_eliminar_acta_recepcion(
    IN p_idActa VARCHAR(30)
)
BEGIN
DELETE FROM ACTA WHERE idActa = p_idActa AND tipoActa = 'RECEPCION';
END //

-- ---------------------------------------------------------------------
-- ACTA DE SALIDA (ACTA + ACTA_SALIDA + ORGANIZADOR.tieneOportunidad)
-- ---------------------------------------------------------------------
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
ELSE
        SET v_detalleDanios = IF(p_detalleDanios IS NULL OR TRIM(p_detalleDanios) = '',
                                 'Se registraron danos durante el evento.', p_detalleDanios);
END IF;

INSERT INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro)
VALUES (p_idActa, 'SALIDA', p_idEvento, p_estadoEspacio, IFNULL(p_observaciones, ''), IFNULL(p_fechaHoraRegistro, NOW()))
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
END //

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
ELSE
        SET v_detalleDanios = IF(p_detalleDanios IS NULL OR TRIM(p_detalleDanios) = '',
                                 'Se registraron danos durante el evento.', p_detalleDanios);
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
END //

-- Borra el acta; ACTA_SALIDA se borra sola por ON DELETE CASCADE
CREATE PROCEDURE sp_eliminar_acta_salida(
    IN p_idActa VARCHAR(30)
)
BEGIN
DELETE FROM ACTA WHERE idActa = p_idActa AND tipoActa = 'SALIDA';
END //

-- ---------------------------------------------------------------------
-- RATING del organizador = promedio de puntajes (0-5) de sus actas de salida.
-- Sin actas evaluadas devuelve 5.00 (igual que el valor inicial en Java).
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_obtener_rating_organizador(
    IN p_idOrganizador INT
)
BEGIN
SELECT IFNULL(ROUND(AVG(s.puntaje), 2), 5.00) AS rating,
       COUNT(s.idActa)                       AS actasEvaluadas
FROM EVENTO e
         JOIN ACTA a         ON a.idEvento = e.idEvento AND a.tipoActa = 'SALIDA'
         JOIN ACTA_SALIDA s  ON s.idActa = a.idActa
WHERE e.idOrganizador = p_idOrganizador;
END //

DELIMITER ;


DROP PROCEDURE IF EXISTS sp_obtener_acta_recepcion_por_evento;
DELIMITER //
CREATE PROCEDURE sp_obtener_acta_recepcion_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
SELECT
    a.idActa,
    a.tipoActa,
    a.idEvento,
    a.estadoEspacio,
    a.observaciones,
    a.fechaHoraRegistro,
    ar.mobiliarioCompleto,
    ar.observacionesEntrega
FROM ACTA a
         INNER JOIN ACTA_RECEPCION ar ON a.idActa = ar.idActa
WHERE a.idEvento = p_idEvento AND a.tipoActa = 'RECEPCION'
ORDER BY a.fechaHoraRegistro DESC
    LIMIT 1;
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_obtener_acta_recepcion_por_id;
DELIMITER //
CREATE PROCEDURE sp_obtener_acta_recepcion_por_id(
    IN p_idActa VARCHAR(30)
)
BEGIN
SELECT
    a.idActa,
    a.tipoActa,
    a.idEvento,
    a.estadoEspacio,
    a.observaciones,
    a.fechaHoraRegistro,
    ar.mobiliarioCompleto,
    ar.observacionesEntrega
FROM ACTA a
         INNER JOIN ACTA_RECEPCION ar ON a.idActa = ar.idActa
WHERE a.idActa = p_idActa;
END //
DELIMITER ;



DROP PROCEDURE IF EXISTS sp_obtener_acta_salida_por_evento;
DELIMITER //
CREATE PROCEDURE sp_obtener_acta_salida_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
SELECT
    a.idActa,
    a.tipoActa,
    a.idEvento,
    a.estadoEspacio,
    a.observaciones,
    a.fechaHoraRegistro,
    asl.estadoEquipamientoFinal,
    asl.huboDanios,
    asl.detalleDanios,
    asl.puntaje,
    asl.vistado
FROM ACTA a
         INNER JOIN ACTA_SALIDA asl ON a.idActa = asl.idActa
WHERE a.idEvento = p_idEvento AND a.tipoActa = 'SALIDA'
ORDER BY a.fechaHoraRegistro DESC
    LIMIT 1;
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_obtener_acta_salida_por_id;
DELIMITER //
CREATE PROCEDURE sp_obtener_acta_salida_por_id(
    IN p_idActa VARCHAR(30)
)
BEGIN
SELECT
    a.idActa,
    a.tipoActa,
    a.idEvento,
    a.estadoEspacio,
    a.observaciones,
    a.fechaHoraRegistro,
    asl.estadoEquipamientoFinal,
    asl.huboDanios,
    asl.detalleDanios,
    asl.puntaje,
    asl.vistado
FROM ACTA a
         INNER JOIN ACTA_SALIDA asl ON a.idActa = asl.idActa
WHERE a.idActa = p_idActa;
END //
DELIMITER ;



--PROCEDIMIENTOS PARA REGISTRO DE APROBACION
DROP PROCEDURE IF EXISTS sp_insertar_aprobacion;
DELIMITER //
CREATE PROCEDURE sp_insertar_aprobacion(
    OUT p_idAprobacion INT UNSIGNED,
    IN p_idEvento VARCHAR(20),
    IN p_tipoAprobacion ENUM('AUTORIDAD','ADMINISTRADOR_ESPACIO'),
    IN p_estadoAprobacion ENUM('PENDIENTE','APROBADO','RECHAZADO'),
    IN p_esObligatoria BOOLEAN,
    IN p_fechaEmision DATETIME,
    IN p_idResponsable INT UNSIGNED
        )
BEGIN
INSERT INTO REGISTRO_APROBACION(
    idEvento,
    tipoAprobacion,
    estadoAprobacion,
    esObligatoria,
    fechaEmision,
    fechaRespuesta,
    motivoRechazo,
    idResponsable
)
VALUES (
           p_idEvento,
           p_tipoAprobacion,
           IFNULL(p_estadoAprobacion, 'PENDIENTE'),
           IFNULL(p_esObligatoria, TRUE),
           IFNULL(p_fechaEmision, NOW()),
           NULL,
           NULL,
           p_idResponsable
       );

SET p_idAprobacion = LAST_INSERT_ID();
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_actualizar_estado_aprobacion;
DELIMITER //
CREATE PROCEDURE sp_actualizar_estado_aprobacion(
    IN p_idAprobacion INT UNSIGNED,
    IN p_nuevoEstado ENUM('PENDIENTE','APROBADO','RECHAZADO'),
    IN p_motivoRechazo TEXT,
    IN p_fechaRespuesta DATETIME
        )
BEGIN
    DECLARE v_fechaRespuesta DATETIME;
    DECLARE v_motivoRechazo TEXT;

    SET v_fechaRespuesta = IFNULL(p_fechaRespuesta, NOW());

    IF p_nuevoEstado = 'APROBADO' THEN
        SET v_motivoRechazo = NULL;
    ELSEIF p_nuevoEstado = 'RECHAZADO' THEN
        SET v_motivoRechazo = IFNULL(p_motivoRechazo, 'Rechazo emitido sin justificación detallada.');
ELSE
        SET v_fechaRespuesta = NULL;
        SET v_motivoRechazo = NULL;
END IF;

UPDATE REGISTRO_APROBACION
SET estadoAprobacion = p_nuevoEstado,
    motivoRechazo = v_motivoRechazo,
    fechaRespuesta = v_fechaRespuesta
WHERE idAprobacion = p_idAprobacion;
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_listar_aprobaciones_por_evento;
DELIMITER //
CREATE PROCEDURE sp_listar_aprobaciones_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
SELECT
    idAprobacion,
    idEvento,
    tipoAprobacion,
    estadoAprobacion,
    esObligatoria,
    fechaEmision,
    fechaRespuesta,
    motivoRechazo,
    idResponsable
FROM REGISTRO_APROBACION
WHERE idEvento = p_idEvento
ORDER BY fechaEmision ASC;
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_obtener_aprobacion_por_id;
DELIMITER //
CREATE PROCEDURE sp_obtener_aprobacion_por_id(
    IN p_idAprobacion INT UNSIGNED
)
BEGIN
SELECT
    idAprobacion,
    idEvento,
    tipoAprobacion,
    estadoAprobacion,
    esObligatoria,
    fechaEmision,
    fechaRespuesta,
    motivoRechazo,
    idResponsable
FROM REGISTRO_APROBACION
WHERE idAprobacion = p_idAprobacion;
END //
DELIMITER ;

-- REGISTRO DE AUDITORIA
DROP PROCEDURE IF EXISTS sp_insertar_auditoria;
DELIMITER //
CREATE PROCEDURE sp_insertar_auditoria(
    OUT p_idRegistro INT UNSIGNED,
    IN p_idUsuario INT UNSIGNED,
    IN p_accionRealizada VARCHAR(100),
    IN p_entidadAfectada VARCHAR(100),
    IN p_idEntidadAfectada INT,
    IN p_estadoAnterior VARCHAR(200),
    IN p_estadoNuevo VARCHAR(200),
    IN p_motivo TEXT,
    IN p_fechaHora DATETIME
)
BEGIN
INSERT INTO REGISTRO_AUDITORIA(
    idUsuario,
    accionRealizada,
    entidadAfectada,
    idEntidadAfectada,
    estadoAnterior,
    estadoNuevo,
    motivo,
    fechaHora
)
VALUES (
           IF(p_idUsuario <= 0, NULL, p_idUsuario),
           p_accionRealizada,
           p_entidadAfectada,
           p_idEntidadAfectada,
           p_estadoAnterior,
           p_estadoNuevo,
           p_motivo,
           IFNULL(p_fechaHora, NOW())
       );

SET p_idRegistro = LAST_INSERT_ID();
END //
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_listar_auditorias;
DELIMITER //
CREATE PROCEDURE sp_listar_auditorias()
BEGIN
SELECT
    idRegistro,
    idUsuario,
    accionRealizada,
    entidadAfectada,
    idEntidadAfectada,
    estadoAnterior,
    estadoNuevo,
    motivo,
    fechaHora
FROM REGISTRO_AUDITORIA
ORDER BY fechaHora DESC;
END //
DELIMITER ;

-- Listado de actas de salida (se habia borrado al integrar las correcciones)
DROP PROCEDURE IF EXISTS sp_listar_actas_salida;
DELIMITER //
CREATE PROCEDURE sp_listar_actas_salida()
BEGIN
SELECT
    a.idActa,
    a.tipoActa,
    a.idEvento,
    a.estadoEspacio,
    a.observaciones,
    a.fechaHoraRegistro,
    asl.estadoEquipamientoFinal,
    asl.huboDanios,
    asl.detalleDanios,
    asl.puntaje,
    asl.vistado
FROM ACTA a
         INNER JOIN ACTA_SALIDA asl ON a.idActa = asl.idActa
ORDER BY a.fechaHoraRegistro DESC;
END //
DELIMITER ;

-- =====================================================================
-- EVENTIA - procedimientos-acta.sql               (Integrante 5: RF-11)
-- Actas de entrega (recepcion) y devolucion (salida), con conteo de
-- inventario y firma digital del Administrador y del Organizador.
--
-- Ejecutar DESPUES de procedimientos-usuario.sql (usa ORGANIZADOR.unidad).
-- No depende de codigo de otros integrantes: lee EVENTO, ESPACIO e
-- ITEM_INVENTARIO directamente, que ya existen en el script base.
-- =====================================================================
USE eventia;
-- Las tildes (Círculo, Ramírez...) se guardan bien aunque el cliente use otra codificación.
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. Tablas nuevas (se pueden ejecutar varias veces)
-- ---------------------------------------------------------------------

-- Conteo del inventario de cada acta: lo que se esperaba y lo que se verifico.
CREATE TABLE IF NOT EXISTS ACTA_ITEM (
    idActaItem         INT UNSIGNED      NOT NULL AUTO_INCREMENT,
    idActa             VARCHAR(30)       NOT NULL,
    idArticulo         INT UNSIGNED      NULL,
    nombreArticulo     VARCHAR(80)       NOT NULL,
    cantidadEsperada   SMALLINT UNSIGNED NOT NULL,
    cantidadVerificada SMALLINT UNSIGNED NOT NULL,
    estado             ENUM('DISPONIBLE','DANIADO','EN_MANTENIMIENTO','FALTANTE') NOT NULL DEFAULT 'DISPONIBLE',
    observacion        VARCHAR(255)      NULL,
    PRIMARY KEY (idActaItem),
    UNIQUE KEY uq_actaitem_nombre (idActa, nombreArticulo),
    CONSTRAINT fk_actaitem_acta FOREIGN KEY (idActa)
        REFERENCES ACTA (idActa) ON DELETE CASCADE,
    CONSTRAINT fk_actaitem_articulo FOREIGN KEY (idArticulo)
        REFERENCES ARTICULO (idArticulo)
) ENGINE=InnoDB;

-- Firma digital: una por rol y por acta. La observacion del organizador
-- (su descargo sobre la entrega o la devolucion) viaja con su firma.
CREATE TABLE IF NOT EXISTS FIRMA_ACTA (
    idFirma            INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    idActa             VARCHAR(30)   NOT NULL,
    rolFirmante        ENUM('ADMINISTRADOR','ORGANIZADOR') NOT NULL,
    idFirmante         INT UNSIGNED  NOT NULL,
    nombreFirmante     VARCHAR(150)  NOT NULL,
    cargo              VARCHAR(120)  NOT NULL,
    fechaHora          DATETIME      NOT NULL,
    codigoVerificacion CHAR(12)      NOT NULL,
    observacion        TEXT          NULL,
    PRIMARY KEY (idFirma),
    UNIQUE KEY uq_firma_acta_rol (idActa, rolFirmante),
    CONSTRAINT fk_firma_acta FOREIGN KEY (idActa)
        REFERENCES ACTA (idActa) ON DELETE CASCADE,
    CONSTRAINT fk_firma_firmante FOREIGN KEY (idFirmante)
        REFERENCES ASISTENTE (idAsistente)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. Vistas
-- ---------------------------------------------------------------------

-- Eventos aprobados con el estado de sus actas (para "Nueva acta" y
-- "Registrar salida"). idOficina = oficina duena del espacio.
CREATE OR REPLACE VIEW vw_evento_acta AS
SELECT e.idEvento,
       e.nombre,
       e.fecha,
       e.horaInicio,
       e.horaFin,
       e.tipoEstadoEvento                                           AS estado,
       es.idEspacio,
       es.nombre                                                    AS espacio,
       es.ubicacion,
       es.idOficina,
       ofi.nombre                                                   AS oficina,
       e.idOrganizador,
       COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
       (SELECT COUNT(*) FROM INSCRIPCION i
         WHERE i.idEvento = e.idEvento
           AND i.estadoInscripcion IN ('CONFIRMADA','REPROGRAMADA'))  AS inscritos,
       ar.idActa                                                    AS idActaRecepcion,
       (fro.idFirma IS NOT NULL)                                    AS recepcionFirmadaOrganizador,
       sa.idActa                                                    AS idActaSalida
  FROM EVENTO e
  JOIN ESPACIO es       ON es.idEspacio    = e.idEspacio
  JOIN OFICINA ofi      ON ofi.idOficina   = es.idOficina
  JOIN ORGANIZADOR org  ON org.idAsistente = e.idOrganizador
  JOIN ASISTENTE a      ON a.idAsistente   = e.idOrganizador
  LEFT JOIN ACTA ar     ON ar.idEvento = e.idEvento AND ar.tipoActa = 'RECEPCION'
  LEFT JOIN FIRMA_ACTA fro ON fro.idActa = ar.idActa AND fro.rolFirmante = 'ORGANIZADOR'
  LEFT JOIN ACTA sa     ON sa.idEvento = e.idEvento AND sa.tipoActa = 'SALIDA';

-- Acta completa: datos del acta + evento + espacio + organizador + las dos firmas.
CREATE OR REPLACE VIEW vw_acta AS
SELECT ac.idActa,
       ac.tipoActa,
       ac.idEvento,
       ve.nombre            AS evento,
       ve.fecha             AS fechaEvento,
       ve.horaInicio,
       ve.horaFin,
       ve.espacio,
       ve.ubicacion,
       ve.idOficina,
       ve.idOrganizador,
       ve.organizador,
       ac.estadoEspacio,
       ac.observaciones,
       ac.fechaHoraRegistro,
       COALESCE(rec.mobiliarioCompleto, FALSE) AS mobiliarioCompleto,
       rec.observacionesEntrega,
       sal.estadoEquipamientoFinal,
       COALESCE(sal.huboDanios, FALSE)         AS huboDanios,
       sal.detalleDanios,
       COALESCE(sal.puntaje, 0)                AS puntaje,
       COALESCE(sal.vistado, FALSE)            AS vistado,
       fa.idFirmante         AS adminId,
       fa.nombreFirmante     AS adminFirmante,
       fa.cargo              AS adminCargo,
       fa.fechaHora          AS adminFecha,
       fa.codigoVerificacion AS adminCodigo,
       fo.nombreFirmante     AS orgFirmante,
       fo.cargo              AS orgCargo,
       fo.fechaHora          AS orgFecha,
       fo.codigoVerificacion AS orgCodigo,
       fo.observacion        AS orgObservacion
  FROM ACTA ac
  JOIN vw_evento_acta ve     ON ve.idEvento = ac.idEvento
  LEFT JOIN ACTA_RECEPCION rec ON rec.idActa = ac.idActa
  LEFT JOIN ACTA_SALIDA sal    ON sal.idActa = ac.idActa
  LEFT JOIN FIRMA_ACTA fa      ON fa.idActa = ac.idActa AND fa.rolFirmante = 'ADMINISTRADOR'
  LEFT JOIN FIRMA_ACTA fo      ON fo.idActa = ac.idActa AND fo.rolFirmante = 'ORGANIZADOR';

-- Reputacion del organizador (RF-11): promedio de los puntajes de sus actas
-- de salida. La puede usar I4 en la evaluacion de solicitudes (RF-08).
CREATE OR REPLACE VIEW vw_rating_organizador AS
SELECT o.idAsistente                         AS idOrganizador,
       ROUND(COALESCE(AVG(s.puntaje), 5), 2) AS rating,
       COUNT(s.idActa)                       AS actasEvaluadas,
       COALESCE(SUM(s.huboDanios), 0)        AS incidentes,
       o.tieneOportunidad
  FROM ORGANIZADOR o
  LEFT JOIN EVENTO e      ON e.idOrganizador = o.idAsistente
  LEFT JOIN ACTA a        ON a.idEvento = e.idEvento AND a.tipoActa = 'SALIDA'
  LEFT JOIN ACTA_SALIDA s ON s.idActa = a.idActa
 GROUP BY o.idAsistente, o.tieneOportunidad;

-- ---------------------------------------------------------------------
-- 3. Procedimientos
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_listar_eventos_para_acta;
DROP PROCEDURE IF EXISTS sp_obtener_evento_para_acta;
DROP PROCEDURE IF EXISTS sp_listar_inventario_de_evento;
DROP PROCEDURE IF EXISTS sp_listar_actas;
DROP PROCEDURE IF EXISTS sp_obtener_acta;
DROP PROCEDURE IF EXISTS sp_listar_items_acta;
DROP PROCEDURE IF EXISTS sp_insertar_item_acta;
DROP PROCEDURE IF EXISTS sp_firmar_acta;

DELIMITER $$

CREATE PROCEDURE sp_listar_eventos_para_acta()
BEGIN
    SELECT * FROM vw_evento_acta
     WHERE estado IN ('APROBADO', 'REPROGRAMADO')
     ORDER BY fecha, horaInicio;
END$$

CREATE PROCEDURE sp_obtener_evento_para_acta(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT * FROM vw_evento_acta WHERE idEvento = p_idEvento;
END$$

-- Inventario registrado del espacio del evento: base para el conteo.
CREATE PROCEDURE sp_listar_inventario_de_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT ar.idArticulo, ar.nombre AS nombreArticulo, it.cantidad
      FROM EVENTO e
      JOIN ITEM_INVENTARIO it ON it.idEspacio = e.idEspacio
      JOIN ARTICULO ar        ON ar.idArticulo = it.idArticulo
     WHERE e.idEvento = p_idEvento
     ORDER BY ar.nombre;
END$$

CREATE PROCEDURE sp_listar_actas()
BEGIN
    SELECT * FROM vw_acta ORDER BY fechaHoraRegistro DESC;
END$$

CREATE PROCEDURE sp_obtener_acta(
    IN p_idActa VARCHAR(30)
)
BEGIN
    SELECT * FROM vw_acta WHERE idActa = p_idActa;
END$$

CREATE PROCEDURE sp_listar_items_acta(
    IN p_idActa VARCHAR(30)
)
BEGIN
    SELECT idActaItem, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado, observacion
      FROM ACTA_ITEM
     WHERE idActa = p_idActa
     ORDER BY nombreArticulo;
END$$

CREATE PROCEDURE sp_insertar_item_acta(
    IN p_idActa             VARCHAR(30),
    IN p_idArticulo         INT UNSIGNED,
    IN p_nombreArticulo     VARCHAR(80),
    IN p_cantidadEsperada   SMALLINT UNSIGNED,
    IN p_cantidadVerificada SMALLINT UNSIGNED,
    IN p_estado             VARCHAR(20),
    IN p_observacion        VARCHAR(255)
)
BEGIN
    INSERT INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado, observacion)
    VALUES (p_idActa, p_idArticulo, p_nombreArticulo, p_cantidadEsperada, p_cantidadVerificada,
            p_estado, NULLIF(TRIM(p_observacion), ''));
END$$

-- Firma de un acta. Reglas que se cumplen aqui mismo, en la base de datos:
--  - cada rol firma una sola vez;
--  - el organizador firma DESPUES del administrador;
--  - solo firma como organizador quien organiza el evento.
CREATE PROCEDURE sp_firmar_acta(
    IN p_idActa             VARCHAR(30),
    IN p_rol                VARCHAR(20),
    IN p_idFirmante         INT UNSIGNED,
    IN p_nombreFirmante     VARCHAR(150),
    IN p_cargo              VARCHAR(120),
    IN p_codigoVerificacion CHAR(12),
    IN p_observacion        TEXT
)
BEGIN
    DECLARE v_idOrganizador INT UNSIGNED;

    SELECT e.idOrganizador INTO v_idOrganizador
      FROM ACTA a JOIN EVENTO e ON e.idEvento = a.idEvento
     WHERE a.idActa = p_idActa;

    IF v_idOrganizador IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el acta indicada.';
    END IF;

    IF EXISTS (SELECT 1 FROM FIRMA_ACTA WHERE idActa = p_idActa AND rolFirmante = p_rol) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El acta ya tiene la firma de ese rol.';
    END IF;

    IF p_rol = 'ORGANIZADOR' THEN
        IF NOT EXISTS (SELECT 1 FROM FIRMA_ACTA WHERE idActa = p_idActa AND rolFirmante = 'ADMINISTRADOR') THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El administrador del espacio debe firmar primero.';
        END IF;
        IF p_idFirmante <> v_idOrganizador THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el organizador del evento puede firmar como organizador.';
        END IF;
    END IF;

    INSERT INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion, observacion)
    VALUES (p_idActa, p_rol, p_idFirmante, p_nombreFirmante, p_cargo, NOW(), p_codigoVerificacion,
            NULLIF(TRIM(p_observacion), ''));
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- 4. Datos de prueba de actas
--    Usan las cuentas de prueba de I1 (docs/usuarios-de-prueba.md):
--      Jorge Paredes (id 2) administra la oficina 2 -> espacio 2
--      Rosa Quispe   (id 1) administra la oficina 1 -> espacios 1, 3 a 7
--      Circulo de IA (id 11) y Valentino Ramirez (id 12) organizan
-- ---------------------------------------------------------------------

-- 4.1 Firmas de las actas que ya existian (EV-005): quedan cerradas.
INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-005', 'ADMINISTRADOR', 1, 'Rosa Elena Quispe', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '09:45:00'), 'A1B2C3D4E5F6'),
    ('REC-EV-005', 'ORGANIZADOR',   4, 'Lucia Torres',      'Organizador responsable',   TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '10:05:00'), 'B2C3D4E5F6A1'),
    ('SAL-EV-005', 'ADMINISTRADOR', 1, 'Rosa Elena Quispe', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '14:20:00'), 'C3D4E5F6A1B2'),
    ('SAL-EV-005', 'ORGANIZADOR',   4, 'Lucia Torres',      'Organizador responsable',   TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '14:40:00'), 'D4E5F6A1B2C3');

-- 4.2 Eventos aprobados de las cuentas de prueba (para poder demostrar el flujo).
INSERT IGNORE INTO EVENTO (idEvento, nombre, descripcion, tipoEvento, tipoModalidad, tipoEstadoEvento,
                           fecha, horaInicio, horaFin, idEspacio, idOrganizador) VALUES
    ('EV-501', 'Taller de Inteligencia Artificial Generativa', 'Taller practico de IA generativa.',
        'TALLER',   'PRESENCIAL', 'APROBADO', DATE_SUB(CURDATE(), INTERVAL 3 DAY), '15:00', '18:00', 2, 11),
    ('EV-502', 'Meetup de Machine Learning', 'Charlas cortas y networking.',
        'CHARLA',   'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 5 DAY), '17:00', '19:00', 2, 11),
    ('EV-503', 'Congreso de Derecho Constitucional 2026', 'Ponencias sobre reforma constitucional.',
        'CONGRESO', 'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:00', '13:00', 1, 12);

-- 4.3 EV-501 (ya realizado): entrada firmada por ambos; salida firmada por
--     el administrador y PENDIENTE de la firma del Circulo de IA.
CALL sp_insertar_acta_recepcion('REC-EV-501', 'EV-501', 'BUENO', 'Laboratorio limpio y ordenado.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:40:00'), TRUE, 'Se entregan las 30 computadoras operativas.');
CALL sp_insertar_acta_salida('SAL-EV-501', 'EV-501', 'BUENO', 'Devuelto a tiempo.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '18:20:00'), 'Equipos operativos', FALSE, NULL, 5, TRUE);

INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado) VALUES
    ('REC-EV-501', 3,  'Computadora de escritorio', 30, 30, 'DISPONIBLE'),
    ('REC-EV-501', 1,  'Proyector multimedia',       1,  1, 'DISPONIBLE'),
    ('SAL-EV-501', 3,  'Computadora de escritorio', 30, 30, 'DISPONIBLE'),
    ('SAL-EV-501', 1,  'Proyector multimedia',       1,  1, 'DISPONIBLE');

INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-501', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:40:00'), 'E5F6A1B2C3D4'),
    ('REC-EV-501', 'ORGANIZADOR',   11, 'Círculo de IA PUCP', 'Organizador responsable',   TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:55:00'), 'F6A1B2C3D4E5'),
    ('SAL-EV-501', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '18:20:00'), 'A2B3C4D5E6F1');

-- 4.4 EV-503 (Facultad de Derecho): entrada firmada por el administrador y
--     PENDIENTE de la firma de Valentino Ramirez (rol Autoridad).
CALL sp_insertar_acta_recepcion('REC-EV-503', 'EV-503', 'BUENO', 'Auditorio listo para el congreso.',
     NOW(), TRUE, 'Se entrega con sistema de sonido y proyector.');

INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-503', 'ADMINISTRADOR', 1, 'Rosa Elena Quispe', 'Administrador del espacio', NOW(), 'B3C4D5E6F1A2');

-- EV-502 no tiene actas: sirve para probar "Nueva acta de entrada" con Jorge Paredes.

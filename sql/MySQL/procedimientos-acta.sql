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
       IF(fra.idFirma IS NOT NULL, ar.idActa, NULL)                 AS idActaRecepcion,
       (fro.idFirma IS NOT NULL)                                    AS recepcionFirmadaOrganizador,
       IF(fsa.idFirma IS NOT NULL, sa.idActa, NULL)                 AS idActaSalida
  FROM EVENTO e
  JOIN ESPACIO es       ON es.idEspacio    = e.idEspacio
  JOIN OFICINA ofi      ON ofi.idOficina   = es.idOficina
  JOIN ORGANIZADOR org  ON org.idAsistente = e.idOrganizador
  JOIN ASISTENTE a      ON a.idAsistente   = e.idOrganizador
  LEFT JOIN ACTA ar     ON ar.idEvento = e.idEvento AND ar.tipoActa = 'RECEPCION'
  LEFT JOIN FIRMA_ACTA fro ON fro.idActa = ar.idActa AND fro.rolFirmante = 'ORGANIZADOR'
  LEFT JOIN ACTA sa     ON sa.idEvento = e.idEvento AND sa.tipoActa = 'SALIDA'
  -- Un acta sin la firma del administrador es un BORRADOR (lo crea el sistema): aun no cuenta como registrada.
  LEFT JOIN FIRMA_ACTA fra ON fra.idActa = ar.idActa AND fra.rolFirmante = 'ADMINISTRADOR'
  LEFT JOIN FIRMA_ACTA fsa ON fsa.idActa = sa.idActa AND fsa.rolFirmante = 'ADMINISTRADOR';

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

-- 4.5 CASOS PARA LA DEMO DEL ADMINISTRADOR (Jorge Paredes, id 2, oficina 2 -> Laboratorio V-201)
--     El administrador firma AL REGISTRAR el acta (su firma sale sola), asi que
--     "firmar" para el es registrar la entrada o la salida. Estos eventos dejan
--     cada accion lista para mostrarse con la cuenta de Jorge:
--       EV-504, EV-505, EV-510, EV-511 ... aprobados por ambos SIN actas
--                          -> aparecen en "Nueva Acta de Entrada" (firma de Jorge)
--       EV-506, EV-507 ... entrada firmada por ambos, evento ya realizado, SIN salida
--                          -> boton "Registrar Salida" (firma de Jorge)
--       EV-508 ........... entrada firmada por Jorge, FALTA el organizador (Circulo de IA)
--       EV-509 ........... salida con danos firmada por Jorge, FALTA el organizador (Circulo de IA)
--     Con el Circulo de IA (id 11) se muestra el panel de firma en EV-508 y EV-509.
--     Con Valentino Ramirez (id 12, Autoridad) se muestra en REC-EV-503.
INSERT IGNORE INTO EVENTO (idEvento, nombre, descripcion, tipoEvento, tipoModalidad, tipoEstadoEvento,
                           fecha, horaInicio, horaFin, idEspacio, idOrganizador) VALUES
    ('EV-504', 'Charla de Ciberseguridad para Estudiantes', 'Buenas practicas de seguridad digital.',
        'CHARLA',   'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 3 DAY), '10:00', '12:00', 2, 11),
    ('EV-505', 'Hackaton de Datos Abiertos', 'Competencia de analisis de datos con casos reales.',
        'HACKATON', 'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 7 DAY), '09:00', '13:00', 2, 12),
    ('EV-506', 'Taller de Python para Ciencia de Datos', 'Introduccion practica con notebooks.',
        'TALLER',   'PRESENCIAL', 'APROBADO', DATE_SUB(CURDATE(), INTERVAL 2 DAY), '14:00', '17:00', 2, 11),
    ('EV-507', 'Seminario de Derecho Digital', 'Proteccion de datos y firma digital.',
        'CHARLA',   'PRESENCIAL', 'APROBADO', DATE_SUB(CURDATE(), INTERVAL 1 DAY), '09:00', '12:00', 2, 12),
    ('EV-508', 'Workshop de Robotica Educativa', 'Armado y programacion de robots.',
        'TALLER',   'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 4 DAY), '15:00', '17:00', 2, 11),
    ('EV-509', 'Feria de Emprendimiento TI', 'Stands de proyectos y startups de la facultad.',
        'FERIA',    'PRESENCIAL', 'APROBADO', DATE_SUB(CURDATE(), INTERVAL 6 DAY), '10:00', '14:00', 2, 11),
    ('EV-510', 'Conferencia de Inteligencia Artificial Aplicada', 'Casos reales de IA en la industria peruana.',
        'CHARLA',   'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 6 DAY), '16:00', '18:00', 2, 11),
    ('EV-511', 'Taller de Diseno de Bases de Datos', 'Modelado relacional y buenas practicas con MySQL.',
        'TALLER',   'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 8 DAY), '14:00', '16:00', 2, 12);

-- Aprobados por AMBOS pasos (como si ya hubieran pasado por Aprobaciones): Carlos Mendoza (id 3, Autoridad)
-- da el visto bueno y Jorge Paredes (id 2, administrador del espacio) aprueba. Un evento solo llega a
-- APROBADO cuando el administrador aprueba, y desde ese momento aparece en "Nueva Acta de Entrada".
INSERT IGNORE INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria,
                                        fechaEmision, fechaRespuesta, motivoRechazo, idResponsable) VALUES
    ('EV-504', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 8 DAY, NULL, 3),
    ('EV-504', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 7 DAY, NULL, 2),
    ('EV-505', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 8 DAY, NULL, 3),
    ('EV-505', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 7 DAY, NULL, 2),
    ('EV-506', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 11 DAY, NULL, 3),
    ('EV-506', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 10 DAY, NULL, 2),
    ('EV-507', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 11 DAY, NULL, 3),
    ('EV-507', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 10 DAY, NULL, 2),
    ('EV-508', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 8 DAY, NULL, 3),
    ('EV-508', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 7 DAY, NULL, 2),
    ('EV-509', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 14 DAY, NOW() - INTERVAL 13 DAY, NULL, 3),
    ('EV-509', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 13 DAY, NOW() - INTERVAL 12 DAY, NULL, 2),
    ('EV-510', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 4 DAY, NULL, 3),
    ('EV-510', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY, NULL, 2),
    ('EV-511', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 4 DAY, NULL, 3),
    ('EV-511', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY, NULL, 2);

-- EV-504, EV-505, EV-510 y EV-511: sin actas a proposito (para registrar la ENTRADA desde la pantalla).

-- EV-506 (Circulo de IA, hace 2 dias): entrada firmada por ambos -> listo para "Registrar Salida".
CALL sp_insertar_acta_recepcion('REC-EV-506', 'EV-506', 'BUENO', 'Laboratorio listo para el taller.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '13:40:00'), TRUE,
     'Se entregan las 30 computadoras y el proyector operativos.');
INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado) VALUES
    ('REC-EV-506', 3, 'Computadora de escritorio', 30, 30, 'DISPONIBLE'),
    ('REC-EV-506', 1, 'Proyector multimedia',       1,  1, 'DISPONIBLE'),
    ('REC-EV-506', 4, 'Pizarra acrilica',           2,  2, 'DISPONIBLE');
INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-506', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '13:40:00'), '1A2B3C4D5E6F'),
    ('REC-EV-506', 'ORGANIZADOR',   11, 'Círculo de IA PUCP', 'Organizador responsable',   TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '13:55:00'), '2B3C4D5E6F1A');

-- EV-507 (Facultad de Derecho, ayer): entrada firmada por ambos; la Autoridad firma como responsable de su unidad.
CALL sp_insertar_acta_recepcion('REC-EV-507', 'EV-507', 'BUENO', 'Laboratorio ordenado para el seminario.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '08:40:00'), TRUE,
     'Se entrega con proyector y computadoras operativas.');
INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado) VALUES
    ('REC-EV-507', 3, 'Computadora de escritorio', 30, 30, 'DISPONIBLE'),
    ('REC-EV-507', 1, 'Proyector multimedia',       1,  1, 'DISPONIBLE');
INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-507', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '08:40:00'), '3C4D5E6F1A2B'),
    ('REC-EV-507', 'ORGANIZADOR',   12, 'Valentino Ramírez',  'Autoridad responsable (Facultad de Derecho)', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '08:55:00'), '4D5E6F1A2B3C');

-- EV-508 (Circulo de IA, en 4 dias): entrada firmada por Jorge, FALTA el organizador.
CALL sp_insertar_acta_recepcion('REC-EV-508', 'EV-508', 'BUENO', 'Laboratorio listo para el workshop.',
     NOW(), TRUE, 'Se entregan las computadoras y las pizarras operativas.');
INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado) VALUES
    ('REC-EV-508', 3, 'Computadora de escritorio', 30, 30, 'DISPONIBLE'),
    ('REC-EV-508', 4, 'Pizarra acrilica',           2,  2, 'DISPONIBLE');
INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-508', 'ADMINISTRADOR', 2, 'Jorge Luis Paredes', 'Administrador del espacio', NOW(), '5E6F1A2B3C4D');

-- EV-509 (Circulo de IA, hace 6 dias): entrada firmada por ambos y salida CON DANOS firmada por Jorge,
--     FALTA el organizador. Vistado = TRUE a proposito: un visto bueno denegado (FALSE) le quita al
--     organizador la posibilidad de reservar y afectaria las demos de las otras pantallas.
--     Si quieres mostrar "Denegado", cambia ese TRUE por FALSE antes de ejecutar.
CALL sp_insertar_acta_recepcion('REC-EV-509', 'EV-509', 'BUENO', 'Laboratorio listo para la feria.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '09:40:00'), TRUE, 'Equipos completos y operativos.');
CALL sp_insertar_acta_salida('SAL-EV-509', 'EV-509', 'REGULAR', 'Devolucion con observaciones.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '14:30:00'), 'Dos equipos con pantalla rota', TRUE,
     'Dos computadoras con la pantalla rota durante el armado de los stands.', 3, TRUE);
INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado, observacion) VALUES
    ('REC-EV-509', 3, 'Computadora de escritorio', 30, 30, 'DISPONIBLE', NULL),
    ('REC-EV-509', 1, 'Proyector multimedia',       1,  1, 'DISPONIBLE', NULL),
    ('SAL-EV-509', 3, 'Computadora de escritorio', 30, 28, 'DANIADO',    'Dos equipos con la pantalla rota'),
    ('SAL-EV-509', 1, 'Proyector multimedia',       1,  1, 'DISPONIBLE', NULL);
INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-509', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '09:40:00'), '6F1A2B3C4D5E'),
    ('REC-EV-509', 'ORGANIZADOR',   11, 'Círculo de IA PUCP', 'Organizador responsable',   TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '09:55:00'), 'A7B8C9D0E1F2'),
    ('SAL-EV-509', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '14:30:00'), 'B8C9D0E1F2A7');

-- PARA REPETIR LA DEMO desde cero (quita las actas creadas desde la pantalla y vuelve a ejecutar este script):
-- DELETE FROM ACTA WHERE idEvento IN ('EV-504','EV-505','EV-506','EV-507','EV-508','EV-509','EV-510','EV-511');
-- DELETE FROM NOTIFICACION WHERE idEvento IN ('EV-504','EV-505','EV-506','EV-507','EV-508','EV-509','EV-510','EV-511');
-- EV-502 tambien nace sin actas; si ya registraste su entrada desde la pantalla:
-- DELETE FROM ACTA WHERE idEvento = 'EV-502';

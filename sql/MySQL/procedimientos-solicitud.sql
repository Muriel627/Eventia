-- =====================================================================
-- EVENTIA - procedimientos-solicitud.sql     (Integrante 3: RF-05)
-- Ejecutar DESPUES de procedimientos-evento.sql (usa sus columnas y
-- funciones). Se puede volver a ejecutar.
--
-- Contiene:
--   1. Espacios que se pueden reservar (paso 1 del formulario).
--   2. Registrar solicitud: EVENTO (PENDIENTE) + requisitos + primer
--      REGISTRO_APROBACION, todo en UNA transacción.
--   3. Actualizar solicitud (solo si el evento sigue PENDIENTE).
--   4. Mis solicitudes / mis eventos.
--   5. Detalle de la solicitud (edición, comprobante y seguimiento).
--   6. Pasos de aprobación del evento (línea de tiempo del seguimiento).
--
-- Regla del primer paso de aprobación (RF-08): la matriz por dirección de sp_ruta_aprobacion
-- (procedimientos-usuario.sql, sección 4):
--   Autoridad en espacio de SU dirección ............ ADMINISTRADOR_ESPACIO (única aprobación)
--   Administrador en espacio de SU dirección ........ AUTORIDAD (única aprobación)
--   cualquier otro caso (organizador común, otra dirección) ... AUTORIDAD y luego ADMINISTRADOR_ESPACIO
-- =====================================================================
USE eventia;
SET NAMES utf8mb4;

DROP PROCEDURE IF EXISTS sp_listar_espacios_reservables;
DROP PROCEDURE IF EXISTS sp_registrar_solicitud;
DROP PROCEDURE IF EXISTS sp_actualizar_solicitud;
DROP PROCEDURE IF EXISTS sp_listar_solicitudes_organizador;
DROP PROCEDURE IF EXISTS sp_obtener_solicitud;
DROP PROCEDURE IF EXISTS sp_listar_pasos_aprobacion;
DROP PROCEDURE IF EXISTS _sp_i3_validar_reserva;
DROP PROCEDURE IF EXISTS _sp_i3_guardar_requisitos;

DELIMITER $$

-- ---------------------------------------------------------------------
-- 1. Espacios reservables. Si llega p_fecha, marca los que tienen un
--    bloqueo de mantenimiento ese día. El inventario va resumido en texto.
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_listar_espacios_reservables(IN p_fecha DATE)
BEGIN
    SELECT e.idEspacio, e.nombre, e.tipoEspacio, e.ubicacion, e.capacidadMaxima, e.estado,
           o.nombre AS oficina,
           EXISTS (SELECT 1 FROM BLOQUEO_MANTENIMIENTO b
                    WHERE b.idEspacio = e.idEspacio AND b.estado = 'ACTIVO' AND p_fecha IS NOT NULL
                      AND DATE(b.fechaHoraInicio) <= p_fecha AND p_fecha <= DATE(b.fechaHoraFin)) AS enMantenimiento,
           (SELECT GROUP_CONCAT(CONCAT(ar.nombre, ' x', ii.cantidad) ORDER BY ar.nombre SEPARATOR '|')
              FROM ITEM_INVENTARIO ii JOIN ARTICULO ar ON ar.idArticulo = ii.idArticulo
             WHERE ii.idEspacio = e.idEspacio AND ii.cantidad > 0) AS inventario
      FROM ESPACIO e
      JOIN OFICINA o ON o.idOficina = e.idOficina
     WHERE e.estado <> 'DE_BAJA'
     ORDER BY e.nombre;
END$$

-- ---------------------------------------------------------------------
-- Validaciones comunes de registrar y actualizar (uso interno).
-- ---------------------------------------------------------------------
CREATE PROCEDURE _sp_i3_validar_reserva(
    IN p_idEspacio  INT UNSIGNED,
    IN p_fecha      DATE,
    IN p_horaInicio TIME,
    IN p_horaFin    TIME,
    IN p_capacidad  INT,
    IN p_nombre     VARCHAR(150),
    IN p_descripcion TEXT,
    IN p_modalidad  VARCHAR(20),
    IN p_url        VARCHAR(255)
)
BEGIN
    DECLARE v_estadoEsp VARCHAR(20);
    DECLARE v_capMax    INT UNSIGNED;
    DECLARE v_msg       VARCHAR(255);

    IF p_nombre IS NULL OR TRIM(p_nombre) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingresa el título del evento.';
    END IF;
    IF CHAR_LENGTH(TRIM(p_nombre)) > 150 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El título admite como máximo 150 caracteres.';
    END IF;
    IF p_descripcion IS NULL OR TRIM(p_descripcion) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingresa una descripción del evento.';
    END IF;
    IF p_horaFin <= p_horaInicio THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La hora de fin debe ser posterior a la hora de inicio.';
    END IF;
    IF TIMESTAMP(p_fecha, p_horaInicio) <= NOW() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha y hora del evento deben ser posteriores a este momento.';
    END IF;
    IF p_modalidad IN ('VIRTUAL', 'HIBRIDO') AND (p_url IS NULL OR TRIM(p_url) = '') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Los eventos virtuales o híbridos necesitan la URL de la transmisión.';
    END IF;

    SELECT estado, capacidadMaxima INTO v_estadoEsp, v_capMax FROM ESPACIO WHERE idEspacio = p_idEspacio;
    IF v_estadoEsp IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Selecciona un espacio válido.';
    END IF;
    IF v_estadoEsp <> 'DISPONIBLE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio no está disponible para reservas (en mantenimiento, dañado o dado de baja).';
    END IF;
    IF EXISTS (SELECT 1 FROM BLOQUEO_MANTENIMIENTO b
                WHERE b.idEspacio = p_idEspacio AND b.estado = 'ACTIVO'
                  AND b.fechaHoraInicio < TIMESTAMP(p_fecha, p_horaFin)
                  AND TIMESTAMP(p_fecha, p_horaInicio) < b.fechaHoraFin) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio está bloqueado por mantenimiento en ese horario. Elige otra fecha u otro espacio.';
    END IF;

    -- Contrato C2: capacidad del evento <= capacidad máxima del espacio.
    IF p_capacidad IS NULL OR p_capacidad < 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La capacidad del evento debe ser mayor que cero.';
    END IF;
    IF p_capacidad > v_capMax THEN
        SET v_msg = CONCAT('La capacidad del evento (', p_capacidad, ') supera la capacidad máxima del espacio (', v_capMax, ' personas).');
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
    END IF;
END$$

-- Reemplaza los requisitos del evento. Vienen en un texto, uno por línea.
CREATE PROCEDURE _sp_i3_guardar_requisitos(IN p_idEvento VARCHAR(20), IN p_requisitos TEXT)
BEGIN
    DECLARE v_resto TEXT;
    DECLARE v_item  VARCHAR(200);
    DECLARE v_pos   INT;

    DELETE FROM REQUISITO_EVENTO WHERE idEvento = p_idEvento;
    SET v_resto = REPLACE(IFNULL(p_requisitos, ''), '\r', '');

    WHILE CHAR_LENGTH(v_resto) > 0 DO
        SET v_pos = LOCATE('\n', v_resto);
        IF v_pos = 0 THEN
            SET v_item = LEFT(TRIM(v_resto), 200);
            SET v_resto = '';
        ELSE
            SET v_item = LEFT(TRIM(SUBSTRING(v_resto, 1, v_pos - 1)), 200);
            SET v_resto = SUBSTRING(v_resto, v_pos + 1);
        END IF;
        IF v_item <> '' THEN
            INSERT IGNORE INTO REQUISITO_EVENTO (idEvento, descripcion) VALUES (p_idEvento, v_item);
        END IF;
    END WHILE;
END$$

-- ---------------------------------------------------------------------
-- 2. Registrar solicitud (RF-05). Una sola transacción:
--    EVENTO en PENDIENTE + requisitos + primer REGISTRO_APROBACION.
--    Devuelve: idEvento, tipoAprobacion, idResponsable, enConflicto.
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_registrar_solicitud(
    IN p_identificador VARCHAR(100),
    IN p_idEspacio     INT UNSIGNED,
    IN p_fecha         DATE,
    IN p_horaInicio    TIME,
    IN p_horaFin       TIME,
    IN p_capacidad     INT,
    IN p_nombre        VARCHAR(150),
    IN p_descripcion   TEXT,
    IN p_tipoEvento    VARCHAR(20),
    IN p_modalidad     VARCHAR(20),
    IN p_url           VARCHAR(255),
    IN p_requisitos    TEXT
)
BEGIN
    DECLARE v_idOrganizador INT UNSIGNED;
    DECLARE v_esOrganizador BOOLEAN DEFAULT FALSE;
    DECLARE v_puedeReservar BOOLEAN;
    DECLARE v_oportunidad   BOOLEAN;
    DECLARE v_activo        VARCHAR(10);
    DECLARE v_nivel         TINYINT UNSIGNED;
    DECLARE v_idAdmin       INT UNSIGNED;
    DECLARE v_tipo          VARCHAR(30);
    DECLARE v_ruta          VARCHAR(20);
    DECLARE v_idEvento      VARCHAR(20);
    DECLARE v_siguiente     INT UNSIGNED;
    DECLARE v_conflictos    INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    -- Quién solicita: debe ser organizador activo, con categoría que reserve y con oportunidad.
    SET v_idOrganizador = (SELECT a_x.idAsistente FROM ASISTENTE a_x WHERE a_x.codigoPUCP = TRIM(p_identificador) OR a_x.correoElectronico = TRIM(p_identificador) LIMIT 1);
    SELECT (o.idAsistente IS NOT NULL), c.puedeReservar, IFNULL(o.tieneOportunidad, FALSE), a.esActivo, c.nivelPrioridad
      INTO v_esOrganizador, v_puedeReservar, v_oportunidad, v_activo, v_nivel
      FROM ASISTENTE a
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
      LEFT JOIN ORGANIZADOR o  ON o.idAsistente = a.idAsistente
     WHERE a.idAsistente = v_idOrganizador;

    IF v_idOrganizador IS NULL OR NOT v_esOrganizador THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo un organizador registrado puede solicitar espacios.';
    END IF;
    IF v_activo <> 'ACTIVO' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tu cuenta está inactiva: no puedes solicitar espacios.';
    END IF;
    IF NOT v_puedeReservar THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tu categoría de usuario no permite reservar espacios.';
    END IF;
    IF NOT v_oportunidad THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No puedes reservar: tu última acta de salida quedó sin visto bueno.';
    END IF;

    CALL _sp_i3_validar_reserva(p_idEspacio, p_fecha, p_horaInicio, p_horaFin, p_capacidad,
                                p_nombre, p_descripcion, p_modalidad, p_url);

    SET v_idAdmin = (SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = p_idEspacio ORDER BY ad_x.idAsistente LIMIT 1);
    IF v_idAdmin IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La oficina dueña del espacio no tiene administrador: nadie podría aprobar la reserva.';
    END IF;
    CALL sp_ruta_aprobacion(v_idOrganizador, p_idEspacio, v_ruta);
    SET v_tipo = IF(v_ruta = 'ADMIN', 'ADMINISTRADOR_ESPACIO', 'AUTORIDAD');

    START TRANSACTION;

    -- Código de negocio EV-### (el siguiente número libre).
    SELECT IFNULL(MAX(CAST(SUBSTRING(idEvento, 4) AS UNSIGNED)), 0) + 1 INTO v_siguiente
      FROM EVENTO WHERE idEvento REGEXP '^EV-[0-9]+$'
       FOR UPDATE;
    SET v_idEvento = CONCAT('EV-', LPAD(v_siguiente, 3, '0'));

    INSERT INTO EVENTO (idEvento, nombre, descripcion, tipoEvento, tipoModalidad, tipoEstadoEvento,
                        fecha, horaInicio, horaFin, idEspacio, idOrganizador, capacidad, urlTransmision)
    VALUES (v_idEvento, TRIM(p_nombre), p_descripcion, p_tipoEvento, p_modalidad, 'PENDIENTE',
            p_fecha, p_horaInicio, p_horaFin, p_idEspacio, v_idOrganizador, p_capacidad, NULLIF(TRIM(p_url), ''));

    CALL _sp_i3_guardar_requisitos(v_idEvento, p_requisitos);

    INSERT INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria, fechaEmision, idResponsable)
    VALUES (v_idEvento, v_tipo, 'PENDIENTE', TRUE, NOW(), IF(v_tipo = 'AUTORIDAD', NULL, v_idAdmin));

    COMMIT;

    -- Cruces con otras reservas vigentes (mismo criterio que el contrato C1).
    SELECT COUNT(*) INTO v_conflictos
      FROM EVENTO e
     WHERE e.idEspacio = p_idEspacio AND e.fecha = p_fecha AND e.idEvento <> v_idEvento
       AND e.tipoEstadoEvento NOT IN ('RECHAZADO', 'CANCELADO')
       AND p_horaInicio < e.horaFin AND e.horaInicio < p_horaFin;

    SELECT v_idEvento AS idEvento, v_tipo AS tipoAprobacion,
           IF(v_tipo = 'AUTORIDAD', NULL, v_idAdmin) AS idResponsable,
           v_conflictos AS enConflicto;
END$$

-- ---------------------------------------------------------------------
-- 3. Actualizar solicitud: solo el organizador dueño y solo si el evento
--    sigue PENDIENTE. Las aprobaciones pendientes no cambian.
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_actualizar_solicitud(
    IN p_idEvento      VARCHAR(20),
    IN p_identificador VARCHAR(100),
    IN p_idEspacio     INT UNSIGNED,
    IN p_fecha         DATE,
    IN p_horaInicio    TIME,
    IN p_horaFin       TIME,
    IN p_capacidad     INT,
    IN p_nombre        VARCHAR(150),
    IN p_descripcion   TEXT,
    IN p_tipoEvento    VARCHAR(20),
    IN p_modalidad     VARCHAR(20),
    IN p_url           VARCHAR(255),
    IN p_requisitos    TEXT
)
BEGIN
    DECLARE v_estado        VARCHAR(20);
    DECLARE v_idOrganizador INT UNSIGNED;
    DECLARE v_idEspacioAnt  INT UNSIGNED;
    DECLARE v_idAdmin       INT UNSIGNED;
    DECLARE v_tipoNuevo     VARCHAR(30);
    DECLARE v_rutaNueva     VARCHAR(20);
    DECLARE v_rutaAnt       VARCHAR(20);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SELECT tipoEstadoEvento, idOrganizador, idEspacio INTO v_estado, v_idOrganizador, v_idEspacioAnt
      FROM EVENTO WHERE idEvento = p_idEvento;
    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el evento indicado.';
    END IF;
    IF IFNULL((SELECT a_x.idAsistente FROM ASISTENTE a_x WHERE a_x.codigoPUCP = TRIM(p_identificador) OR a_x.correoElectronico = TRIM(p_identificador) LIMIT 1), 0) <> v_idOrganizador THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el organizador del evento puede editar la solicitud.';
    END IF;
    IF v_estado <> 'PENDIENTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se pueden editar solicitudes pendientes. Para un evento aprobado usa Reprogramar.';
    END IF;

    CALL _sp_i3_validar_reserva(p_idEspacio, p_fecha, p_horaInicio, p_horaFin, p_capacidad,
                                p_nombre, p_descripcion, p_modalidad, p_url);

    SET v_idAdmin = (SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = p_idEspacio ORDER BY ad_x.idAsistente LIMIT 1);
    IF v_idAdmin IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La oficina dueña del espacio no tiene administrador: nadie podría aprobar la reserva.';
    END IF;

    START TRANSACTION;

    UPDATE EVENTO
       SET nombre         = TRIM(p_nombre),
           descripcion    = p_descripcion,
           tipoEvento     = p_tipoEvento,
           tipoModalidad  = p_modalidad,
           fecha          = p_fecha,
           horaInicio     = p_horaInicio,
           horaFin        = p_horaFin,
           idEspacio      = p_idEspacio,
           capacidad      = p_capacidad,
           urlTransmision = NULLIF(TRIM(p_url), '')
     WHERE idEvento = p_idEvento;

    CALL _sp_i3_guardar_requisitos(p_idEvento, p_requisitos);

    -- Si cambió el espacio y eso cambia la ruta de aprobación (otra dirección), el flujo se reinicia.
    CALL sp_ruta_aprobacion(v_idOrganizador, p_idEspacio, v_rutaNueva);
    CALL sp_ruta_aprobacion(v_idOrganizador, v_idEspacioAnt, v_rutaAnt);
    IF p_idEspacio <> v_idEspacioAnt AND v_rutaNueva <> v_rutaAnt THEN
        SET v_tipoNuevo = IF(v_rutaNueva = 'ADMIN', 'ADMINISTRADOR_ESPACIO', 'AUTORIDAD');
        DELETE FROM REGISTRO_APROBACION WHERE idEvento = p_idEvento;
        INSERT INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria, fechaEmision, idResponsable)
        VALUES (p_idEvento, v_tipoNuevo, 'PENDIENTE', TRUE, NOW(), IF(v_tipoNuevo = 'AUTORIDAD', NULL, v_idAdmin));
    -- Si cambió el espacio (misma ruta), el paso del administrador pasa al de la nueva oficina.
    ELSEIF p_idEspacio <> v_idEspacioAnt THEN
        UPDATE REGISTRO_APROBACION
           SET idResponsable = v_idAdmin
         WHERE idEvento = p_idEvento AND tipoAprobacion = 'ADMINISTRADOR_ESPACIO' AND estadoAprobacion = 'PENDIENTE';
    END IF;

    COMMIT;

    SELECT p_idEvento AS idEvento;
END$$

-- ---------------------------------------------------------------------
-- 4. Mis eventos: todas las solicitudes del organizador.
--    enConflicto: cuántas reservas vigentes se cruzan con este horario.
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_listar_solicitudes_organizador(IN p_identificador VARCHAR(100))
BEGIN
    DECLARE v_id INT UNSIGNED;
    SET v_id = (SELECT a_x.idAsistente FROM ASISTENTE a_x WHERE a_x.codigoPUCP = TRIM(p_identificador) OR a_x.correoElectronico = TRIM(p_identificador) LIMIT 1);
    IF v_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el usuario indicado.';
    END IF;

    SELECT e.idEvento, e.nombre, e.tipoEvento, e.tipoModalidad, e.tipoEstadoEvento,
           e.fecha, e.horaInicio, e.horaFin, e.capacidad,
           e.idEspacio, es.nombre AS espacio, es.ubicacion,
           (SELECT MIN(r.fechaEmision) FROM REGISTRO_APROBACION r WHERE r.idEvento = e.idEvento) AS fechaSolicitud,
           (SELECT COUNT(*) FROM INSCRIPCION i
             WHERE i.idEvento = e.idEvento AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')) AS inscritos,
           (SELECT COUNT(*) FROM EVENTO x
             WHERE x.idEspacio = e.idEspacio AND x.fecha = e.fecha AND x.idEvento <> e.idEvento
               AND x.tipoEstadoEvento NOT IN ('RECHAZADO', 'CANCELADO')
               AND e.horaInicio < x.horaFin AND x.horaInicio < e.horaFin) AS enConflicto
      FROM EVENTO e
      JOIN ESPACIO es ON es.idEspacio = e.idEspacio
     WHERE e.idOrganizador = v_id
     ORDER BY e.fecha DESC, e.horaInicio DESC;
END$$

-- ---------------------------------------------------------------------
-- 5. Detalle de la solicitud: datos del evento, del espacio, del
--    organizador y un resumen de sus actas (para el seguimiento).
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_obtener_solicitud(IN p_idEvento VARCHAR(20))
BEGIN
    SELECT e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad, e.tipoEstadoEvento,
           e.fecha, e.horaInicio, e.horaFin, e.capacidad, e.urlTransmision, e.motivoCancelacion,
           e.idEspacio, es.nombre AS espacio, es.ubicacion, es.capacidadMaxima,
           e.idOrganizador,
           COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
           a.codigoPUCP AS codigoOrganizador, a.correoElectronico AS correoOrganizador,
           (SELECT MIN(r.fechaEmision) FROM REGISTRO_APROBACION r WHERE r.idEvento = e.idEvento) AS fechaSolicitud,
           (SELECT COUNT(*) FROM INSCRIPCION i
             WHERE i.idEvento = e.idEvento AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')) AS inscritos,
           (SELECT COUNT(*) FROM EVENTO x
             WHERE x.idEspacio = e.idEspacio AND x.fecha = e.fecha AND x.idEvento <> e.idEvento
               AND x.tipoEstadoEvento NOT IN ('RECHAZADO', 'CANCELADO')
               AND e.horaInicio < x.horaFin AND x.horaInicio < e.horaFin) AS enConflicto,
           (SELECT GROUP_CONCAT(rq.descripcion ORDER BY rq.descripcion SEPARATOR '\n')
              FROM REQUISITO_EVENTO rq WHERE rq.idEvento = e.idEvento) AS requisitos,
           rec.idActa AS idActaRecepcion, rec.fechaHoraRegistro AS fechaRecepcion, rec.estadoEspacio AS estadoEspacioRecepcion,
           sal.idActa AS idActaSalida, sal.fechaHoraRegistro AS fechaSalida,
           ss.puntaje, ss.vistado, ss.huboDanios, ss.detalleDanios
      FROM EVENTO e
      JOIN ESPACIO es          ON es.idEspacio = e.idEspacio
      JOIN ASISTENTE a         ON a.idAsistente = e.idOrganizador
      LEFT JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
      LEFT JOIN ACTA rec       ON rec.idEvento = e.idEvento AND rec.tipoActa = 'RECEPCION'
      LEFT JOIN ACTA sal       ON sal.idEvento = e.idEvento AND sal.tipoActa = 'SALIDA'
      LEFT JOIN ACTA_SALIDA ss ON ss.idActa = sal.idActa
     WHERE e.idEvento = p_idEvento;
END$$

-- ---------------------------------------------------------------------
-- 6. Pasos de aprobación del evento, en orden (línea de tiempo).
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_listar_pasos_aprobacion(IN p_idEvento VARCHAR(20))
BEGIN
    SELECT r.idAprobacion, r.tipoAprobacion, r.estadoAprobacion, r.fechaEmision, r.fechaRespuesta,
           r.motivoRechazo, r.idResponsable,
           IF(a.idAsistente IS NULL, NULL, CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS responsable
      FROM REGISTRO_APROBACION r
      LEFT JOIN ASISTENTE a ON a.idAsistente = r.idResponsable
     WHERE r.idEvento = p_idEvento
     ORDER BY FIELD(r.tipoAprobacion, 'AUTORIDAD', 'ADMINISTRADOR_ESPACIO'), r.fechaEmision;
END$$

DELIMITER ;

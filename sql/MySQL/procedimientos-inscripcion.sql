-- =====================================================================
-- EVENTIA - procedimientos-inscripcion.sql       (Integrante 6: RF-06, RF-07, RF-13)
-- Ejecutar DESPUES de eventiaFinal.sql y procedimientos-usuario.sql.
-- Contiene:
--   1. ALTER de tablas: EVENTO (capacidad, TERMINADO), INSCRIPCION y ENCUESTA.
--   2. Procedimientos de Catálogo de Eventos (RF-06).
--   3. Procedimientos de Inscripción y Anulación (RF-07).
--   4. Procedimientos de Mis Inscripciones y Eventos Asistidos.
--   5. Procedimientos de Encuesta de Satisfacción (RF-07).
--   6. Datos de prueba sembrados para asistente/estudiante.
-- =====================================================================
USE eventia;

-- ---------------------------------------------------------------------
-- 1. Modificaciones de tablas y restricciones
-- ---------------------------------------------------------------------

-- Ampliar estado del evento para incluir TERMINADO (para encuestas y reportes)
ALTER TABLE EVENTO
    MODIFY COLUMN tipoEstadoEvento ENUM('PENDIENTE','APROBADO','RECHAZADO','CANCELADO','REPROGRAMADO','TERMINADO')
    NOT NULL DEFAULT 'PENDIENTE';

-- Contrato C2: EVENTO.capacidad como capacidad personalizada del evento
-- (I3 garantiza capacidad <= ESPACIO.capacidadMaxima; I6 valida vacantes).
DROP PROCEDURE IF EXISTS _tmp_agregar_capacidad;
DELIMITER $$
CREATE PROCEDURE _tmp_agregar_capacidad()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'EVENTO' AND COLUMN_NAME = 'capacidad'
    ) THEN
        ALTER TABLE EVENTO ADD COLUMN capacidad INT UNSIGNED NOT NULL DEFAULT 50;
    END IF;
END$$
DELIMITER ;
CALL _tmp_agregar_capacidad();
DROP PROCEDURE IF EXISTS _tmp_agregar_capacidad;

-- Tabla ENCUESTA (idInscripcion único, 1 a 5 por concepto, comentario y fecha)
CREATE TABLE IF NOT EXISTS ENCUESTA (
    idEncuesta          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    idInscripcion       INT UNSIGNED NOT NULL,
    puntajeContenido    TINYINT UNSIGNED NOT NULL,
    puntajePonentes     TINYINT UNSIGNED NOT NULL,
    puntajeOrganizacion TINYINT UNSIGNED NOT NULL,
    puntajeEspacio      TINYINT UNSIGNED NOT NULL,
    comentario          TEXT NULL,
    fechaRegistro       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (idEncuesta),
    UNIQUE KEY uq_encuesta_inscripcion (idInscripcion),
    CONSTRAINT fk_encuesta_inscripcion FOREIGN KEY (idInscripcion)
        REFERENCES INSCRIPCION (idInscripcion) ON DELETE CASCADE,
    CONSTRAINT chk_encuesta_contenido CHECK (puntajeContenido BETWEEN 1 AND 5),
    CONSTRAINT chk_encuesta_ponentes CHECK (puntajePonentes BETWEEN 1 AND 5),
    CONSTRAINT chk_encuesta_organizacion CHECK (puntajeOrganizacion BETWEEN 1 AND 5),
    CONSTRAINT chk_encuesta_espacio CHECK (puntajeEspacio BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Restricción única en INSCRIPCION (una sola inscripción por persona y evento)
DROP PROCEDURE IF EXISTS _tmp_agregar_uq_inscripcion;
DELIMITER $$
CREATE PROCEDURE _tmp_agregar_uq_inscripcion()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'INSCRIPCION' AND INDEX_NAME = 'uq_inscripcion_persona_evento'
    ) THEN
        ALTER TABLE INSCRIPCION ADD UNIQUE KEY uq_inscripcion_persona_evento (idAsistente, idEvento);
    END IF;
END$$
DELIMITER ;
CALL _tmp_agregar_uq_inscripcion();
DROP PROCEDURE IF EXISTS _tmp_agregar_uq_inscripcion;


-- ---------------------------------------------------------------------
-- 2. Procedimientos de Catálogo (RF-06, RF-07)
-- ---------------------------------------------------------------------

-- Panel de control del administrador: eventos de TODOS los estados (el catalogo solo publica los aprobados).
DROP PROCEDURE IF EXISTS sp_panel_eventos;
DELIMITER $$
CREATE PROCEDURE sp_panel_eventos(
    IN p_estado VARCHAR(20)
)
BEGIN
    SELECT 
        e.idEvento,
        e.nombre,
        e.descripcion,
        e.tipoEvento,
        e.tipoModalidad,
        e.tipoEstadoEvento AS estado,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        e.idEspacio,
        esp.nombre AS espacio,
        esp.ubicacion,
        e.idOrganizador,
        COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
        COALESCE(NULLIF(org.unidad, ''), o.nombre, 'Comunidad PUCP') AS facultad,
        COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS capacidad,
        (
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS cantidadInscritos,
        GREATEST(0, CAST(COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS SIGNED) - CAST((
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS SIGNED)) AS vacantesDisponibles
    FROM EVENTO e
    JOIN ESPACIO esp ON esp.idEspacio = e.idEspacio
    JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
    JOIN ASISTENTE a ON a.idAsistente = org.idAsistente
    LEFT JOIN ADMINISTRADOR ad ON ad.idAsistente = a.idAsistente
    LEFT JOIN OFICINA o ON o.idOficina = ad.idOficina
    WHERE (p_estado IS NULL OR p_estado = '' OR e.tipoEstadoEvento = p_estado)
    ORDER BY e.fecha DESC, e.idEvento;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_catalogo_eventos;
DELIMITER $$
CREATE PROCEDURE sp_catalogo_eventos(
    IN p_organizador VARCHAR(100),
    IN p_facultad    VARCHAR(100),
    IN p_lugar       VARCHAR(100),
    IN p_tipo        VARCHAR(20),
    IN p_modalidad   VARCHAR(20),
    IN p_texto       VARCHAR(100)
)
BEGIN
    SELECT 
        e.idEvento,
        e.nombre,
        e.descripcion,
        e.tipoEvento,
        e.tipoModalidad,
        e.tipoEstadoEvento AS estado,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        e.idEspacio,
        esp.nombre AS espacio,
        esp.ubicacion,
        e.idOrganizador,
        COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
        COALESCE(NULLIF(org.unidad, ''), o.nombre, 'Comunidad PUCP') AS facultad,
        COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS capacidad,
        (
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS cantidadInscritos,
        GREATEST(0, CAST(COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS SIGNED) - CAST((
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS SIGNED)) AS vacantesDisponibles
    FROM EVENTO e
    JOIN ESPACIO esp ON esp.idEspacio = e.idEspacio
    JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
    JOIN ASISTENTE a ON a.idAsistente = org.idAsistente
    LEFT JOIN ADMINISTRADOR ad ON ad.idAsistente = a.idAsistente
    LEFT JOIN OFICINA o ON o.idOficina = ad.idOficina
    WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
      AND (p_organizador IS NULL OR p_organizador = '' OR 
           LOWER(COALESCE(org.unidad, '')) LIKE LOWER(CONCAT('%', p_organizador, '%')) OR
           LOWER(CONCAT(a.nombres, ' ', a.apellidoPaterno)) LIKE LOWER(CONCAT('%', p_organizador, '%')))
      AND (p_facultad IS NULL OR p_facultad = '' OR 
           LOWER(COALESCE(org.unidad, '')) LIKE LOWER(CONCAT('%', p_facultad, '%')) OR
           LOWER(COALESCE(o.nombre, '')) LIKE LOWER(CONCAT('%', p_facultad, '%')))
      AND (p_lugar IS NULL OR p_lugar = '' OR 
           LOWER(esp.nombre) LIKE LOWER(CONCAT('%', p_lugar, '%')) OR
           LOWER(esp.ubicacion) LIKE LOWER(CONCAT('%', p_lugar, '%')))
      AND (p_tipo IS NULL OR p_tipo = '' OR e.tipoEvento = p_tipo)
      AND (p_modalidad IS NULL OR p_modalidad = '' OR e.tipoModalidad = p_modalidad)
      AND (p_texto IS NULL OR p_texto = '' OR 
           LOWER(e.nombre) LIKE LOWER(CONCAT('%', p_texto, '%')) OR 
           LOWER(COALESCE(e.descripcion, '')) LIKE LOWER(CONCAT('%', p_texto, '%')) OR
           LOWER(esp.nombre) LIKE LOWER(CONCAT('%', p_texto, '%')))
    ORDER BY e.fecha ASC, e.horaInicio ASC;
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_obtener_evento_catalogo;
DELIMITER $$
CREATE PROCEDURE sp_obtener_evento_catalogo(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT 
        e.idEvento,
        e.nombre,
        e.descripcion,
        e.tipoEvento,
        e.tipoModalidad,
        e.tipoEstadoEvento AS estado,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        e.idEspacio,
        esp.nombre AS espacio,
        esp.ubicacion,
        e.idOrganizador,
        COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
        COALESCE(NULLIF(org.unidad, ''), o.nombre, 'Comunidad PUCP') AS facultad,
        COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS capacidad,
        (
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS cantidadInscritos,
        GREATEST(0, CAST(COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS SIGNED) - CAST((
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS SIGNED)) AS vacantesDisponibles
    FROM EVENTO e
    JOIN ESPACIO esp ON esp.idEspacio = e.idEspacio
    JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
    JOIN ASISTENTE a ON a.idAsistente = org.idAsistente
    LEFT JOIN ADMINISTRADOR ad ON ad.idAsistente = a.idAsistente
    LEFT JOIN OFICINA o ON o.idOficina = ad.idOficina
    WHERE e.idEvento = p_idEvento
      AND e.tipoEstadoEvento NOT IN ('PENDIENTE', 'RECHAZADO');
END$$
DELIMITER ;


-- ---------------------------------------------------------------------
-- 3. Procedimientos de Inscripción y Anulación (RF-07)
-- ---------------------------------------------------------------------

DROP PROCEDURE IF EXISTS sp_resolver_asistente;
DELIMITER $$
CREATE PROCEDURE sp_resolver_asistente(
    IN  p_identificador VARCHAR(100),
    OUT p_idAsistente   INT UNSIGNED
)
BEGIN
    SELECT idAsistente INTO p_idAsistente
    FROM ASISTENTE
    WHERE codigoPUCP = p_identificador OR LOWER(correoElectronico) = LOWER(p_identificador)
    LIMIT 1;

    IF p_idAsistente IS NULL AND p_identificador REGEXP '^[0-9]+$' THEN
        SELECT idAsistente INTO p_idAsistente
        FROM ASISTENTE
        WHERE idAsistente = CAST(p_identificador AS UNSIGNED)
        LIMIT 1;
    END IF;
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_inscribir_evento;
DELIMITER $$
CREATE PROCEDURE sp_inscribir_evento(
    IN  p_identificador VARCHAR(100),
    IN  p_idEvento      VARCHAR(20),
    OUT p_idInscripcion INT UNSIGNED,
    OUT p_mensajeAviso  VARCHAR(255)
)
BEGIN
    DECLARE v_idAsistente INT UNSIGNED;
    DECLARE v_capacidad INT UNSIGNED;
    DECLARE v_inscritos INT UNSIGNED;
    DECLARE v_fecha DATE;
    DECLARE v_horaInicio TIME;
    DECLARE v_horaFin TIME;
    DECLARE v_idExistente INT UNSIGNED;
    DECLARE v_estadoExistente VARCHAR(20);
    DECLARE v_eventoCruce VARCHAR(150);
    DECLARE v_nombreEvento VARCHAR(150);
    DECLARE v_enEspera TINYINT DEFAULT 0;

    -- Cualquier error (incluido SIGNAL) deshace la transaccion y libera el bloqueo del evento.
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET p_mensajeAviso = NULL;

    -- 1. Resolver asistente
    CALL sp_resolver_asistente(p_identificador, v_idAsistente);
    IF v_idAsistente IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Usuario o asistente no encontrado en el sistema.';
    END IF;

    -- Concurrencia: toda la secuencia validar-cupo + insertar es atomica y se serializa por evento.
    -- FOR UPDATE bloquea la fila del EVENTO: una segunda inscripcion al mismo evento espera aqui hasta
    -- que la primera haga COMMIT, y entonces cuenta los inscritos ya actualizados (no se pasa del aforo).
    START TRANSACTION;

    -- 2. Validar que el evento exista, este aprobado/reprogramado y aun no haya comenzado
    SELECT COALESCE(capacidad, 50), fecha, horaInicio, horaFin, nombre
    INTO v_capacidad, v_fecha, v_horaInicio, v_horaFin, v_nombreEvento
    FROM EVENTO
    WHERE idEvento = p_idEvento
      AND tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
    LIMIT 1
    FOR UPDATE;

    IF v_fecha IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El evento no existe o no se encuentra publicado para inscripciones.';
    END IF;

    IF TIMESTAMP(v_fecha, v_horaInicio) <= NOW() THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El evento ya comenzó o finalizó: las inscripciones están cerradas.';
    END IF;

    -- 3. Validar duplicado (FOR UPDATE: si hay una inscripcion previa, nadie mas la modifica a la vez)
    SELECT idInscripcion, estadoInscripcion
    INTO v_idExistente, v_estadoExistente
    FROM INSCRIPCION
    WHERE idAsistente = v_idAsistente AND idEvento = p_idEvento
    LIMIT 1
    FOR UPDATE;

    IF v_estadoExistente IN ('PENDIENTE', 'CONFIRMADA') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ya te encuentras inscrito en este evento.';
    END IF;

    IF v_estadoExistente = 'EN_ESPERA' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ya estás en la lista de espera de este evento.';
    END IF;

    -- 4. Validar vacantes contra EVENTO.capacidad (Contrato C2), con el evento ya bloqueado
    SELECT COUNT(*) INTO v_inscritos
    FROM INSCRIPCION
    WHERE idEvento = p_idEvento AND estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA');

    -- Sin vacantes: en vez de rechazar, se anota en la lista de espera (pasa solo si alguien anula).
    IF v_inscritos >= v_capacidad THEN
        SET v_enEspera = 1;
    END IF;

    -- 5. Validar cruce de horario con otros eventos inscritos
    -- Condicion de cruce: fecha igual y (horaInicio < horaFinExistente AND horaInicioExistente < horaFin)
    SELECT ev2.nombre INTO v_eventoCruce
    FROM INSCRIPCION i2
    JOIN EVENTO ev2 ON ev2.idEvento = i2.idEvento
    WHERE i2.idAsistente = v_idAsistente
      AND i2.idEvento <> p_idEvento
      AND i2.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
      AND ev2.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
      AND ev2.fecha = v_fecha
      AND (v_horaInicio < ev2.horaFin AND ev2.horaInicio < v_horaFin)
    LIMIT 1;

    IF v_eventoCruce IS NOT NULL THEN
        SET p_mensajeAviso = CONCAT('Aviso: Este evento se cruza con tu inscripción en el evento "', v_eventoCruce, '".');
    END IF;

    -- 6. Insertar o reactivar inscripción
    IF v_idExistente IS NOT NULL THEN
        UPDATE INSCRIPCION
        SET estadoInscripcion = IF(v_enEspera = 1, 'EN_ESPERA', 'CONFIRMADA'),
            fechaInscripcion = NOW(),
            asistioAlEvento = FALSE
        WHERE idInscripcion = v_idExistente;
        SET p_idInscripcion = v_idExistente;
    ELSE
        INSERT INTO INSCRIPCION (idAsistente, idEvento, fechaInscripcion, estadoInscripcion, asistioAlEvento)
        VALUES (v_idAsistente, p_idEvento, NOW(), IF(v_enEspera = 1, 'EN_ESPERA', 'CONFIRMADA'), FALSE);
        SET p_idInscripcion = LAST_INSERT_ID();
    END IF;

    -- Aviso para el asistente (dentro de la transacción: si algo falla, no queda avisado).
    IF v_enEspera = 1 THEN
        SET p_mensajeAviso = CONCAT('El evento está lleno: quedaste en la lista de espera (puesto ',
            (SELECT COUNT(*) FROM INSCRIPCION w WHERE w.idEvento = p_idEvento AND w.estadoInscripcion = 'EN_ESPERA'),
            '). Si se libera un cupo, te inscribimos y te avisamos.');
        CALL sp_notificar(v_idAsistente, 'Estás en la lista de espera',
            CONCAT('«', v_nombreEvento, '» está lleno. Te inscribiremos automáticamente si se libera un cupo.'),
            p_idEvento, CONCAT('eventos/ver/', p_idEvento), 'bi-hourglass-split');
    ELSE
        CALL sp_notificar(v_idAsistente, 'Inscripción confirmada',
            CONCAT('Quedaste inscrito en «', v_nombreEvento, '» del ', DATE_FORMAT(v_fecha, '%d/%m/%Y'),
                   ' a las ', TIME_FORMAT(v_horaInicio, '%H:%i'), '.'),
            p_idEvento, CONCAT('eventos/ver/', p_idEvento), 'bi-ticket-perforated');
    END IF;

    COMMIT;
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_anular_inscripcion;
DELIMITER $$
CREATE PROCEDURE sp_anular_inscripcion(
    IN p_idInscripcion  INT UNSIGNED,
    IN p_identificador  VARCHAR(100)
)
BEGIN
    DECLARE v_idAsistente INT UNSIGNED;
    DECLARE v_inscripcionValida INT UNSIGNED;
    DECLARE v_idEvento VARCHAR(20) DEFAULT NULL;
    DECLARE v_estadoPrevio VARCHAR(20) DEFAULT NULL;
    DECLARE v_idSiguiente INT UNSIGNED DEFAULT NULL;
    DECLARE v_asistenteSiguiente INT UNSIGNED DEFAULT NULL;
    DECLARE v_nombreEvento VARCHAR(150) DEFAULT NULL;

    -- Solo el titular puede anular: el identificador es obligatorio y debe corresponder a un asistente real.
    IF p_identificador IS NOT NULL AND p_identificador <> '' THEN
        CALL sp_resolver_asistente(p_identificador, v_idAsistente);
    END IF;

    IF v_idAsistente IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se pudo identificar al usuario que anula la inscripción.';
    END IF;

    SELECT idInscripcion, idEvento, estadoInscripcion
      INTO v_inscripcionValida, v_idEvento, v_estadoPrevio
    FROM INSCRIPCION
    WHERE idInscripcion = p_idInscripcion
      AND idAsistente = v_idAsistente
      AND estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA', 'EN_ESPERA')
    LIMIT 1;

    IF v_inscripcionValida IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se encontró una inscripción vigente que anular.';
    END IF;

    UPDATE INSCRIPCION
    SET estadoInscripcion = 'CANCELADA'
    WHERE idInscripcion = p_idInscripcion;

    -- Se liberó un cupo real: pasa el primero de la lista de espera (si el evento aún no empieza).
    IF v_estadoPrevio IN ('PENDIENTE', 'CONFIRMADA')
       AND EXISTS (SELECT 1 FROM EVENTO
                    WHERE idEvento = v_idEvento
                      AND tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
                      AND TIMESTAMP(fecha, horaInicio) > NOW()) THEN
        SELECT idInscripcion, idAsistente INTO v_idSiguiente, v_asistenteSiguiente
          FROM INSCRIPCION
         WHERE idEvento = v_idEvento AND estadoInscripcion = 'EN_ESPERA'
         ORDER BY fechaInscripcion, idInscripcion
         LIMIT 1;

        IF v_idSiguiente IS NOT NULL THEN
            UPDATE INSCRIPCION SET estadoInscripcion = 'CONFIRMADA' WHERE idInscripcion = v_idSiguiente;
            SELECT nombre INTO v_nombreEvento FROM EVENTO WHERE idEvento = v_idEvento;
            CALL sp_notificar(v_asistenteSiguiente, '¡Se liberó un cupo!',
                CONCAT('Quedaste inscrito en «', v_nombreEvento, '»: era tu turno en la lista de espera.'),
                v_idEvento, CONCAT('eventos/ver/', v_idEvento), 'bi-ticket-perforated');
        END IF;
    END IF;
END$$
DELIMITER ;


-- ---------------------------------------------------------------------
-- 4. Procedimientos de Mis Inscripciones y Eventos Asistidos
-- ---------------------------------------------------------------------

DROP PROCEDURE IF EXISTS sp_listar_mis_inscripciones;
DELIMITER $$
CREATE PROCEDURE sp_listar_mis_inscripciones(
    IN p_identificador VARCHAR(100)
)
BEGIN
    DECLARE v_idAsistente INT UNSIGNED;
    CALL sp_resolver_asistente(p_identificador, v_idAsistente);

    SELECT 
        i.idInscripcion,
        i.idEvento,
        e.nombre AS nombreEvento,
        e.descripcion AS descripcionEvento,
        e.tipoEvento,
        e.tipoModalidad,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        esp.nombre AS espacio,
        esp.ubicacion,
        COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
        i.fechaInscripcion,
        i.estadoInscripcion AS estado,
        i.asistioAlEvento
    FROM INSCRIPCION i
    JOIN EVENTO e ON e.idEvento = i.idEvento
    JOIN ESPACIO esp ON esp.idEspacio = e.idEspacio
    JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
    JOIN ASISTENTE a ON a.idAsistente = org.idAsistente
    WHERE i.idAsistente = v_idAsistente
      AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
    ORDER BY e.fecha ASC, e.horaInicio ASC;
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_listar_eventos_asistidos;
DELIMITER $$
CREATE PROCEDURE sp_listar_eventos_asistidos(
    IN p_identificador VARCHAR(100)
)
BEGIN
    DECLARE v_idAsistente INT UNSIGNED;
    CALL sp_resolver_asistente(p_identificador, v_idAsistente);

    SELECT 
        i.idInscripcion,
        i.idEvento,
        e.nombre AS nombreEvento,
        e.tipoEvento,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        esp.nombre AS espacio,
        COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
        i.asistioAlEvento,
        -- Estado de la encuesta: ENVIADA, PENDIENTE o CERRADA (> 7 dias)
        CASE 
            WHEN enc.idEncuesta IS NOT NULL THEN 'ENVIADA'
            WHEN DATEDIFF(CURDATE(), e.fecha) > 7 THEN 'CERRADA'
            ELSE 'PENDIENTE'
        END AS estadoEncuesta,
        enc.idEncuesta,
        enc.fechaRegistro AS fechaEncuesta
    FROM INSCRIPCION i
    JOIN EVENTO e ON e.idEvento = i.idEvento
    JOIN ESPACIO esp ON esp.idEspacio = e.idEspacio
    JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
    JOIN ASISTENTE a ON a.idAsistente = org.idAsistente
    LEFT JOIN ENCUESTA enc ON enc.idInscripcion = i.idInscripcion
    WHERE i.idAsistente = v_idAsistente
      AND (
          i.asistioAlEvento = TRUE 
          OR e.tipoEstadoEvento = 'TERMINADO'
          OR (e.fecha < CURDATE() AND i.estadoInscripcion = 'CONFIRMADA')
      )
    ORDER BY e.fecha DESC, e.horaInicio DESC;
END$$
DELIMITER ;


-- ---------------------------------------------------------------------
-- 5. Procedimientos de Encuesta de Satisfacción (RF-07)
-- ---------------------------------------------------------------------

DROP PROCEDURE IF EXISTS sp_registrar_encuesta;
DELIMITER $$
CREATE PROCEDURE sp_registrar_encuesta(
    IN  p_idInscripcion       INT UNSIGNED,
    IN  p_identificador       VARCHAR(100),
    IN  p_puntajeContenido    TINYINT UNSIGNED,
    IN  p_puntajePonentes     TINYINT UNSIGNED,
    IN  p_puntajeOrganizacion TINYINT UNSIGNED,
    IN  p_puntajeEspacio      TINYINT UNSIGNED,
    IN  p_comentario          TEXT,
    OUT p_idEncuesta          INT UNSIGNED
)
BEGIN
    DECLARE v_idAsistente INT UNSIGNED;
    DECLARE v_idAsistenteInscrito INT UNSIGNED;
    DECLARE v_asistioAlEvento BOOLEAN;
    DECLARE v_estadoInscripcion VARCHAR(20);
    DECLARE v_idEvento VARCHAR(20);
    DECLARE v_fechaEvento DATE;
    DECLARE v_horaFin TIME;
    DECLARE v_estadoEvento VARCHAR(20);

    -- 1. Validar que exista la inscripción
    SELECT i.idAsistente, i.asistioAlEvento, i.estadoInscripcion, i.idEvento,
           e.fecha, e.horaFin, e.tipoEstadoEvento
    INTO v_idAsistenteInscrito, v_asistioAlEvento, v_estadoInscripcion, v_idEvento,
         v_fechaEvento, v_horaFin, v_estadoEvento
    FROM INSCRIPCION i
    JOIN EVENTO e ON e.idEvento = i.idEvento
    WHERE i.idInscripcion = p_idInscripcion
    LIMIT 1;

    IF v_idEvento IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se encontró la inscripción para registrar la encuesta.';
    END IF;

    -- 2. Validar que la persona que responde sea el titular (si se proporcionó identificador)
    IF p_identificador IS NOT NULL AND p_identificador <> '' THEN
        CALL sp_resolver_asistente(p_identificador, v_idAsistente);
        IF v_idAsistente IS NOT NULL AND v_idAsistente <> v_idAsistenteInscrito THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No tienes permiso para responder una encuesta ajena.';
        END IF;
    END IF;

    -- 3. Validar asistencia efectiva o confirmada
    IF NOT (v_asistioAlEvento = TRUE OR v_estadoInscripcion = 'CONFIRMADA') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Solo los participantes que asistieron al evento pueden responder la encuesta.';
    END IF;

    -- 4. Validar que el evento ya concluyó
    IF NOT (v_fechaEvento < CURDATE() OR (v_fechaEvento = CURDATE() AND v_horaFin <= CURTIME()) OR v_estadoEvento = 'TERMINADO') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede responder la encuesta de un evento que aún no ha concluido.';
    END IF;

    -- 5. Validar plazo de 7 días
    IF DATEDIFF(CURDATE(), v_fechaEvento) > 7 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El plazo de 7 días para responder la encuesta ha expirado.';
    END IF;

    -- 6. Validar que no la haya respondido antes
    IF EXISTS (SELECT 1 FROM ENCUESTA WHERE idInscripcion = p_idInscripcion) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ya has respondido la encuesta de satisfacción para este evento.';
    END IF;

    -- 7. Validar mínimo 1 estrella por concepto (1 a 5)
    IF p_puntajeContenido < 1 OR p_puntajeContenido > 5 OR
       p_puntajePonentes < 1 OR p_puntajePonentes > 5 OR
       p_puntajeOrganizacion < 1 OR p_puntajeOrganizacion > 5 OR
       p_puntajeEspacio < 1 OR p_puntajeEspacio > 5 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Debes asignar al menos 1 estrella (entre 1 y 5) en cada uno de los conceptos evaluados.';
    END IF;

    -- 8. Insertar encuesta
    INSERT INTO ENCUESTA (idInscripcion, puntajeContenido, puntajePonentes, puntajeOrganizacion, puntajeEspacio, comentario, fechaRegistro)
    VALUES (p_idInscripcion, p_puntajeContenido, p_puntajePonentes, p_puntajeOrganizacion, p_puntajeEspacio, p_comentario, NOW());

    SET p_idEncuesta = LAST_INSERT_ID();
END$$
DELIMITER ;


-- ---------------------------------------------------------------------
-- 6. Datos de prueba sembrados para asistente / estudiante
-- ---------------------------------------------------------------------
-- Asegurar que los eventos publicados tengan capacidad asignada
UPDATE EVENTO SET capacidad = 40 WHERE idEvento = 'EV-001' AND (capacidad IS NULL OR capacidad = 0);
UPDATE EVENTO SET capacidad = 250 WHERE idEvento = 'EV-002' AND (capacidad IS NULL OR capacidad = 0);
UPDATE EVENTO SET capacidad = 300 WHERE idEvento = 'EV-003' AND (capacidad IS NULL OR capacidad = 0);
UPDATE EVENTO SET capacidad = 60 WHERE idEvento = 'EV-004' AND (capacidad IS NULL OR capacidad = 0);
UPDATE EVENTO SET capacidad = 80 WHERE idEvento = 'EV-005' AND (capacidad IS NULL OR capacidad = 0);
UPDATE EVENTO SET capacidad = 50 WHERE capacidad IS NULL OR capacidad = 0;


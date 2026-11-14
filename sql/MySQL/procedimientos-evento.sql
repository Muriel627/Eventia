-- =====================================================================
-- EVENTIA - procedimientos-evento.sql        (Integrante 3: RF-05, RF-09)
-- Ejecutar DESPUES de eventiaFinal.sql y de procedimientos-usuario.sql.
-- Se puede volver a ejecutar: los ALTER revisan si el cambio ya existe.
--
-- Contiene:
--   1. Cambios de tablas
--      - EVENTO.tipoEstadoEvento incluye TERMINADO.
--      - EVENTO.urlTransmision     (eventos virtuales o híbridos).
--      - EVENTO.motivoCancelacion  (se muestra en el seguimiento).
--      - Tabla PONENTE con idEvento y foto (MEDIUMBLOB).
--   2. Funciones de apoyo (resolver el identificador de sesión).
--   3. Cancelar evento (regla de 48 h si cancela el administrador).
--   4. Reprogramar evento (vuelve a PENDIENTE y reinicia aprobaciones).
--   5. Destinatarios de los avisos de un evento (para NotificacionDAO, C5).
--   6. CRUD de ponentes por evento.
-- =====================================================================
USE eventia;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. Cambios de tablas
-- ---------------------------------------------------------------------

-- TERMINADO: el evento ya se realizó (I6 lo usa para encuestas). Repetir
-- este MODIFY es inofensivo: deja la columna exactamente igual.
ALTER TABLE EVENTO
    MODIFY COLUMN tipoEstadoEvento ENUM('PENDIENTE','APROBADO','RECHAZADO','CANCELADO','REPROGRAMADO','TERMINADO')
    NOT NULL DEFAULT 'PENDIENTE';

DROP PROCEDURE IF EXISTS _tmp_i3_agregar_columna;
DELIMITER $$
CREATE PROCEDURE _tmp_i3_agregar_columna(IN p_tabla VARCHAR(64), IN p_columna VARCHAR(64), IN p_definicion VARCHAR(200))
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_tabla AND COLUMN_NAME = p_columna) THEN
        SET @sql_i3 = CONCAT('ALTER TABLE ', p_tabla, ' ADD COLUMN ', p_columna, ' ', p_definicion);
        PREPARE st FROM @sql_i3;
        EXECUTE st;
        DEALLOCATE PREPARE st;
    END IF;
END$$
DELIMITER ;

-- Contrato C2: EVENTO.capacidad es la capacidad personalizada del evento.
-- (I6 ya la crea; se repite por si este script corre primero.)
CALL _tmp_i3_agregar_columna('EVENTO', 'capacidad',         'INT UNSIGNED NOT NULL DEFAULT 50');
CALL _tmp_i3_agregar_columna('EVENTO', 'urlTransmision',    'VARCHAR(255) NULL');
CALL _tmp_i3_agregar_columna('EVENTO', 'motivoCancelacion', 'TEXT NULL');
DROP PROCEDURE IF EXISTS _tmp_i3_agregar_columna;

CREATE TABLE IF NOT EXISTS PONENTE (
    idPonente  INT UNSIGNED NOT NULL AUTO_INCREMENT,
    idEvento   VARCHAR(20)  NOT NULL,
    nombre     VARCHAR(120) NOT NULL,
    afiliacion VARCHAR(150) NULL,
    biografia  TEXT         NULL,
    foto       MEDIUMBLOB   NULL,          -- hasta 16 MB; la web limita a 2 MB
    fotoTipo   VARCHAR(40)  NULL,          -- image/png, image/jpeg...
    PRIMARY KEY (idPonente),
    KEY idx_ponente_evento (idEvento),
    CONSTRAINT fk_ponente_evento FOREIGN KEY (idEvento)
        REFERENCES EVENTO (idEvento) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. Funciones de apoyo
--    La web identifica al usuario con Sesion.Identificador (código PUCP
--    o correo, contrato C6). Estas funciones lo convierten en idAsistente.
-- ---------------------------------------------------------------------
DROP FUNCTION IF EXISTS fn_id_asistente;
DROP FUNCTION IF EXISTS fn_id_administrador_espacio;

-- (RDS no permite CREATE FUNCTION sin SUPER: las búsquedas van en línea como subconsultas.)

-- ---------------------------------------------------------------------
-- 3. Cancelar evento
--    - Puede cancelar el organizador dueño (si está PENDIENTE equivale a
--      retirar la solicitud) o el administrador de la oficina del espacio.
--    - Si cancela el administrador: solo con 48 h o más de anticipación.
--    - Cancela las inscripciones vigentes y retira las aprobaciones pendientes.
--    Devuelve: estadoAnterior, inscripcionesCanceladas, aprobacionesRetiradas.
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_cancelar_evento;
DELIMITER $$
CREATE PROCEDURE sp_cancelar_evento(
    IN p_idEvento         VARCHAR(20),
    IN p_identificador    VARCHAR(100),
    IN p_porAdministrador BOOLEAN,
    IN p_motivo           TEXT
)
BEGIN
    DECLARE v_estado        VARCHAR(20);
    DECLARE v_idOrganizador INT UNSIGNED;
    DECLARE v_idEspacio     INT UNSIGNED;
    DECLARE v_inicio        DATETIME;
    DECLARE v_idUsuario     INT UNSIGNED;
    DECLARE v_inscripciones INT DEFAULT 0;
    DECLARE v_aprobaciones  INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF p_motivo IS NULL OR CHAR_LENGTH(TRIM(p_motivo)) < 5 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Indica el motivo de la cancelación (al menos 5 caracteres).';
    END IF;

    START TRANSACTION;

    SELECT tipoEstadoEvento, idOrganizador, idEspacio, TIMESTAMP(fecha, horaInicio)
      INTO v_estado, v_idOrganizador, v_idEspacio, v_inicio
      FROM EVENTO WHERE idEvento = p_idEvento
       FOR UPDATE;

    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el evento indicado.';
    END IF;
    IF v_estado NOT IN ('PENDIENTE', 'APROBADO', 'REPROGRAMADO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se pueden cancelar eventos pendientes, aprobados o reprogramados.';
    END IF;

    SET v_idUsuario = (SELECT a_x.idAsistente FROM ASISTENTE a_x WHERE a_x.codigoPUCP = TRIM(p_identificador) OR a_x.correoElectronico = TRIM(p_identificador) LIMIT 1);

    IF p_porAdministrador THEN
        IF v_idUsuario IS NULL OR v_idUsuario <> IFNULL((SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = v_idEspacio ORDER BY ad_x.idAsistente LIMIT 1), 0) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el administrador de la oficina dueña del espacio puede cancelar este evento.';
        END IF;
        -- Regla de 48 h: el administrador no puede cancelar a última hora.
        IF v_inicio < NOW() + INTERVAL 48 HOUR THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El administrador solo puede cancelar con al menos 48 horas de anticipación.';
        END IF;
    ELSE
        IF v_idUsuario IS NULL OR v_idUsuario <> v_idOrganizador THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el organizador del evento puede cancelarlo.';
        END IF;
    END IF;

    UPDATE EVENTO
       SET tipoEstadoEvento  = 'CANCELADO',
           motivoCancelacion = TRIM(p_motivo)
     WHERE idEvento = p_idEvento;

    UPDATE INSCRIPCION
       SET estadoInscripcion = 'CANCELADA'
     WHERE idEvento = p_idEvento
       AND estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA', 'REPROGRAMADA', 'EN_ESPERA');
    SET v_inscripciones = ROW_COUNT();

    DELETE FROM REGISTRO_APROBACION
     WHERE idEvento = p_idEvento AND estadoAprobacion = 'PENDIENTE';
    SET v_aprobaciones = ROW_COUNT();

    COMMIT;

    SELECT v_estado AS estadoAnterior,
           v_inscripciones AS inscripcionesCanceladas,
           v_aprobaciones AS aprobacionesRetiradas;
END$$
DELIMITER ;

-- ---------------------------------------------------------------------
-- 4. Reprogramar evento
--    El evento vuelve a PENDIENTE y el flujo de aprobación empieza de nuevo
--    con la misma regla que una solicitud nueva (matriz por dirección: sp_ruta_aprobacion).
--    Puede reprogramar el organizador dueño o el administrador del espacio.
--    Devuelve: estadoAnterior y tipoAprobacion (primer paso nuevo).
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_reprogramar_evento;
DELIMITER $$
CREATE PROCEDURE sp_reprogramar_evento(
    IN p_idEvento         VARCHAR(20),
    IN p_identificador    VARCHAR(100),
    IN p_porAdministrador BOOLEAN,
    IN p_idEspacio        INT UNSIGNED,
    IN p_fecha            DATE,
    IN p_horaInicio       TIME,
    IN p_horaFin          TIME,
    IN p_motivo           TEXT
)
BEGIN
    DECLARE v_estado        VARCHAR(20);
    DECLARE v_idOrganizador INT UNSIGNED;
    DECLARE v_idEspacioAnt  INT UNSIGNED;
    DECLARE v_capacidad     INT UNSIGNED;
    DECLARE v_idUsuario     INT UNSIGNED;
    DECLARE v_estadoEsp     VARCHAR(20);
    DECLARE v_capMax        INT UNSIGNED;
    DECLARE v_nivel         TINYINT UNSIGNED;
    DECLARE v_inscritos     INT DEFAULT 0;
    DECLARE v_idAdmin       INT UNSIGNED;
    DECLARE v_tipo          VARCHAR(30);
    DECLARE v_ruta          VARCHAR(20);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF p_fecha IS NULL OR p_horaInicio IS NULL OR p_horaFin IS NULL OR p_idEspacio IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Indica el espacio, la fecha y el horario nuevos.';
    END IF;
    IF p_horaFin <= p_horaInicio THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La hora de fin debe ser posterior a la hora de inicio.';
    END IF;
    IF TIMESTAMP(p_fecha, p_horaInicio) <= NOW() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La nueva fecha y hora deben ser posteriores a este momento.';
    END IF;
    IF p_motivo IS NULL OR CHAR_LENGTH(TRIM(p_motivo)) < 5 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Indica el motivo de la reprogramación (al menos 5 caracteres).';
    END IF;

    START TRANSACTION;

    SELECT tipoEstadoEvento, idOrganizador, idEspacio, capacidad
      INTO v_estado, v_idOrganizador, v_idEspacioAnt, v_capacidad
      FROM EVENTO WHERE idEvento = p_idEvento
       FOR UPDATE;

    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el evento indicado.';
    END IF;
    -- PENDIENTE no se reprograma: se edita la solicitud. CANCELADO sí, porque la
    -- administración puede cancelar ofreciendo reprogramar (RF-09).
    IF v_estado NOT IN ('APROBADO', 'REPROGRAMADO', 'CANCELADO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se reprograman eventos aprobados, reprogramados o cancelados. Si sigue pendiente, edita la solicitud.';
    END IF;

    SET v_idUsuario = (SELECT a_x.idAsistente FROM ASISTENTE a_x WHERE a_x.codigoPUCP = TRIM(p_identificador) OR a_x.correoElectronico = TRIM(p_identificador) LIMIT 1);
    IF p_porAdministrador THEN
        IF v_idUsuario IS NULL OR v_idUsuario <> IFNULL((SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = v_idEspacioAnt ORDER BY ad_x.idAsistente LIMIT 1), 0) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el administrador de la oficina dueña del espacio puede reprogramar este evento.';
        END IF;
    ELSEIF v_idUsuario IS NULL OR v_idUsuario <> v_idOrganizador THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el organizador del evento puede reprogramarlo.';
    END IF;

    -- Nuevo espacio: debe existir, estar disponible y no tener mantenimiento ese día.
    SELECT estado, capacidadMaxima INTO v_estadoEsp, v_capMax
      FROM ESPACIO WHERE idEspacio = p_idEspacio;
    IF v_estadoEsp IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el espacio indicado.';
    END IF;
    IF v_estadoEsp <> 'DISPONIBLE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio elegido no está disponible (en mantenimiento, dañado o dado de baja).';
    END IF;
    IF EXISTS (SELECT 1 FROM BLOQUEO_MANTENIMIENTO b
                WHERE b.idEspacio = p_idEspacio AND b.estado = 'ACTIVO'
                  AND b.fechaHoraInicio < TIMESTAMP(p_fecha, p_horaFin)
                  AND TIMESTAMP(p_fecha, p_horaInicio) < b.fechaHoraFin) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio elegido está bloqueado por mantenimiento en ese horario.';
    END IF;

    -- C2: la capacidad del evento no puede pasar la del nuevo espacio.
    SELECT COUNT(*) INTO v_inscritos
      FROM INSCRIPCION WHERE idEvento = p_idEvento AND estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA');
    IF v_inscritos > v_capMax THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio elegido no alcanza para las personas ya inscritas. Elige un espacio más grande.';
    END IF;

    SELECT c.nivelPrioridad INTO v_nivel
      FROM ASISTENTE a JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE a.idAsistente = v_idOrganizador;

    SET v_idAdmin = (SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = p_idEspacio ORDER BY ad_x.idAsistente LIMIT 1);
    IF v_idAdmin IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La oficina dueña del nuevo espacio no tiene administrador: nadie podría aprobar la reserva.';
    END IF;

    UPDATE EVENTO
       SET idEspacio        = p_idEspacio,
           fecha            = p_fecha,
           horaInicio       = p_horaInicio,
           horaFin          = p_horaFin,
           capacidad        = LEAST(capacidad, v_capMax),
           tipoEstadoEvento = 'PENDIENTE',
           motivoCancelacion = NULL
     WHERE idEvento = p_idEvento;

    -- El flujo de aprobación empieza de nuevo (UNIQUE idEvento + tipo).
    DELETE FROM REGISTRO_APROBACION WHERE idEvento = p_idEvento;
    CALL sp_ruta_aprobacion(v_idOrganizador, p_idEspacio, v_ruta);
    SET v_tipo = IF(v_ruta = 'ADMIN', 'ADMINISTRADOR_ESPACIO', 'AUTORIDAD');
    INSERT INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria, fechaEmision, idResponsable)
    VALUES (p_idEvento, v_tipo, 'PENDIENTE', TRUE, NOW(), IF(v_tipo = 'AUTORIDAD', NULL, v_idAdmin));

    COMMIT;

    SELECT v_estado AS estadoAnterior, v_tipo AS tipoAprobacion;
END$$
DELIMITER ;

-- Cambio de horario sin reglas: lo usa EventoDAO.reprogramar (codigo anterior).
-- Mismo comportamiento que el sp_reprogramar_evento original de eventiaFinal.sql.
DROP PROCEDURE IF EXISTS sp_cambiar_horario_evento;
DELIMITER $$
CREATE PROCEDURE sp_cambiar_horario_evento(
    IN p_idEvento        VARCHAR(20),
    IN p_nuevaFecha      DATE,
    IN p_nuevaHoraInicio TIME,
    IN p_nuevaHoraFin    TIME
)
BEGIN
    UPDATE EVENTO
       SET fecha            = p_nuevaFecha,
           horaInicio       = p_nuevaHoraInicio,
           horaFin          = p_nuevaHoraFin,
           tipoEstadoEvento = 'PENDIENTE'
     WHERE idEvento = p_idEvento;
END$$
DELIMITER ;

-- ---------------------------------------------------------------------
-- 5. Destinatarios de los avisos de un evento (contrato C5)
--    La BL los consulta y envía cada aviso con el NotificacionDAO de I5.
--    rol: ORGANIZADOR, INSCRITO (inscripción vigente), ADMINISTRADOR
--    (de la oficina del espacio) o AUTORIDAD.
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_destinatarios_evento;
DELIMITER $$
CREATE PROCEDURE sp_destinatarios_evento(IN p_idEvento VARCHAR(20))
BEGIN
    SELECT e.idOrganizador AS idAsistente, 'ORGANIZADOR' AS rol
      FROM EVENTO e WHERE e.idEvento = p_idEvento
    UNION
    SELECT i.idAsistente, 'INSCRITO'
      FROM INSCRIPCION i
     WHERE i.idEvento = p_idEvento AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA', 'EN_ESPERA')
    UNION
    SELECT (SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = e.idEspacio ORDER BY ad_x.idAsistente LIMIT 1), 'ADMINISTRADOR'
      FROM EVENTO e WHERE e.idEvento = p_idEvento AND (SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = e.idEspacio ORDER BY ad_x.idAsistente LIMIT 1) IS NOT NULL
    UNION
    -- Solo la Autoridad que puede dar el visto bueno (la de la dirección del espacio; si la dirección
    -- no tiene autoridad asignada, cualquiera): igual que sp_autoridad_puede_aprobar. Antes avisaba a TODAS.
    SELECT au.idAsistente, 'AUTORIDAD'
      FROM AUTORIDAD au JOIN ASISTENTE a ON a.idAsistente = au.idAsistente AND a.esActivo = 'ACTIVO'
     WHERE NOT EXISTS (SELECT 1
                         FROM EVENTO ev
                         JOIN DIRECCION_OFICINA dof ON dof.idOficina = (SELECT es.idOficina FROM ESPACIO es WHERE es.idEspacio = ev.idEspacio)
                         JOIN DIRECCION d ON d.idDireccion = dof.idDireccion
                        WHERE ev.idEvento = p_idEvento AND d.idAutoridad IS NOT NULL)
        OR EXISTS (SELECT 1
                     FROM EVENTO ev
                     JOIN DIRECCION_OFICINA dof ON dof.idOficina = (SELECT es.idOficina FROM ESPACIO es WHERE es.idEspacio = ev.idEspacio)
                     JOIN DIRECCION d ON d.idDireccion = dof.idDireccion
                    WHERE ev.idEvento = p_idEvento AND d.idAutoridad = au.idAsistente);
END$$
DELIMITER ;

-- ---------------------------------------------------------------------
-- 6. Ponentes por evento
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_listar_ponentes_evento;
DROP PROCEDURE IF EXISTS sp_obtener_ponente;
DROP PROCEDURE IF EXISTS sp_insertar_ponente;
DROP PROCEDURE IF EXISTS sp_actualizar_ponente;
DROP PROCEDURE IF EXISTS sp_eliminar_ponente;

DELIMITER $$

CREATE PROCEDURE sp_listar_ponentes_evento(IN p_idEvento VARCHAR(20))
BEGIN
    IF NOT EXISTS (SELECT 1 FROM EVENTO WHERE idEvento = p_idEvento) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el evento indicado.';
    END IF;
    SELECT idPonente, idEvento, nombre, afiliacion, biografia, foto, fotoTipo
      FROM PONENTE
     WHERE idEvento = p_idEvento
     ORDER BY nombre;
END$$

CREATE PROCEDURE sp_obtener_ponente(IN p_idPonente INT UNSIGNED)
BEGIN
    SELECT idPonente, idEvento, nombre, afiliacion, biografia, foto, fotoTipo
      FROM PONENTE
     WHERE idPonente = p_idPonente;
END$$

CREATE PROCEDURE sp_insertar_ponente(
    IN p_idEvento   VARCHAR(20),
    IN p_nombre     VARCHAR(120),
    IN p_afiliacion VARCHAR(150),
    IN p_biografia  TEXT,
    IN p_foto       MEDIUMBLOB,
    IN p_fotoTipo   VARCHAR(40)
)
BEGIN
    DECLARE v_estado VARCHAR(20);
    SELECT tipoEstadoEvento INTO v_estado FROM EVENTO WHERE idEvento = p_idEvento;
    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el evento indicado.';
    END IF;
    IF v_estado IN ('RECHAZADO', 'CANCELADO', 'TERMINADO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se pueden agregar ponentes a un evento rechazado, cancelado o terminado.';
    END IF;
    IF p_nombre IS NULL OR TRIM(p_nombre) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingresa el nombre del ponente.';
    END IF;

    INSERT INTO PONENTE (idEvento, nombre, afiliacion, biografia, foto, fotoTipo)
    VALUES (p_idEvento, TRIM(p_nombre), NULLIF(TRIM(p_afiliacion), ''), NULLIF(TRIM(p_biografia), ''),
            p_foto, IF(p_foto IS NULL, NULL, p_fotoTipo));

    SELECT LAST_INSERT_ID() AS idPonente;
END$$

-- p_quitarFoto = TRUE borra la foto; si p_foto es NULL y no se pide quitarla, se conserva la actual.
CREATE PROCEDURE sp_actualizar_ponente(
    IN p_idPonente  INT UNSIGNED,
    IN p_nombre     VARCHAR(120),
    IN p_afiliacion VARCHAR(150),
    IN p_biografia  TEXT,
    IN p_foto       MEDIUMBLOB,
    IN p_fotoTipo   VARCHAR(40),
    IN p_quitarFoto BOOLEAN
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM PONENTE WHERE idPonente = p_idPonente) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el ponente indicado.';
    END IF;
    IF p_nombre IS NULL OR TRIM(p_nombre) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingresa el nombre del ponente.';
    END IF;

    UPDATE PONENTE
       SET nombre     = TRIM(p_nombre),
           afiliacion = NULLIF(TRIM(p_afiliacion), ''),
           biografia  = NULLIF(TRIM(p_biografia), ''),
           foto       = CASE WHEN p_quitarFoto THEN NULL WHEN p_foto IS NOT NULL THEN p_foto ELSE foto END,
           fotoTipo   = CASE WHEN p_quitarFoto THEN NULL WHEN p_foto IS NOT NULL THEN p_fotoTipo ELSE fotoTipo END
     WHERE idPonente = p_idPonente;
END$$

CREATE PROCEDURE sp_eliminar_ponente(IN p_idPonente INT UNSIGNED)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM PONENTE WHERE idPonente = p_idPonente) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el ponente indicado.';
    END IF;
    DELETE FROM PONENTE WHERE idPonente = p_idPonente;
END$$

DELIMITER ;

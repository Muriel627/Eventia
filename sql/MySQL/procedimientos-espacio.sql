-- =====================================================================
-- procedimientos-espacio.sql  (Integrante 2)
-- Se ejecuta DESPUES de eventiaFinal.sql. NO se edita eventiaFinal.sql.
-- Es re-ejecutable: ALTER con MODIFY, columnas con comprobacion previa
-- y todos los procedimientos con DROP IF EXISTS.
-- Errores de negocio:
--   SQLSTATE '45000' -> ValidacionException (HTTP 400)
--   SQLSTATE '45001' -> NoEncontradoException (HTTP 404)
-- =====================================================================
USE eventia;

-- ---------------------------------------------------------------------
-- 1. ALTER (por si la BD de RDS aun tiene el esquema antiguo)
-- ---------------------------------------------------------------------
ALTER TABLE ESPACIO MODIFY tipoEspacio
    ENUM('SALON','LABORATORIO','AUDITORIO','CANCHA_DEPORTIVA','SALA_ESTUDIO','SALA_USOS_MULTIPLES','AREA_VERDE') NOT NULL;
ALTER TABLE ESPACIO MODIFY estado
    ENUM('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') NOT NULL DEFAULT 'DISPONIBLE';

-- Columnas nuevas (la pantalla ya las maneja). ADD COLUMN IF NOT EXISTS no
-- existe en MySQL: este procedimiento temporal lo hace re-ejecutable.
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
                     AND TABLE_NAME = p_tabla
                     AND COLUMN_NAME = p_columna) THEN
        SET @ddl = CONCAT('ALTER TABLE ', p_tabla, ' ADD COLUMN ', p_columna, ' ', p_definicion);
PREPARE s FROM @ddl;
EXECUTE s;
DEALLOCATE PREPARE s;
END IF;
END$$
DELIMITER ;

CALL sp_tmp_agregar_columna('ARTICULO', 'categoria', "VARCHAR(50) NOT NULL DEFAULT ''");
CALL sp_tmp_agregar_columna('ARTICULO', 'estado', "ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO'");
CALL sp_tmp_agregar_columna('ITEM_INVENTARIO', 'estado',
    "ENUM('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') NOT NULL DEFAULT 'DISPONIBLE'");

DROP PROCEDURE sp_tmp_agregar_columna;

-- ---------------------------------------------------------------------
-- 2. Limpieza
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_insertar_espacio;
DROP PROCEDURE IF EXISTS sp_modificar_espacio;
DROP PROCEDURE IF EXISTS sp_obtener_espacio_por_id;
DROP PROCEDURE IF EXISTS sp_eliminar_espacio;
DROP PROCEDURE IF EXISTS sp_cambiar_estado_espacio;
DROP PROCEDURE IF EXISTS sp_listar_espacios_filtros;
DROP PROCEDURE IF EXISTS sp_buscar_espacios_disponibles_filtros;
DROP PROCEDURE IF EXISTS sp_buscar_espacios_disponibles;
DROP PROCEDURE IF EXISTS sp_horario_sugerido;
DROP PROCEDURE IF EXISTS sp_insertar_item_inventario;
DROP PROCEDURE IF EXISTS sp_modificar_item_inventario;
DROP PROCEDURE IF EXISTS sp_eliminar_item_inventario;
DROP PROCEDURE IF EXISTS sp_listar_items_por_espacio;
DROP PROCEDURE IF EXISTS sp_insertar_bloqueo_mantenimiento;
DROP PROCEDURE IF EXISTS sp_modificar_bloqueo_mantenimiento;
DROP PROCEDURE IF EXISTS sp_cancelar_bloqueo_mantenimiento;
DROP PROCEDURE IF EXISTS sp_insertar_articulo;
DROP PROCEDURE IF EXISTS sp_modificar_articulo;
DROP PROCEDURE IF EXISTS sp_eliminar_articulo;
DROP PROCEDURE IF EXISTS sp_listar_articulos;
DROP PROCEDURE IF EXISTS sp_obtener_articulo_por_id;
DROP PROCEDURE IF EXISTS sp_buscar_articulos;
DROP PROCEDURE IF EXISTS sp_obtener_item_inventario_por_id;
DROP PROCEDURE IF EXISTS sp_obtener_bloqueo_por_id;

DELIMITER $$

-- ---------------------------------------------------------------------
-- ESPACIO
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_espacio(
    OUT p_idEspacio       INT,
    IN  p_nombre          VARCHAR(100),
    IN  p_tipoEspacio     VARCHAR(50),
    IN  p_ubicacion       VARCHAR(150),
    IN  p_capacidadMaxima INT,
    IN  p_idOficina       INT,
    IN  p_estado          VARCHAR(50)
)
BEGIN
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del espacio es obligatorio';
END IF;
    IF NULLIF(TRIM(p_ubicacion),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La ubicacion es obligatoria';
END IF;
    IF p_tipoEspacio IS NULL OR p_tipoEspacio NOT IN
       ('SALON','LABORATORIO','AUDITORIO','CANCHA_DEPORTIVA','SALA_ESTUDIO','SALA_USOS_MULTIPLES','AREA_VERDE') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tipo de espacio no valido';
END IF;
    IF p_capacidadMaxima IS NULL OR p_capacidadMaxima < 1 OR p_capacidadMaxima > 65535 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La capacidad maxima debe estar entre 1 y 65535';
END IF;
    IF p_idOficina IS NULL
       OR NOT EXISTS (SELECT 1 FROM OFICINA WHERE idOficina = p_idOficina) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La oficina responsable no existe';
END IF;
    IF COALESCE(p_estado,'DISPONIBLE') NOT IN ('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del espacio no valido';
END IF;
    IF EXISTS (SELECT 1 FROM ESPACIO
               WHERE nombre = TRIM(p_nombre) AND ubicacion = TRIM(p_ubicacion)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un espacio con ese nombre en esa ubicacion';
END IF;

INSERT INTO ESPACIO (nombre, tipoEspacio, ubicacion, capacidadMaxima, idOficina, estado)
VALUES (TRIM(p_nombre), p_tipoEspacio, TRIM(p_ubicacion), p_capacidadMaxima, p_idOficina,
        COALESCE(p_estado, 'DISPONIBLE'));
SET p_idEspacio = LAST_INSERT_ID();
END$$

-- Modifica los datos del espacio. p_estado se ignora a proposito (se conserva
-- para no cambiar la firma que usa el DAO): el estado solo cambia con
-- sp_cambiar_estado_espacio, que valida la regla de la baja.
CREATE PROCEDURE sp_modificar_espacio(
    IN p_idEspacio       INT,
    IN p_nombre          VARCHAR(100),
    IN p_tipoEspacio     VARCHAR(50),
    IN p_ubicacion       VARCHAR(150),
    IN p_capacidadMaxima INT,
    IN p_idOficina       INT,
    IN p_estado          VARCHAR(50)
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM ESPACIO WHERE idEspacio = p_idEspacio) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El espacio no existe';
END IF;
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del espacio es obligatorio';
END IF;
    IF NULLIF(TRIM(p_ubicacion),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La ubicacion es obligatoria';
END IF;
    IF p_tipoEspacio IS NULL OR p_tipoEspacio NOT IN
       ('SALON','LABORATORIO','AUDITORIO','CANCHA_DEPORTIVA','SALA_ESTUDIO','SALA_USOS_MULTIPLES','AREA_VERDE') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tipo de espacio no valido';
END IF;
    IF p_capacidadMaxima IS NULL OR p_capacidadMaxima < 1 OR p_capacidadMaxima > 65535 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La capacidad maxima debe estar entre 1 y 65535';
END IF;
    IF p_idOficina IS NULL
       OR NOT EXISTS (SELECT 1 FROM OFICINA WHERE idOficina = p_idOficina) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La oficina responsable no existe';
END IF;
    IF EXISTS (SELECT 1 FROM ESPACIO
               WHERE nombre = TRIM(p_nombre) AND ubicacion = TRIM(p_ubicacion)
                 AND idEspacio <> p_idEspacio) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un espacio con ese nombre en esa ubicacion';
END IF;

UPDATE ESPACIO
SET nombre          = TRIM(p_nombre),
    tipoEspacio     = p_tipoEspacio,
    ubicacion       = TRIM(p_ubicacion),
    capacidadMaxima = p_capacidadMaxima,
    idOficina       = p_idOficina
WHERE idEspacio = p_idEspacio;
END$$

-- Incluye nombreOficina (antes solo lo devolvia el listado)
CREATE PROCEDURE sp_obtener_espacio_por_id(IN p_idEspacio INT)
BEGIN
SELECT e.*, o.nombre AS nombreOficina
FROM ESPACIO e
         INNER JOIN OFICINA o ON o.idOficina = e.idOficina
WHERE e.idEspacio = p_idEspacio;
END$$

-- Cambia el estado (habilitar, DANIADO, EN_MANTENIMIENTO, DE_BAJA).
-- Para DE_BAJA exige que no haya eventos futuros activos.
CREATE PROCEDURE sp_cambiar_estado_espacio(
    IN p_idEspacio INT,
    IN p_estado    VARCHAR(50)
)
BEGIN
    IF p_estado IS NULL OR p_estado NOT IN ('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del espacio no valido';
END IF;
    IF NOT EXISTS (SELECT 1 FROM ESPACIO WHERE idEspacio = p_idEspacio) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El espacio no existe';
END IF;
    IF p_estado = 'DE_BAJA' AND EXISTS (
        SELECT 1 FROM EVENTO
        WHERE idEspacio = p_idEspacio
          AND fecha >= CURDATE()
          AND tipoEstadoEvento IN ('PENDIENTE','APROBADO','REPROGRAMADO')) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede dar de baja: el espacio tiene eventos futuros pendientes o aprobados';
END IF;
UPDATE ESPACIO SET estado = p_estado WHERE idEspacio = p_idEspacio;
END$$

-- Baja logica (con validacion)
CREATE PROCEDURE sp_eliminar_espacio(IN p_idEspacio INT)
BEGIN
CALL sp_cambiar_estado_espacio(p_idEspacio, 'DE_BAJA');
END$$

-- GET /espacios con filtros opcionales (NULL o '' = sin filtro)
CREATE PROCEDURE sp_listar_espacios_filtros(
    IN p_texto       VARCHAR(100),
    IN p_tipo        VARCHAR(50),
    IN p_estado      VARCHAR(50),
    IN p_idOficina   INT,
    IN p_incluirBaja BOOLEAN
)
BEGIN
SELECT e.*, o.nombre AS nombreOficina
FROM ESPACIO e
         INNER JOIN OFICINA o ON o.idOficina = e.idOficina
WHERE (NULLIF(p_texto,'') IS NULL
    OR e.nombre LIKE CONCAT('%', p_texto, '%')
    OR e.ubicacion LIKE CONCAT('%', p_texto, '%'))
  AND (NULLIF(p_tipo,'')   IS NULL OR e.tipoEspacio = p_tipo)
  AND (NULLIF(p_estado,'') IS NULL OR e.estado = p_estado)
  AND (p_idOficina IS NULL OR e.idOficina = p_idOficina)
  AND (COALESCE(p_incluirBaja, FALSE) OR e.estado <> 'DE_BAJA')
ORDER BY e.nombre;
END$$

-- GET /espacios/disponibles  (nombre segun la guia)
CREATE PROCEDURE sp_buscar_espacios_disponibles(
    IN p_fecha     DATE,
    IN p_inicio    TIME,
    IN p_fin       TIME,
    IN p_aforo     INT,
    IN p_idOficina INT
)
BEGIN
SELECT e.*, o.nombre AS nombreOficina
FROM ESPACIO e
         INNER JOIN OFICINA o ON o.idOficina = e.idOficina
WHERE e.estado = 'DISPONIBLE'
  AND (p_idOficina IS NULL OR e.idOficina = p_idOficina)
  AND (p_aforo IS NULL OR e.capacidadMaxima >= p_aforo)
  AND NOT EXISTS (
    SELECT 1 FROM EVENTO ev
    WHERE ev.idEspacio = e.idEspacio
      AND ev.fecha = p_fecha
      AND ev.tipoEstadoEvento NOT IN ('RECHAZADO','CANCELADO')
      AND ev.horaInicio < p_fin AND p_inicio < ev.horaFin)
  AND NOT EXISTS (
    -- se compara con DATETIME completo: soporta bloqueos de varios dias
    SELECT 1 FROM BLOQUEO_MANTENIMIENTO bm
    WHERE bm.idEspacio = e.idEspacio
      AND bm.estado = 'ACTIVO'
      AND bm.fechaHoraInicio < TIMESTAMP(p_fecha, p_fin)
        AND TIMESTAMP(p_fecha, p_inicio) < bm.fechaHoraFin)
ORDER BY e.nombre;
END$$

-- C1: sp_conflictos_espacio de eventiaFinal.sql ya cumple el contrato (no se redefine).

-- C1: primer bloque libre del mismo tamano a partir de p_inicio.
-- Los candidatos son: la hora pedida, el fin de cada evento y el fin de cada
-- bloqueo de mantenimiento de ese dia.
-- Sin resultado (0 filas) => el backend responde 204.
CREATE PROCEDURE sp_horario_sugerido(
    IN p_idEspacio INT,
    IN p_fecha     DATE,
    IN p_inicio    TIME,
    IN p_fin       TIME
)
BEGIN
    DECLARE v_dur TIME;
    SET v_dur = TIMEDIFF(p_fin, p_inicio);

SELECT c.horaInicio
FROM (
         SELECT p_inicio AS horaInicio
         UNION
         SELECT ev.horaFin
         FROM EVENTO ev
         WHERE ev.idEspacio = p_idEspacio AND ev.fecha = p_fecha
           AND ev.tipoEstadoEvento NOT IN ('RECHAZADO','CANCELADO')
           AND ev.horaFin > p_inicio
         UNION
         SELECT TIME(bm.fechaHoraFin)
    FROM BLOQUEO_MANTENIMIENTO bm
WHERE bm.idEspacio = p_idEspacio AND bm.estado = 'ACTIVO'
  AND DATE(bm.fechaHoraFin) = p_fecha
  AND TIME(bm.fechaHoraFin) > p_inicio
    ) c
WHERE ADDTIME(c.horaInicio, v_dur) <= '24:00:00'
  AND NOT EXISTS (
    SELECT 1 FROM EVENTO ev
    WHERE ev.idEspacio = p_idEspacio AND ev.fecha = p_fecha
  AND ev.tipoEstadoEvento NOT IN ('RECHAZADO','CANCELADO')
  AND ev.horaInicio < ADDTIME(c.horaInicio, v_dur) AND c.horaInicio < ev.horaFin)
  AND NOT EXISTS (
    SELECT 1 FROM BLOQUEO_MANTENIMIENTO bm
    WHERE bm.idEspacio = p_idEspacio AND bm.estado = 'ACTIVO'
  AND bm.fechaHoraInicio < TIMESTAMP(p_fecha, ADDTIME(c.horaInicio, v_dur))
  AND TIMESTAMP(p_fecha, c.horaInicio) < bm.fechaHoraFin)
ORDER BY c.horaInicio
    LIMIT 1;
END$$

-- ---------------------------------------------------------------------
-- ITEM_INVENTARIO (con estado por item)
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_item_inventario(
    OUT p_idItem    INT,
    IN  p_idEspacio INT,
    IN  p_nombre    VARCHAR(80),
    IN  p_cantidad  INT,
    IN  p_estado    VARCHAR(50)
)
BEGIN
    DECLARE v_idArticulo     INT DEFAULT NULL;
    DECLARE v_estadoArticulo VARCHAR(20) DEFAULT NULL;
    DECLARE v_idItem         INT DEFAULT NULL;

    IF p_cantidad IS NULL OR p_cantidad < 1 OR p_cantidad > 65535 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad debe estar entre 1 y 65535';
END IF;
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;
    IF COALESCE(p_estado,'DISPONIBLE') NOT IN ('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del item no valido';
END IF;
    IF NOT EXISTS (SELECT 1 FROM ESPACIO WHERE idEspacio = p_idEspacio) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El espacio no existe';
END IF;

SELECT idArticulo, estado INTO v_idArticulo, v_estadoArticulo
FROM ARTICULO WHERE nombre = TRIM(p_nombre);

IF v_idArticulo IS NULL THEN
        INSERT INTO ARTICULO (nombre, categoria, estado)
        VALUES (TRIM(p_nombre), 'Sin clasificar', 'ACTIVO');
        SET v_idArticulo = LAST_INSERT_ID();
    ELSEIF v_estadoArticulo = 'INACTIVO' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El articulo esta inactivo en el catalogo';
END IF;

SELECT idItem INTO v_idItem FROM ITEM_INVENTARIO
WHERE idEspacio = p_idEspacio AND idArticulo = v_idArticulo;

IF v_idItem IS NOT NULL THEN
        -- si ya estaba en el espacio, solo suma la cantidad (el estado no cambia)
IF (SELECT cantidad FROM ITEM_INVENTARIO WHERE idItem = v_idItem) + p_cantidad > 65535 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad total del articulo en el espacio no puede superar 65535';
END IF;
UPDATE ITEM_INVENTARIO SET cantidad = cantidad + p_cantidad WHERE idItem = v_idItem;
SET p_idItem = v_idItem;
ELSE
        INSERT INTO ITEM_INVENTARIO (idEspacio, idArticulo, cantidad, estado)
        VALUES (p_idEspacio, v_idArticulo, p_cantidad, COALESCE(p_estado,'DISPONIBLE'));
        SET p_idItem = LAST_INSERT_ID();
END IF;
END$$

CREATE PROCEDURE sp_modificar_item_inventario(
    IN p_idItem   INT,
    IN p_nombre   VARCHAR(80),
    IN p_cantidad INT,
    IN p_estado   VARCHAR(50)
)
BEGIN
    DECLARE v_idArticulo     INT DEFAULT NULL;
    DECLARE v_estadoArticulo VARCHAR(20) DEFAULT NULL;
    DECLARE v_idEspacio      INT DEFAULT NULL;

    IF p_cantidad IS NULL OR p_cantidad < 0 OR p_cantidad > 65535 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad debe estar entre 0 y 65535';
END IF;
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;
    IF COALESCE(p_estado,'DISPONIBLE') NOT IN ('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del item no valido';
END IF;

SELECT idEspacio INTO v_idEspacio FROM ITEM_INVENTARIO WHERE idItem = p_idItem;
IF v_idEspacio IS NULL THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El item de inventario no existe';
END IF;

SELECT idArticulo, estado INTO v_idArticulo, v_estadoArticulo
FROM ARTICULO WHERE nombre = TRIM(p_nombre);

IF v_idArticulo IS NULL THEN
        INSERT INTO ARTICULO (nombre, categoria, estado)
        VALUES (TRIM(p_nombre), 'Sin clasificar', 'ACTIVO');
        SET v_idArticulo = LAST_INSERT_ID();
    ELSEIF v_estadoArticulo = 'INACTIVO'
           AND v_idArticulo <> (SELECT idArticulo FROM ITEM_INVENTARIO WHERE idItem = p_idItem) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El articulo esta inactivo en el catalogo';
END IF;

    -- evita violar uq_item_espacio_articulo al renombrar a un articulo ya presente
    IF EXISTS (SELECT 1 FROM ITEM_INVENTARIO
               WHERE idEspacio = v_idEspacio AND idArticulo = v_idArticulo AND idItem <> p_idItem) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ese articulo ya esta registrado en el espacio';
END IF;

UPDATE ITEM_INVENTARIO
SET idArticulo = v_idArticulo,
    cantidad   = p_cantidad,
    estado     = COALESCE(p_estado, estado)
WHERE idItem = p_idItem;
END$$

CREATE PROCEDURE sp_eliminar_item_inventario(IN p_idItem INT)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM ITEM_INVENTARIO WHERE idItem = p_idItem) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El item de inventario no existe';
END IF;
DELETE FROM ITEM_INVENTARIO WHERE idItem = p_idItem;
END$$

CREATE PROCEDURE sp_obtener_item_inventario_por_id(IN p_idItem INT)
BEGIN
SELECT i.idItem, i.idEspacio, i.idArticulo, i.cantidad, i.estado, a.nombre
FROM ITEM_INVENTARIO i
         INNER JOIN ARTICULO a ON a.idArticulo = i.idArticulo
WHERE i.idItem = p_idItem;
END$$

CREATE PROCEDURE sp_listar_items_por_espacio(IN p_idEspacio INT)
BEGIN
SELECT i.idItem, i.idEspacio, i.idArticulo, i.cantidad, i.estado, a.nombre
FROM ITEM_INVENTARIO i
         INNER JOIN ARTICULO a ON a.idArticulo = i.idArticulo
WHERE i.idEspacio = p_idEspacio
ORDER BY a.nombre;
END$$

-- ---------------------------------------------------------------------
-- BLOQUEO_MANTENIMIENTO
-- (no cambia ESPACIO.estado: la disponibilidad ya consulta los bloqueos por fecha)
-- sp_listar_bloqueos_por_espacio de eventiaFinal.sql se conserva (solo ACTIVOS).
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_bloqueo_mantenimiento(
    OUT p_idBloqueo       INT,
    IN  p_idEspacio       INT,
    IN  p_motivo          VARCHAR(200),
    IN  p_fechaHoraInicio DATETIME,
    IN  p_fechaHoraFin    DATETIME,
    IN  p_estado          VARCHAR(50)
)
BEGIN
    DECLARE v_conflictos INT DEFAULT 0;
    DECLARE v_primerEvento VARCHAR(200) DEFAULT NULL;
    IF NOT EXISTS (SELECT 1 FROM ESPACIO WHERE idEspacio = p_idEspacio) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El espacio no existe';
END IF;
    IF NULLIF(TRIM(p_motivo),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El motivo del mantenimiento es obligatorio';
END IF;
    IF p_fechaHoraInicio IS NULL OR p_fechaHoraFin IS NULL OR p_fechaHoraFin <= p_fechaHoraInicio THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha fin debe ser posterior a la fecha inicio';
END IF;

    -- Un mantenimiento no puede pisar eventos ya pedidos o aprobados en ese espacio:
    -- primero hay que cancelarlos o reprogramarlos.
    SELECT COUNT(*), MIN(CONCAT(ev.nombre, ' (', DATE_FORMAT(ev.fecha, '%d/%m/%Y'), ')'))
      INTO v_conflictos, v_primerEvento
      FROM EVENTO ev
     WHERE ev.idEspacio = p_idEspacio
       AND ev.tipoEstadoEvento IN ('PENDIENTE','APROBADO','REPROGRAMADO')
       AND TIMESTAMP(ev.fecha, ev.horaInicio) < p_fechaHoraFin
       AND p_fechaHoraInicio < TIMESTAMP(ev.fecha, ev.horaFin);
    IF COALESCE(p_estado,'ACTIVO') = 'ACTIVO' AND v_conflictos > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = CONCAT('No se puede programar el mantenimiento: hay ', v_conflictos,
                ' evento(s) en ese horario, por ejemplo ', v_primerEvento,
                '. Cancelalos o reprogramalos primero');
    END IF;
    IF COALESCE(p_estado,'ACTIVO') NOT IN ('ACTIVO','INACTIVO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del bloqueo no valido';
END IF;

INSERT INTO BLOQUEO_MANTENIMIENTO (idEspacio, motivo, fechaHoraInicio, fechaHoraFin, estado)
VALUES (p_idEspacio, TRIM(p_motivo), p_fechaHoraInicio, p_fechaHoraFin, COALESCE(p_estado,'ACTIVO'));
SET p_idBloqueo = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_bloqueo_mantenimiento(
    IN p_idBloqueo       INT,
    IN p_motivo          VARCHAR(200),
    IN p_fechaHoraInicio DATETIME,
    IN p_fechaHoraFin    DATETIME
)
BEGIN
    DECLARE v_estado VARCHAR(20) DEFAULT NULL;
    DECLARE v_idEspacio INT DEFAULT NULL;
    DECLARE v_conflictos INT DEFAULT 0;
    DECLARE v_primerEvento VARCHAR(200) DEFAULT NULL;

SELECT estado, idEspacio INTO v_estado, v_idEspacio FROM BLOQUEO_MANTENIMIENTO WHERE idBloqueo = p_idBloqueo;
IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El bloqueo no existe';
END IF;
    IF v_estado = 'INACTIVO' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se puede modificar un bloqueo cancelado';
END IF;
    IF NULLIF(TRIM(p_motivo),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El motivo del mantenimiento es obligatorio';
END IF;
    IF p_fechaHoraInicio IS NULL OR p_fechaHoraFin IS NULL OR p_fechaHoraFin <= p_fechaHoraInicio THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha fin debe ser posterior a la fecha inicio';
END IF;

    -- Un mantenimiento no puede pisar eventos ya pedidos o aprobados en ese espacio:
    -- primero hay que cancelarlos o reprogramarlos.
    SELECT COUNT(*), MIN(CONCAT(ev.nombre, ' (', DATE_FORMAT(ev.fecha, '%d/%m/%Y'), ')'))
      INTO v_conflictos, v_primerEvento
      FROM EVENTO ev
     WHERE ev.idEspacio = v_idEspacio
       AND ev.tipoEstadoEvento IN ('PENDIENTE','APROBADO','REPROGRAMADO')
       AND TIMESTAMP(ev.fecha, ev.horaInicio) < p_fechaHoraFin
       AND p_fechaHoraInicio < TIMESTAMP(ev.fecha, ev.horaFin);
    IF v_conflictos > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = CONCAT('No se puede programar el mantenimiento: hay ', v_conflictos,
                ' evento(s) en ese horario, por ejemplo ', v_primerEvento,
                '. Cancelalos o reprogramalos primero');
    END IF;

UPDATE BLOQUEO_MANTENIMIENTO
SET motivo = TRIM(p_motivo), fechaHoraInicio = p_fechaHoraInicio, fechaHoraFin = p_fechaHoraFin
WHERE idBloqueo = p_idBloqueo;
END$$

CREATE PROCEDURE sp_cancelar_bloqueo_mantenimiento(IN p_idBloqueo INT)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM BLOQUEO_MANTENIMIENTO WHERE idBloqueo = p_idBloqueo) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El bloqueo no existe';
END IF;
UPDATE BLOQUEO_MANTENIMIENTO SET estado = 'INACTIVO' WHERE idBloqueo = p_idBloqueo;
END$$

CREATE PROCEDURE sp_obtener_bloqueo_por_id(IN p_idBloqueo INT)
BEGIN
SELECT idBloqueo, idEspacio, motivo, fechaHoraInicio, fechaHoraFin, estado
FROM BLOQUEO_MANTENIMIENTO
WHERE idBloqueo = p_idBloqueo;
END$$

-- ---------------------------------------------------------------------
-- ARTICULO (catalogo; nombre unico, categoria y estado).
-- Las tres consultas devuelven las mismas 5 columnas: un solo mapeo en el DAO.
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_articulo(
    OUT p_idArticulo INT,
    IN  p_nombre     VARCHAR(80),
    IN  p_categoria  VARCHAR(50),
    IN  p_estado     VARCHAR(20)
)
BEGIN
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;
    IF COALESCE(p_estado,'ACTIVO') NOT IN ('ACTIVO','INACTIVO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del articulo no valido';
END IF;
    IF EXISTS (SELECT 1 FROM ARTICULO WHERE nombre = TRIM(p_nombre)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un articulo con ese nombre';
END IF;

INSERT INTO ARTICULO (nombre, categoria, estado)
VALUES (TRIM(p_nombre), COALESCE(TRIM(p_categoria),''), COALESCE(p_estado,'ACTIVO'));
SET p_idArticulo = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_articulo(
    IN p_idArticulo INT,
    IN p_nombre     VARCHAR(80),
    IN p_categoria  VARCHAR(50),
    IN p_estado     VARCHAR(20)
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM ARTICULO WHERE idArticulo = p_idArticulo) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El articulo no existe';
END IF;
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;
    IF COALESCE(p_estado,'ACTIVO') NOT IN ('ACTIVO','INACTIVO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del articulo no valido';
END IF;
    IF EXISTS (SELECT 1 FROM ARTICULO WHERE nombre = TRIM(p_nombre) AND idArticulo <> p_idArticulo) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un articulo con ese nombre';
END IF;

UPDATE ARTICULO
SET nombre = TRIM(p_nombre),
    categoria = COALESCE(TRIM(p_categoria),''),
    estado = COALESCE(p_estado,'ACTIVO')
WHERE idArticulo = p_idArticulo;
END$$

CREATE PROCEDURE sp_eliminar_articulo(IN p_idArticulo INT)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM ARTICULO WHERE idArticulo = p_idArticulo) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El articulo no existe';
END IF;
    IF EXISTS (SELECT 1 FROM ITEM_INVENTARIO WHERE idArticulo = p_idArticulo) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede eliminar: el articulo esta en el inventario de algun espacio';
END IF;
DELETE FROM ARTICULO WHERE idArticulo = p_idArticulo;
END$$

CREATE PROCEDURE sp_listar_articulos()
BEGIN
SELECT a.idArticulo, a.nombre, a.categoria, a.estado,
       (SELECT COUNT(DISTINCT ii.idEspacio) FROM ITEM_INVENTARIO ii
        WHERE ii.idArticulo = a.idArticulo) AS espaciosQueLoUsan
FROM ARTICULO a
ORDER BY a.categoria, a.nombre;
END$$

CREATE PROCEDURE sp_obtener_articulo_por_id(IN p_idArticulo INT)
BEGIN
SELECT a.idArticulo, a.nombre, a.categoria, a.estado,
       (SELECT COUNT(DISTINCT ii.idEspacio) FROM ITEM_INVENTARIO ii
        WHERE ii.idArticulo = a.idArticulo) AS espaciosQueLoUsan
FROM ARTICULO a
WHERE a.idArticulo = p_idArticulo;
END$$

-- Autocompletado del inventario: solo articulos ACTIVOS
CREATE PROCEDURE sp_buscar_articulos(IN p_texto VARCHAR(80))
BEGIN
SELECT a.idArticulo, a.nombre, a.categoria, a.estado,
       (SELECT COUNT(DISTINCT ii.idEspacio) FROM ITEM_INVENTARIO ii
        WHERE ii.idArticulo = a.idArticulo) AS espaciosQueLoUsan
FROM ARTICULO a
WHERE a.estado = 'ACTIVO'
  AND (NULLIF(p_texto,'') IS NULL OR a.nombre LIKE CONCAT('%', p_texto, '%'))
ORDER BY a.nombre
    LIMIT 15;
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- Datos: categorias de los articulos que ya existian (quedaron en '').
-- Se puede ejecutar varias veces. Al consolidar, pasa a insertar-datos.sql.
-- Ajusta las categorias a las que usaba la pantalla.
-- ---------------------------------------------------------------------
UPDATE ARTICULO SET categoria = CASE
                                    WHEN nombre IN ('Proyector multimedia','Microfono inalambrico','Sistema de sonido','Pantalla LED','Ecran de proyeccion') THEN 'Audiovisual'
                                    WHEN nombre IN ('Computadora de escritorio','Laptop de apoyo','Punto de red cableado') THEN 'Tecnologia'
                                    WHEN nombre IN ('Silla apilable','Butaca','Carpeta','Mesa plegable','Podio','Pizarra acrilica') THEN 'Mobiliario'
                                    WHEN nombre IN ('Aire acondicionado','Ventilador de techo') THEN 'Climatizacion'
                                    WHEN nombre IN ('Extintor','Senaletica de evacuacion') THEN 'Seguridad'
                                    WHEN nombre IN ('Arco de futbol','Tablero de basquet') THEN 'Deportes'
                                    ELSE categoria END
WHERE categoria = '';
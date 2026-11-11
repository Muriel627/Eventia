-- =====================================================================
-- procedimientos-espacio.sql  (Integrante 2)
-- Se ejecuta DESPUES de eventiaFinal.sql. NO se edita eventiaFinal.sql.
-- Es re-ejecutable: todo lleva DROP IF EXISTS / MODIFY.
-- Los errores de negocio usan SQLSTATE '45000' (Java: -> ValidacionException).
-- =====================================================================
USE eventia;

-- ---------------------------------------------------------------------
-- 1. ALTER (por si la BD de RDS aun tiene el esquema antiguo)
-- ---------------------------------------------------------------------
ALTER TABLE ESPACIO MODIFY tipoEspacio
    ENUM('AULA','AUDITORIO','LABORATORIO','SALA_ESTUDIO','SALA_CONFERENCIAS','ZONA_DEPORTIVA','OTRO') NOT NULL;
ALTER TABLE ESPACIO MODIFY estado
    ENUM('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') NOT NULL DEFAULT 'DISPONIBLE';

-- ---------------------------------------------------------------------
-- 2. Limpieza
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_insertar_espacio;
DROP PROCEDURE IF EXISTS sp_eliminar_espacio;
DROP PROCEDURE IF EXISTS sp_cambiar_estado_espacio;
DROP PROCEDURE IF EXISTS sp_listar_espacios_filtros;
DROP PROCEDURE IF EXISTS sp_buscar_espacios_disponibles_filtros;
DROP PROCEDURE IF EXISTS sp_buscar_espacios_disponibles;
DROP PROCEDURE IF EXISTS sp_horario_sugerido;
DROP PROCEDURE IF EXISTS sp_insertar_item_inventario;
DROP PROCEDURE IF EXISTS sp_modificar_item_inventario;
DROP PROCEDURE IF EXISTS sp_insertar_bloqueo_mantenimiento;
DROP PROCEDURE IF EXISTS sp_modificar_bloqueo_mantenimiento;
DROP PROCEDURE IF EXISTS sp_cancelar_bloqueo_mantenimiento;
DROP PROCEDURE IF EXISTS sp_insertar_articulo;
DROP PROCEDURE IF EXISTS sp_modificar_articulo;
DROP PROCEDURE IF EXISTS sp_eliminar_articulo;
DROP PROCEDURE IF EXISTS sp_listar_articulos;
DROP PROCEDURE IF EXISTS sp_obtener_articulo_por_id;
DROP PROCEDURE IF EXISTS sp_buscar_articulos;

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
    IF p_capacidadMaxima IS NULL OR p_capacidadMaxima <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La capacidad maxima debe ser mayor a 0';
END IF;
    IF EXISTS (SELECT 1 FROM ESPACIO WHERE nombre = TRIM(p_nombre) AND ubicacion = TRIM(p_ubicacion)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un espacio con ese nombre en esa ubicacion';
END IF;
INSERT INTO ESPACIO (nombre, tipoEspacio, ubicacion, capacidadMaxima, idOficina, estado)
VALUES (TRIM(p_nombre), p_tipoEspacio, TRIM(p_ubicacion), p_capacidadMaxima, p_idOficina,
        COALESCE(p_estado, 'DISPONIBLE'));
SET p_idEspacio = LAST_INSERT_ID();
END$$

-- Cambia el estado (habilitar, DANIADO, EN_MANTENIMIENTO, DE_BAJA).
-- Para DE_BAJA exige que no haya eventos futuros activos.
CREATE PROCEDURE sp_cambiar_estado_espacio(
    IN p_idEspacio INT,
    IN p_estado    VARCHAR(50)
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM ESPACIO WHERE idEspacio = p_idEspacio) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio no existe';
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

-- Baja logica (reemplaza la version anterior, ahora con validacion)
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
-- ITEM_INVENTARIO
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_item_inventario(
    OUT p_idItem    INT,
    IN  p_idEspacio INT,
    IN  p_nombre    VARCHAR(80),
    IN  p_cantidad  INT
)
BEGIN
    DECLARE v_idArticulo INT DEFAULT NULL;
    DECLARE v_idItem     INT DEFAULT NULL;

    IF p_cantidad IS NULL OR p_cantidad <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad debe ser mayor a 0';
END IF;
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;

SELECT idArticulo INTO v_idArticulo FROM ARTICULO WHERE nombre = TRIM(p_nombre);
IF v_idArticulo IS NULL THEN
        INSERT INTO ARTICULO (nombre) VALUES (TRIM(p_nombre));
        SET v_idArticulo = LAST_INSERT_ID();
END IF;

SELECT idItem INTO v_idItem FROM ITEM_INVENTARIO
WHERE idEspacio = p_idEspacio AND idArticulo = v_idArticulo;

IF v_idItem IS NOT NULL THEN
UPDATE ITEM_INVENTARIO SET cantidad = cantidad + p_cantidad WHERE idItem = v_idItem;
SET p_idItem = v_idItem;
ELSE
        INSERT INTO ITEM_INVENTARIO (idEspacio, idArticulo, cantidad)
        VALUES (p_idEspacio, v_idArticulo, p_cantidad);
        SET p_idItem = LAST_INSERT_ID();
END IF;
END$$

CREATE PROCEDURE sp_modificar_item_inventario(
    IN p_idItem   INT,
    IN p_nombre   VARCHAR(80),
    IN p_cantidad INT
)
BEGIN
    DECLARE v_idArticulo INT DEFAULT NULL;
    DECLARE v_idEspacio  INT DEFAULT NULL;

    IF p_cantidad IS NULL OR p_cantidad < 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad no puede ser negativa';
END IF;
SELECT idEspacio INTO v_idEspacio FROM ITEM_INVENTARIO WHERE idItem = p_idItem;
IF v_idEspacio IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El item de inventario no existe';
END IF;

SELECT idArticulo INTO v_idArticulo FROM ARTICULO WHERE nombre = TRIM(p_nombre);
IF v_idArticulo IS NULL THEN
        INSERT INTO ARTICULO (nombre) VALUES (TRIM(p_nombre));
        SET v_idArticulo = LAST_INSERT_ID();
END IF;

    -- evita violar uq_item_espacio_articulo al renombrar a un articulo ya presente
    IF EXISTS (SELECT 1 FROM ITEM_INVENTARIO
               WHERE idEspacio = v_idEspacio AND idArticulo = v_idArticulo AND idItem <> p_idItem) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ese articulo ya esta registrado en el espacio';
END IF;

UPDATE ITEM_INVENTARIO SET idArticulo = v_idArticulo, cantidad = p_cantidad WHERE idItem = p_idItem;
END$$

-- ---------------------------------------------------------------------
-- BLOQUEO_MANTENIMIENTO
-- (no cambia ESPACIO.estado: la disponibilidad ya consulta los bloqueos por fecha)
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
    IF p_fechaHoraFin <= p_fechaHoraInicio THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha fin debe ser posterior a la fecha inicio';
END IF;
    IF NULLIF(TRIM(p_motivo),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El motivo del mantenimiento es obligatorio';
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
    IF p_fechaHoraFin <= p_fechaHoraInicio THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha fin debe ser posterior a la fecha inicio';
END IF;
UPDATE BLOQUEO_MANTENIMIENTO
SET motivo = TRIM(p_motivo), fechaHoraInicio = p_fechaHoraInicio, fechaHoraFin = p_fechaHoraFin
WHERE idBloqueo = p_idBloqueo;
END$$

CREATE PROCEDURE sp_cancelar_bloqueo_mantenimiento(IN p_idBloqueo INT)
BEGIN
UPDATE BLOQUEO_MANTENIMIENTO SET estado = 'INACTIVO' WHERE idBloqueo = p_idBloqueo;
END$$

-- ---------------------------------------------------------------------
-- ARTICULO (catalogo; nombre unico)
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_articulo(
    OUT p_idArticulo INT,
    IN  p_nombre     VARCHAR(80)
)
BEGIN
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;
    IF EXISTS (SELECT 1 FROM ARTICULO WHERE nombre = TRIM(p_nombre)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un articulo con ese nombre';
END IF;
INSERT INTO ARTICULO (nombre) VALUES (TRIM(p_nombre));
SET p_idArticulo = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_articulo(
    IN p_idArticulo INT,
    IN p_nombre     VARCHAR(80)
)
BEGIN
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;
    IF EXISTS (SELECT 1 FROM ARTICULO WHERE nombre = TRIM(p_nombre) AND idArticulo <> p_idArticulo) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un articulo con ese nombre';
END IF;
UPDATE ARTICULO SET nombre = TRIM(p_nombre) WHERE idArticulo = p_idArticulo;
END$$

CREATE PROCEDURE sp_eliminar_articulo(IN p_idArticulo INT)
BEGIN
    IF EXISTS (SELECT 1 FROM ITEM_INVENTARIO WHERE idArticulo = p_idArticulo) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede eliminar: el articulo esta en el inventario de algun espacio';
END IF;
DELETE FROM ARTICULO WHERE idArticulo = p_idArticulo;
END$$

CREATE PROCEDURE sp_listar_articulos()
BEGIN
SELECT idArticulo, nombre FROM ARTICULO ORDER BY nombre;
END$$

CREATE PROCEDURE sp_obtener_articulo_por_id(IN p_idArticulo INT)
BEGIN
SELECT idArticulo, nombre FROM ARTICULO WHERE idArticulo = p_idArticulo;
END$$

-- Autocompletado del inventario
CREATE PROCEDURE sp_buscar_articulos(IN p_texto VARCHAR(80))
BEGIN
SELECT idArticulo, nombre FROM ARTICULO
WHERE NULLIF(p_texto,'') IS NULL OR nombre LIKE CONCAT('%', p_texto, '%')
ORDER BY nombre
    LIMIT 15;
END$$

DELIMITER ;
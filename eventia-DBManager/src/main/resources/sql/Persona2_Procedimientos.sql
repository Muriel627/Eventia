DELIMITER $$

-- Espacio
CREATE PROCEDURE sp_insertar_espacio(
    OUT p_id_espacio INT,
    IN p_nombre VARCHAR(100),
    IN p_tipo_espacio VARCHAR(50),
    IN p_ubicacion VARCHAR(255),
    IN p_capacidad_maxima INT,
    IN p_oficina_responsable_id INT,
    IN p_estado VARCHAR(50)
)
BEGIN
    INSERT INTO espacio (nombre, tipo_espacio, ubicacion, capacidad_maxima, oficina_responsable_id, estado)
    VALUES (p_nombre, p_tipo_espacio, p_ubicacion, p_capacidad_maxima, p_oficina_responsable_id, p_estado);
    SET p_id_espacio = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_espacio(
    IN p_id_espacio INT,
    IN p_nombre VARCHAR(100),
    IN p_tipo_espacio VARCHAR(50),
    IN p_ubicacion VARCHAR(255),
    IN p_capacidad_maxima INT,
    IN p_oficina_responsable_id INT,
    IN p_estado VARCHAR(50)
)
BEGIN
    UPDATE espacio
    SET nombre = p_nombre,
        tipo_espacio = p_tipo_espacio,
        ubicacion = p_ubicacion,
        capacidad_maxima = p_capacidad_maxima,
        oficina_responsable_id = p_oficina_responsable_id,
        estado = p_estado
    WHERE id_espacio = p_id_espacio;
END$$

CREATE PROCEDURE sp_eliminar_espacio(
    IN p_id_espacio INT
)
BEGIN
    -- Logical delete assuming 'DE_BAJA'
    UPDATE espacio SET estado = 'DE_BAJA' WHERE id_espacio = p_id_espacio;
END$$

CREATE PROCEDURE sp_listar_espacios()
BEGIN
    SELECT * FROM espacio WHERE estado != 'DE_BAJA';
END$$

CREATE PROCEDURE sp_obtener_espacio_por_id(
    IN p_id_espacio INT
)
BEGIN
    SELECT * FROM espacio WHERE id_espacio = p_id_espacio;
END$$

CREATE PROCEDURE sp_listar_espacios_disponibles()
BEGIN
    SELECT * FROM espacio WHERE estado = 'DISPONIBLE';
END$$

-- ItemInventario
CREATE PROCEDURE sp_insertar_item_inventario(
    OUT p_id_item INT,
    IN p_id_espacio INT,
    IN p_nombre VARCHAR(100),
    IN p_cantidad INT,
    IN p_estado VARCHAR(50)
)
BEGIN
    INSERT INTO item_inventario (id_espacio, nombre, cantidad, estado)
    VALUES (p_id_espacio, p_nombre, p_cantidad, p_estado);
    SET p_id_item = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_item_inventario(
    IN p_id_item INT,
    IN p_nombre VARCHAR(100),
    IN p_cantidad INT,
    IN p_estado VARCHAR(50)
)
BEGIN
    UPDATE item_inventario
    SET nombre = p_nombre,
        cantidad = p_cantidad,
        estado = p_estado
    WHERE id_item = p_id_item;
END$$

CREATE PROCEDURE sp_eliminar_item_inventario(
    IN p_id_item INT
)
BEGIN
    UPDATE item_inventario SET estado = 'DE_BAJA' WHERE id_item = p_id_item;
END$$

CREATE PROCEDURE sp_listar_items_por_espacio(
    IN p_id_espacio INT
)
BEGIN
    SELECT * FROM item_inventario WHERE id_espacio = p_id_espacio AND estado != 'DE_BAJA';
END$$

-- BloqueoMantenimiento
CREATE PROCEDURE sp_insertar_bloqueo_mantenimiento(
    OUT p_id_bloqueo INT,
    IN p_id_espacio INT,
    IN p_motivo VARCHAR(255),
    IN p_fecha_hora_inicio DATETIME,
    IN p_fecha_hora_fin DATETIME,
    IN p_estado VARCHAR(50)
)
BEGIN
    INSERT INTO bloqueo_mantenimiento (id_espacio, motivo, fecha_hora_inicio, fecha_hora_fin, estado)
    VALUES (p_id_espacio, p_motivo, p_fecha_hora_inicio, p_fecha_hora_fin, p_estado);
    SET p_id_bloqueo = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_listar_bloqueos_por_espacio(
    IN p_id_espacio INT
)
BEGIN
    SELECT * FROM bloqueo_mantenimiento WHERE id_espacio = p_id_espacio AND estado = 'ACTIVO';
END$$

DELIMITER ;

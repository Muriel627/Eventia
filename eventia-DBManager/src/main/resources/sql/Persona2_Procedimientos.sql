DELIMITER $$

-- Espacio
CREATE PROCEDURE sp_insertar_espacio(
    OUT p_idEspacio INT,
    IN p_nombre VARCHAR(100),
    IN p_tipoEspacio VARCHAR(50),
    IN p_ubicacion VARCHAR(150),
    IN p_capacidadMaxima INT,
    IN p_idOficina INT,
    IN p_estado VARCHAR(50)
)
BEGIN
    INSERT INTO ESPACIO (nombre, tipoEspacio, ubicacion, capacidadMaxima, idOficina, estado)
    VALUES (p_nombre, p_tipoEspacio, p_ubicacion, p_capacidadMaxima, p_idOficina, p_estado);
    SET p_idEspacio = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_espacio(
    IN p_idEspacio INT,
    IN p_nombre VARCHAR(100),
    IN p_tipoEspacio VARCHAR(50),
    IN p_ubicacion VARCHAR(150),
    IN p_capacidadMaxima INT,
    IN p_idOficina INT,
    IN p_estado VARCHAR(50)
)
BEGIN
    UPDATE ESPACIO
    SET nombre = p_nombre,
        tipoEspacio = p_tipoEspacio,
        ubicacion = p_ubicacion,
        capacidadMaxima = p_capacidadMaxima,
        idOficina = p_idOficina,
        estado = p_estado
    WHERE idEspacio = p_idEspacio;
END$$

CREATE PROCEDURE sp_eliminar_espacio(
    IN p_idEspacio INT
)
BEGIN
    -- Logical delete assuming 'DE_BAJA'
    UPDATE ESPACIO SET estado = 'DE_BAJA' WHERE idEspacio = p_idEspacio;
END$$

CREATE PROCEDURE sp_listar_espacios()
BEGIN
    SELECT * FROM ESPACIO WHERE estado != 'DE_BAJA';
END$$

CREATE PROCEDURE sp_obtener_espacio_por_id(
    IN p_idEspacio INT
)
BEGIN
    SELECT * FROM ESPACIO WHERE idEspacio = p_idEspacio;
END$$

CREATE PROCEDURE sp_listar_espacios_disponibles()
BEGIN
    SELECT * FROM ESPACIO WHERE estado = 'DISPONIBLE';
END$$

-- ItemInventario
CREATE PROCEDURE sp_insertar_item_inventario(
    OUT p_idItem INT,
    IN p_idEspacio INT,
    IN p_nombre VARCHAR(80),
    IN p_cantidad INT
)
BEGIN
    DECLARE v_idArticulo INT;
    
    -- Check if ARTICULO exists
    SELECT idArticulo INTO v_idArticulo FROM ARTICULO WHERE nombre = p_nombre;
    
    IF v_idArticulo IS NULL THEN
        INSERT INTO ARTICULO (nombre) VALUES (p_nombre);
        SET v_idArticulo = LAST_INSERT_ID();
    END IF;

    INSERT INTO ITEM_INVENTARIO (idEspacio, idArticulo, cantidad)
    VALUES (p_idEspacio, v_idArticulo, p_cantidad);
    SET p_idItem = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_item_inventario(
    IN p_idItem INT,
    IN p_nombre VARCHAR(80),
    IN p_cantidad INT
)
BEGIN
    DECLARE v_idArticulo INT;
    
    SELECT idArticulo INTO v_idArticulo FROM ARTICULO WHERE nombre = p_nombre;
    
    IF v_idArticulo IS NULL THEN
        INSERT INTO ARTICULO (nombre) VALUES (p_nombre);
        SET v_idArticulo = LAST_INSERT_ID();
    END IF;

    UPDATE ITEM_INVENTARIO
    SET idArticulo = v_idArticulo,
        cantidad = p_cantidad
    WHERE idItem = p_idItem;
END$$

CREATE PROCEDURE sp_eliminar_item_inventario(
    IN p_idItem INT
)
BEGIN
    DELETE FROM ITEM_INVENTARIO WHERE idItem = p_idItem;
END$$

CREATE PROCEDURE sp_listar_items_por_espacio(
    IN p_idEspacio INT
)
BEGIN
    SELECT i.idItem, i.idEspacio, i.idArticulo, i.cantidad, a.nombre
    FROM ITEM_INVENTARIO i
    INNER JOIN ARTICULO a ON i.idArticulo = a.idArticulo
    WHERE i.idEspacio = p_idEspacio;
END$$

-- BloqueoMantenimiento
CREATE PROCEDURE sp_insertar_bloqueo_mantenimiento(
    OUT p_idBloqueo INT,
    IN p_idEspacio INT,
    IN p_motivo VARCHAR(200),
    IN p_fechaHoraInicio DATETIME,
    IN p_fechaHoraFin DATETIME,
    IN p_estado VARCHAR(50)
)
BEGIN
    INSERT INTO BLOQUEO_MANTENIMIENTO (idEspacio, motivo, fechaHoraInicio, fechaHoraFin, estado)
    VALUES (p_idEspacio, p_motivo, p_fechaHoraInicio, p_fechaHoraFin, p_estado);
    SET p_idBloqueo = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_listar_bloqueos_por_espacio(
    IN p_idEspacio INT
)
BEGIN
    SELECT * FROM BLOQUEO_MANTENIMIENTO WHERE idEspacio = p_idEspacio AND estado = 'ACTIVO';
END$$

DELIMITER ;

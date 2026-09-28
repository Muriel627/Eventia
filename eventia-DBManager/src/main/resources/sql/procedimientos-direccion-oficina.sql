-- =====================================================================
-- EVENTIA - Procedimientos almacenados (PERSONA 1)
-- Entidades: DIRECCION, OFICINA (y su tabla puente DIRECCION_OFICINA)
-- Requisito funcional asociado: RF-02 Gestion Integral de Direcciones y Oficinas
--
-- Ejecutar DESPUES de sqlEventiaCorregido.sql (usa las mismas tablas y columnas).
-- El script se puede volver a correr sin errores (DROP ... IF EXISTS).
-- La eliminacion es LOGICA: se cambia tipoEstado a 'INACTIVO' (RF-02: "desactivar").
-- =====================================================================
USE eventia;

DROP PROCEDURE IF EXISTS sp_insertar_direccion;
DROP PROCEDURE IF EXISTS sp_modificar_direccion;
DROP PROCEDURE IF EXISTS sp_eliminar_direccion;
DROP PROCEDURE IF EXISTS sp_listar_direcciones;
DROP PROCEDURE IF EXISTS sp_obtener_direccion_por_id;
DROP PROCEDURE IF EXISTS sp_insertar_oficina;
DROP PROCEDURE IF EXISTS sp_modificar_oficina;
DROP PROCEDURE IF EXISTS sp_eliminar_oficina;
DROP PROCEDURE IF EXISTS sp_listar_oficinas;
DROP PROCEDURE IF EXISTS sp_obtener_oficina_por_id;
DROP PROCEDURE IF EXISTS sp_asignar_oficina_a_direccion;
DROP PROCEDURE IF EXISTS sp_retirar_oficina_de_direccion;
DROP PROCEDURE IF EXISTS sp_listar_oficinas_por_direccion;

DELIMITER $$

-- ---------------------------------------------------------------------
-- DIRECCION
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_direccion(
    OUT p_idDireccion INT,
    IN  p_nombre      VARCHAR(100)
)
BEGIN
    INSERT INTO DIRECCION (nombre, tipoEstado)
    VALUES (p_nombre, 'ACTIVO');
    SET p_idDireccion = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_direccion(
    IN p_idDireccion INT,
    IN p_nombre      VARCHAR(100),
    IN p_tipoEstado  VARCHAR(10)
)
BEGIN
    UPDATE DIRECCION
       SET nombre     = p_nombre,
           tipoEstado = p_tipoEstado
     WHERE idDireccion = p_idDireccion;
END$$

CREATE PROCEDURE sp_eliminar_direccion(
    IN p_idDireccion INT
)
BEGIN
    UPDATE DIRECCION
       SET tipoEstado = 'INACTIVO'
     WHERE idDireccion = p_idDireccion;
END$$

-- Lista solo las direcciones activas
CREATE PROCEDURE sp_listar_direcciones()
BEGIN
    SELECT idDireccion, nombre, tipoEstado
      FROM DIRECCION
     WHERE tipoEstado = 'ACTIVO'
     ORDER BY nombre;
END$$

-- Devuelve la direccion aunque este INACTIVA (para poder reactivarla)
CREATE PROCEDURE sp_obtener_direccion_por_id(
    IN p_idDireccion INT
)
BEGIN
    SELECT idDireccion, nombre, tipoEstado
      FROM DIRECCION
     WHERE idDireccion = p_idDireccion;
END$$

-- ---------------------------------------------------------------------
-- OFICINA
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_oficina(
    OUT p_idOficina         INT,
    IN  p_nombre            VARCHAR(100),
    IN  p_telefonoAnexo     VARCHAR(10),
    IN  p_sitioWebUrl       VARCHAR(200),
    IN  p_correoElectronico VARCHAR(100)
)
BEGIN
    INSERT INTO OFICINA (nombre, telefonoAnexo, sitioWebUrl, correoElectronico, tipoEstado)
    VALUES (p_nombre, p_telefonoAnexo, p_sitioWebUrl, p_correoElectronico, 'ACTIVO');
    SET p_idOficina = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_oficina(
    IN p_idOficina         INT,
    IN p_nombre            VARCHAR(100),
    IN p_telefonoAnexo     VARCHAR(10),
    IN p_sitioWebUrl       VARCHAR(200),
    IN p_correoElectronico VARCHAR(100),
    IN p_tipoEstado        VARCHAR(10)
)
BEGIN
    UPDATE OFICINA
       SET nombre            = p_nombre,
           telefonoAnexo     = p_telefonoAnexo,
           sitioWebUrl       = p_sitioWebUrl,
           correoElectronico = p_correoElectronico,
           tipoEstado        = p_tipoEstado
     WHERE idOficina = p_idOficina;
END$$

CREATE PROCEDURE sp_eliminar_oficina(
    IN p_idOficina INT
)
BEGIN
    UPDATE OFICINA
       SET tipoEstado = 'INACTIVO'
     WHERE idOficina = p_idOficina;
END$$

-- Lista solo las oficinas activas
CREATE PROCEDURE sp_listar_oficinas()
BEGIN
    SELECT idOficina, nombre, telefonoAnexo, sitioWebUrl, correoElectronico, tipoEstado
      FROM OFICINA
     WHERE tipoEstado = 'ACTIVO'
     ORDER BY nombre;
END$$

-- Devuelve la oficina aunque este INACTIVA (para poder reactivarla)
CREATE PROCEDURE sp_obtener_oficina_por_id(
    IN p_idOficina INT
)
BEGIN
    SELECT idOficina, nombre, telefonoAnexo, sitioWebUrl, correoElectronico, tipoEstado
      FROM OFICINA
     WHERE idOficina = p_idOficina;
END$$

-- ---------------------------------------------------------------------
-- DIRECCION_OFICINA (relacion muchos a muchos)
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_asignar_oficina_a_direccion(
    IN p_idDireccion INT,
    IN p_idOficina   INT
)
BEGIN
    -- INSERT IGNORE: si la relacion ya existe no lanza error
    INSERT IGNORE INTO DIRECCION_OFICINA (idDireccion, idOficina)
    VALUES (p_idDireccion, p_idOficina);
END$$

CREATE PROCEDURE sp_retirar_oficina_de_direccion(
    IN p_idDireccion INT,
    IN p_idOficina   INT
)
BEGIN
    DELETE FROM DIRECCION_OFICINA
     WHERE idDireccion = p_idDireccion
       AND idOficina   = p_idOficina;
END$$

CREATE PROCEDURE sp_listar_oficinas_por_direccion(
    IN p_idDireccion INT
)
BEGIN
    SELECT o.idOficina, o.nombre, o.telefonoAnexo, o.sitioWebUrl, o.correoElectronico, o.tipoEstado
      FROM OFICINA o
      JOIN DIRECCION_OFICINA dof ON dof.idOficina = o.idOficina
     WHERE dof.idDireccion = p_idDireccion
       AND o.tipoEstado = 'ACTIVO'
     ORDER BY o.nombre;
END$$

DELIMITER ;

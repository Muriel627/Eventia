
USE eventia;

DELIMITER $$

-- =====================================================================
-- ASISTENTE
-- =====================================================================

DROP PROCEDURE IF EXISTS sp_insertar_asistente $$
CREATE PROCEDURE sp_insertar_asistente(
    IN p_documentoIdentidad VARCHAR(15),
    IN p_codigoPUCP         VARCHAR(8),
    IN p_nombres            VARCHAR(60),
    IN p_apellidoPaterno    VARCHAR(40),
    IN p_apellidoMaterno    VARCHAR(40),
    IN p_correoElectronico  VARCHAR(100),
    IN p_esActivo           VARCHAR(10),
    IN p_categoriaUsuario   VARCHAR(40)
)
BEGIN
    DECLARE v_idCategoria TINYINT UNSIGNED DEFAULT NULL;

    SELECT idCategoriaUsuario INTO v_idCategoria
    FROM CATEGORIA_USUARIO
    WHERE nombre = p_categoriaUsuario;

    IF v_idCategoria IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Categoria de usuario inexistente';
    END IF;

    INSERT INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno,
                           apellidoMaterno, correoElectronico, esActivo, idCategoriaUsuario)
    VALUES (p_documentoIdentidad, p_codigoPUCP, p_nombres, p_apellidoPaterno,
            p_apellidoMaterno, p_correoElectronico, p_esActivo, v_idCategoria);

    SELECT LAST_INSERT_ID() AS idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_modificar_asistente $$
CREATE PROCEDURE sp_modificar_asistente(
    IN p_idAsistente        INT UNSIGNED,
    IN p_documentoIdentidad VARCHAR(15),
    IN p_codigoPUCP         VARCHAR(8),
    IN p_nombres            VARCHAR(60),
    IN p_apellidoPaterno    VARCHAR(40),
    IN p_apellidoMaterno    VARCHAR(40),
    IN p_correoElectronico  VARCHAR(100),
    IN p_esActivo           VARCHAR(10),
    IN p_categoriaUsuario   VARCHAR(40)
)
BEGIN
    DECLARE v_idCategoria TINYINT UNSIGNED DEFAULT NULL;

    SELECT idCategoriaUsuario INTO v_idCategoria
    FROM CATEGORIA_USUARIO
    WHERE nombre = p_categoriaUsuario;

    IF v_idCategoria IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Categoria de usuario inexistente';
    END IF;

    UPDATE ASISTENTE
       SET documentoIdentidad = p_documentoIdentidad,
           codigoPUCP         = p_codigoPUCP,
           nombres            = p_nombres,
           apellidoPaterno    = p_apellidoPaterno,
           apellidoMaterno    = p_apellidoMaterno,
           correoElectronico  = p_correoElectronico,
           esActivo           = p_esActivo,
           idCategoriaUsuario = v_idCategoria
     WHERE idAsistente = p_idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_eliminar_asistente $$
CREATE PROCEDURE sp_eliminar_asistente(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    DELETE FROM ASISTENTE WHERE idAsistente = p_idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_listar_asistentes $$
CREATE PROCEDURE sp_listar_asistentes()
BEGIN
    SELECT a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
           a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
           c.nombre AS categoriaUsuario
    FROM ASISTENTE a
    JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
    ORDER BY a.idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_obtener_asistente_por_id $$
CREATE PROCEDURE sp_obtener_asistente_por_id(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    SELECT a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
           a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
           c.nombre AS categoriaUsuario
    FROM ASISTENTE a
    JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
    WHERE a.idAsistente = p_idAsistente;
END $$


-- =====================================================================
-- ORGANIZADOR (subtipo de Asistente: idAsistente es PK y FK a la vez)
-- =====================================================================

DROP PROCEDURE IF EXISTS sp_insertar_organizador $$
CREATE PROCEDURE sp_insertar_organizador(
    IN p_idAsistente      INT UNSIGNED,
    IN p_cargo            VARCHAR(60),
    IN p_telefonoContacto VARCHAR(15),
    IN p_descripcion      VARCHAR(255)
)
BEGIN
    INSERT INTO ORGANIZADOR (idAsistente, cargo, telefonoContacto, descripcion, tieneOportunidad)
    VALUES (p_idAsistente, p_cargo, p_telefonoContacto, p_descripcion, TRUE);
END $$


DROP PROCEDURE IF EXISTS sp_modificar_organizador $$
CREATE PROCEDURE sp_modificar_organizador(
    IN p_idAsistente       INT UNSIGNED,
    IN p_cargo             VARCHAR(60),
    IN p_telefonoContacto  VARCHAR(15),
    IN p_descripcion       VARCHAR(255),
    IN p_tieneOportunidad  BOOLEAN
)
BEGIN
    UPDATE ORGANIZADOR
       SET cargo            = p_cargo,
           telefonoContacto = p_telefonoContacto,
           descripcion      = p_descripcion,
           tieneOportunidad = p_tieneOportunidad
     WHERE idAsistente = p_idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_obtener_organizador_por_id $$
CREATE PROCEDURE sp_obtener_organizador_por_id(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    SELECT o.idAsistente, o.cargo, o.telefonoContacto, o.descripcion, o.tieneOportunidad,
           a.documentoIdentidad, a.codigoPUCP, a.nombres, a.apellidoPaterno, a.apellidoMaterno,
           a.correoElectronico, a.esActivo, c.nombre AS categoriaUsuario
    FROM ORGANIZADOR o
    JOIN ASISTENTE a         ON a.idAsistente        = o.idAsistente
    JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
    WHERE o.idAsistente = p_idAsistente;
END $$


-- Solo quita el rol; el Asistente base se conserva.
DROP PROCEDURE IF EXISTS sp_eliminar_organizador $$
CREATE PROCEDURE sp_eliminar_organizador(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    DELETE FROM ORGANIZADOR WHERE idAsistente = p_idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_listar_organizadores $$
CREATE PROCEDURE sp_listar_organizadores()
BEGIN
    SELECT o.idAsistente, o.cargo, o.telefonoContacto, o.descripcion, o.tieneOportunidad,
           a.documentoIdentidad, a.codigoPUCP, a.nombres, a.apellidoPaterno, a.apellidoMaterno,
           a.correoElectronico, a.esActivo, c.nombre AS categoriaUsuario
    FROM ORGANIZADOR o
    JOIN ASISTENTE a         ON a.idAsistente        = o.idAsistente
    JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
    ORDER BY o.idAsistente;
END $$


-- =====================================================================
-- ADMINISTRADOR (mismo patron de subtipo)
-- =====================================================================

DROP PROCEDURE IF EXISTS sp_insertar_administrador $$
CREATE PROCEDURE sp_insertar_administrador(
    IN p_idAsistente INT UNSIGNED,
    IN p_cargo       VARCHAR(60),
    IN p_idOficina   INT UNSIGNED
)
BEGIN
    INSERT INTO ADMINISTRADOR (idAsistente, cargo, idOficina)
    VALUES (p_idAsistente, p_cargo, p_idOficina);
END $$


DROP PROCEDURE IF EXISTS sp_obtener_administrador_por_id $$
CREATE PROCEDURE sp_obtener_administrador_por_id(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    SELECT ad.idAsistente, ad.cargo, ad.idOficina,
           a.documentoIdentidad, a.codigoPUCP, a.nombres, a.apellidoPaterno, a.apellidoMaterno,
           a.correoElectronico, a.esActivo, c.nombre AS categoriaUsuario
    FROM ADMINISTRADOR ad
    JOIN ASISTENTE a         ON a.idAsistente        = ad.idAsistente
    JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
    WHERE ad.idAsistente = p_idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_modificar_administrador $$
CREATE PROCEDURE sp_modificar_administrador(
    IN p_idAsistente INT UNSIGNED,
    IN p_cargo       VARCHAR(60),
    IN p_idOficina   INT UNSIGNED
)
BEGIN
    UPDATE ADMINISTRADOR
       SET cargo     = p_cargo,
           idOficina = p_idOficina
     WHERE idAsistente = p_idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_eliminar_administrador $$
CREATE PROCEDURE sp_eliminar_administrador(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    DELETE FROM ADMINISTRADOR WHERE idAsistente = p_idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_listar_administradores $$
CREATE PROCEDURE sp_listar_administradores()
BEGIN
    SELECT ad.idAsistente, ad.cargo, ad.idOficina,
           a.documentoIdentidad, a.codigoPUCP, a.nombres, a.apellidoPaterno, a.apellidoMaterno,
           a.correoElectronico, a.esActivo, c.nombre AS categoriaUsuario
    FROM ADMINISTRADOR ad
    JOIN ASISTENTE a         ON a.idAsistente        = ad.idAsistente
    JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
    ORDER BY ad.idAsistente;
END $$


-- =====================================================================
-- AUTORIDAD 
-- =====================================================================

DROP PROCEDURE IF EXISTS sp_insertar_autoridad $$
CREATE PROCEDURE sp_insertar_autoridad(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    INSERT INTO AUTORIDAD (idAsistente)
    VALUES (p_idAsistente);
END $$


DROP PROCEDURE IF EXISTS sp_obtener_autoridad_por_id $$
CREATE PROCEDURE sp_obtener_autoridad_por_id(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    SELECT au.idAsistente,
           a.documentoIdentidad, a.codigoPUCP, a.nombres, a.apellidoPaterno, a.apellidoMaterno,
           a.correoElectronico, a.esActivo, c.nombre AS categoriaUsuario
    FROM AUTORIDAD au
    JOIN ASISTENTE a         ON a.idAsistente        = au.idAsistente
    JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
    WHERE au.idAsistente = p_idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_eliminar_autoridad $$
CREATE PROCEDURE sp_eliminar_autoridad(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    DELETE FROM AUTORIDAD WHERE idAsistente = p_idAsistente;
END $$


DROP PROCEDURE IF EXISTS sp_listar_autoridades $$
CREATE PROCEDURE sp_listar_autoridades()
BEGIN
    SELECT au.idAsistente,
           a.documentoIdentidad, a.codigoPUCP, a.nombres, a.apellidoPaterno, a.apellidoMaterno,
           a.correoElectronico, a.esActivo, c.nombre AS categoriaUsuario
    FROM AUTORIDAD au
    JOIN ASISTENTE a         ON a.idAsistente        = au.idAsistente
    JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
    ORDER BY au.idAsistente;
END $$

DELIMITER ;
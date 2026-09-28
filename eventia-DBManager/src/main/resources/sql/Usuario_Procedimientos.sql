-- =====================================================================
-- EVENTIA - Procedimientos almacenados de USUARIO (cuenta de acceso)
-- Requisitos: RF-01 (autenticacion), RNF-04 (hash), RNF-07 (sesion 15 min)
--
-- Ejecutar DESPUES de 01_Eventia_Tablas.sql. Se puede volver a correr.
-- El correo de login es ASISTENTE.correoElectronico (Usuario.correoPUCP en Java).
-- Todos los SELECT devuelven las mismas columnas para mapear igual en el DAO.
-- =====================================================================
USE eventia;

DROP PROCEDURE IF EXISTS sp_insertar_usuario;
DROP PROCEDURE IF EXISTS sp_modificar_usuario;
DROP PROCEDURE IF EXISTS sp_eliminar_usuario;
DROP PROCEDURE IF EXISTS sp_listar_usuarios;
DROP PROCEDURE IF EXISTS sp_obtener_usuario_por_id;
DROP PROCEDURE IF EXISTS sp_obtener_usuario_por_correo;
DROP PROCEDURE IF EXISTS sp_obtener_usuario_por_token;
DROP PROCEDURE IF EXISTS sp_actualizar_sesion_usuario;
DROP PROCEDURE IF EXISTS sp_cerrar_sesion_usuario;

DELIMITER $$

CREATE PROCEDURE sp_insertar_usuario(
    OUT p_idUsuario   INT,
    IN  p_idAsistente INT,
    IN  p_contrasena  VARCHAR(255)
)
BEGIN
    INSERT INTO USUARIO (idAsistente, contrasena)
    VALUES (p_idAsistente, p_contrasena);
    SET p_idUsuario = LAST_INSERT_ID();
END$$

-- Cambia la contrasena (ya hasheada). Al cambiarla se cierra la sesion abierta.
CREATE PROCEDURE sp_modificar_usuario(
    IN p_idUsuario  INT,
    IN p_contrasena VARCHAR(255)
)
BEGIN
    UPDATE USUARIO
       SET contrasena            = p_contrasena,
           tokenSesion           = NULL,
           fechaExpiracionSesion = NULL
     WHERE idUsuario = p_idUsuario;
END$$

-- Borra solo la cuenta de acceso; el ASISTENTE se mantiene.
CREATE PROCEDURE sp_eliminar_usuario(
    IN p_idUsuario INT
)
BEGIN
    DELETE FROM USUARIO WHERE idUsuario = p_idUsuario;
END$$

CREATE PROCEDURE sp_listar_usuarios()
BEGIN
    SELECT u.idUsuario, u.contrasena, u.tokenSesion, u.fechaExpiracionSesion,
           a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
           a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
           c.nombre AS categoriaUsuario
      FROM USUARIO u
      JOIN ASISTENTE a         ON a.idAsistente = u.idAsistente
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     ORDER BY a.apellidoPaterno, a.nombres;
END$$

CREATE PROCEDURE sp_obtener_usuario_por_id(
    IN p_idUsuario INT
)
BEGIN
    SELECT u.idUsuario, u.contrasena, u.tokenSesion, u.fechaExpiracionSesion,
           a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
           a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
           c.nombre AS categoriaUsuario
      FROM USUARIO u
      JOIN ASISTENTE a         ON a.idAsistente = u.idAsistente
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE u.idUsuario = p_idUsuario;
END$$

-- Usado en el inicio de sesion
CREATE PROCEDURE sp_obtener_usuario_por_correo(
    IN p_correo VARCHAR(100)
)
BEGIN
    SELECT u.idUsuario, u.contrasena, u.tokenSesion, u.fechaExpiracionSesion,
           a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
           a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
           c.nombre AS categoriaUsuario
      FROM USUARIO u
      JOIN ASISTENTE a         ON a.idAsistente = u.idAsistente
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE a.correoElectronico = p_correo;
END$$

-- Usado para validar que una sesion siga activa
CREATE PROCEDURE sp_obtener_usuario_por_token(
    IN p_token CHAR(36)
)
BEGIN
    SELECT u.idUsuario, u.contrasena, u.tokenSesion, u.fechaExpiracionSesion,
           a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
           a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
           c.nombre AS categoriaUsuario
      FROM USUARIO u
      JOIN ASISTENTE a         ON a.idAsistente = u.idAsistente
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE u.tokenSesion = p_token;
END$$

-- Guarda el token al iniciar sesion o renueva la expiracion (RNF-07)
CREATE PROCEDURE sp_actualizar_sesion_usuario(
    IN p_idUsuario             INT,
    IN p_tokenSesion           CHAR(36),
    IN p_fechaExpiracionSesion DATETIME
)
BEGIN
    UPDATE USUARIO
       SET tokenSesion           = p_tokenSesion,
           fechaExpiracionSesion = p_fechaExpiracionSesion
     WHERE idUsuario = p_idUsuario;
END$$

CREATE PROCEDURE sp_cerrar_sesion_usuario(
    IN p_idUsuario INT
)
BEGIN
    UPDATE USUARIO
       SET tokenSesion           = NULL,
           fechaExpiracionSesion = NULL
     WHERE idUsuario = p_idUsuario;
END$$

DELIMITER ;

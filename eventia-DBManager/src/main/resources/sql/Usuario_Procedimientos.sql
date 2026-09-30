-- =====================================================================
-- EVENTIA - USUARIO con login institucional PUCP (RF-01, RNF-04, RNF-07)
--
-- La contrasena YA NO se guarda: el usuario escribe su clave, la valida la
-- PUCP y nos devuelve un TOKEN. En la BD solo se guarda el HASH (SHA-256) de
-- ese token y cuando vence. Si alguien roba la BD no obtiene ni claves ni
-- sesiones utilizables.
--
-- Ejecutar DESPUES del script de tablas. Se puede volver a correr.
-- OJO: recrea la tabla USUARIO (se pierden las cuentas de prueba anteriores).
-- =====================================================================
USE eventia;

-- ---------------------------------------------------------------------
-- Tabla USUARIO (reemplaza a la version con "contrasena")
-- ---------------------------------------------------------------------
SET FOREIGN_KEY_CHECKS = 0;   -- REGISTRO_AUDITORIA apunta a USUARIO
DROP TABLE IF EXISTS USUARIO;
CREATE TABLE USUARIO (
                         idUsuario             INT UNSIGNED NOT NULL AUTO_INCREMENT,
                         idAsistente           INT UNSIGNED NOT NULL,
                         tokenSesionHash       CHAR(64)     NULL,   -- SHA-256 en hexadecimal del token de la PUCP
                         fechaExpiracionSesion DATETIME     NULL,
                         fechaUltimoAcceso     DATETIME     NULL,
                         PRIMARY KEY (idUsuario),
                         UNIQUE KEY uq_usuario_asistente (idAsistente),
                         UNIQUE KEY uq_usuario_token     (tokenSesionHash),
                         CONSTRAINT fk_usuario_asistente FOREIGN KEY (idAsistente)
                             REFERENCES ASISTENTE (idAsistente) ON DELETE CASCADE
) ENGINE=InnoDB;
SET FOREIGN_KEY_CHECKS = 1;

DROP PROCEDURE IF EXISTS sp_insertar_usuario;
DROP PROCEDURE IF EXISTS sp_modificar_usuario;
DROP PROCEDURE IF EXISTS sp_eliminar_usuario;
DROP PROCEDURE IF EXISTS sp_listar_usuarios;
DROP PROCEDURE IF EXISTS sp_obtener_usuario_por_id;
DROP PROCEDURE IF EXISTS sp_obtener_usuario_por_correo;
DROP PROCEDURE IF EXISTS sp_obtener_usuario_por_token;
DROP PROCEDURE IF EXISTS sp_registrar_usuario_por_correo;
DROP PROCEDURE IF EXISTS sp_actualizar_sesion_usuario;
DROP PROCEDURE IF EXISTS sp_cerrar_sesion_usuario;

DELIMITER $$

-- Crea la cuenta de un asistente ya registrado (uso administrativo)
CREATE PROCEDURE sp_insertar_usuario(
    OUT p_idUsuario   INT,
    IN  p_idAsistente INT
)
BEGIN
INSERT INTO USUARIO (idAsistente) VALUES (p_idAsistente);
SET p_idUsuario = LAST_INSERT_ID();
END$$

-- Primer login: busca al asistente por su correo PUCP y le crea la cuenta si no tiene.
-- Devuelve el idUsuario, o 0 si el correo no pertenece a ningun asistente.
CREATE PROCEDURE sp_registrar_usuario_por_correo(
    OUT p_idUsuario INT,
    IN  p_correo    VARCHAR(100)
)
BEGIN
    DECLARE v_idAsistente INT DEFAULT NULL;
SELECT idAsistente INTO v_idAsistente
FROM ASISTENTE WHERE correoElectronico = p_correo LIMIT 1;

IF v_idAsistente IS NULL THEN
        SET p_idUsuario = 0;
ELSE
        INSERT IGNORE INTO USUARIO (idAsistente) VALUES (v_idAsistente);
SELECT idUsuario INTO p_idUsuario FROM USUARIO WHERE idAsistente = v_idAsistente;
END IF;
END$$

-- Guarda la sesion al iniciar sesion o la renueva (RNF-07: 15 min de inactividad)
CREATE PROCEDURE sp_actualizar_sesion_usuario(
    IN p_idUsuario             INT,
    IN p_tokenSesionHash       CHAR(64),
    IN p_fechaExpiracionSesion DATETIME
)
BEGIN
UPDATE USUARIO
SET tokenSesionHash       = p_tokenSesionHash,
    fechaExpiracionSesion = p_fechaExpiracionSesion,
    fechaUltimoAcceso     = NOW()
WHERE idUsuario = p_idUsuario;
END$$

CREATE PROCEDURE sp_cerrar_sesion_usuario(
    IN p_idUsuario INT
)
BEGIN
UPDATE USUARIO
SET tokenSesionHash       = NULL,
    fechaExpiracionSesion = NULL
WHERE idUsuario = p_idUsuario;
END$$

-- Borra solo la cuenta de acceso; el ASISTENTE se mantiene
CREATE PROCEDURE sp_eliminar_usuario(
    IN p_idUsuario INT
)
BEGIN
DELETE FROM USUARIO WHERE idUsuario = p_idUsuario;
END$$

-- Todos los SELECT devuelven las mismas columnas para mapear igual en el DAO
CREATE PROCEDURE sp_listar_usuarios()
BEGIN
SELECT u.idUsuario, u.tokenSesionHash, u.fechaExpiracionSesion, u.fechaUltimoAcceso,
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
SELECT u.idUsuario, u.tokenSesionHash, u.fechaExpiracionSesion, u.fechaUltimoAcceso,
       a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
       a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
       c.nombre AS categoriaUsuario
FROM USUARIO u
         JOIN ASISTENTE a         ON a.idAsistente = u.idAsistente
         JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
WHERE u.idUsuario = p_idUsuario;
END$$

CREATE PROCEDURE sp_obtener_usuario_por_correo(
    IN p_correo VARCHAR(100)
)
BEGIN
SELECT u.idUsuario, u.tokenSesionHash, u.fechaExpiracionSesion, u.fechaUltimoAcceso,
       a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
       a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
       c.nombre AS categoriaUsuario
FROM USUARIO u
         JOIN ASISTENTE a         ON a.idAsistente = u.idAsistente
         JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
WHERE a.correoElectronico = p_correo;
END$$

-- Se busca por el HASH del token (el token original nunca se guarda)
CREATE PROCEDURE sp_obtener_usuario_por_token(
    IN p_tokenSesionHash CHAR(64)
)
BEGIN
SELECT u.idUsuario, u.tokenSesionHash, u.fechaExpiracionSesion, u.fechaUltimoAcceso,
       a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
       a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
       c.nombre AS categoriaUsuario
FROM USUARIO u
         JOIN ASISTENTE a         ON a.idAsistente = u.idAsistente
         JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
WHERE u.tokenSesionHash = p_tokenSesionHash;
END$$

DELIMITER ;

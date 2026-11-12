-- =====================================================================
-- EVENTIA - procedimientos-organizacion.sql        (Integrante 1: RF-02)
-- Direcciones y oficinas. Ejecutar DESPUES de procedimientos-usuario.sql.
-- =====================================================================
USE eventia;
-- Las tildes (Círculo, Ramírez...) se guardan bien aunque el cliente use otra codificación.
SET NAMES utf8mb4;

-- Oficina + direccion padre + administrador + espacios activos a su cargo.
CREATE OR REPLACE VIEW vw_oficina_detalle AS
SELECT o.idOficina,
       o.nombre,
       o.telefonoAnexo,
       o.sitioWebUrl,
       o.correoElectronico,
       o.tipoEstado,
       d.idDireccion,
       d.nombre                                    AS direccion,
       ad.idAsistente                              AS idAdministrador,
       CONCAT(a.nombres, ' ', a.apellidoPaterno)   AS administrador,
       (SELECT COUNT(*)
          FROM ESPACIO e
         WHERE e.idOficina = o.idOficina
           AND e.estado <> 'DE_BAJA')              AS cantidadEspacios
  FROM OFICINA o
  LEFT JOIN DIRECCION_OFICINA dof ON dof.idOficina = o.idOficina
  LEFT JOIN DIRECCION d           ON d.idDireccion = dof.idDireccion
  LEFT JOIN ADMINISTRADOR ad      ON ad.idOficina  = o.idOficina
  LEFT JOIN ASISTENTE a           ON a.idAsistente = ad.idAsistente;

DROP PROCEDURE IF EXISTS sp_listar_oficinas_detalle;
DROP PROCEDURE IF EXISTS sp_obtener_oficina_detalle;
DROP PROCEDURE IF EXISTS sp_registrar_oficina_completa;

DELIMITER $$

CREATE PROCEDURE sp_listar_oficinas_detalle()
BEGIN
    SELECT * FROM vw_oficina_detalle ORDER BY nombre;
END$$

CREATE PROCEDURE sp_obtener_oficina_detalle(
    IN p_idOficina INT UNSIGNED
)
BEGIN
    SELECT * FROM vw_oficina_detalle WHERE idOficina = p_idOficina LIMIT 1;
END$$

-- Registra la oficina, su direccion padre y (opcional) su administrador en
-- UNA sola transaccion: si algo falla, no queda una oficina a medias.
-- Al editar NO se usa este procedimiento sino sp_modificar_oficina, que no
-- toca la direccion padre ni el administrador: por eso quedan fijos.
CREATE PROCEDURE sp_registrar_oficina_completa(
    OUT p_idOficina       INT,
    IN  p_nombre          VARCHAR(100),
    IN  p_telefonoAnexo   VARCHAR(10),
    IN  p_sitioWebUrl     VARCHAR(200),
    IN  p_correo          VARCHAR(100),
    IN  p_idDireccion     INT UNSIGNED,
    IN  p_idAdministrador INT UNSIGNED,
    IN  p_cargo           VARCHAR(60)
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF NOT EXISTS (SELECT 1 FROM DIRECCION WHERE idDireccion = p_idDireccion AND tipoEstado = 'ACTIVO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La direccion padre no existe o esta inactiva.';
    END IF;

    -- Una oficina tiene UN solo administrador (nueva oficina: ninguno todavia); una persona puede
    -- administrar varias oficinas. Debe ser una persona activa que no sea estudiante.
    IF p_idAdministrador IS NOT NULL
       AND NOT EXISTS (SELECT 1 FROM ASISTENTE a JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
                        WHERE a.idAsistente = p_idAdministrador AND a.esActivo = 'ACTIVO'
                          AND a.tipoCuenta = 'PERSONA' AND c.nombre <> 'ESTUDIANTE') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El administrador debe ser una persona activa que no sea estudiante.';
    END IF;

    START TRANSACTION;

    INSERT INTO OFICINA (nombre, telefonoAnexo, sitioWebUrl, correoElectronico)
    VALUES (p_nombre, p_telefonoAnexo, p_sitioWebUrl, p_correo);
    SET p_idOficina = LAST_INSERT_ID();

    INSERT INTO DIRECCION_OFICINA (idDireccion, idOficina)
    VALUES (p_idDireccion, p_idOficina);

    IF p_idAdministrador IS NOT NULL THEN
        INSERT INTO ADMINISTRADOR (idAsistente, cargo, idOficina)
        VALUES (p_idAdministrador, COALESCE(NULLIF(p_cargo, ''), 'Administrador de oficina'), p_idOficina);
    END IF;

    COMMIT;
END$$

DELIMITER ;

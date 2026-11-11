USE eventia;

DELIMITER $$

-- 1. Listar oficinas con detalle (Dirección + Administrador + Cantidad de Espacios)
DROP PROCEDURE IF EXISTS sp_listar_oficinas_detalle$$
CREATE PROCEDURE sp_listar_oficinas_detalle()
BEGIN
SELECT
    o.idOficina,
    o.nombre,
    o.telefonoAnexo,
    o.sitioWebUrl,
    o.correoElectronico,
    o.tipoEstado,
    d.idDireccion,
    d.nombre AS direccion,
    ad.idAsistente AS idAdministrador,
    TRIM(CONCAT(a.nombres, ' ', a.apellidoPaterno, ' ', IFNULL(a.apellidoMaterno, ''))) AS administrador,
    COUNT(DISTINCT CASE WHEN e.estado <> 'DE_BAJA' THEN e.idEspacio END) AS cantidadEspacios
FROM OFICINA o
         LEFT JOIN DIRECCION_OFICINA dof ON dof.idOficina = o.idOficina
         LEFT JOIN DIRECCION d ON d.idDireccion = dof.idDireccion AND d.tipoEstado = 'ACTIVO'
         LEFT JOIN ADMINISTRADOR ad ON ad.idOficina = o.idOficina
         LEFT JOIN ASISTENTE a ON a.idAsistente = ad.idAsistente AND a.esActivo = 'ACTIVO'
         LEFT JOIN ESPACIO e ON e.idOficina = o.idOficina
WHERE o.tipoEstado = 'ACTIVO'
GROUP BY
    o.idOficina, o.nombre, o.telefonoAnexo, o.sitioWebUrl, o.correoElectronico, o.tipoEstado,
    d.idDireccion, d.nombre, ad.idAsistente, a.nombres, a.apellidoPaterno, a.apellidoMaterno
ORDER BY o.nombre;
END$$

-- 2. Obtener una oficina por su ID con detalle
DROP PROCEDURE IF EXISTS sp_obtener_oficina_detalle$$
CREATE PROCEDURE sp_obtener_oficina_detalle(
    IN p_idOficina INT
)
BEGIN
SELECT
    o.idOficina,
    o.nombre,
    o.telefonoAnexo,
    o.sitioWebUrl,
    o.correoElectronico,
    o.tipoEstado,
    d.idDireccion,
    d.nombre AS direccion,
    ad.idAsistente AS idAdministrador,
    TRIM(CONCAT(a.nombres, ' ', a.apellidoPaterno, ' ', IFNULL(a.apellidoMaterno, ''))) AS administrador,
    COUNT(DISTINCT CASE WHEN e.estado <> 'DE_BAJA' THEN e.idEspacio END) AS cantidadEspacios
FROM OFICINA o
         LEFT JOIN DIRECCION_OFICINA dof ON dof.idOficina = o.idOficina
         LEFT JOIN DIRECCION d ON d.idDireccion = dof.idDireccion
         LEFT JOIN ADMINISTRADOR ad ON ad.idOficina = o.idOficina
         LEFT JOIN ASISTENTE a ON a.idAsistente = ad.idAsistente
         LEFT JOIN ESPACIO e ON e.idOficina = o.idOficina
WHERE o.idOficina = p_idOficina
GROUP BY
    o.idOficina, o.nombre, o.telefonoAnexo, o.sitioWebUrl, o.correoElectronico, o.tipoEstado,
    d.idDireccion, d.nombre, ad.idAsistente, a.nombres, a.apellidoPaterno, a.apellidoMaterno;
END$$

-- 3. Registrar oficina completa (Oficina + Dirección + Administrador)
DROP PROCEDURE IF EXISTS sp_registrar_oficina_completa$$
CREATE PROCEDURE sp_registrar_oficina_completa(
    OUT p_idOficina          INT,
    IN  p_nombre             VARCHAR(100),
    IN  p_telefonoAnexo      VARCHAR(10),
    IN  p_sitioWebUrl        VARCHAR(200),
    IN  p_correoElectronico  VARCHAR(100),
    IN  p_idDireccion        INT,
    IN  p_idAdministrador    INT,
    IN  p_cargoAdministrador VARCHAR(60)
)
BEGIN
    -- Insertar oficina
INSERT INTO OFICINA (nombre, telefonoAnexo, sitioWebUrl, correoElectronico, tipoEstado)
VALUES (p_nombre, p_telefonoAnexo, p_sitioWebUrl, p_correoElectronico, 'ACTIVO');
SET p_idOficina = LAST_INSERT_ID();

    -- Vincular con la direccion seleccionada
    IF p_idDireccion IS NOT NULL AND p_idDireccion > 0 THEN
        INSERT IGNORE INTO DIRECCION_OFICINA (idDireccion, idOficina)
        VALUES (p_idDireccion, p_idOficina);
END IF;

    -- Asignar administrador si se envio uno
    IF p_idAdministrador IS NOT NULL AND p_idAdministrador > 0 THEN
        INSERT INTO ADMINISTRADOR (idAsistente, cargo, idOficina)
        VALUES (p_idAdministrador, IFNULL(p_cargoAdministrador, 'Administrador de Oficina'), p_idOficina)
        ON DUPLICATE KEY UPDATE
                                    idOficina = p_idOficina,
                                    cargo = IFNULL(p_cargoAdministrador, cargo);
END IF;
END$$

DELIMITER ;
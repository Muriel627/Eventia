-- =====================================================================
-- EVENTIA - procedimientos-usuario.sql            (Integrante 1: RF-01, RF-02)
-- Ejecutar DESPUES de eventiaFinal.sql. Contiene:
--   1. Cambios de tablas (ejecutar una sola vez)
--   2. Vista vw_cuenta (persona + categoria + roles)
--   3. Procedimientos de inicio de sesion y gestion de usuarios
--   4. Cuentas de prueba alineadas con el frontend
-- =====================================================================
USE eventia;
-- Las tildes (Círculo, Ramírez...) se guardan bien aunque el cliente use otra codificación.
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. Cambios de tablas
--    tipoCuenta: las organizaciones estudiantiles ingresan con su correo.
--    femenino:   solo para el saludo ("Bienvenida").
--    unidad:     nombre con el que el organizador figura en sus eventos
--                (ej. "Facultad de Derecho", "Círculo de IA PUCP").
-- ---------------------------------------------------------------------
ALTER TABLE ASISTENTE
    ADD COLUMN tipoCuenta ENUM('PERSONA','ORGANIZACION_ESTUDIANTIL') NOT NULL DEFAULT 'PERSONA',
    ADD COLUMN femenino   BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE ORGANIZADOR
    ADD COLUMN unidad VARCHAR(100) NULL;

-- ---------------------------------------------------------------------
-- 2. Vista de cuenta: todo lo que el login y la pantalla de usuarios
--    necesitan, en una sola consulta.
-- ---------------------------------------------------------------------
CREATE OR REPLACE VIEW vw_cuenta AS
SELECT a.idAsistente,
       a.codigoPUCP,
       a.correoElectronico,
       a.nombres,
       a.apellidoPaterno,
       a.apellidoMaterno,
       a.documentoIdentidad,
       a.tipoCuenta,
       a.femenino,
       a.esActivo,
       c.nombre         AS categoria,
       c.nivelPrioridad,
       ad.idOficina,
       o.nombre         AS oficina,
       COALESCE(ad.cargo, org.cargo, c.nombre)            AS cargo,
       COALESCE(NULLIF(org.unidad, ''), o.nombre, '')     AS organizacion,
       (au.idAsistente  IS NOT NULL)                       AS esAutoridad,
       (org.idAsistente IS NOT NULL)                       AS esOrganizador,
       u.fechaUltimoAcceso
  FROM ASISTENTE a
  JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
  LEFT JOIN ADMINISTRADOR ad ON ad.idAsistente = a.idAsistente
  LEFT JOIN OFICINA o        ON o.idOficina    = ad.idOficina
  LEFT JOIN AUTORIDAD au     ON au.idAsistente = a.idAsistente
  LEFT JOIN ORGANIZADOR org  ON org.idAsistente = a.idAsistente
  LEFT JOIN USUARIO u        ON u.idAsistente  = a.idAsistente;

-- ---------------------------------------------------------------------
-- 3. Procedimientos
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_obtener_cuenta_por_identificador;
DROP PROCEDURE IF EXISTS sp_obtener_cuenta_por_id;
DROP PROCEDURE IF EXISTS sp_listar_cuentas;
DROP PROCEDURE IF EXISTS sp_listar_candidatos_administrador;
DROP PROCEDURE IF EXISTS sp_sincronizar_roles_asistente;
DROP PROCEDURE IF EXISTS sp_registrar_acceso;

DELIMITER $$

-- RF-01: se ingresa con el codigo PUCP o con el correo institucional.
CREATE PROCEDURE sp_obtener_cuenta_por_identificador(
    IN p_identificador VARCHAR(100)
)
BEGIN
    SELECT *
      FROM vw_cuenta
     WHERE codigoPUCP = p_identificador
        OR LOWER(correoElectronico) = LOWER(p_identificador)
     LIMIT 1;
END$$

CREATE PROCEDURE sp_obtener_cuenta_por_id(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    SELECT * FROM vw_cuenta WHERE idAsistente = p_idAsistente;
END$$

CREATE PROCEDURE sp_listar_cuentas()
BEGIN
    SELECT * FROM vw_cuenta ORDER BY apellidoPaterno, nombres;
END$$

-- Personas que pueden quedar a cargo de una oficina nueva: activas, que no
-- sean organizaciones ni estudiantes y que todavia no administren otra.
CREATE PROCEDURE sp_listar_candidatos_administrador()
BEGIN
    SELECT *
      FROM vw_cuenta
     WHERE idOficina IS NULL
       AND esActivo   = 'ACTIVO'
       AND tipoCuenta = 'PERSONA'
       AND categoria <> 'ESTUDIANTE'
     ORDER BY apellidoPaterno, nombres;
END$$

-- Crea las filas de rol que exige la categoria. Solo AGREGA: nunca borra
-- AUTORIDAD u ORGANIZADOR porque eventos y aprobaciones los referencian.
-- El rol que ve el usuario se calcula por categoria (vw_cuenta + Java).
CREATE PROCEDURE sp_sincronizar_roles_asistente(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    DECLARE v_categoria VARCHAR(40);
    DECLARE v_puedeReservar BOOLEAN;

    SELECT c.nombre, c.puedeReservar
      INTO v_categoria, v_puedeReservar
      FROM ASISTENTE a
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE a.idAsistente = p_idAsistente;

    IF v_categoria IN ('ALTAS_AUTORIDADES', 'AUTORIDADES_UNIDAD_ACADEMICA') THEN
        INSERT IGNORE INTO AUTORIDAD (idAsistente) VALUES (p_idAsistente);
    END IF;

    IF v_puedeReservar THEN
        INSERT IGNORE INTO ORGANIZADOR (idAsistente, cargo, telefonoContacto, descripcion, tieneOportunidad)
        VALUES (p_idAsistente, 'Organizador', NULL, NULL, TRUE);
    END IF;
END$$

-- Ultimo acceso: la fila de USUARIO se crea en el primer ingreso (RF-01).
CREATE PROCEDURE sp_registrar_acceso(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    INSERT INTO USUARIO (idAsistente, fechaUltimoAcceso)
    VALUES (p_idAsistente, NOW())
    ON DUPLICATE KEY UPDATE fechaUltimoAcceso = NOW();
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- 4. Cuentas de prueba: las MISMAS del frontend (DatosDemo.Cuentas),
--    para que el equipo pueda ingresar con cualquier rol.
-- ---------------------------------------------------------------------

-- 4.1 Las dos administradoras ya existentes toman el codigo y correo del frontend.
UPDATE ASISTENTE
   SET codigoPUCP = '19980077', nombres = 'Rosa Elena', apellidoPaterno = 'Quispe', apellidoMaterno = 'Valdivia',
       correoElectronico = 'r.quispe@pucp.edu.pe', femenino = TRUE,
       idCategoriaUsuario = (SELECT idCategoriaUsuario FROM CATEGORIA_USUARIO WHERE nombre = 'ALTAS_AUTORIDADES')
 WHERE idAsistente = 1;

UPDATE ASISTENTE
   SET codigoPUCP = '20050123', nombres = 'Jorge Luis', apellidoPaterno = 'Paredes', apellidoMaterno = 'Salas',
       correoElectronico = 'jparedes@pucp.edu.pe',
       idCategoriaUsuario = (SELECT idCategoriaUsuario FROM CATEGORIA_USUARIO WHERE nombre = 'CARGOS_ADMINISTRATIVOS')
 WHERE idAsistente = 2;

-- 4.2 Cuentas que faltaban (ids 9 a 12).
INSERT IGNORE INTO ASISTENTE (idAsistente, documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, femenino)
SELECT 9,  '72210958', '20210958', 'Astrid Carolina', 'Serna', 'Garrampie', 'a.serna@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA', TRUE  FROM CATEGORIA_USUARIO WHERE nombre = 'ESTUDIANTE'
UNION ALL
SELECT 10, '72220401', '20220401', 'Luciana Muriel', 'Pastor', 'Fortún', 'l.pastor@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA', TRUE  FROM CATEGORIA_USUARIO WHERE nombre = 'ESTUDIANTE'
UNION ALL
SELECT 11, 'ORG-0001', 'ORG00001', 'Círculo de IA PUCP', '', NULL, 'circulo.ia@pucp.edu.pe',
       idCategoriaUsuario, 'ORGANIZACION_ESTUDIANTIL', FALSE FROM CATEGORIA_USUARIO WHERE nombre = 'AGRUPACION_ESTUDIANTIL'
UNION ALL
SELECT 12, '42212601', '20212601', 'Antonio Valentino', 'Ramírez', 'Guzmán', 'a.ramirez@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA', FALSE FROM CATEGORIA_USUARIO WHERE nombre = 'AUTORIDADES_UNIDAD_ACADEMICA';

-- 4.3 Roles de las cuentas nuevas.
INSERT IGNORE INTO ORGANIZADOR (idAsistente, cargo, telefonoContacto, descripcion, tieneOportunidad, unidad) VALUES
    (11, 'Organización estudiantil', NULL, 'Agrupación de IA de Ingeniería Informática', TRUE, 'Círculo de IA PUCP'),
    (12, 'Director de estudios de Derecho', NULL, NULL, TRUE, 'Facultad de Derecho');

INSERT IGNORE INTO AUTORIDAD (idAsistente) VALUES (12);

-- 4.4 Las demas personas reciben las filas de rol que pide su categoria.
CALL sp_sincronizar_roles_asistente(1);
CALL sp_sincronizar_roles_asistente(2);
CALL sp_sincronizar_roles_asistente(3);

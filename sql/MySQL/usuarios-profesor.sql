-- =====================================================================
-- EVENTIA - usuarios-profesor.sql
-- Cuentas de prueba del profesor (hoja LoginPUCP). Ejecutar DESPUES de
-- procedimientos-usuario.sql. Es opcional: si no se ejecuta, cada cuenta se
-- crea sola en Eventia la primera vez que inicia sesion con la API real
-- (https://api-login.cr.net.pe/api/login). Aqui se precargan para que el
-- administrador las vea en "Usuarios" antes de su primer ingreso.
--
-- NO se guardan contrasenas: las valida unicamente la API externa.
-- El documento de identidad no viene en la hoja; se usa el codigo PUCP como
-- valor provisional (el administrador puede corregirlo desde Usuarios).
-- Correspondencia categoria API -> categoria Eventia:
--   ASISTENTE     -> ESTUDIANTE
--   ORGANIZADOR   -> CARGOS_ACADEMICOS
--   AUTORIDAD     -> AUTORIDADES_UNIDAD_ACADEMICA
--   ADMINISTRADOR -> CARGOS_ADMINISTRATIVOS (y rolExterno = ADMINISTRADOR)
-- =====================================================================
USE eventia;
SET NAMES utf8mb4;

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20201452', '20201452', 'Diego Alonso', 'Mendoza', 'Castro',
       'a20201452@pucp.edu.pe', idCategoriaUsuario, 'PERSONA', 'ASISTENTE'
  FROM CATEGORIA_USUARIO WHERE nombre = 'ESTUDIANTE'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = '20201452' OR LOWER(correoElectronico) = 'a20201452@pucp.edu.pe');
UPDATE ASISTENTE SET rolExterno = 'ASISTENTE' WHERE codigoPUCP = '20201452';
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20201452');
CALL sp_sincronizar_roles_asistente(@id);

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20213890', '20213890', 'Valeria Sofía', 'Flores', 'Romero',
       'a20213890@pucp.edu.pe', idCategoriaUsuario, 'PERSONA', 'ASISTENTE'
  FROM CATEGORIA_USUARIO WHERE nombre = 'ESTUDIANTE'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = '20213890' OR LOWER(correoElectronico) = 'a20213890@pucp.edu.pe');
UPDATE ASISTENTE SET rolExterno = 'ASISTENTE' WHERE codigoPUCP = '20213890';
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20213890');
CALL sp_sincronizar_roles_asistente(@id);

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20220914', '20220914', 'Juan Pablo', 'Quispe', 'Sanchez',
       'a20220914@pucp.edu.pe', idCategoriaUsuario, 'PERSONA', 'ASISTENTE'
  FROM CATEGORIA_USUARIO WHERE nombre = 'ESTUDIANTE'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = '20220914' OR LOWER(correoElectronico) = 'a20220914@pucp.edu.pe');
UPDATE ASISTENTE SET rolExterno = 'ASISTENTE' WHERE codigoPUCP = '20220914';
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20220914');
CALL sp_sincronizar_roles_asistente(@id);

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20205831', '20205831', 'Carlos Eduardo', 'Vargas', 'Reyes',
       'a20205831@pucp.edu.pe', idCategoriaUsuario, 'PERSONA', 'AUTORIDAD'
  FROM CATEGORIA_USUARIO WHERE nombre = 'AUTORIDADES_UNIDAD_ACADEMICA'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = '20205831' OR LOWER(correoElectronico) = 'a20205831@pucp.edu.pe');
UPDATE ASISTENTE SET rolExterno = 'AUTORIDAD' WHERE codigoPUCP = '20205831';
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20205831');
CALL sp_sincronizar_roles_asistente(@id);

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20214725', '20214725', 'Ana Lucía', 'Castillo', 'Diaz',
       'a20214725@pucp.edu.pe', idCategoriaUsuario, 'PERSONA', 'AUTORIDAD'
  FROM CATEGORIA_USUARIO WHERE nombre = 'AUTORIDADES_UNIDAD_ACADEMICA'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = '20214725' OR LOWER(correoElectronico) = 'a20214725@pucp.edu.pe');
UPDATE ASISTENTE SET rolExterno = 'AUTORIDAD' WHERE codigoPUCP = '20214725';
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20214725');
CALL sp_sincronizar_roles_asistente(@id);

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20228163', '20228163', 'Rodrigo Andrés', 'Morales', 'Paredes',
       'a20228163@pucp.edu.pe', idCategoriaUsuario, 'PERSONA', 'ORGANIZADOR'
  FROM CATEGORIA_USUARIO WHERE nombre = 'CARGOS_ACADEMICOS'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = '20228163' OR LOWER(correoElectronico) = 'a20228163@pucp.edu.pe');
UPDATE ASISTENTE SET rolExterno = 'ORGANIZADOR' WHERE codigoPUCP = '20228163';
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20228163');
CALL sp_sincronizar_roles_asistente(@id);

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20231940', '20231940', 'Camila Esperanza', 'Rojas', 'Silva',
       'a20231940@pucp.edu.pe', idCategoriaUsuario, 'PERSONA', 'ORGANIZADOR'
  FROM CATEGORIA_USUARIO WHERE nombre = 'CARGOS_ACADEMICOS'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = '20231940' OR LOWER(correoElectronico) = 'a20231940@pucp.edu.pe');
UPDATE ASISTENTE SET rolExterno = 'ORGANIZADOR' WHERE codigoPUCP = '20231940';
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20231940');
CALL sp_sincronizar_roles_asistente(@id);

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20209218', '20209218', 'Sebastián Mateo', 'Torres', 'Gutierrez',
       'a20209218@pucp.edu.pe', idCategoriaUsuario, 'PERSONA', 'ADMINISTRADOR'
  FROM CATEGORIA_USUARIO WHERE nombre = 'CARGOS_ADMINISTRATIVOS'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = '20209218' OR LOWER(correoElectronico) = 'a20209218@pucp.edu.pe');
UPDATE ASISTENTE SET rolExterno = 'ADMINISTRADOR' WHERE codigoPUCP = '20209218';
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20209218');
CALL sp_sincronizar_roles_asistente(@id);

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20216504', '20216504', 'Gabriel Alejandro', 'Herrera', 'Espinoza',
       'a20216504@pucp.edu.pe', idCategoriaUsuario, 'PERSONA', 'ADMINISTRADOR'
  FROM CATEGORIA_USUARIO WHERE nombre = 'CARGOS_ADMINISTRATIVOS'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = '20216504' OR LOWER(correoElectronico) = 'a20216504@pucp.edu.pe');
UPDATE ASISTENTE SET rolExterno = 'ADMINISTRADOR' WHERE codigoPUCP = '20216504';
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20216504');
CALL sp_sincronizar_roles_asistente(@id);

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20057238', '20057238', 'César Augusto', 'Ruiz', 'Vergara',
       'a20057238@pucp.edu.pe', idCategoriaUsuario, 'PERSONA', 'ADMINISTRADOR'
  FROM CATEGORIA_USUARIO WHERE nombre = 'CARGOS_ADMINISTRATIVOS'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = '20057238' OR LOWER(correoElectronico) = 'a20057238@pucp.edu.pe');
UPDATE ASISTENTE SET rolExterno = 'ADMINISTRADOR' WHERE codigoPUCP = '20057238';
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20057238');
CALL sp_sincronizar_roles_asistente(@id);

-- Asociación estudiantil AAII: ingresa con su correo institucional de asociación y es SOLO Organizador
-- (tipoCuenta ORGANIZACION_ESTUDIANTIL, categoría AGRUPACION_ESTUDIANTIL; nunca asistente común).
INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT 'ORG-0002', 'ORG00002', 'AAII PUCP', '', NULL,
       'aaii@pucp.edu.pe', idCategoriaUsuario, 'ORGANIZACION_ESTUDIANTIL', 'ORGANIZADOR'
  FROM CATEGORIA_USUARIO WHERE nombre = 'AGRUPACION_ESTUDIANTIL'
   AND NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE codigoPUCP = 'ORG00002' OR LOWER(correoElectronico) = 'aaii@pucp.edu.pe');
SET @id = (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = 'ORG00002');
CALL sp_sincronizar_roles_asistente(@id);
UPDATE ORGANIZADOR SET cargo = 'Organización estudiantil', unidad = 'AAII PUCP'
 WHERE idAsistente = @id;

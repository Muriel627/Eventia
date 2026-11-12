-- =====================================================================
-- EVENTIA - datos-prueba-usuarios.sql   (SOLO datos de prueba; no es estructura)
-- Ejecutar DESPUES de procedimientos-usuario.sql y ANTES de los demas scripts de
-- procedimientos/datos (acta, notificacion...) que usan los ids 9 a 12.
-- No hace UPDATE sobre registros existentes: nunca pisa datos reales. Se puede
-- ejecutar varias veces (INSERT IGNORE). NO ejecutar en produccion.
-- =====================================================================
USE eventia;
SET NAMES utf8mb4;

-- Cuentas de prueba (ids 9 a 12; otros scripts de datos las referencian).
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

-- Roles de las cuentas nuevas (con la unidad con la que figuran en sus eventos).
INSERT IGNORE INTO ORGANIZADOR (idAsistente, cargo, telefonoContacto, descripcion, tieneOportunidad, unidad) VALUES
    (11, 'Organización estudiantil', NULL, 'Agrupación de IA de Ingeniería Informática', TRUE, 'Círculo de IA PUCP'),
    (12, 'Director de estudios de Derecho', NULL, NULL, TRUE, 'Facultad de Derecho');

-- Las filas de rol que pide la categoria de cada cuenta (no toca las ya existentes).
CALL sp_sincronizar_roles_asistente(9);
CALL sp_sincronizar_roles_asistente(10);
CALL sp_sincronizar_roles_asistente(11);
CALL sp_sincronizar_roles_asistente(12);

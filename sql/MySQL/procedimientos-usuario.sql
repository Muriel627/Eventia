-- =====================================================================
-- EVENTIA - procedimientos-usuario.sql            (Integrante 1: RF-01, RF-02)
-- Ejecutar DESPUES de eventiaFinal.sql. Contiene:
--   1. Cambios de tablas (idempotentes)
--   2. Vista vw_cuenta (persona + categoria + roles)
--   3. Procedimientos de inicio de sesion y gestion de usuarios/asistentes
-- Es IDEMPOTENTE: se puede volver a ejecutar sin errores ni perdida de datos.
-- Las cuentas de prueba estan aparte, en datos-prueba-usuarios.sql.
-- =====================================================================
USE eventia;
-- Las tildes (Círculo, Ramírez...) se guardan bien aunque el cliente use otra codificación.
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. Cambios de tablas
--    tipoCuenta: las organizaciones estudiantiles ingresan con su correo.
--    femenino:   solo para el saludo ("Bienvenida").
--    rolExterno: rol que declara la API de autenticacion de la PUCP al iniciar sesion
--                (ASISTENTE, ORGANIZADOR, AUTORIDAD o ADMINISTRADOR). NULL = cuenta
--                creada a mano en Eventia.
--    unidad:     nombre con el que el organizador figura en sus eventos
--                (ej. "Facultad de Derecho", "Círculo de IA PUCP").
-- ---------------------------------------------------------------------
-- Ayudante: agrega una columna solo si todavia no existe.
DROP PROCEDURE IF EXISTS sp_agregar_columna_si_falta;
DELIMITER $$
CREATE PROCEDURE sp_agregar_columna_si_falta(
    IN p_tabla      VARCHAR(64),
    IN p_columna    VARCHAR(64),
    IN p_definicion VARCHAR(255)
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                    WHERE TABLE_SCHEMA = DATABASE()
                      AND TABLE_NAME   = p_tabla
                      AND COLUMN_NAME  = p_columna) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_tabla, '` ADD COLUMN `', p_columna, '` ', p_definicion);
        PREPARE sentencia FROM @ddl;
        EXECUTE sentencia;
        DEALLOCATE PREPARE sentencia;
    END IF;
END$$
DELIMITER ;

CALL sp_agregar_columna_si_falta('ASISTENTE', 'tipoCuenta',
     "ENUM('PERSONA','ORGANIZACION_ESTUDIANTIL') NOT NULL DEFAULT 'PERSONA'");
CALL sp_agregar_columna_si_falta('ASISTENTE', 'femenino', 'BOOLEAN NOT NULL DEFAULT FALSE');
CALL sp_agregar_columna_si_falta('ASISTENTE', 'rolExterno', 'VARCHAR(20) NULL');
CALL sp_agregar_columna_si_falta('ORGANIZADOR', 'unidad', 'VARCHAR(100) NULL');
-- idAutoridad: la Autoridad de la direccion (una sola por direccion; NULL = aun sin asignar).
CALL sp_agregar_columna_si_falta('DIRECCION', 'idAutoridad', 'INT UNSIGNED NULL');

DROP PROCEDURE IF EXISTS sp_agregar_columna_si_falta;

-- Estructura institucional:
--   * Una DIRECCION tiene UNA sola autoridad (DIRECCION.idAutoridad); una Autoridad puede tener varias direcciones.
--   * Una OFICINA tiene UN solo administrador (UNIQUE idOficina); un Administrador puede tener varias oficinas,
--     por eso la clave de ADMINISTRADOR pasa de (idAsistente) a (idAsistente, idOficina).
DROP PROCEDURE IF EXISTS sp_ajustar_clave_administrador;
DELIMITER $$
CREATE PROCEDURE sp_ajustar_clave_administrador()
BEGIN
    IF (SELECT COUNT(*) FROM information_schema.STATISTICS
         WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ADMINISTRADOR' AND INDEX_NAME = 'PRIMARY') = 1 THEN
        ALTER TABLE ADMINISTRADOR DROP PRIMARY KEY, ADD PRIMARY KEY (idAsistente, idOficina);
    END IF;
    IF (SELECT COUNT(*) FROM information_schema.STATISTICS
         WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ADMINISTRADOR' AND INDEX_NAME = 'uq_administrador_oficina') = 0 THEN
        IF EXISTS (SELECT 1 FROM ADMINISTRADOR GROUP BY idOficina HAVING COUNT(*) > 1) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Hay oficinas con mas de un administrador: deje uno por oficina y vuelva a ejecutar el script.';
        END IF;
        ALTER TABLE ADMINISTRADOR ADD UNIQUE KEY uq_administrador_oficina (idOficina);
    END IF;
END$$
DELIMITER ;
CALL sp_ajustar_clave_administrador();
DROP PROCEDURE IF EXISTS sp_ajustar_clave_administrador;

-- ---------------------------------------------------------------------
-- 2. Vista de cuenta: todo lo que el login y la pantalla de usuarios
--    necesitan, en una sola consulta. UNA fila por persona: la oficina sale de
--    una subconsulta que solo considera oficinas ACTIVAS y, si alguien
--    administrara varias, elige siempre la de menor id; asi el LEFT JOIN
--    nunca duplica filas.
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
       a.rolExterno,
       a.esActivo,
       c.nombre         AS categoria,
       c.nivelPrioridad,
       ad.idOficina,
       adm.oficinas     AS oficina,
       COALESCE(ad.cargo, org.cargo, c.nombre)            AS cargo,
       COALESCE(NULLIF(org.unidad, ''), adm.oficinas, '')     AS organizacion,
       (au.idAsistente  IS NOT NULL)                       AS esAutoridad,
       (org.idAsistente IS NOT NULL)                       AS esOrganizador,
       u.fechaUltimoAcceso
  FROM ASISTENTE a
  JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
  LEFT JOIN (SELECT x.idAsistente, MIN(x.idOficina) AS idOficina,
                    GROUP_CONCAT(ofi.nombre ORDER BY ofi.nombre SEPARATOR ', ') AS oficinas
               FROM ADMINISTRADOR x
               JOIN OFICINA ofi ON ofi.idOficina = x.idOficina AND ofi.tipoEstado = 'ACTIVO'
              GROUP BY x.idAsistente) adm ON adm.idAsistente = a.idAsistente
  LEFT JOIN ADMINISTRADOR ad ON ad.idAsistente = adm.idAsistente AND ad.idOficina = adm.idOficina
  LEFT JOIN AUTORIDAD au     ON au.idAsistente  = a.idAsistente
  LEFT JOIN ORGANIZADOR org  ON org.idAsistente = a.idAsistente
  LEFT JOIN USUARIO u        ON u.idAsistente   = a.idAsistente;

-- ---------------------------------------------------------------------
-- 3. Procedimientos
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_obtener_cuenta_por_identificador;
DROP PROCEDURE IF EXISTS sp_obtener_cuenta_por_id;
DROP PROCEDURE IF EXISTS sp_listar_cuentas;
DROP PROCEDURE IF EXISTS sp_listar_candidatos_administrador;
DROP PROCEDURE IF EXISTS sp_sincronizar_roles_asistente;
DROP PROCEDURE IF EXISTS sp_registrar_acceso;
DROP PROCEDURE IF EXISTS sp_actualizar_rol_externo;
DROP PROCEDURE IF EXISTS sp_asignar_direccion_autoridad;
DROP PROCEDURE IF EXISTS sp_asignar_autoridad_direccion;
DROP PROCEDURE IF EXISTS sp_insertar_asistente;
DROP PROCEDURE IF EXISTS sp_modificar_asistente;
DROP PROCEDURE IF EXISTS sp_listar_asistentes;
DROP PROCEDURE IF EXISTS sp_obtener_asistente_por_id;

DELIMITER $$

-- RF-01: se ingresa con el codigo PUCP o con el correo institucional.
-- Primero se resuelve el id con busquedas directas por los indices unicos
-- (uq_asistente_codigo / uq_asistente_correo; la collation de la columna ya ignora
-- mayusculas, asi que no se aplica LOWER() a la columna) y luego se lee la vista
-- por clave primaria. Los ORDER BY hacen determinista el LIMIT 1.
CREATE PROCEDURE sp_obtener_cuenta_por_identificador(
    IN p_identificador VARCHAR(100)
)
BEGIN
    DECLARE v_clave VARCHAR(100) DEFAULT TRIM(p_identificador);
    DECLARE v_id    INT UNSIGNED DEFAULT NULL;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_id = NULL;

    IF v_clave IS NOT NULL AND v_clave <> '' THEN
        SELECT idAsistente INTO v_id
          FROM ASISTENTE
         WHERE codigoPUCP = v_clave
         ORDER BY idAsistente
         LIMIT 1;
        IF v_id IS NULL THEN
            SELECT idAsistente INTO v_id
              FROM ASISTENTE
             WHERE correoElectronico = LOWER(v_clave)
             ORDER BY idAsistente
             LIMIT 1;
        END IF;
    END IF;

    SELECT * FROM vw_cuenta WHERE idAsistente = v_id ORDER BY idAsistente LIMIT 1;
END$$

CREATE PROCEDURE sp_obtener_cuenta_por_id(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    SELECT * FROM vw_cuenta WHERE idAsistente = p_idAsistente;
END$$

CREATE PROCEDURE sp_listar_cuentas()
BEGIN
    SELECT * FROM vw_cuenta ORDER BY apellidoPaterno, nombres, idAsistente;
END$$

-- Personas que pueden quedar a cargo de una oficina nueva: activas y que no sean
-- organizaciones ni estudiantes. Un administrador puede tener varias oficinas.
CREATE PROCEDURE sp_listar_candidatos_administrador()
BEGIN
    SELECT *
      FROM vw_cuenta
     WHERE esActivo   = 'ACTIVO'
       AND tipoCuenta = 'PERSONA'
       AND categoria <> 'ESTUDIANTE'
     ORDER BY apellidoPaterno, nombres, idAsistente;
END$$

-- Deja las filas de rol de acuerdo con la categoria y los cargos, en ambos sentidos.
-- Los roles son ACUMULATIVOS: un Administrador o una Autoridad tambien pueden ser
-- Asistentes y Organizadores (organizar y reservar), por eso:
--   * ORGANIZADOR: existe si la categoria puede reservar O la persona es administradora
--     (administra una oficina o la API la declara ADMINISTRADOR) o autoridad.
--   * AUTORIDAD  : existe para las categorias de autoridad; no se quita a un administrador.
-- EXCEPCION: un ESTUDIANTE es solo estudiante. Nunca recibe (y se le quitan) las filas
-- AUTORIDAD y ORGANIZADOR, aunque tenga rolExterno o una fila en ADMINISTRADOR.
-- Lo que ya no corresponde se QUITA, salvo un ORGANIZADOR con eventos (EVENTO.idOrganizador
-- lo referencia), que se conserva para no perder el historial.
CREATE PROCEDURE sp_sincronizar_roles_asistente(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    DECLARE v_categoria VARCHAR(40) DEFAULT NULL;
    DECLARE v_puedeReservar BOOLEAN DEFAULT FALSE;
    DECLARE v_rolExterno VARCHAR(20) DEFAULT NULL;
    DECLARE v_esAdmin BOOLEAN DEFAULT FALSE;
    DECLARE v_esAutoridad BOOLEAN DEFAULT FALSE;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_categoria = NULL;

    SELECT c.nombre, c.puedeReservar, a.rolExterno
      INTO v_categoria, v_puedeReservar, v_rolExterno
      FROM ASISTENTE a
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE a.idAsistente = p_idAsistente;

    IF v_categoria IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Asistente inexistente';
    END IF;

    IF v_categoria = 'ESTUDIANTE' THEN
        SET v_esAdmin = FALSE, v_esAutoridad = FALSE;
    ELSE
        SET v_esAdmin = EXISTS (SELECT 1 FROM ADMINISTRADOR WHERE idAsistente = p_idAsistente)
                        OR v_rolExterno = 'ADMINISTRADOR';
        SET v_esAutoridad = v_categoria IN ('ALTAS_AUTORIDADES', 'AUTORIDADES_UNIDAD_ACADEMICA')
                            OR v_rolExterno = 'AUTORIDAD';
    END IF;

    IF v_esAutoridad THEN
        INSERT IGNORE INTO AUTORIDAD (idAsistente) VALUES (p_idAsistente);
    ELSEIF NOT v_esAdmin THEN
        DELETE FROM AUTORIDAD WHERE idAsistente = p_idAsistente;
    END IF;

    IF v_puedeReservar OR v_esAdmin OR v_esAutoridad THEN
        INSERT IGNORE INTO ORGANIZADOR (idAsistente, cargo, telefonoContacto, descripcion, tieneOportunidad)
        VALUES (p_idAsistente, 'Organizador', NULL, NULL, TRUE);
    ELSE
        DELETE FROM ORGANIZADOR
         WHERE idAsistente = p_idAsistente
           AND NOT EXISTS (SELECT 1 FROM EVENTO e WHERE e.idOrganizador = p_idAsistente);
    END IF;
END$$

-- Ultimo acceso: la fila de USUARIO se crea en el primer ingreso (RF-01).
-- Idempotente: si ya existe, solo actualiza la fecha.
CREATE PROCEDURE sp_registrar_acceso(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    INSERT INTO USUARIO (idAsistente, fechaUltimoAcceso)
    VALUES (p_idAsistente, NOW())
    ON DUPLICATE KEY UPDATE fechaUltimoAcceso = NOW();
END$$

-- Guarda el rol que informo la API de la PUCP en el ultimo inicio de sesion.
CREATE PROCEDURE sp_actualizar_rol_externo(
    IN p_idAsistente INT UNSIGNED,
    IN p_rolExterno  VARCHAR(20)
)
BEGIN
    UPDATE ASISTENTE SET rolExterno = p_rolExterno WHERE idAsistente = p_idAsistente;
END$$

-- Direccion de una Autoridad: la direccion tiene UNA sola autoridad (la anterior deja de serlo) y una
-- Autoridad puede tener varias direcciones. La autoridad anterior no puede quedar sin ninguna direccion.
CREATE PROCEDURE sp_asignar_autoridad_direccion(
    IN p_idDireccion INT UNSIGNED,
    IN p_idAutoridad INT UNSIGNED
)
BEGIN
    DECLARE v_anterior INT UNSIGNED DEFAULT NULL;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_anterior = NULL;

    IF NOT EXISTS (SELECT 1 FROM DIRECCION WHERE idDireccion = p_idDireccion AND tipoEstado = 'ACTIVO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La direccion indicada no existe o esta inactiva.';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM AUTORIDAD au JOIN ASISTENTE a ON a.idAsistente = au.idAsistente AND a.esActivo = 'ACTIVO'
                    WHERE au.idAsistente = p_idAutoridad) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo una Autoridad activa puede quedar a cargo de una direccion.';
    END IF;

    SELECT idAutoridad INTO v_anterior FROM DIRECCION WHERE idDireccion = p_idDireccion;
    IF v_anterior IS NOT NULL AND v_anterior <> p_idAutoridad
       AND (SELECT COUNT(*) FROM DIRECCION WHERE idAutoridad = v_anterior AND tipoEstado = 'ACTIVO') <= 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La autoridad actual de la direccion no puede quedar sin ninguna direccion: asignele otra antes.';
    END IF;

    UPDATE DIRECCION SET idAutoridad = p_idAutoridad WHERE idDireccion = p_idDireccion;
END$$

-- Alta de persona (misma firma que usa AsistenteDAOImpl). Valida categoria y
-- estado (vacio/NULL = ACTIVO) y crea los roles que la categoria exige.
CREATE PROCEDURE sp_insertar_asistente(
    IN p_documentoIdentidad VARCHAR(15),
    IN p_codigoPUCP         VARCHAR(8),
    IN p_nombres            VARCHAR(60),
    IN p_apellidoPaterno    VARCHAR(40),
    IN p_apellidoMaterno    VARCHAR(40),
    IN p_correoElectronico  VARCHAR(100),
    IN p_esActivo           VARCHAR(10),
    IN p_categoriaUsuario   VARCHAR(40),
    IN p_tipoCuenta         VARCHAR(30),    -- NULL = PERSONA
    IN p_femenino           TINYINT         -- NULL = FALSE
)
BEGIN
    DECLARE v_idCategoria TINYINT UNSIGNED DEFAULT NULL;
    DECLARE v_estado      VARCHAR(10) DEFAULT UPPER(TRIM(COALESCE(NULLIF(p_esActivo, ''), 'ACTIVO')));
    DECLARE v_tipo        VARCHAR(30) DEFAULT UPPER(TRIM(COALESCE(NULLIF(p_tipoCuenta, ''), 'PERSONA')));
    DECLARE v_id          INT UNSIGNED;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_idCategoria = NULL;

    IF v_estado NOT IN ('ACTIVO', 'INACTIVO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado invalido: use ACTIVO o INACTIVO';
    END IF;

    IF v_tipo NOT IN ('PERSONA', 'ORGANIZACION_ESTUDIANTIL') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tipo de cuenta invalido';
    END IF;

    SELECT idCategoriaUsuario INTO v_idCategoria
      FROM CATEGORIA_USUARIO WHERE nombre = p_categoriaUsuario;
    IF v_idCategoria IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Categoria de usuario inexistente';
    END IF;

    INSERT INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno,
                           apellidoMaterno, correoElectronico, esActivo, idCategoriaUsuario,
                           tipoCuenta, femenino)
    VALUES (p_documentoIdentidad, p_codigoPUCP, p_nombres, p_apellidoPaterno,
            p_apellidoMaterno, LOWER(TRIM(p_correoElectronico)), v_estado, v_idCategoria,
            v_tipo, COALESCE(p_femenino, 0));
    SET v_id = LAST_INSERT_ID();

    CALL sp_sincronizar_roles_asistente(v_id);
    SELECT v_id AS idAsistente;
END$$

-- Modificacion de persona: un cambio de categoria reajusta tambien sus roles.
CREATE PROCEDURE sp_modificar_asistente(
    IN p_idAsistente        INT UNSIGNED,
    IN p_documentoIdentidad VARCHAR(15),
    IN p_codigoPUCP         VARCHAR(8),
    IN p_nombres            VARCHAR(60),
    IN p_apellidoPaterno    VARCHAR(40),
    IN p_apellidoMaterno    VARCHAR(40),
    IN p_correoElectronico  VARCHAR(100),
    IN p_esActivo           VARCHAR(10),
    IN p_categoriaUsuario   VARCHAR(40),
    IN p_tipoCuenta         VARCHAR(30),    -- NULL = conservar el actual
    IN p_femenino           TINYINT         -- NULL = conservar el actual
)
BEGIN
    DECLARE v_idCategoria TINYINT UNSIGNED DEFAULT NULL;
    DECLARE v_estado      VARCHAR(10) DEFAULT UPPER(TRIM(COALESCE(NULLIF(p_esActivo, ''), 'ACTIVO')));
    DECLARE v_tipo        VARCHAR(30) DEFAULT UPPER(NULLIF(TRIM(p_tipoCuenta), ''));
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_idCategoria = NULL;

    IF v_estado NOT IN ('ACTIVO', 'INACTIVO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado invalido: use ACTIVO o INACTIVO';
    END IF;

    SELECT idCategoriaUsuario INTO v_idCategoria
      FROM CATEGORIA_USUARIO WHERE nombre = p_categoriaUsuario;
    IF v_idCategoria IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Categoria de usuario inexistente';
    END IF;

    IF v_tipo IS NOT NULL AND v_tipo NOT IN ('PERSONA', 'ORGANIZACION_ESTUDIANTIL') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tipo de cuenta invalido';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM ASISTENTE WHERE idAsistente = p_idAsistente) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Asistente inexistente';
    END IF;

    UPDATE ASISTENTE
       SET documentoIdentidad = p_documentoIdentidad,
           codigoPUCP         = p_codigoPUCP,
           nombres            = p_nombres,
           apellidoPaterno    = p_apellidoPaterno,
           apellidoMaterno    = p_apellidoMaterno,
           correoElectronico  = LOWER(TRIM(p_correoElectronico)),
           esActivo           = v_estado,
           idCategoriaUsuario = v_idCategoria,
           tipoCuenta         = COALESCE(v_tipo, tipoCuenta),
           femenino           = COALESCE(p_femenino, femenino)
     WHERE idAsistente = p_idAsistente;

    CALL sp_sincronizar_roles_asistente(p_idAsistente);
END$$

-- Lecturas de ASISTENTE (las usa AsistenteDAOImpl): ahora incluyen tipoCuenta y femenino.
CREATE PROCEDURE sp_listar_asistentes()
BEGIN
    SELECT a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
           a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
           c.nombre AS categoriaUsuario, a.tipoCuenta, a.femenino
      FROM ASISTENTE a
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     ORDER BY a.idAsistente;
END$$

CREATE PROCEDURE sp_obtener_asistente_por_id(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    SELECT a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
           a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
           c.nombre AS categoriaUsuario, a.tipoCuenta, a.femenino
      FROM ASISTENTE a
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE a.idAsistente = p_idAsistente;
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- 4. Reglas de aprobacion de espacios (matriz por direccion)
--    Estructura: Direccion 1--1 Autoridad (una autoridad puede tener varias direcciones);
--                Direccion 1--N Oficinas; Oficina 1--1 Administrador (un administrador puede tener
--                varias oficinas); Oficina 1--N Espacios.
--    "Misma direccion": la direccion de la oficina duena del espacio es una de las direcciones de la
--    Autoridad (DIRECCION.idAutoridad) o de las oficinas del Administrador (DIRECCION_OFICINA).
--      Autoridad  -> espacio de SU direccion ........ ADMIN            (1 aprobacion: administrador del espacio)
--      Autoridad  -> espacio de OTRA direccion ...... AUTORIDAD_ADMIN   (2 aprobaciones)
--      Administrador -> espacio de SU direccion ..... AUTORIDAD         (1 aprobacion: autoridad de esa direccion)
--      Administrador -> OTRA direccion, organizador comun u organizacion estudiantil ... AUTORIDAD_ADMIN
--    Si una persona es Administrador y Autoridad, cuenta como Administrador (igual que rolMasAlto).
-- ---------------------------------------------------------------------
DROP FUNCTION IF EXISTS fn_ruta_aprobacion;
DROP FUNCTION IF EXISTS fn_autoridad_puede_aprobar;
DROP FUNCTION IF EXISTS fn_administrador_puede_aprobar;
DROP PROCEDURE IF EXISTS sp_ruta_aprobacion;
DROP PROCEDURE IF EXISTS sp_autoridad_puede_aprobar;
DROP PROCEDURE IF EXISTS sp_administrador_puede_aprobar;

-- Son PROCEDIMIENTOS con parametro OUT (no funciones): en la RDS con binlog, CREATE FUNCTION exige
-- el privilegio SUPER o log_bin_trust_function_creators (error 1419).
DELIMITER $$

CREATE PROCEDURE sp_ruta_aprobacion(
    IN  p_idOrganizador INT UNSIGNED,
    IN  p_idEspacio     INT UNSIGNED,
    OUT p_ruta          VARCHAR(20)
)
ruta: BEGIN
    DECLARE v_categoria  VARCHAR(40) DEFAULT NULL;
    DECLARE v_rolExterno VARCHAR(20) DEFAULT NULL;
    DECLARE v_misma      BOOLEAN DEFAULT FALSE;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_categoria = NULL;

    SET p_ruta = 'AUTORIDAD_ADMIN';

    SELECT c.nombre, a.rolExterno INTO v_categoria, v_rolExterno
      FROM ASISTENTE a JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE a.idAsistente = p_idOrganizador;

    IF v_categoria IS NULL OR v_categoria = 'ESTUDIANTE' THEN
        LEAVE ruta;
    END IF;

    -- Administrador: pertenece a al menos una oficina (ADMINISTRADOR).
    IF EXISTS (SELECT 1 FROM ADMINISTRADOR ad
                 JOIN OFICINA o ON o.idOficina = ad.idOficina AND o.tipoEstado = 'ACTIVO'
                WHERE ad.idAsistente = p_idOrganizador) THEN
        SET v_misma = EXISTS (SELECT 1
                                FROM ADMINISTRADOR ad
                                JOIN DIRECCION_OFICINA d1 ON d1.idOficina = ad.idOficina
                                JOIN ESPACIO e            ON e.idEspacio = p_idEspacio
                                JOIN DIRECCION_OFICINA d2 ON d2.idOficina = e.idOficina AND d2.idDireccion = d1.idDireccion
                               WHERE ad.idAsistente = p_idOrganizador);
        SET p_ruta = IF(v_misma, 'AUTORIDAD', 'AUTORIDAD_ADMIN');
        LEAVE ruta;
    END IF;

    IF v_categoria IN ('ALTAS_AUTORIDADES', 'AUTORIDADES_UNIDAD_ACADEMICA') OR v_rolExterno = 'AUTORIDAD' THEN
        SET v_misma = EXISTS (SELECT 1
                                FROM DIRECCION d
                                JOIN DIRECCION_OFICINA dof ON dof.idDireccion = d.idDireccion
                                JOIN ESPACIO e             ON e.idOficina = dof.idOficina
                               WHERE d.idAutoridad = p_idOrganizador AND e.idEspacio = p_idEspacio);
        SET p_ruta = IF(v_misma, 'ADMIN', 'AUTORIDAD_ADMIN');
    END IF;
END$$

-- Visto bueno (paso AUTORIDAD): lo da la Autoridad de la direccion a la que pertenece el espacio.
-- Si esa direccion todavia no tiene autoridad asignada, cualquier Autoridad puede (para no bloquear la solicitud).
CREATE PROCEDURE sp_autoridad_puede_aprobar(
    IN  p_idResponsable INT UNSIGNED,
    IN  p_idEvento      VARCHAR(20),
    OUT p_puede         TINYINT
)
autoridad: BEGIN
    DECLARE v_idEspacio INT UNSIGNED DEFAULT NULL;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_idEspacio = NULL;

    SET p_puede = 0;
    SELECT idEspacio INTO v_idEspacio FROM EVENTO WHERE idEvento = p_idEvento;
    IF v_idEspacio IS NULL THEN
        LEAVE autoridad;
    END IF;

    IF NOT EXISTS (SELECT 1
                     FROM ASISTENTE a
                     JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
                    WHERE a.idAsistente = p_idResponsable AND a.esActivo = 'ACTIVO'
                      AND c.nombre <> 'ESTUDIANTE'
                      AND (c.nombre IN ('ALTAS_AUTORIDADES', 'AUTORIDADES_UNIDAD_ACADEMICA')
                           OR a.rolExterno = 'AUTORIDAD')) THEN
        LEAVE autoridad;
    END IF;

    IF NOT EXISTS (SELECT 1
                     FROM DIRECCION d
                     JOIN DIRECCION_OFICINA dof ON dof.idDireccion = d.idDireccion
                     JOIN ESPACIO e             ON e.idOficina = dof.idOficina
                    WHERE e.idEspacio = v_idEspacio AND d.idAutoridad IS NOT NULL) THEN
        SET p_puede = 1;
        LEAVE autoridad;
    END IF;

    SET p_puede = EXISTS (SELECT 1
                            FROM DIRECCION d
                            JOIN DIRECCION_OFICINA dof ON dof.idDireccion = d.idDireccion
                            JOIN ESPACIO e             ON e.idOficina = dof.idOficina
                           WHERE e.idEspacio = v_idEspacio AND d.idAutoridad = p_idResponsable);
END$$

-- Aprobacion del uso del espacio: solo el administrador de la oficina duena del espacio.
CREATE PROCEDURE sp_administrador_puede_aprobar(
    IN  p_idResponsable INT UNSIGNED,
    IN  p_idEvento      VARCHAR(20),
    OUT p_puede         TINYINT
)
BEGIN
    SET p_puede = EXISTS (SELECT 1
                            FROM EVENTO ev
                            JOIN ESPACIO e        ON e.idEspacio = ev.idEspacio
                            JOIN ADMINISTRADOR ad ON ad.idOficina = e.idOficina AND ad.idAsistente = p_idResponsable
                            JOIN ASISTENTE a      ON a.idAsistente = ad.idAsistente AND a.esActivo = 'ACTIVO'
                           WHERE ev.idEvento = p_idEvento);
END$$

DELIMITER ;

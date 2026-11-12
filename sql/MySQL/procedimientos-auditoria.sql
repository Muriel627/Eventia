-- =====================================================================
-- EVENTIA - procedimientos-auditoria.sql          (RF-12, bitacora inmutable)
-- Sello de integridad GUARDADO en la base de datos.
--
-- Antes la "cadena de hashes" se calculaba al LEER, sobre lo que hubiera en la
-- tabla: si alguien editaba una fila en MySQL el hash se recalculaba con el
-- dato alterado y la verificacion pasaba igual. Ahora:
--   * cada registro guarda al insertarse hashPrevio y hashRegistro
--     (SHA-256 del registro + hash del anterior);
--   * sp_verificar_auditoria recalcula toda la cadena y la compara con lo
--     guardado: cualquier cambio posterior se detecta;
--   * dos triggers impiden UPDATE y DELETE sobre la bitacora.
--
-- Ejecutar DESPUES de procedimientos-reportes.sql (que define
-- sp_listar_auditorias_filtro). Se puede repetir sin problema.
-- Si CREATE TRIGGER falla por permisos (error 1419), ejecutar con un usuario
-- con SUPER o activar log_bin_trust_function_creators; el resto funciona igual.
-- Ademas conviene quitar al usuario de la aplicacion el permiso de modificar:
--   REVOKE UPDATE, DELETE ON eventia.REGISTRO_AUDITORIA FROM '<usuario_app>'@'%';
-- =====================================================================
USE eventia;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. Columnas del sello
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_tmp_agregar_columna;
DELIMITER $$
CREATE PROCEDURE sp_tmp_agregar_columna(
    IN p_tabla      VARCHAR(64),
    IN p_columna    VARCHAR(64),
    IN p_definicion VARCHAR(200)
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                    WHERE TABLE_SCHEMA = DATABASE()
                      AND TABLE_NAME   = p_tabla
                      AND COLUMN_NAME  = p_columna) THEN
        SET @sql_alter = CONCAT('ALTER TABLE ', p_tabla, ' ADD COLUMN ', p_columna, ' ', p_definicion);
        PREPARE stmt_alter FROM @sql_alter;
        EXECUTE stmt_alter;
        DEALLOCATE PREPARE stmt_alter;
    END IF;
END$$
DELIMITER ;

-- Los triggers se quitan primero: el sellado de registros antiguos (seccion 4) necesita hacer UPDATE.
DROP TRIGGER IF EXISTS trg_auditoria_no_update;
DROP TRIGGER IF EXISTS trg_auditoria_no_delete;

CALL sp_tmp_agregar_columna('REGISTRO_AUDITORIA', 'hashPrevio',   'CHAR(64) NULL');
CALL sp_tmp_agregar_columna('REGISTRO_AUDITORIA', 'hashRegistro', 'CHAR(64) NULL');
DROP PROCEDURE IF EXISTS sp_tmp_agregar_columna;

-- ---------------------------------------------------------------------
-- 2. Insertar con sello. El hash cubre el contenido del registro y el hash anterior.
--    GET_LOCK serializa las inserciones para que la cadena no se bifurque.
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_insertar_auditoria;
DROP PROCEDURE IF EXISTS sp_verificar_auditoria;
DROP PROCEDURE IF EXISTS sp_tmp_sellar_auditoria;

DELIMITER $$

CREATE PROCEDURE sp_insertar_auditoria(
    OUT p_idRegistro        INT UNSIGNED,
    IN  p_idUsuario         INT UNSIGNED,
    IN  p_accionRealizada   VARCHAR(100),
    IN  p_entidadAfectada   VARCHAR(100),
    IN  p_idEntidadAfectada INT,
    IN  p_estadoAnterior    VARCHAR(200),
    IN  p_estadoNuevo       VARCHAR(200),
    IN  p_motivo            TEXT,
    IN  p_fechaHora         DATETIME
)
BEGIN
    DECLARE v_prev    CHAR(64) DEFAULT '';
    DECLARE v_fecha   DATETIME;
    DECLARE v_usuario INT UNSIGNED;
    DECLARE v_lock    INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        DO RELEASE_LOCK('eventia_auditoria_cadena');
        RESIGNAL;
    END;

    SET v_fecha   = IFNULL(p_fechaHora, NOW());
    SET v_usuario = IF(p_idUsuario <= 0, NULL, p_idUsuario);

    SELECT GET_LOCK('eventia_auditoria_cadena', 10) INTO v_lock;

    SELECT IFNULL((SELECT hashRegistro FROM REGISTRO_AUDITORIA
                    WHERE hashRegistro IS NOT NULL
                    ORDER BY idRegistro DESC LIMIT 1), '') INTO v_prev;

    INSERT INTO REGISTRO_AUDITORIA (
        idUsuario, accionRealizada, entidadAfectada, idEntidadAfectada,
        estadoAnterior, estadoNuevo, motivo, fechaHora, hashPrevio, hashRegistro
    )
    VALUES (
        v_usuario, p_accionRealizada, p_entidadAfectada, p_idEntidadAfectada,
        p_estadoAnterior, p_estadoNuevo, p_motivo, v_fecha, v_prev,
        SHA2(CONCAT_WS('|', v_prev,
                       IFNULL(v_usuario, ''), p_accionRealizada, p_entidadAfectada,
                       IFNULL(p_idEntidadAfectada, ''), IFNULL(p_estadoAnterior, ''),
                       IFNULL(p_estadoNuevo, ''), IFNULL(p_motivo, ''),
                       DATE_FORMAT(v_fecha, '%Y-%m-%d %H:%i:%s')), 256)
    );

    SET p_idRegistro = LAST_INSERT_ID();
    DO RELEASE_LOCK('eventia_auditoria_cadena');
END$$

-- ---------------------------------------------------------------------
-- 3. Verificar la cadena completa: devuelve una fila
--    (integra, revisados, sinSello, primerAlterado)
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_verificar_auditoria()
BEGIN
    DECLARE v_fin      INT DEFAULT 0;
    DECLARE v_prev     CHAR(64) DEFAULT '';
    DECLARE v_n        INT DEFAULT 0;
    DECLARE v_sinsello INT DEFAULT 0;
    DECLARE v_mal      INT UNSIGNED DEFAULT NULL;

    DECLARE r_id      INT UNSIGNED;
    DECLARE r_usuario INT UNSIGNED;
    DECLARE r_accion  VARCHAR(100);
    DECLARE r_entidad VARCHAR(100);
    DECLARE r_ident   INT;
    DECLARE r_ant     VARCHAR(200);
    DECLARE r_nuevo   VARCHAR(200);
    DECLARE r_motivo  TEXT;
    DECLARE r_fecha   DATETIME;
    DECLARE r_prev    CHAR(64);
    DECLARE r_hash    CHAR(64);

    DECLARE cur CURSOR FOR
        SELECT idRegistro, idUsuario, accionRealizada, entidadAfectada, idEntidadAfectada,
               estadoAnterior, estadoNuevo, motivo, fechaHora, hashPrevio, hashRegistro
          FROM REGISTRO_AUDITORIA
         ORDER BY idRegistro;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_fin = 1;

    OPEN cur;
    bucle: LOOP
        FETCH cur INTO r_id, r_usuario, r_accion, r_entidad, r_ident, r_ant, r_nuevo, r_motivo, r_fecha, r_prev, r_hash;
        IF v_fin = 1 THEN
            LEAVE bucle;
        END IF;
        SET v_n = v_n + 1;

        IF r_hash IS NULL THEN
            SET v_sinsello = v_sinsello + 1;     -- registro anterior al sello (ver seccion 4)
        ELSE
            IF IFNULL(r_prev, '') <> v_prev
               OR r_hash <> SHA2(CONCAT_WS('|', v_prev,
                                           IFNULL(r_usuario, ''), r_accion, r_entidad,
                                           IFNULL(r_ident, ''), IFNULL(r_ant, ''),
                                           IFNULL(r_nuevo, ''), IFNULL(r_motivo, ''),
                                           DATE_FORMAT(r_fecha, '%Y-%m-%d %H:%i:%s')), 256) THEN
                SET v_mal = r_id;
                LEAVE bucle;
            END IF;
            SET v_prev = r_hash;
        END IF;
    END LOOP;
    CLOSE cur;

    SELECT (v_mal IS NULL) AS integra, v_n AS revisados, v_sinsello AS sinSello, v_mal AS primerAlterado;
END$$

-- ---------------------------------------------------------------------
-- 4. Sellar los registros que ya existian (sin hash). Solo la primera vez.
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_tmp_sellar_auditoria()
BEGIN
    DECLARE v_id   INT UNSIGNED DEFAULT 0;
    DECLARE v_prev CHAR(64);

    sellar: LOOP
        SELECT MIN(idRegistro) INTO v_id
          FROM REGISTRO_AUDITORIA
         WHERE hashRegistro IS NULL AND idRegistro > v_id;
        IF v_id IS NULL THEN
            LEAVE sellar;
        END IF;

        SELECT IFNULL((SELECT hashRegistro FROM REGISTRO_AUDITORIA
                        WHERE idRegistro < v_id AND hashRegistro IS NOT NULL
                        ORDER BY idRegistro DESC LIMIT 1), '') INTO v_prev;

        UPDATE REGISTRO_AUDITORIA
           SET hashPrevio   = v_prev,
               hashRegistro = SHA2(CONCAT_WS('|', v_prev,
                                  IFNULL(idUsuario, ''), accionRealizada, entidadAfectada,
                                  IFNULL(idEntidadAfectada, ''), IFNULL(estadoAnterior, ''),
                                  IFNULL(estadoNuevo, ''), IFNULL(motivo, ''),
                                  DATE_FORMAT(fechaHora, '%Y-%m-%d %H:%i:%s')), 256)
         WHERE idRegistro = v_id;
    END LOOP;
END$$

DELIMITER ;

CALL sp_tmp_sellar_auditoria();
DROP PROCEDURE IF EXISTS sp_tmp_sellar_auditoria;

-- ---------------------------------------------------------------------
-- 5. La bitacora no se modifica ni se borra (las claves foraneas no activan triggers,
--    asi que ON DELETE SET NULL de USUARIO sigue funcionando; ver nota abajo).
--    Nota: si se borra un USUARIO, su idUsuario pasa a NULL en sus registros y el sello
--    de esos registros deja de coincidir. Por eso las cuentas se dan de baja, no se borran.
-- ---------------------------------------------------------------------
DELIMITER $$

CREATE TRIGGER trg_auditoria_no_update
BEFORE UPDATE ON REGISTRO_AUDITORIA
FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'La bitacora de auditoria es inmutable: no se permite modificar registros.';
END$$

CREATE TRIGGER trg_auditoria_no_delete
BEFORE DELETE ON REGISTRO_AUDITORIA
FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'La bitacora de auditoria es inmutable: no se permite eliminar registros.';
END$$

DELIMITER ;

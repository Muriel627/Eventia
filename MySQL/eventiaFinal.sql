DROP DATABASE IF EXISTS eventia;
CREATE DATABASE eventia CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE eventia;
SET time_zone = '-05:00';


CREATE TABLE CATEGORIA_USUARIO (
                                   idCategoriaUsuario  TINYINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                   nombre              VARCHAR(40)      NOT NULL,
                                   nivelPrioridad      TINYINT UNSIGNED NOT NULL,
                                   puedeReservar       BOOLEAN          NOT NULL,
                                   PRIMARY KEY (idCategoriaUsuario),
                                   UNIQUE KEY uq_categoria_nombre (nombre),
                                   CONSTRAINT chk_categoria_prioridad CHECK (nivelPrioridad BETWEEN 1 AND 10)
) ENGINE=InnoDB;

CREATE TABLE ARTICULO (
                          idArticulo  INT UNSIGNED NOT NULL AUTO_INCREMENT,
                          nombre      VARCHAR(80)  NOT NULL,
                          PRIMARY KEY (idArticulo),
                          UNIQUE KEY uq_articulo_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE ASISTENTE (
                           idAsistente         INT UNSIGNED NOT NULL AUTO_INCREMENT,
                           documentoIdentidad  VARCHAR(15)  NOT NULL,
                           codigoPUCP          VARCHAR(8)   NOT NULL,
                           nombres             VARCHAR(60)  NOT NULL,
                           apellidoPaterno     VARCHAR(40)  NOT NULL,
                           apellidoMaterno     VARCHAR(40)  NULL,
                           correoElectronico   VARCHAR(100) NOT NULL,
                           esActivo            ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
                           idCategoriaUsuario  TINYINT UNSIGNED NOT NULL,
                           PRIMARY KEY (idAsistente),
                           UNIQUE KEY uq_asistente_documento (documentoIdentidad),
                           UNIQUE KEY uq_asistente_codigo    (codigoPUCP),
                           UNIQUE KEY uq_asistente_correo    (correoElectronico),
                           CONSTRAINT fk_asistente_categoria FOREIGN KEY (idCategoriaUsuario)
                               REFERENCES CATEGORIA_USUARIO (idCategoriaUsuario)
) ENGINE=InnoDB;

CREATE TABLE ORGANIZADOR (
                             idAsistente       INT UNSIGNED NOT NULL,
                             cargo             VARCHAR(60)  NOT NULL,
                             telefonoContacto  VARCHAR(15)  NULL,
                             descripcion       VARCHAR(255) NULL,
                             tieneOportunidad  BOOLEAN      NOT NULL DEFAULT TRUE,
                             PRIMARY KEY (idAsistente),
                             CONSTRAINT fk_organizador_asistente FOREIGN KEY (idAsistente)
                                 REFERENCES ASISTENTE (idAsistente) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE AUTORIDAD (
                           idAsistente INT UNSIGNED NOT NULL,
                           PRIMARY KEY (idAsistente),
                           CONSTRAINT fk_autoridad_asistente FOREIGN KEY (idAsistente)
                               REFERENCES ASISTENTE (idAsistente) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE DIRECCION (
                           idDireccion INT UNSIGNED NOT NULL AUTO_INCREMENT,
                           nombre      VARCHAR(100) NOT NULL,
                           tipoEstado  ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
                           PRIMARY KEY (idDireccion),
                           UNIQUE KEY uq_direccion_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE OFICINA (
                         idOficina           INT UNSIGNED NOT NULL AUTO_INCREMENT,
                         nombre              VARCHAR(100) NOT NULL,
                         telefonoAnexo       VARCHAR(10)  NULL,
                         sitioWebUrl         VARCHAR(200) NULL,
                         correoElectronico   VARCHAR(100) NULL,
                         tipoEstado          ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
                         PRIMARY KEY (idOficina),
                         UNIQUE KEY uq_oficina_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE ADMINISTRADOR (
                               idAsistente INT UNSIGNED NOT NULL,
                               cargo       VARCHAR(60)  NOT NULL,
                               idOficina   INT UNSIGNED NOT NULL,
                               PRIMARY KEY (idAsistente),
                               CONSTRAINT fk_administrador_asistente FOREIGN KEY (idAsistente)
                                   REFERENCES ASISTENTE (idAsistente) ON DELETE CASCADE,
                               CONSTRAINT fk_administrador_oficina FOREIGN KEY (idOficina)
                                   REFERENCES OFICINA (idOficina)
) ENGINE=InnoDB;

CREATE TABLE DIRECCION_OFICINA (
                                   idDireccion INT UNSIGNED NOT NULL,
                                   idOficina   INT UNSIGNED NOT NULL,
                                   PRIMARY KEY (idDireccion, idOficina),
                                   CONSTRAINT fk_dirofi_direccion FOREIGN KEY (idDireccion)
                                       REFERENCES DIRECCION (idDireccion) ON DELETE CASCADE,
                                   CONSTRAINT fk_dirofi_oficina FOREIGN KEY (idOficina)
                                       REFERENCES OFICINA (idOficina) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE ESPACIO (
                         idEspacio       INT UNSIGNED      NOT NULL AUTO_INCREMENT,
                         nombre          VARCHAR(100)      NOT NULL,
                         tipoEspacio     ENUM('SALON','LABORATORIO','AUDITORIO','CANCHA_DEPORTIVA',
                        'SALA_ESTUDIO','SALA_USOS_MULTIPLES','AREA_VERDE') NOT NULL,
                         ubicacion       VARCHAR(150)      NOT NULL,
                         capacidadMaxima SMALLINT UNSIGNED NOT NULL,
                         estado          ENUM('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') NOT NULL DEFAULT 'DISPONIBLE',
                         idOficina       INT UNSIGNED      NOT NULL,
                         PRIMARY KEY (idEspacio),
                         UNIQUE KEY uq_espacio_nombre_ubicacion (nombre, ubicacion),
                         CONSTRAINT chk_espacio_capacidad CHECK (capacidadMaxima > 0),
                         CONSTRAINT fk_espacio_oficina FOREIGN KEY (idOficina)
                             REFERENCES OFICINA (idOficina)
) ENGINE=InnoDB;

CREATE TABLE ITEM_INVENTARIO (
                                 idItem     INT UNSIGNED      NOT NULL AUTO_INCREMENT,
                                 idEspacio  INT UNSIGNED      NOT NULL,
                                 idArticulo INT UNSIGNED      NOT NULL,
                                 cantidad   SMALLINT UNSIGNED NOT NULL,
                                 PRIMARY KEY (idItem),
                                 UNIQUE KEY uq_item_espacio_articulo (idEspacio, idArticulo),
                                 CONSTRAINT chk_item_cantidad CHECK (cantidad >= 0),
                                 CONSTRAINT fk_item_espacio FOREIGN KEY (idEspacio)
                                     REFERENCES ESPACIO (idEspacio) ON DELETE CASCADE,
                                 CONSTRAINT fk_item_articulo FOREIGN KEY (idArticulo)
                                     REFERENCES ARTICULO (idArticulo)
) ENGINE=InnoDB;

CREATE TABLE BLOQUEO_MANTENIMIENTO (
                                       idBloqueo       INT UNSIGNED NOT NULL AUTO_INCREMENT,
                                       idEspacio       INT UNSIGNED NOT NULL,
                                       motivo          VARCHAR(200) NOT NULL,
                                       fechaHoraInicio DATETIME     NOT NULL,
                                       fechaHoraFin    DATETIME     NOT NULL,
                                       estado          ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
                                       PRIMARY KEY (idBloqueo),
                                       KEY idx_bloqueo_espacio_rango (idEspacio, fechaHoraInicio, fechaHoraFin),
                                       CONSTRAINT chk_bloqueo_rango CHECK (fechaHoraFin > fechaHoraInicio),
                                       CONSTRAINT fk_bloqueo_espacio FOREIGN KEY (idEspacio)
                                           REFERENCES ESPACIO (idEspacio) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE EVENTO (
                        idEvento         VARCHAR(20)  NOT NULL,
                        nombre           VARCHAR(150) NOT NULL,
                        descripcion      TEXT         NULL,
                        tipoEvento       ENUM('TALLER','CHARLA','CONGRESO','FERIA','HACKATON') NOT NULL,
                        tipoModalidad    ENUM('PRESENCIAL','HIBRIDO','VIRTUAL') NOT NULL,
                        tipoEstadoEvento ENUM('PENDIENTE','APROBADO','RECHAZADO','CANCELADO','REPROGRAMADO')
                     NOT NULL DEFAULT 'PENDIENTE',
                        fecha            DATE         NOT NULL,
                        horaInicio       TIME         NOT NULL,
                        horaFin          TIME         NOT NULL,
                        idEspacio        INT UNSIGNED NOT NULL,
                        idOrganizador    INT UNSIGNED NOT NULL,
                        PRIMARY KEY (idEvento),
                        KEY idx_evento_espacio_fecha (idEspacio, fecha, horaInicio, horaFin),
                        CONSTRAINT chk_evento_horas CHECK (horaFin > horaInicio),
                        CONSTRAINT fk_evento_espacio FOREIGN KEY (idEspacio)
                            REFERENCES ESPACIO (idEspacio),
                        CONSTRAINT fk_evento_organizador FOREIGN KEY (idOrganizador)
                            REFERENCES ORGANIZADOR (idAsistente)
) ENGINE=InnoDB;

CREATE TABLE REQUISITO_EVENTO (
                                  idEvento    VARCHAR(20)  NOT NULL,
                                  descripcion VARCHAR(200) NOT NULL,
                                  PRIMARY KEY (idEvento, descripcion),
                                  CONSTRAINT fk_requisito_evento FOREIGN KEY (idEvento)
                                      REFERENCES EVENTO (idEvento) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE INSCRIPCION (
                             idInscripcion     INT UNSIGNED NOT NULL AUTO_INCREMENT,
                             idAsistente       INT UNSIGNED NOT NULL,
                             idEvento          VARCHAR(20)  NOT NULL,
                             fechaInscripcion  DATETIME     NOT NULL,
                             estadoInscripcion ENUM('PENDIENTE','CONFIRMADA','REPROGRAMADA','CANCELADA','EN_ESPERA')
                      NOT NULL DEFAULT 'PENDIENTE',
                             asistioAlEvento   BOOLEAN      NOT NULL DEFAULT FALSE,
                             PRIMARY KEY (idInscripcion),
                             KEY idx_inscripcion_evento_estado (idEvento, estadoInscripcion),
                             CONSTRAINT fk_inscripcion_asistente FOREIGN KEY (idAsistente)
                                 REFERENCES ASISTENTE (idAsistente),
                             CONSTRAINT fk_inscripcion_evento FOREIGN KEY (idEvento)
                                 REFERENCES EVENTO (idEvento) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE REGISTRO_APROBACION (
                                     idAprobacion     INT UNSIGNED NOT NULL AUTO_INCREMENT,
                                     idEvento         VARCHAR(20)  NOT NULL,
                                     tipoAprobacion   ENUM('AUTORIDAD','ADMINISTRADOR_ESPACIO') NOT NULL,
                                     estadoAprobacion ENUM('PENDIENTE','APROBADO','RECHAZADO') NOT NULL DEFAULT 'PENDIENTE',
                                     esObligatoria    BOOLEAN      NOT NULL DEFAULT TRUE,
                                     fechaEmision     DATETIME     NOT NULL,
                                     fechaRespuesta   DATETIME     NULL,
                                     motivoRechazo    TEXT         NULL,
                                     observacion      TEXT         NULL,
                                     idResponsable    INT UNSIGNED NULL,
                                     PRIMARY KEY (idAprobacion),
                                     UNIQUE KEY uq_aprobacion_evento_tipo (idEvento, tipoAprobacion),
                                     CONSTRAINT fk_aprobacion_evento FOREIGN KEY (idEvento)
                                         REFERENCES EVENTO (idEvento) ON DELETE CASCADE,
                                     CONSTRAINT fk_aprobacion_responsable FOREIGN KEY (idResponsable)
                                         REFERENCES ASISTENTE (idAsistente),
                                     CONSTRAINT chk_aprobacion_fechas CHECK (fechaRespuesta IS NULL OR fechaRespuesta >= fechaEmision),
                                     CONSTRAINT chk_aprobacion_coherencia CHECK (
                                         (estadoAprobacion = 'PENDIENTE' AND fechaRespuesta IS NULL     AND motivoRechazo IS NULL) OR
                                         (estadoAprobacion = 'APROBADO'  AND fechaRespuesta IS NOT NULL AND motivoRechazo IS NULL) OR
                                         (estadoAprobacion = 'RECHAZADO' AND fechaRespuesta IS NOT NULL AND motivoRechazo IS NOT NULL)
                                         )
) ENGINE=InnoDB;

CREATE TABLE ACTA (
                      idActa            VARCHAR(30)  NOT NULL,
                      tipoActa          ENUM('RECEPCION','SALIDA') NOT NULL,
                      idEvento          VARCHAR(20)  NOT NULL,
                      estadoEspacio     VARCHAR(50)  NOT NULL,
                      observaciones     TEXT         NOT NULL,
                      fechaHoraRegistro DATETIME     NOT NULL,
                      PRIMARY KEY (idActa),
                      UNIQUE KEY uq_acta_evento_tipo (idEvento, tipoActa),
                      CONSTRAINT fk_acta_evento FOREIGN KEY (idEvento)
                          REFERENCES EVENTO (idEvento)
) ENGINE=InnoDB;

CREATE TABLE ACTA_RECEPCION (
                                idActa               VARCHAR(30)  NOT NULL,
                                mobiliarioCompleto   BOOLEAN      NOT NULL,
                                observacionesEntrega TEXT         NULL,
                                PRIMARY KEY (idActa),
                                CONSTRAINT fk_actarecepcion_acta FOREIGN KEY (idActa)
                                    REFERENCES ACTA (idActa) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE ACTA_SALIDA (
                             idActa                  VARCHAR(30)      NOT NULL,
                             estadoEquipamientoFinal VARCHAR(100)     NOT NULL,
                             huboDanios              BOOLEAN          NOT NULL DEFAULT FALSE,
                             detalleDanios           TEXT             NULL,
                             puntaje                 TINYINT UNSIGNED NOT NULL DEFAULT 0,
                             vistado                 BOOLEAN          NOT NULL DEFAULT FALSE,
                             PRIMARY KEY (idActa),
                             CONSTRAINT fk_actasalida_acta FOREIGN KEY (idActa)
                                 REFERENCES ACTA (idActa) ON DELETE CASCADE,
                             CONSTRAINT chk_salida_danios CHECK (
                                 (huboDanios = FALSE AND detalleDanios IS NULL) OR
                                 (huboDanios = TRUE  AND detalleDanios IS NOT NULL)
                                 ),
                             CONSTRAINT chk_salida_puntaje CHECK (puntaje BETWEEN 0 AND 5)
) ENGINE=InnoDB;

CREATE TABLE NOTIFICACION (
                              idNotificacion     INT UNSIGNED  NOT NULL AUTO_INCREMENT,
                              asunto             VARCHAR(150)  NOT NULL,
                              mensaje            TEXT          NOT NULL,
                              fechaEnvio         DATETIME      NULL,
                              estadoNotificacion ENUM('PENDIENTE','ENVIADA','LEIDA','FALLIDA') NOT NULL DEFAULT 'PENDIENTE',
                              idDestinatario     INT UNSIGNED  NOT NULL,
                              idEvento           VARCHAR(20)   NULL,
                              rol                ENUM('ASISTENTE','ORGANIZADOR','AUTORIDAD','ADMINISTRADOR') NOT NULL DEFAULT 'ASISTENTE',
                              PRIMARY KEY (idNotificacion),
                              KEY idx_notificacion_destinatario (idDestinatario, estadoNotificacion),
                              CONSTRAINT fk_notificacion_destinatario FOREIGN KEY (idDestinatario)
                                  REFERENCES ASISTENTE (idAsistente) ON DELETE CASCADE,
                              CONSTRAINT fk_notificacion_evento FOREIGN KEY (idEvento)
                                  REFERENCES EVENTO (idEvento) ON DELETE SET NULL,
                              CONSTRAINT chk_notificacion_envio CHECK (
                                  (estadoNotificacion = 'PENDIENTE' AND fechaEnvio IS NULL) OR
                                  (estadoNotificacion <> 'PENDIENTE' AND fechaEnvio IS NOT NULL)
                                  )
) ENGINE=InnoDB;

CREATE TABLE USUARIO (
                         idUsuario             INT UNSIGNED NOT NULL AUTO_INCREMENT,
                         idAsistente           INT UNSIGNED NOT NULL,
                         tokenSesionHash       CHAR(64)     NULL,
                         fechaExpiracionSesion DATETIME     NULL,
                         fechaUltimoAcceso     DATETIME     NULL,
                         PRIMARY KEY (idUsuario),
                         UNIQUE KEY uq_usuario_asistente (idAsistente),
                         UNIQUE KEY uq_usuario_token     (tokenSesionHash),
                         CONSTRAINT fk_usuario_asistente FOREIGN KEY (idAsistente)
                             REFERENCES ASISTENTE (idAsistente) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE REGISTRO_AUDITORIA (
                                    idRegistro        INT UNSIGNED NOT NULL AUTO_INCREMENT,
                                    idUsuario         INT UNSIGNED NULL,
                                    accionRealizada   VARCHAR(100) NOT NULL,
                                    entidadAfectada   VARCHAR(100) NOT NULL,
                                    idEntidadAfectada INT          NULL,
                                    estadoAnterior    VARCHAR(200) NULL,
                                    estadoNuevo       VARCHAR(200) NULL,
                                    motivo            TEXT         NULL,
                                    fechaHora         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    PRIMARY KEY (idRegistro),
                                    KEY idx_auditoria_fecha (fechaHora),
                                    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (idUsuario)
                                        REFERENCES USUARIO (idUsuario) ON DELETE SET NULL
) ENGINE=InnoDB;


INSERT INTO CATEGORIA_USUARIO (nombre, nivelPrioridad, puedeReservar) VALUES
                                                                          ('ALTAS_AUTORIDADES',            1, TRUE),
                                                                          ('AUTORIDADES_UNIDAD_ACADEMICA', 2, TRUE),
                                                                          ('CARGOS_ACADEMICOS',            3, TRUE),
                                                                          ('CARGOS_ADMINISTRATIVOS',       3, TRUE),
                                                                          ('AGRUPACION_ESTUDIANTIL',       4, TRUE),
                                                                          ('PERSONAL_ADMINISTRATIVO',      4, TRUE),
                                                                          ('ESTUDIANTE',                   5, FALSE);


CREATE OR REPLACE VIEW VW_EVENTO_AFORO AS
SELECT  e.idEvento,
        e.nombre,
        es.capacidadMaxima,
        COUNT(i.idInscripcion) AS cantidadInscritos,
        es.capacidadMaxima - COUNT(i.idInscripcion) AS cuposDisponibles
FROM EVENTO e
         JOIN ESPACIO es ON es.idEspacio = e.idEspacio
         LEFT JOIN INSCRIPCION i
                   ON i.idEvento = e.idEvento
                       AND i.estadoInscripcion = 'CONFIRMADA'
GROUP BY e.idEvento, e.nombre, es.capacidadMaxima;

CREATE OR REPLACE VIEW VW_ORGANIZADOR_RATING AS
SELECT  o.idAsistente,
        COUNT(ev.idEvento) AS totalResueltos,
        SUM(ev.tipoEstadoEvento = 'APROBADO') AS aprobados,
        CASE WHEN COUNT(ev.idEvento) = 0 THEN 0
             ELSE SUM(ev.tipoEstadoEvento = 'APROBADO') / COUNT(ev.idEvento)
            END AS rating
FROM ORGANIZADOR o
         LEFT JOIN EVENTO ev
                   ON ev.idOrganizador = o.idAsistente
                       AND ev.tipoEstadoEvento IN ('APROBADO','RECHAZADO','CANCELADO')
GROUP BY o.idAsistente;

CREATE OR REPLACE VIEW VW_HISTORIAL_ACTAS_ESPACIO AS
SELECT  es.idEspacio,
        es.nombre AS nombreEspacio,
        a.idActa,
        a.tipoActa,
        a.fechaHoraRegistro,
        a.estadoEspacio,
        a.observaciones
FROM ACTA a
         JOIN EVENTO e   ON e.idEvento   = a.idEvento
         JOIN ESPACIO es ON es.idEspacio = e.idEspacio;


DELIMITER $$

CREATE PROCEDURE sp_insertar_direccion(
    OUT p_idDireccion INT,
    IN  p_nombre      VARCHAR(100)
)
BEGIN
INSERT INTO DIRECCION (nombre, tipoEstado)
VALUES (p_nombre, 'ACTIVO');
SET p_idDireccion = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_direccion(
    IN p_idDireccion INT,
    IN p_nombre      VARCHAR(100),
    IN p_tipoEstado  VARCHAR(10)
)
BEGIN
UPDATE DIRECCION
SET nombre     = p_nombre,
    tipoEstado = p_tipoEstado
WHERE idDireccion = p_idDireccion;
END$$

CREATE PROCEDURE sp_eliminar_direccion(
    IN p_idDireccion INT
)
BEGIN
UPDATE DIRECCION
SET tipoEstado = 'INACTIVO'
WHERE idDireccion = p_idDireccion;
END$$

CREATE PROCEDURE sp_listar_direcciones()
BEGIN
SELECT idDireccion, nombre, tipoEstado
FROM DIRECCION
WHERE tipoEstado = 'ACTIVO'
ORDER BY nombre;
END$$

CREATE PROCEDURE sp_obtener_direccion_por_id(
    IN p_idDireccion INT
)
BEGIN
SELECT idDireccion, nombre, tipoEstado
FROM DIRECCION
WHERE idDireccion = p_idDireccion;
END$$

CREATE PROCEDURE sp_insertar_oficina(
    OUT p_idOficina         INT,
    IN  p_nombre            VARCHAR(100),
    IN  p_telefonoAnexo     VARCHAR(10),
    IN  p_sitioWebUrl       VARCHAR(200),
    IN  p_correoElectronico VARCHAR(100)
)
BEGIN
INSERT INTO OFICINA (nombre, telefonoAnexo, sitioWebUrl, correoElectronico, tipoEstado)
VALUES (p_nombre, p_telefonoAnexo, p_sitioWebUrl, p_correoElectronico, 'ACTIVO');
SET p_idOficina = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_oficina(
    IN p_idOficina         INT,
    IN p_nombre            VARCHAR(100),
    IN p_telefonoAnexo     VARCHAR(10),
    IN p_sitioWebUrl       VARCHAR(200),
    IN p_correoElectronico VARCHAR(100),
    IN p_tipoEstado        VARCHAR(10)
)
BEGIN
    DECLARE v_espacios INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;
    IF NOT EXISTS (SELECT 1 FROM OFICINA WHERE idOficina = p_idOficina FOR UPDATE) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'La oficina no existe';
    END IF;
    IF p_tipoEstado = 'INACTIVO' THEN
        SELECT COUNT(*) INTO v_espacios FROM ESPACIO
         WHERE idOficina = p_idOficina AND estado <> 'DE_BAJA';
        IF v_espacios > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No se puede inactivar la oficina: tiene espacios activos a su cargo';
        END IF;
    END IF;
    UPDATE OFICINA
       SET nombre            = p_nombre,
           telefonoAnexo     = p_telefonoAnexo,
           sitioWebUrl       = p_sitioWebUrl,
           correoElectronico = p_correoElectronico,
           tipoEstado        = p_tipoEstado
     WHERE idOficina = p_idOficina;
    COMMIT;
END$$

CREATE PROCEDURE sp_eliminar_oficina(
    IN p_idOficina INT
)
BEGIN
    DECLARE v_espacios INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;
    IF NOT EXISTS (SELECT 1 FROM OFICINA WHERE idOficina = p_idOficina FOR UPDATE) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'La oficina no existe';
    END IF;
    SELECT COUNT(*) INTO v_espacios FROM ESPACIO
     WHERE idOficina = p_idOficina AND estado <> 'DE_BAJA';
    IF v_espacios > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede dar de baja la oficina: tiene espacios activos a su cargo';
    END IF;
    UPDATE OFICINA SET tipoEstado = 'INACTIVO' WHERE idOficina = p_idOficina;
    COMMIT;
END$$

CREATE PROCEDURE sp_listar_oficinas()
BEGIN
SELECT idOficina, nombre, telefonoAnexo, sitioWebUrl, correoElectronico, tipoEstado
FROM OFICINA
WHERE tipoEstado = 'ACTIVO'
ORDER BY nombre;
END$$

CREATE PROCEDURE sp_obtener_oficina_por_id(
    IN p_idOficina INT
)
BEGIN
SELECT idOficina, nombre, telefonoAnexo, sitioWebUrl, correoElectronico, tipoEstado
FROM OFICINA
WHERE idOficina = p_idOficina;
END$$

CREATE PROCEDURE sp_asignar_oficina_a_direccion(
    IN p_idDireccion INT,
    IN p_idOficina   INT
)
BEGIN
    INSERT IGNORE INTO DIRECCION_OFICINA (idDireccion, idOficina)
    VALUES (p_idDireccion, p_idOficina);
END$$

CREATE PROCEDURE sp_retirar_oficina_de_direccion(
    IN p_idDireccion INT,
    IN p_idOficina   INT
)
BEGIN
DELETE FROM DIRECCION_OFICINA
WHERE idDireccion = p_idDireccion
  AND idOficina   = p_idOficina;
END$$

CREATE PROCEDURE sp_listar_oficinas_por_direccion(
    IN p_idDireccion INT
)
BEGIN
SELECT o.idOficina, o.nombre, o.telefonoAnexo, o.sitioWebUrl, o.correoElectronico, o.tipoEstado
FROM OFICINA o
         JOIN DIRECCION_OFICINA dof ON dof.idOficina = o.idOficina
WHERE dof.idDireccion = p_idDireccion
  AND o.tipoEstado = 'ACTIVO'
ORDER BY o.nombre;
END$$

CREATE PROCEDURE sp_insertar_espacio(
    OUT p_idEspacio      INT,
    IN  p_nombre         VARCHAR(100),
    IN  p_tipoEspacio    VARCHAR(50),
    IN  p_ubicacion      VARCHAR(150),
    IN  p_capacidadMaxima INT,
    IN  p_idOficina      INT,
    IN  p_estado         VARCHAR(50)
)
BEGIN
INSERT INTO ESPACIO (nombre, tipoEspacio, ubicacion, capacidadMaxima, idOficina, estado)
VALUES (p_nombre, p_tipoEspacio, p_ubicacion, p_capacidadMaxima, p_idOficina, p_estado);
SET p_idEspacio = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_espacio(
    IN p_idEspacio       INT,
    IN p_nombre          VARCHAR(100),
    IN p_tipoEspacio     VARCHAR(50),
    IN p_ubicacion       VARCHAR(150),
    IN p_capacidadMaxima INT,
    IN p_idOficina       INT,
    IN p_estado          VARCHAR(50)
)
BEGIN
UPDATE ESPACIO
SET nombre          = p_nombre,
    tipoEspacio     = p_tipoEspacio,
    ubicacion       = p_ubicacion,
    capacidadMaxima = p_capacidadMaxima,
    idOficina       = p_idOficina,
    estado          = p_estado
WHERE idEspacio = p_idEspacio;
END$$

CREATE PROCEDURE sp_eliminar_espacio(
    IN p_idEspacio INT
)
BEGIN
UPDATE ESPACIO SET estado = 'DE_BAJA' WHERE idEspacio = p_idEspacio;
END$$

CREATE PROCEDURE sp_listar_espacios()
BEGIN
SELECT * FROM ESPACIO WHERE estado != 'DE_BAJA';
END$$

CREATE PROCEDURE sp_obtener_espacio_por_id(
    IN p_idEspacio INT
)
BEGIN
SELECT * FROM ESPACIO WHERE idEspacio = p_idEspacio;
END$$

CREATE PROCEDURE sp_listar_espacios_disponibles()
BEGIN
SELECT * FROM ESPACIO WHERE estado = 'DISPONIBLE';
END$$

CREATE PROCEDURE sp_insertar_item_inventario(
    OUT p_idItem   INT,
    IN  p_idEspacio INT,
    IN  p_nombre   VARCHAR(80),
    IN  p_cantidad INT
)
BEGIN
    DECLARE v_idArticulo INT DEFAULT NULL;

SELECT idArticulo INTO v_idArticulo FROM ARTICULO WHERE nombre = p_nombre;

IF v_idArticulo IS NULL THEN
        INSERT INTO ARTICULO (nombre) VALUES (p_nombre);
        SET v_idArticulo = LAST_INSERT_ID();
END IF;

INSERT INTO ITEM_INVENTARIO (idEspacio, idArticulo, cantidad)
VALUES (p_idEspacio, v_idArticulo, p_cantidad);
SET p_idItem = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_item_inventario(
    IN p_idItem    INT,
    IN p_nombre    VARCHAR(80),
    IN p_cantidad  INT
)
BEGIN
    DECLARE v_idArticulo INT DEFAULT NULL;

SELECT idArticulo INTO v_idArticulo FROM ARTICULO WHERE nombre = p_nombre;

IF v_idArticulo IS NULL THEN
        INSERT INTO ARTICULO (nombre) VALUES (p_nombre);
        SET v_idArticulo = LAST_INSERT_ID();
END IF;

UPDATE ITEM_INVENTARIO
SET idArticulo = v_idArticulo,
    cantidad   = p_cantidad
WHERE idItem = p_idItem;
END$$

CREATE PROCEDURE sp_eliminar_item_inventario(
    IN p_idItem INT
)
BEGIN
DELETE FROM ITEM_INVENTARIO WHERE idItem = p_idItem;
END$$

CREATE PROCEDURE sp_listar_items_por_espacio(
    IN p_idEspacio INT
)
BEGIN
SELECT i.idItem, i.idEspacio, i.idArticulo, i.cantidad, a.nombre
FROM ITEM_INVENTARIO i
         INNER JOIN ARTICULO a ON i.idArticulo = a.idArticulo
WHERE i.idEspacio = p_idEspacio;
END$$

CREATE PROCEDURE sp_insertar_bloqueo_mantenimiento(
    OUT p_idBloqueo       INT,
    IN  p_idEspacio       INT,
    IN  p_motivo          VARCHAR(200),
    IN  p_fechaHoraInicio DATETIME,
    IN  p_fechaHoraFin    DATETIME,
    IN  p_estado          VARCHAR(50)
)
BEGIN
INSERT INTO BLOQUEO_MANTENIMIENTO (idEspacio, motivo, fechaHoraInicio, fechaHoraFin, estado)
VALUES (p_idEspacio, p_motivo, p_fechaHoraInicio, p_fechaHoraFin, p_estado);
SET p_idBloqueo = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_listar_bloqueos_por_espacio(
    IN p_idEspacio INT
)
BEGIN
SELECT * FROM BLOQUEO_MANTENIMIENTO
WHERE idEspacio = p_idEspacio AND estado = 'ACTIVO';
END$$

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
END$$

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
END$$

CREATE PROCEDURE sp_eliminar_asistente(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
UPDATE ASISTENTE
SET esActivo = 'INACTIVO'
WHERE idAsistente = p_idAsistente;
END$$

CREATE PROCEDURE sp_listar_asistentes()
BEGIN
SELECT a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
       a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
       c.nombre AS categoriaUsuario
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
       c.nombre AS categoriaUsuario
FROM ASISTENTE a
         JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
WHERE a.idAsistente = p_idAsistente;
END$$

CREATE PROCEDURE sp_insertar_organizador(
    IN p_idAsistente      INT UNSIGNED,
    IN p_cargo            VARCHAR(60),
    IN p_telefonoContacto VARCHAR(15),
    IN p_descripcion      VARCHAR(255)
)
BEGIN
INSERT INTO ORGANIZADOR (idAsistente, cargo, telefonoContacto, descripcion, tieneOportunidad)
VALUES (p_idAsistente, p_cargo, p_telefonoContacto, p_descripcion, TRUE);
END$$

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
END$$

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
END$$

CREATE PROCEDURE sp_eliminar_organizador(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
DELETE FROM ORGANIZADOR WHERE idAsistente = p_idAsistente;
END$$

CREATE PROCEDURE sp_listar_organizadores()
BEGIN
SELECT o.idAsistente, o.cargo, o.telefonoContacto, o.descripcion, o.tieneOportunidad,
       a.documentoIdentidad, a.codigoPUCP, a.nombres, a.apellidoPaterno, a.apellidoMaterno,
       a.correoElectronico, a.esActivo, c.nombre AS categoriaUsuario
FROM ORGANIZADOR o
         JOIN ASISTENTE a         ON a.idAsistente        = o.idAsistente
         JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
ORDER BY o.idAsistente;
END$$

CREATE PROCEDURE sp_insertar_administrador(
    IN p_idAsistente INT UNSIGNED,
    IN p_cargo       VARCHAR(60),
    IN p_idOficina   INT UNSIGNED
)
BEGIN
INSERT INTO ADMINISTRADOR (idAsistente, cargo, idOficina)
VALUES (p_idAsistente, p_cargo, p_idOficina);
END$$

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
END$$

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
END$$

CREATE PROCEDURE sp_eliminar_administrador(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
DELETE FROM ADMINISTRADOR WHERE idAsistente = p_idAsistente;
END$$

CREATE PROCEDURE sp_listar_administradores()
BEGIN
SELECT ad.idAsistente, ad.cargo, ad.idOficina,
       a.documentoIdentidad, a.codigoPUCP, a.nombres, a.apellidoPaterno, a.apellidoMaterno,
       a.correoElectronico, a.esActivo, c.nombre AS categoriaUsuario
FROM ADMINISTRADOR ad
         JOIN ASISTENTE a         ON a.idAsistente        = ad.idAsistente
         JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
ORDER BY ad.idAsistente;
END$$

CREATE PROCEDURE sp_insertar_autoridad(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
INSERT INTO AUTORIDAD (idAsistente)
VALUES (p_idAsistente);
END$$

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
END$$

CREATE PROCEDURE sp_eliminar_autoridad(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
DELETE FROM AUTORIDAD WHERE idAsistente = p_idAsistente;
END$$

CREATE PROCEDURE sp_listar_autoridades()
BEGIN
SELECT au.idAsistente,
       a.documentoIdentidad, a.codigoPUCP, a.nombres, a.apellidoPaterno, a.apellidoMaterno,
       a.correoElectronico, a.esActivo, c.nombre AS categoriaUsuario
FROM AUTORIDAD au
         JOIN ASISTENTE a         ON a.idAsistente        = au.idAsistente
         JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
ORDER BY au.idAsistente;
END$$

CREATE PROCEDURE sp_insertar_evento(
    IN p_idEvento         VARCHAR(20),
    IN p_nombre           VARCHAR(150),
    IN p_descripcion      TEXT,
    IN p_tipoEvento       VARCHAR(50),
    IN p_tipoModalidad    VARCHAR(50),
    IN p_tipoEstadoEvento VARCHAR(50),
    IN p_fecha            DATE,
    IN p_horaInicio       TIME,
    IN p_horaFin          TIME,
    IN p_idEspacio        INT UNSIGNED,
    IN p_idOrganizador    INT UNSIGNED
)
BEGIN
INSERT INTO EVENTO (
    idEvento, nombre, descripcion, tipoEvento, tipoModalidad, tipoEstadoEvento,
    fecha, horaInicio, horaFin, idEspacio, idOrganizador
) VALUES (
             p_idEvento, p_nombre, p_descripcion, p_tipoEvento, p_tipoModalidad,
             IFNULL(p_tipoEstadoEvento, 'PENDIENTE'),
             p_fecha, p_horaInicio, p_horaFin, p_idEspacio, p_idOrganizador
         );
END$$

CREATE PROCEDURE sp_modificar_evento(
    IN p_idEvento         VARCHAR(20),
    IN p_nombre           VARCHAR(150),
    IN p_descripcion      TEXT,
    IN p_tipoEvento       VARCHAR(50),
    IN p_tipoModalidad    VARCHAR(50),
    IN p_tipoEstadoEvento VARCHAR(50),
    IN p_fecha            DATE,
    IN p_horaInicio       TIME,
    IN p_horaFin          TIME,
    IN p_idEspacio        INT UNSIGNED,
    IN p_idOrganizador    INT UNSIGNED
)
BEGIN
UPDATE EVENTO
SET nombre           = p_nombre,
    descripcion      = p_descripcion,
    tipoEvento       = p_tipoEvento,
    tipoModalidad    = p_tipoModalidad,
    tipoEstadoEvento = p_tipoEstadoEvento,
    fecha            = p_fecha,
    horaInicio       = p_horaInicio,
    horaFin          = p_horaFin,
    idEspacio        = p_idEspacio,
    idOrganizador    = p_idOrganizador
WHERE idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_eliminar_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
UPDATE EVENTO
SET tipoEstadoEvento = 'CANCELADO'
WHERE idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_cancelar_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
UPDATE EVENTO
SET tipoEstadoEvento = 'CANCELADO'
WHERE idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_reprogramar_evento(
    IN p_idEvento        VARCHAR(20),
    IN p_nuevaFecha      DATE,
    IN p_nuevaHoraInicio TIME,
    IN p_nuevaHoraFin    TIME
)
BEGIN
UPDATE EVENTO
SET fecha            = p_nuevaFecha,
    horaInicio       = p_nuevaHoraInicio,
    horaFin          = p_nuevaHoraFin,
    tipoEstadoEvento = 'PENDIENTE'
WHERE idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_obtener_evento_por_id(
    IN p_idEvento VARCHAR(20)
)
BEGIN
SELECT e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad,
       e.tipoEstadoEvento, e.fecha, e.horaInicio, e.horaFin,
       e.idEspacio, e.idOrganizador,
       COUNT(i.idInscripcion) AS cantidadInscritos
FROM EVENTO e
         LEFT JOIN INSCRIPCION i
                   ON i.idEvento = e.idEvento
                       AND i.estadoInscripcion = 'CONFIRMADA'
WHERE e.idEvento = p_idEvento
GROUP BY e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad,
         e.tipoEstadoEvento, e.fecha, e.horaInicio, e.horaFin, e.idEspacio, e.idOrganizador;
END$$

CREATE PROCEDURE sp_listar_eventos()
BEGIN
SELECT e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad,
       e.tipoEstadoEvento, e.fecha, e.horaInicio, e.horaFin,
       e.idEspacio, e.idOrganizador,
       COUNT(i.idInscripcion) AS cantidadInscritos
FROM EVENTO e
         LEFT JOIN INSCRIPCION i
                   ON i.idEvento = e.idEvento
                       AND i.estadoInscripcion = 'CONFIRMADA'
GROUP BY e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad,
         e.tipoEstadoEvento, e.fecha, e.horaInicio, e.horaFin, e.idEspacio, e.idOrganizador
ORDER BY e.fecha DESC, e.horaInicio ASC;
END$$

CREATE PROCEDURE sp_listar_eventos_por_estado(
    IN p_estado VARCHAR(50)
)
BEGIN
SELECT e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad,
       e.tipoEstadoEvento, e.fecha, e.horaInicio, e.horaFin,
       e.idEspacio, e.idOrganizador,
       COUNT(i.idInscripcion) AS cantidadInscritos
FROM EVENTO e
         LEFT JOIN INSCRIPCION i
                   ON i.idEvento = e.idEvento
                       AND i.estadoInscripcion = 'CONFIRMADA'
WHERE e.tipoEstadoEvento = p_estado
GROUP BY e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad,
         e.tipoEstadoEvento, e.fecha, e.horaInicio, e.horaFin, e.idEspacio, e.idOrganizador
ORDER BY e.fecha ASC, e.horaInicio ASC;
END$$

CREATE PROCEDURE sp_insertar_requisito_evento(
    IN p_idEvento    VARCHAR(20),
    IN p_descripcion VARCHAR(200)
)
BEGIN
INSERT INTO REQUISITO_EVENTO (idEvento, descripcion)
VALUES (p_idEvento, p_descripcion);
END$$

CREATE PROCEDURE sp_listar_requisitos_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
SELECT descripcion
FROM REQUISITO_EVENTO
WHERE idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_eliminar_requisitos_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
DELETE FROM REQUISITO_EVENTO
WHERE idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_insertar_inscripcion(
    IN p_fechaInscripcion  DATETIME,
    IN p_estadoInscripcion VARCHAR(20),
    IN p_idAsistente       INT UNSIGNED,
    IN p_idEvento          VARCHAR(20)
)
BEGIN
INSERT INTO INSCRIPCION (fechaInscripcion, estadoInscripcion, idAsistente, idEvento)
VALUES (p_fechaInscripcion, p_estadoInscripcion, p_idAsistente, p_idEvento);

SELECT * FROM INSCRIPCION WHERE idInscripcion = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_inscripcion(
    IN p_idInscripcion     INT UNSIGNED,
    IN p_estadoInscripcion VARCHAR(20)
)
BEGIN
UPDATE INSCRIPCION
SET estadoInscripcion = p_estadoInscripcion
WHERE idInscripcion = p_idInscripcion;

SELECT * FROM INSCRIPCION WHERE idInscripcion = p_idInscripcion;
END$$

CREATE PROCEDURE sp_cancelar_inscripcion(
    IN p_idInscripcion INT UNSIGNED
)
BEGIN
UPDATE INSCRIPCION
SET estadoInscripcion = 'CANCELADA'
WHERE idInscripcion = p_idInscripcion;
END$$

CREATE PROCEDURE sp_listar_inscripciones_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
SELECT * FROM INSCRIPCION WHERE idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_obtener_inscripcion_por_id(
    IN p_idInscripcion INT UNSIGNED
)
BEGIN
SELECT * FROM INSCRIPCION WHERE idInscripcion = p_idInscripcion;
END$$

CREATE PROCEDURE sp_listar_inscripciones()
BEGIN
SELECT * FROM INSCRIPCION;
END$$

CREATE PROCEDURE sp_eliminar_inscripcion(
    IN p_idInscripcion INT UNSIGNED
)
BEGIN
DELETE FROM INSCRIPCION WHERE idInscripcion = p_idInscripcion;
END$$

CREATE PROCEDURE sp_insertar_notificacion(
    IN p_asunto             VARCHAR(150),
    IN p_mensaje            TEXT,
    IN p_fechaEnvio         DATETIME,
    IN p_estadoNotificacion VARCHAR(20),
    IN p_idDestinatario     INT UNSIGNED,
    IN p_idEvento           VARCHAR(20),
    IN p_rol                VARCHAR(20)
)
BEGIN
INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, rol)
VALUES (p_asunto, p_mensaje, p_fechaEnvio, p_estadoNotificacion, p_idDestinatario, p_idEvento, COALESCE(p_rol, 'ASISTENTE'));

SELECT * FROM NOTIFICACION WHERE idNotificacion = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_notificacion(
    IN p_idNotificacion     INT UNSIGNED,
    IN p_asunto             VARCHAR(150),
    IN p_mensaje            TEXT,
    IN p_estadoNotificacion VARCHAR(20)
)
BEGIN
UPDATE NOTIFICACION
SET asunto             = p_asunto,
    mensaje            = p_mensaje,
    estadoNotificacion = p_estadoNotificacion
WHERE idNotificacion = p_idNotificacion;

SELECT * FROM NOTIFICACION WHERE idNotificacion = p_idNotificacion;
END$$

CREATE PROCEDURE sp_marcar_notificacion_leida(
    IN p_idNotificacion INT UNSIGNED
)
BEGIN
UPDATE NOTIFICACION
SET estadoNotificacion = 'LEIDA'
WHERE idNotificacion = p_idNotificacion;
END$$

CREATE PROCEDURE sp_listar_notificaciones_por_usuario(
    IN p_idDestinatario INT UNSIGNED
)
BEGIN
SELECT * FROM NOTIFICACION WHERE idDestinatario = p_idDestinatario;
END$$

CREATE PROCEDURE sp_obtener_notificacion_por_id(
    IN p_idNotificacion INT UNSIGNED
)
BEGIN
SELECT * FROM NOTIFICACION WHERE idNotificacion = p_idNotificacion;
END$$

CREATE PROCEDURE sp_listar_notificaciones()
BEGIN
SELECT * FROM NOTIFICACION;
END$$

CREATE PROCEDURE sp_eliminar_notificacion(
    IN p_idNotificacion INT UNSIGNED
)
BEGIN
DELETE FROM NOTIFICACION WHERE idNotificacion = p_idNotificacion;
END$$

CREATE PROCEDURE sp_insertar_acta_recepcion(
    IN p_idActa               VARCHAR(30),
    IN p_idEvento             VARCHAR(20),
    IN p_estadoEspacio        VARCHAR(50),
    IN p_observaciones        TEXT,
    IN p_fechaHoraRegistro    DATETIME,
    IN p_mobiliarioCompleto   BOOLEAN,
    IN p_observacionesEntrega TEXT
)
BEGIN
INSERT INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro)
VALUES (p_idActa, 'RECEPCION', p_idEvento, p_estadoEspacio,
        IFNULL(p_observaciones, ''), IFNULL(p_fechaHoraRegistro, NOW()))
    ON DUPLICATE KEY UPDATE
                         estadoEspacio     = p_estadoEspacio,
                         observaciones     = IFNULL(p_observaciones, observaciones),
                         fechaHoraRegistro = IFNULL(p_fechaHoraRegistro, fechaHoraRegistro);

INSERT INTO ACTA_RECEPCION (idActa, mobiliarioCompleto, observacionesEntrega)
VALUES (p_idActa, p_mobiliarioCompleto, p_observacionesEntrega)
    ON DUPLICATE KEY UPDATE
                         mobiliarioCompleto   = p_mobiliarioCompleto,
                         observacionesEntrega = p_observacionesEntrega;
END$$

CREATE PROCEDURE sp_eliminar_acta_recepcion(
    IN p_idActa VARCHAR(30)
)
BEGIN
DELETE FROM ACTA WHERE idActa = p_idActa AND tipoActa = 'RECEPCION';
END$$

CREATE PROCEDURE sp_obtener_acta_recepcion_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
SELECT a.idActa, a.tipoActa, a.idEvento, a.estadoEspacio, a.observaciones,
       a.fechaHoraRegistro, ar.mobiliarioCompleto, ar.observacionesEntrega
FROM ACTA a
         INNER JOIN ACTA_RECEPCION ar ON a.idActa = ar.idActa
WHERE a.idEvento = p_idEvento AND a.tipoActa = 'RECEPCION'
ORDER BY a.fechaHoraRegistro DESC
    LIMIT 1;
END$$

CREATE PROCEDURE sp_obtener_acta_recepcion_por_id(
    IN p_idActa VARCHAR(30)
)
BEGIN
SELECT a.idActa, a.tipoActa, a.idEvento, a.estadoEspacio, a.observaciones,
       a.fechaHoraRegistro, ar.mobiliarioCompleto, ar.observacionesEntrega
FROM ACTA a
         INNER JOIN ACTA_RECEPCION ar ON a.idActa = ar.idActa
WHERE a.idActa = p_idActa;
END$$

CREATE PROCEDURE sp_insertar_acta_salida(
    IN p_idActa                  VARCHAR(30),
    IN p_idEvento                VARCHAR(20),
    IN p_estadoEspacio           VARCHAR(50),
    IN p_observaciones           TEXT,
    IN p_fechaHoraRegistro       DATETIME,
    IN p_estadoEquipamientoFinal VARCHAR(100),
    IN p_huboDanios              BOOLEAN,
    IN p_detalleDanios           TEXT,
    IN p_puntaje                 TINYINT UNSIGNED,
    IN p_vistado                 BOOLEAN
)
BEGIN
    DECLARE v_detalleDanios TEXT;

    IF p_huboDanios = FALSE THEN
        SET v_detalleDanios = NULL;
    ELSEIF p_detalleDanios IS NULL OR TRIM(p_detalleDanios) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Si hubo danios, describa el detalle.';
    ELSE
        SET v_detalleDanios = TRIM(p_detalleDanios);
    END IF;

INSERT INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro)
VALUES (p_idActa, 'SALIDA', p_idEvento, p_estadoEspacio,
        IFNULL(p_observaciones, ''), IFNULL(p_fechaHoraRegistro, NOW()))
    ON DUPLICATE KEY UPDATE
                         estadoEspacio     = p_estadoEspacio,
                         observaciones     = IFNULL(p_observaciones, observaciones),
                         fechaHoraRegistro = IFNULL(p_fechaHoraRegistro, fechaHoraRegistro);

INSERT INTO ACTA_SALIDA (idActa, estadoEquipamientoFinal, huboDanios, detalleDanios, puntaje, vistado)
VALUES (p_idActa, p_estadoEquipamientoFinal, p_huboDanios, v_detalleDanios, p_puntaje, p_vistado)
    ON DUPLICATE KEY UPDATE
                         estadoEquipamientoFinal = p_estadoEquipamientoFinal,
                         huboDanios              = p_huboDanios,
                         detalleDanios           = v_detalleDanios,
                         puntaje                 = p_puntaje,
                         vistado                 = p_vistado;

UPDATE ORGANIZADOR o
    JOIN EVENTO e ON e.idOrganizador = o.idAsistente
    SET o.tieneOportunidad = p_vistado
WHERE e.idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_actualizar_acta_salida(
    IN p_idActa                  VARCHAR(30),
    IN p_estadoEspacio           VARCHAR(50),
    IN p_observaciones           TEXT,
    IN p_estadoEquipamientoFinal VARCHAR(100),
    IN p_huboDanios              BOOLEAN,
    IN p_detalleDanios           TEXT,
    IN p_puntaje                 TINYINT UNSIGNED,
    IN p_vistado                 BOOLEAN
)
BEGIN
    DECLARE v_detalleDanios TEXT;

    IF p_huboDanios = FALSE THEN
        SET v_detalleDanios = NULL;
    ELSEIF p_detalleDanios IS NULL OR TRIM(p_detalleDanios) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Si hubo danios, describa el detalle.';
    ELSE
        SET v_detalleDanios = TRIM(p_detalleDanios);
    END IF;

UPDATE ACTA
SET estadoEspacio = p_estadoEspacio,
    observaciones = IFNULL(p_observaciones, observaciones)
WHERE idActa = p_idActa;

UPDATE ACTA_SALIDA
SET estadoEquipamientoFinal = p_estadoEquipamientoFinal,
    huboDanios              = p_huboDanios,
    detalleDanios           = v_detalleDanios,
    puntaje                 = p_puntaje,
    vistado                 = p_vistado
WHERE idActa = p_idActa;

UPDATE ORGANIZADOR o
    JOIN EVENTO e ON e.idOrganizador = o.idAsistente
    JOIN ACTA a   ON a.idEvento = e.idEvento
    SET o.tieneOportunidad = p_vistado
WHERE a.idActa = p_idActa;
END$$

CREATE PROCEDURE sp_eliminar_acta_salida(
    IN p_idActa VARCHAR(30)
)
BEGIN
DELETE FROM ACTA WHERE idActa = p_idActa AND tipoActa = 'SALIDA';
END$$

CREATE PROCEDURE sp_obtener_acta_salida_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
SELECT a.idActa, a.tipoActa, a.idEvento, a.estadoEspacio, a.observaciones,
       a.fechaHoraRegistro, asl.estadoEquipamientoFinal, asl.huboDanios,
       asl.detalleDanios, asl.puntaje, asl.vistado
FROM ACTA a
         INNER JOIN ACTA_SALIDA asl ON a.idActa = asl.idActa
WHERE a.idEvento = p_idEvento AND a.tipoActa = 'SALIDA'
ORDER BY a.fechaHoraRegistro DESC
    LIMIT 1;
END$$

CREATE PROCEDURE sp_obtener_acta_salida_por_id(
    IN p_idActa VARCHAR(30)
)
BEGIN
SELECT a.idActa, a.tipoActa, a.idEvento, a.estadoEspacio, a.observaciones,
       a.fechaHoraRegistro, asl.estadoEquipamientoFinal, asl.huboDanios,
       asl.detalleDanios, asl.puntaje, asl.vistado
FROM ACTA a
         INNER JOIN ACTA_SALIDA asl ON a.idActa = asl.idActa
WHERE a.idActa = p_idActa;
END$$

CREATE PROCEDURE sp_listar_actas_salida()
BEGIN
SELECT a.idActa, a.tipoActa, a.idEvento, a.estadoEspacio, a.observaciones,
       a.fechaHoraRegistro, asl.estadoEquipamientoFinal, asl.huboDanios,
       asl.detalleDanios, asl.puntaje, asl.vistado
FROM ACTA a
         INNER JOIN ACTA_SALIDA asl ON a.idActa = asl.idActa
ORDER BY a.fechaHoraRegistro DESC;
END$$

CREATE PROCEDURE sp_obtener_rating_organizador(
    IN p_idOrganizador INT
)
BEGIN
SELECT IFNULL(ROUND(AVG(s.puntaje), 2), 5.00) AS rating,
       COUNT(s.idActa)                        AS actasEvaluadas
FROM EVENTO e
         JOIN ACTA a        ON a.idEvento = e.idEvento AND a.tipoActa = 'SALIDA'
         JOIN ACTA_SALIDA s ON s.idActa = a.idActa
WHERE e.idOrganizador = p_idOrganizador;
END$$

CREATE PROCEDURE sp_insertar_aprobacion(
    OUT p_idAprobacion   INT UNSIGNED,
    IN  p_idEvento       VARCHAR(20),
    IN  p_tipoAprobacion VARCHAR(30),
    IN  p_estadoAprobacion VARCHAR(20),
    IN  p_esObligatoria  BOOLEAN,
    IN  p_fechaEmision   DATETIME,
    IN  p_idResponsable  INT UNSIGNED
)
BEGIN
INSERT INTO REGISTRO_APROBACION (
    idEvento, tipoAprobacion, estadoAprobacion, esObligatoria,
    fechaEmision, fechaRespuesta, motivoRechazo, idResponsable
)
VALUES (
           p_idEvento,
           p_tipoAprobacion,
           IFNULL(p_estadoAprobacion, 'PENDIENTE'),
           IFNULL(p_esObligatoria, TRUE),
           IFNULL(p_fechaEmision, NOW()),
           NULL,
           NULL,
           p_idResponsable
       );

SET p_idAprobacion = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_actualizar_estado_aprobacion(
    IN p_idAprobacion   INT UNSIGNED,
    IN p_nuevoEstado    VARCHAR(20),
    IN p_motivoRechazo  TEXT,
    IN p_fechaRespuesta DATETIME
)
BEGIN
    DECLARE v_fechaRespuesta DATETIME;
    DECLARE v_motivoRechazo  TEXT;

    SET v_fechaRespuesta = IFNULL(p_fechaRespuesta, NOW());

    IF p_nuevoEstado = 'APROBADO' THEN
        SET v_motivoRechazo = NULL;
    ELSEIF p_nuevoEstado = 'RECHAZADO' THEN
        SET v_motivoRechazo = IFNULL(p_motivoRechazo, 'Rechazo emitido sin justificacion detallada.');
ELSE
        SET v_fechaRespuesta = NULL;
        SET v_motivoRechazo  = NULL;
END IF;

UPDATE REGISTRO_APROBACION
SET estadoAprobacion = p_nuevoEstado,
    motivoRechazo    = v_motivoRechazo,
    fechaRespuesta   = v_fechaRespuesta
WHERE idAprobacion = p_idAprobacion;
END$$

CREATE PROCEDURE sp_listar_aprobaciones_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
SELECT idAprobacion, idEvento, tipoAprobacion, estadoAprobacion, esObligatoria,
       fechaEmision, fechaRespuesta, motivoRechazo, idResponsable
FROM REGISTRO_APROBACION
WHERE idEvento = p_idEvento
ORDER BY fechaEmision ASC;
END$$

CREATE PROCEDURE sp_obtener_aprobacion_por_id(
    IN p_idAprobacion INT UNSIGNED
)
BEGIN
SELECT idAprobacion, idEvento, tipoAprobacion, estadoAprobacion, esObligatoria,
       fechaEmision, fechaRespuesta, motivoRechazo, idResponsable
FROM REGISTRO_APROBACION
WHERE idAprobacion = p_idAprobacion;
END$$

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
INSERT INTO REGISTRO_AUDITORIA (
    idUsuario, accionRealizada, entidadAfectada, idEntidadAfectada,
    estadoAnterior, estadoNuevo, motivo, fechaHora
)
VALUES (
           IF(p_idUsuario <= 0, NULL, p_idUsuario),
           p_accionRealizada,
           p_entidadAfectada,
           p_idEntidadAfectada,
           p_estadoAnterior,
           p_estadoNuevo,
           p_motivo,
           IFNULL(p_fechaHora, NOW())
       );

SET p_idRegistro = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_listar_auditorias()
BEGIN
SELECT idRegistro, idUsuario, accionRealizada, entidadAfectada, idEntidadAfectada,
       estadoAnterior, estadoNuevo, motivo, fechaHora
FROM REGISTRO_AUDITORIA
ORDER BY fechaHora DESC;
END$$

CREATE PROCEDURE sp_insertar_usuario(
    OUT p_idUsuario   INT,
    IN  p_idAsistente INT
)
BEGIN
INSERT INTO USUARIO (idAsistente) VALUES (p_idAsistente);
SET p_idUsuario = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_registrar_usuario_por_correo(
    OUT p_idUsuario INT,
    IN  p_correo    VARCHAR(100)
)
BEGIN
    DECLARE v_idAsistente INT DEFAULT NULL;

SELECT idAsistente INTO v_idAsistente
FROM ASISTENTE WHERE correoElectronico = p_correo AND esActivo = 'ACTIVO' LIMIT 1;

IF v_idAsistente IS NULL THEN
        SET p_idUsuario = 0;
ELSE
        INSERT IGNORE INTO USUARIO (idAsistente) VALUES (v_idAsistente);
SELECT idUsuario INTO p_idUsuario FROM USUARIO WHERE idAsistente = v_idAsistente;
END IF;
END$$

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

CREATE PROCEDURE sp_eliminar_usuario(
    IN p_idUsuario INT
)
BEGIN
DELETE FROM USUARIO WHERE idUsuario = p_idUsuario;
END$$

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

USE eventia;

INSERT INTO DIRECCION (idDireccion, nombre) VALUES
                                                (1, 'Direccion de Asuntos Estudiantiles'),
                                                (2, 'Direccion de Tecnologias de Informacion');

INSERT INTO OFICINA (idOficina, nombre, telefonoAnexo, sitioWebUrl, correoElectronico) VALUES
                                                                                           (1, 'Oficina de Infraestructura',        '4512', 'https://infraestructura.pucp.edu.pe', 'infraestructura@pucp.edu.pe'),
                                                                                           (2, 'Oficina de Servicios Informaticos', '4630', 'https://dti.pucp.edu.pe',             'serviciosti@pucp.edu.pe');

INSERT INTO DIRECCION_OFICINA (idDireccion, idOficina) VALUES
                                                           (1, 1),
                                                           (2, 2);

INSERT INTO ESPACIO (idEspacio, nombre, tipoEspacio, ubicacion, capacidadMaxima, estado, idOficina) VALUES
                                                                                                        (1, 'Auditorio de Ingenieria',  'AUDITORIO',           'Pabellon V - 1er piso',  120, 'DISPONIBLE', 1),
                                                                                                        (2, 'Laboratorio V-201',        'LABORATORIO',         'Pabellon V - 2do piso',   30, 'DISPONIBLE', 2),
                                                                                                        (3, 'Sala de usos multiples A', 'SALA_USOS_MULTIPLES', 'Complejo Mac Gregor',     60, 'DISPONIBLE', 1),
                                                                                                        (4, 'Aula H-203',               'SALON',               'Pabellon H - 2do piso',   45, 'DISPONIBLE', 1),
                                                                                                        (5, 'Cancha de futbol',         'CANCHA_DEPORTIVA',    'Complejo Polideportivo', 200, 'DISPONIBLE', 1),
                                                                                                        (6, 'Sala de estudio BC-301',   'SALA_ESTUDIO',        'Biblioteca Central',      35, 'DISPONIBLE', 1),
                                                                                                        (7, 'Explanada de Letras',      'AREA_VERDE',          'Frente a Letras',        500, 'DISPONIBLE', 1);

INSERT INTO ARTICULO (idArticulo, nombre) VALUES
                                              (1,  'Proyector multimedia'),   (2,  'Silla apilable'),
                                              (3,  'Computadora de escritorio'), (4, 'Pizarra acrilica'),
                                              (5,  'Microfono inalambrico'),  (6,  'Sistema de sonido'),
                                              (7,  'Pantalla LED'),           (8,  'Ecran de proyeccion'),
                                              (9,  'Laptop de apoyo'),        (10, 'Punto de red cableado'),
                                              (11, 'Butaca'),                 (12, 'Carpeta'),
                                              (13, 'Mesa plegable'),          (14, 'Podio'),
                                              (15, 'Aire acondicionado'),     (16, 'Ventilador de techo'),
                                              (17, 'Extintor'),               (18, 'Senaletica de evacuacion'),
                                              (19, 'Arco de futbol'),         (20, 'Tablero de basquet');

INSERT INTO ITEM_INVENTARIO (idEspacio, idArticulo, cantidad) VALUES
                                                                  (1, 1, 2),  (1, 11, 120), (1, 5, 4),  (1, 14, 1),
                                                                  (2, 3, 30), (2, 1, 1),    (2, 4, 2),  (2, 10, 30),
                                                                  (3, 2, 60), (3, 1, 1),    (3, 13, 15),
                                                                  (4, 12, 45), (4, 4, 1),   (4, 1, 1),
                                                                  (5, 19, 2), (5, 20, 2),   (5, 2, 60),
                                                                  (6, 13, 8), (6, 4, 2),    (6, 10, 10),
                                                                  (7, 2, 100), (7, 6, 1);

INSERT INTO ASISTENTE (idAsistente, documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                       correoElectronico, idCategoriaUsuario) VALUES
                                                                  (1, '70100001', '19950001', 'Rosa',   'Quispe',  'Luna',  'rquispe@pucp.edu.pe',  4),
                                                                  (2, '70100002', '19950002', 'Jorge',  'Paredes', 'Cruz',  'jparedes@pucp.edu.pe', 4),
                                                                  (3, '70100003', '19900003', 'Carlos', 'Mendoza', 'Rios',  'cmendoza@pucp.edu.pe', 2),
                                                                  (4, '70100004', '20210004', 'Lucia',  'Torres',  'Vega',  'a20210004@pucp.edu.pe', 5),
                                                                  (5, '70100005', '20220005', 'Diego',  'Salas',   'Paz',   'a20220005@pucp.edu.pe', 7),
                                                                  (6, '70100006', '20230006', 'Ana',    'Flores',  'Rojas', 'a20230006@pucp.edu.pe', 7),
                                                                  (7, '70100007', '20230007', 'Bruno',  'Diaz',    'Soto',  'a20230007@pucp.edu.pe', 7),
                                                                  (8, '70100008', '20230008', 'Carla',  'Ramos',   'Gil',   'a20230008@pucp.edu.pe', 7);

INSERT INTO ADMINISTRADOR (idAsistente, cargo, idOficina) VALUES
                                                              (1, 'Jefa de Infraestructura',        1),
                                                              (2, 'Coordinador de Laboratorios TI', 2);

INSERT INTO AUTORIDAD (idAsistente) VALUES (3);

INSERT INTO ORGANIZADOR (idAsistente, cargo, telefonoContacto, descripcion, tieneOportunidad) VALUES
                                                                                                  (4, 'Presidenta del Club de Programacion', '987654321', 'Agrupacion estudiantil de la FCI', TRUE),
                                                                                                  (5, 'Estudiante',                          '912345678', 'Estudiante sin permiso de reserva', TRUE);

INSERT INTO EVENTO (idEvento, nombre, descripcion, tipoEvento, tipoModalidad, tipoEstadoEvento,
                    fecha, horaInicio, horaFin, idEspacio, idOrganizador) VALUES
                                                                              ('EV-001', 'Taller de Java con BD', 'Taller practico de JDBC y procedimientos almacenados',
                                                                               'TALLER', 'PRESENCIAL', 'APROBADO',  DATE_ADD(CURDATE(), INTERVAL 10 DAY), '16:00', '18:00', 2, 4),
                                                                              ('EV-002', 'Charla de Inteligencia Artificial', 'Charla introductoria sobre IA generativa',
                                                                               'CHARLA', 'HIBRIDO',    'PENDIENTE', DATE_ADD(CURDATE(), INTERVAL 15 DAY), '11:00', '13:00', 1, 4),
                                                                              ('EV-003', 'Congreso de Ingenieria de Software', 'Ponencias de egresados y empresas',
                                                                               'CONGRESO', 'PRESENCIAL', 'PENDIENTE', DATE_ADD(CURDATE(), INTERVAL 20 DAY), '09:00', '17:00', 1, 4),
                                                                              ('EV-004', 'Hackaton nocturna', 'Competencia de programacion de 12 horas',
                                                                               'HACKATON', 'PRESENCIAL', 'RECHAZADO', DATE_ADD(CURDATE(), INTERVAL 25 DAY), '19:00', '23:59', 3, 4),
                                                                              ('EV-005', 'Feria de clubes estudiantiles', 'Presentacion de las agrupaciones de la facultad',
                                                                               'FERIA', 'PRESENCIAL', 'APROBADO',  DATE_SUB(CURDATE(), INTERVAL 5 DAY),  '10:00', '14:00', 3, 4);

INSERT INTO REQUISITO_EVENTO (idEvento, descripcion) VALUES
                                                         ('EV-001', 'Traer laptop'),
                                                         ('EV-001', 'Conocimientos basicos de SQL'),
                                                         ('EV-003', 'Inscripcion previa obligatoria');

INSERT INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria,
                                 fechaEmision, fechaRespuesta, motivoRechazo, idResponsable) VALUES
                                                                                                 ('EV-001', 'AUTORIDAD',             'APROBADO',  TRUE, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 5 DAY, NULL, 3),
                                                                                                 ('EV-001', 'ADMINISTRADOR_ESPACIO', 'APROBADO',  TRUE, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 4 DAY, NULL, 2),
                                                                                                 ('EV-002', 'AUTORIDAD',             'PENDIENTE', TRUE, NOW() - INTERVAL 1 DAY, NULL, NULL, 3),
                                                                                                 ('EV-003', 'AUTORIDAD',             'APROBADO',  TRUE, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY, NULL, 3),
                                                                                                 ('EV-003', 'ADMINISTRADOR_ESPACIO', 'PENDIENTE', TRUE, NOW() - INTERVAL 2 DAY, NULL, NULL, 1),
                                                                                                 ('EV-004', 'AUTORIDAD',             'RECHAZADO', TRUE, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY,
                                                                                                  'El horario excede el permitido en el campus', 3),
                                                                                                 ('EV-005', 'AUTORIDAD',             'APROBADO',  TRUE, NOW() - INTERVAL 20 DAY, NOW() - INTERVAL 19 DAY, NULL, 3),
                                                                                                 ('EV-005', 'ADMINISTRADOR_ESPACIO', 'APROBADO',  TRUE, NOW() - INTERVAL 19 DAY, NOW() - INTERVAL 18 DAY, NULL, 1);

INSERT INTO INSCRIPCION (idAsistente, idEvento, fechaInscripcion, estadoInscripcion, asistioAlEvento) VALUES
                                                                                                          (6, 'EV-001', NOW() - INTERVAL 3 DAY,  'CONFIRMADA', FALSE),
                                                                                                          (7, 'EV-001', NOW() - INTERVAL 2 DAY,  'CONFIRMADA', FALSE),
                                                                                                          (8, 'EV-001', NOW() - INTERVAL 1 DAY,  'CANCELADA',  FALSE),
                                                                                                          (6, 'EV-005', NOW() - INTERVAL 15 DAY, 'CONFIRMADA', TRUE),
                                                                                                          (8, 'EV-005', NOW() - INTERVAL 14 DAY, 'CONFIRMADA', FALSE);

INSERT INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro) VALUES
                                                                                                   ('REC-EV-005', 'RECEPCION', 'EV-005', 'BUENO',   'Se entrega la sala limpia y ordenada',
                                                                                                    TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '09:45:00')),
                                                                                                   ('SAL-EV-005', 'SALIDA',    'EV-005', 'BUENO',   'Se devolvio a tiempo; una silla con rayones leves',
                                                                                                    TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '14:20:00'));

INSERT INTO ACTA_RECEPCION (idActa, mobiliarioCompleto, observacionesEntrega) VALUES
    ('REC-EV-005', TRUE, 'Proyector y 60 sillas');

INSERT INTO ACTA_SALIDA (idActa, estadoEquipamientoFinal, huboDanios, detalleDanios, puntaje, vistado) VALUES
    ('SAL-EV-005', 'Proyector operativo', TRUE, 'Una silla con rayones leves', 4, TRUE);

INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, rol) VALUES
                                                                                                         ('Evento aprobado',   'Tu evento ''Taller de Java con BD'' fue APROBADO y ya es publico.',
                                                                                                          NOW() - INTERVAL 4 DAY, 'ENVIADA', 4, 'EV-001', 'ORGANIZADOR'),
                                                                                                         ('Evento rechazado',  'Tu evento ''Hackaton nocturna'' fue RECHAZADO. Motivo: El horario excede el permitido en el campus',
                                                                                                          NOW() - INTERVAL 3 DAY, 'ENVIADA', 4, 'EV-004', 'ORGANIZADOR'),
                                                                                                         ('Inscripcion confirmada', 'Te inscribiste en ''Taller de Java con BD''.',
                                                                                                          NOW() - INTERVAL 3 DAY, 'ENVIADA', 6, 'EV-001', 'ASISTENTE'),
                                                                                                         ('Recordatorio', 'Manana es el ''Taller de Java con BD''. Te esperamos en el Laboratorio V-201.',
                                                                                                          NULL, 'PENDIENTE', 7, 'EV-001', 'ASISTENTE');

INSERT INTO REGISTRO_AUDITORIA (idUsuario, accionRealizada, entidadAfectada, idEntidadAfectada,
                                estadoAnterior, estadoNuevo, motivo, fechaHora) VALUES
                                                                                    (NULL, 'SOLICITAR_EVENTO',              'Evento',             0, NULL,        'PENDIENTE', 'Evento EV-001 enviado a la autoridad 3',  NOW() - INTERVAL 6 DAY),
                                                                                    (NULL, 'APROBAR_AUTORIDAD',             'RegistroAprobacion', 1, 'PENDIENTE', 'APROBADO',  'Evento EV-001 aprobado por el asistente 3', NOW() - INTERVAL 5 DAY),
                                                                                    (NULL, 'APROBAR_ADMINISTRADOR_ESPACIO', 'RegistroAprobacion', 2, 'PENDIENTE', 'APROBADO',  'Evento EV-001 aprobado por el asistente 2', NOW() - INTERVAL 4 DAY),
                                                                                    (NULL, 'RECHAZAR_AUTORIDAD',            'RegistroAprobacion', 6, 'PENDIENTE', 'RECHAZADO', 'Evento EV-004: El horario excede el permitido en el campus', NOW() - INTERVAL 3 DAY),
                                                                                    (NULL, 'REGISTRAR_ACTA_SALIDA',         'ActaDeSalida',       0, NULL,        'puntaje=4, vistado=true', 'Acta SAL-EV-005 del evento EV-005', NOW() - INTERVAL 5 DAY);


USE eventia;

DROP PROCEDURE IF EXISTS sp_actualizar_estado_evento;
DROP PROCEDURE IF EXISTS sp_obtener_administrador_de_espacio;
DROP PROCEDURE IF EXISTS sp_eliminar_aprobacion;
DROP PROCEDURE IF EXISTS sp_listar_aprobaciones;

DELIMITER //

CREATE PROCEDURE sp_actualizar_estado_evento(
    IN p_idEvento         VARCHAR(20),
    IN p_tipoEstadoEvento VARCHAR(20)
)
BEGIN
UPDATE EVENTO
SET tipoEstadoEvento = p_tipoEstadoEvento
WHERE idEvento = p_idEvento;
END //

CREATE PROCEDURE sp_obtener_administrador_de_espacio(
    IN p_idEspacio INT
)
BEGIN
SELECT ad.idAsistente
FROM ESPACIO e
         JOIN ADMINISTRADOR ad ON ad.idOficina = e.idOficina
         JOIN ASISTENTE a      ON a.idAsistente = ad.idAsistente
WHERE e.idEspacio = p_idEspacio
  AND a.esActivo = 'ACTIVO'
ORDER BY ad.idAsistente
    LIMIT 1;
END //

CREATE PROCEDURE sp_eliminar_aprobacion(
    IN p_idAprobacion INT
)
BEGIN
DELETE FROM REGISTRO_APROBACION WHERE idAprobacion = p_idAprobacion;
END //

CREATE PROCEDURE sp_listar_aprobaciones()
BEGIN
SELECT idAprobacion, idEvento, tipoAprobacion, estadoAprobacion, esObligatoria,
       fechaEmision, fechaRespuesta, motivoRechazo, idResponsable
FROM REGISTRO_APROBACION
ORDER BY fechaEmision DESC;
END //

DELIMITER ;

USE eventia;
SET NAMES utf8mb4;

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
CALL sp_agregar_columna_si_falta('ASISTENTE', 'rolExterno', 'VARCHAR(20) NULL');
CALL sp_agregar_columna_si_falta('ORGANIZADOR', 'unidad', 'VARCHAR(100) NULL');
CALL sp_agregar_columna_si_falta('DIRECCION', 'idAutoridad', 'INT UNSIGNED NULL');

DROP PROCEDURE IF EXISTS sp_agregar_columna_si_falta;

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

CREATE OR REPLACE VIEW vw_cuenta AS
SELECT a.idAsistente,
       a.codigoPUCP,
       a.correoElectronico,
       a.nombres,
       a.apellidoPaterno,
       a.apellidoMaterno,
       a.documentoIdentidad,
       a.tipoCuenta,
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

CREATE PROCEDURE sp_listar_candidatos_administrador()
BEGIN
    SELECT *
      FROM vw_cuenta
     WHERE esActivo   = 'ACTIVO'
       AND tipoCuenta = 'PERSONA'
       AND categoria <> 'ESTUDIANTE'
     ORDER BY apellidoPaterno, nombres, idAsistente;
END$$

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

CREATE PROCEDURE sp_registrar_acceso(
    IN p_idAsistente INT UNSIGNED
)
BEGIN
    INSERT INTO USUARIO (idAsistente, fechaUltimoAcceso)
    VALUES (p_idAsistente, NOW())
    ON DUPLICATE KEY UPDATE fechaUltimoAcceso = NOW();
END$$

CREATE PROCEDURE sp_actualizar_rol_externo(
    IN p_idAsistente INT UNSIGNED,
    IN p_rolExterno  VARCHAR(20)
)
BEGIN
    UPDATE ASISTENTE SET rolExterno = p_rolExterno WHERE idAsistente = p_idAsistente;
END$$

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

CREATE PROCEDURE sp_insertar_asistente(
    IN p_documentoIdentidad VARCHAR(15),
    IN p_codigoPUCP         VARCHAR(8),
    IN p_nombres            VARCHAR(60),
    IN p_apellidoPaterno    VARCHAR(40),
    IN p_apellidoMaterno    VARCHAR(40),
    IN p_correoElectronico  VARCHAR(100),
    IN p_esActivo           VARCHAR(10),
    IN p_categoriaUsuario   VARCHAR(40),
    IN p_tipoCuenta         VARCHAR(30)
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
                           tipoCuenta)
    VALUES (p_documentoIdentidad, p_codigoPUCP, p_nombres, p_apellidoPaterno,
            p_apellidoMaterno, LOWER(TRIM(p_correoElectronico)), v_estado, v_idCategoria,
            v_tipo);
    SET v_id = LAST_INSERT_ID();

    CALL sp_sincronizar_roles_asistente(v_id);
    SELECT v_id AS idAsistente;
END$$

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
    IN p_tipoCuenta         VARCHAR(30)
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
           tipoCuenta         = COALESCE(v_tipo, tipoCuenta)
     WHERE idAsistente = p_idAsistente;

    CALL sp_sincronizar_roles_asistente(p_idAsistente);
END$$

CREATE PROCEDURE sp_listar_asistentes()
BEGIN
    SELECT a.idAsistente, a.documentoIdentidad, a.codigoPUCP, a.nombres,
           a.apellidoPaterno, a.apellidoMaterno, a.correoElectronico, a.esActivo,
           c.nombre AS categoriaUsuario, a.tipoCuenta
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
           c.nombre AS categoriaUsuario, a.tipoCuenta
      FROM ASISTENTE a
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE a.idAsistente = p_idAsistente;
END$$

DELIMITER ;

DROP FUNCTION IF EXISTS fn_ruta_aprobacion;
DROP FUNCTION IF EXISTS fn_autoridad_puede_aprobar;
DROP FUNCTION IF EXISTS fn_administrador_puede_aprobar;
DROP PROCEDURE IF EXISTS sp_ruta_aprobacion;
DROP PROCEDURE IF EXISTS sp_autoridad_puede_aprobar;
DROP PROCEDURE IF EXISTS sp_administrador_puede_aprobar;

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

USE eventia;
SET NAMES utf8mb4;

INSERT IGNORE INTO ASISTENTE (idAsistente, documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta)
SELECT 9,  '72210958', '20210958', 'Astrid Carolina', 'Serna', 'Garrampie', 'a.serna@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA' FROM CATEGORIA_USUARIO WHERE nombre = 'ESTUDIANTE'
UNION ALL
SELECT 10, '72220401', '20220401', 'Luciana Muriel', 'Pastor', 'Fortún', 'l.pastor@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA' FROM CATEGORIA_USUARIO WHERE nombre = 'ESTUDIANTE'
UNION ALL
SELECT 11, 'ORG-0001', 'ORG00001', 'Círculo de IA PUCP', '', NULL, 'circulo.ia@pucp.edu.pe',
       idCategoriaUsuario, 'ORGANIZACION_ESTUDIANTIL' FROM CATEGORIA_USUARIO WHERE nombre = 'AGRUPACION_ESTUDIANTIL'
UNION ALL
SELECT 12, '42212601', '20212601', 'Antonio Valentino', 'Ramírez', 'Guzmán', 'a.ramirez@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA' FROM CATEGORIA_USUARIO WHERE nombre = 'AUTORIDADES_UNIDAD_ACADEMICA';

INSERT IGNORE INTO ORGANIZADOR (idAsistente, cargo, telefonoContacto, descripcion, tieneOportunidad, unidad) VALUES
    (11, 'Organización estudiantil', NULL, 'Agrupación de IA de Ingeniería Informática', TRUE, 'Círculo de IA PUCP'),
    (12, 'Director de estudios de Derecho', NULL, NULL, TRUE, 'Facultad de Derecho');

CALL sp_sincronizar_roles_asistente(9);
CALL sp_sincronizar_roles_asistente(10);
CALL sp_sincronizar_roles_asistente(11);
CALL sp_sincronizar_roles_asistente(12);

USE eventia;
SET NAMES utf8mb4;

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

USE eventia;

ALTER TABLE ESPACIO MODIFY tipoEspacio
    ENUM('SALON','LABORATORIO','AUDITORIO','CANCHA_DEPORTIVA','SALA_ESTUDIO','SALA_USOS_MULTIPLES','AREA_VERDE') NOT NULL;
ALTER TABLE ESPACIO MODIFY estado
    ENUM('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') NOT NULL DEFAULT 'DISPONIBLE';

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
                     AND TABLE_NAME = p_tabla
                     AND COLUMN_NAME = p_columna) THEN
        SET @ddl = CONCAT('ALTER TABLE ', p_tabla, ' ADD COLUMN ', p_columna, ' ', p_definicion);
PREPARE s FROM @ddl;
EXECUTE s;
DEALLOCATE PREPARE s;
END IF;
END$$
DELIMITER ;

CALL sp_tmp_agregar_columna('ARTICULO', 'categoria', "VARCHAR(50) NOT NULL DEFAULT ''");
CALL sp_tmp_agregar_columna('ARTICULO', 'estado', "ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO'");
CALL sp_tmp_agregar_columna('ITEM_INVENTARIO', 'estado',
    "ENUM('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') NOT NULL DEFAULT 'DISPONIBLE'");

DROP PROCEDURE sp_tmp_agregar_columna;

DROP PROCEDURE IF EXISTS sp_insertar_espacio;
DROP PROCEDURE IF EXISTS sp_modificar_espacio;
DROP PROCEDURE IF EXISTS sp_obtener_espacio_por_id;
DROP PROCEDURE IF EXISTS sp_eliminar_espacio;
DROP PROCEDURE IF EXISTS sp_cambiar_estado_espacio;
DROP PROCEDURE IF EXISTS sp_listar_espacios_filtros;
DROP PROCEDURE IF EXISTS sp_buscar_espacios_disponibles_filtros;
DROP PROCEDURE IF EXISTS sp_buscar_espacios_disponibles;
DROP PROCEDURE IF EXISTS sp_conflictos_espacio;
DROP PROCEDURE IF EXISTS sp_horario_sugerido;
DROP PROCEDURE IF EXISTS sp_insertar_item_inventario;
DROP PROCEDURE IF EXISTS sp_modificar_item_inventario;
DROP PROCEDURE IF EXISTS sp_eliminar_item_inventario;
DROP PROCEDURE IF EXISTS sp_listar_items_por_espacio;
DROP PROCEDURE IF EXISTS sp_insertar_bloqueo_mantenimiento;
DROP PROCEDURE IF EXISTS sp_modificar_bloqueo_mantenimiento;
DROP PROCEDURE IF EXISTS sp_cancelar_bloqueo_mantenimiento;
DROP PROCEDURE IF EXISTS sp_insertar_articulo;
DROP PROCEDURE IF EXISTS sp_modificar_articulo;
DROP PROCEDURE IF EXISTS sp_eliminar_articulo;
DROP PROCEDURE IF EXISTS sp_listar_articulos;
DROP PROCEDURE IF EXISTS sp_obtener_articulo_por_id;
DROP PROCEDURE IF EXISTS sp_buscar_articulos;
DROP PROCEDURE IF EXISTS sp_obtener_item_inventario_por_id;
DROP PROCEDURE IF EXISTS sp_obtener_bloqueo_por_id;

DELIMITER $$

CREATE PROCEDURE sp_insertar_espacio(
    OUT p_idEspacio       INT,
    IN  p_nombre          VARCHAR(100),
    IN  p_tipoEspacio     VARCHAR(50),
    IN  p_ubicacion       VARCHAR(150),
    IN  p_capacidadMaxima INT,
    IN  p_idOficina       INT,
    IN  p_estado          VARCHAR(50)
)
BEGIN
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del espacio es obligatorio';
END IF;
    IF NULLIF(TRIM(p_ubicacion),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La ubicacion es obligatoria';
END IF;
    IF p_tipoEspacio IS NULL OR p_tipoEspacio NOT IN
       ('SALON','LABORATORIO','AUDITORIO','CANCHA_DEPORTIVA','SALA_ESTUDIO','SALA_USOS_MULTIPLES','AREA_VERDE') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tipo de espacio no valido';
END IF;
    IF p_capacidadMaxima IS NULL OR p_capacidadMaxima < 1 OR p_capacidadMaxima > 65535 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La capacidad maxima debe estar entre 1 y 65535';
END IF;
    IF p_idOficina IS NULL
       OR NOT EXISTS (SELECT 1 FROM OFICINA WHERE idOficina = p_idOficina) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La oficina responsable no existe';
END IF;
    IF COALESCE(p_estado,'DISPONIBLE') NOT IN ('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del espacio no valido';
END IF;
    IF EXISTS (SELECT 1 FROM ESPACIO
               WHERE nombre = TRIM(p_nombre) AND ubicacion = TRIM(p_ubicacion)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un espacio con ese nombre en esa ubicacion';
END IF;

INSERT INTO ESPACIO (nombre, tipoEspacio, ubicacion, capacidadMaxima, idOficina, estado)
VALUES (TRIM(p_nombre), p_tipoEspacio, TRIM(p_ubicacion), p_capacidadMaxima, p_idOficina,
        COALESCE(p_estado, 'DISPONIBLE'));
SET p_idEspacio = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_espacio(
    IN p_idEspacio       INT,
    IN p_nombre          VARCHAR(100),
    IN p_tipoEspacio     VARCHAR(50),
    IN p_ubicacion       VARCHAR(150),
    IN p_capacidadMaxima INT,
    IN p_idOficina       INT,
    IN p_estado          VARCHAR(50)
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM ESPACIO WHERE idEspacio = p_idEspacio) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El espacio no existe';
END IF;
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del espacio es obligatorio';
END IF;
    IF NULLIF(TRIM(p_ubicacion),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La ubicacion es obligatoria';
END IF;
    IF p_tipoEspacio IS NULL OR p_tipoEspacio NOT IN
       ('SALON','LABORATORIO','AUDITORIO','CANCHA_DEPORTIVA','SALA_ESTUDIO','SALA_USOS_MULTIPLES','AREA_VERDE') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tipo de espacio no valido';
END IF;
    IF p_capacidadMaxima IS NULL OR p_capacidadMaxima < 1 OR p_capacidadMaxima > 65535 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La capacidad maxima debe estar entre 1 y 65535';
END IF;
    IF p_idOficina IS NULL
       OR NOT EXISTS (SELECT 1 FROM OFICINA WHERE idOficina = p_idOficina) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La oficina responsable no existe';
END IF;
    IF EXISTS (SELECT 1 FROM ESPACIO
               WHERE nombre = TRIM(p_nombre) AND ubicacion = TRIM(p_ubicacion)
                 AND idEspacio <> p_idEspacio) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un espacio con ese nombre en esa ubicacion';
END IF;

UPDATE ESPACIO
SET nombre          = TRIM(p_nombre),
    tipoEspacio     = p_tipoEspacio,
    ubicacion       = TRIM(p_ubicacion),
    capacidadMaxima = p_capacidadMaxima,
    idOficina       = p_idOficina
WHERE idEspacio = p_idEspacio;
END$$

CREATE PROCEDURE sp_obtener_espacio_por_id(IN p_idEspacio INT)
BEGIN
SELECT e.*, o.nombre AS nombreOficina
FROM ESPACIO e
         INNER JOIN OFICINA o ON o.idOficina = e.idOficina
WHERE e.idEspacio = p_idEspacio;
END$$

CREATE PROCEDURE sp_cambiar_estado_espacio(
    IN p_idEspacio INT,
    IN p_estado    VARCHAR(50)
)
BEGIN
    IF p_estado IS NULL OR p_estado NOT IN ('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del espacio no valido';
END IF;
    IF NOT EXISTS (SELECT 1 FROM ESPACIO WHERE idEspacio = p_idEspacio) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El espacio no existe';
END IF;
    IF p_estado = 'DE_BAJA' AND EXISTS (
        SELECT 1 FROM EVENTO
        WHERE idEspacio = p_idEspacio
          AND fecha >= CURDATE()
          AND tipoEstadoEvento IN ('PENDIENTE','APROBADO','REPROGRAMADO')) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede dar de baja: el espacio tiene eventos futuros pendientes o aprobados';
END IF;
UPDATE ESPACIO SET estado = p_estado WHERE idEspacio = p_idEspacio;
END$$

CREATE PROCEDURE sp_eliminar_espacio(IN p_idEspacio INT)
BEGIN
CALL sp_cambiar_estado_espacio(p_idEspacio, 'DE_BAJA');
END$$

CREATE PROCEDURE sp_listar_espacios_filtros(
    IN p_texto       VARCHAR(100),
    IN p_tipo        VARCHAR(50),
    IN p_estado      VARCHAR(50),
    IN p_idOficina   INT,
    IN p_incluirBaja BOOLEAN
)
BEGIN
SELECT e.*, o.nombre AS nombreOficina
FROM ESPACIO e
         INNER JOIN OFICINA o ON o.idOficina = e.idOficina
WHERE (NULLIF(p_texto,'') IS NULL
    OR e.nombre LIKE CONCAT('%', p_texto, '%')
    OR e.ubicacion LIKE CONCAT('%', p_texto, '%'))
  AND (NULLIF(p_tipo,'')   IS NULL OR e.tipoEspacio = p_tipo)
  AND (NULLIF(p_estado,'') IS NULL OR e.estado = p_estado)
  AND (p_idOficina IS NULL OR e.idOficina = p_idOficina)
  AND (COALESCE(p_incluirBaja, FALSE) OR e.estado <> 'DE_BAJA')
ORDER BY e.nombre;
END$$

CREATE PROCEDURE sp_buscar_espacios_disponibles(
    IN p_fecha     DATE,
    IN p_inicio    TIME,
    IN p_fin       TIME,
    IN p_aforo     INT,
    IN p_idOficina INT
)
BEGIN
SELECT e.*, o.nombre AS nombreOficina
FROM ESPACIO e
         INNER JOIN OFICINA o ON o.idOficina = e.idOficina
WHERE e.estado IN ('DISPONIBLE', 'EN_MANTENIMIENTO')
  AND (p_idOficina IS NULL OR e.idOficina = p_idOficina)
  AND (p_aforo IS NULL OR e.capacidadMaxima >= p_aforo)
  AND NOT EXISTS (
    SELECT 1 FROM EVENTO ev
    WHERE ev.idEspacio = e.idEspacio
      AND ev.fecha = p_fecha
      AND ev.tipoEstadoEvento NOT IN ('RECHAZADO','CANCELADO')
      AND ev.horaInicio < p_fin AND p_inicio < ev.horaFin)
  AND NOT EXISTS (
    SELECT 1 FROM BLOQUEO_MANTENIMIENTO bm
    WHERE bm.idEspacio = e.idEspacio
      AND bm.estado = 'ACTIVO'
      AND bm.fechaHoraInicio < TIMESTAMP(p_fecha, p_fin)
        AND TIMESTAMP(p_fecha, p_inicio) < bm.fechaHoraFin)
ORDER BY e.nombre;
END$$

CREATE PROCEDURE sp_conflictos_espacio(
    IN p_idEspacio INT,
    IN p_fecha     DATE,
    IN p_inicio    TIME,
    IN p_fin       TIME,
    IN p_excluir   VARCHAR(20)
)
BEGIN
    SELECT ev.idEvento,
           ev.nombre,
           COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
           ev.horaInicio,
           ev.horaFin,
           CASE 
               WHEN ev.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO') THEN ev.tipoEstadoEvento
               WHEN EXISTS (
                   SELECT 1 FROM SOLICITUD_RESERVA sr2
                   JOIN APROBACION ap ON ap.idAprobacion IN (sr2.idAprobacionAutoridad, sr2.idAprobacionAdmin)
                   WHERE sr2.idEvento = ev.idEvento AND ap.estado = 'APROBADO'
               ) THEN 'APROBADO'
               ELSE ev.tipoEstadoEvento
           END AS estado,
           c.nivelPrioridad
      FROM EVENTO ev
      JOIN ORGANIZADOR org       ON org.idAsistente = ev.idOrganizador
      JOIN ASISTENTE a           ON a.idAsistente = org.idAsistente
      JOIN CATEGORIA_USUARIO c   ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE ev.idEspacio = p_idEspacio
       AND ev.fecha = p_fecha
       AND ev.tipoEstadoEvento NOT IN ('RECHAZADO', 'CANCELADO')
       AND ev.horaInicio < p_fin AND p_inicio < ev.horaFin
       AND (p_excluir IS NULL OR p_excluir = '' OR ev.idEvento <> p_excluir)
     ORDER BY c.nivelPrioridad ASC, ev.horaInicio ASC, ev.idEvento ASC;
END$$


CREATE PROCEDURE sp_horario_sugerido(
    IN p_idEspacio INT,
    IN p_fecha     DATE,
    IN p_inicio    TIME,
    IN p_fin       TIME
)
BEGIN
    DECLARE v_dur TIME;
    SET v_dur = TIMEDIFF(p_fin, p_inicio);

SELECT c.horaInicio
FROM (
         SELECT p_inicio AS horaInicio
         UNION
         SELECT ev.horaFin
         FROM EVENTO ev
         WHERE ev.idEspacio = p_idEspacio AND ev.fecha = p_fecha
           AND ev.tipoEstadoEvento NOT IN ('RECHAZADO','CANCELADO')
           AND ev.horaFin > p_inicio
         UNION
         SELECT TIME(bm.fechaHoraFin)
    FROM BLOQUEO_MANTENIMIENTO bm
WHERE bm.idEspacio = p_idEspacio AND bm.estado = 'ACTIVO'
  AND DATE(bm.fechaHoraFin) = p_fecha
  AND TIME(bm.fechaHoraFin) > p_inicio
    ) c
WHERE ADDTIME(c.horaInicio, v_dur) <= '24:00:00'
  AND NOT EXISTS (
    SELECT 1 FROM EVENTO ev
    WHERE ev.idEspacio = p_idEspacio AND ev.fecha = p_fecha
  AND ev.tipoEstadoEvento NOT IN ('RECHAZADO','CANCELADO')
  AND ev.horaInicio < ADDTIME(c.horaInicio, v_dur) AND c.horaInicio < ev.horaFin)
  AND NOT EXISTS (
    SELECT 1 FROM BLOQUEO_MANTENIMIENTO bm
    WHERE bm.idEspacio = p_idEspacio AND bm.estado = 'ACTIVO'
  AND bm.fechaHoraInicio < TIMESTAMP(p_fecha, ADDTIME(c.horaInicio, v_dur))
  AND TIMESTAMP(p_fecha, c.horaInicio) < bm.fechaHoraFin)
ORDER BY c.horaInicio
    LIMIT 1;
END$$

CREATE PROCEDURE sp_insertar_item_inventario(
    OUT p_idItem    INT,
    IN  p_idEspacio INT,
    IN  p_nombre    VARCHAR(80),
    IN  p_cantidad  INT,
    IN  p_estado    VARCHAR(50)
)
BEGIN
    DECLARE v_idArticulo     INT DEFAULT NULL;
    DECLARE v_estadoArticulo VARCHAR(20) DEFAULT NULL;
    DECLARE v_idItem         INT DEFAULT NULL;

    IF p_cantidad IS NULL OR p_cantidad < 1 OR p_cantidad > 65535 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad debe estar entre 1 y 65535';
END IF;
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;
    IF COALESCE(p_estado,'DISPONIBLE') NOT IN ('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del item no valido';
END IF;
    IF NOT EXISTS (SELECT 1 FROM ESPACIO WHERE idEspacio = p_idEspacio) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El espacio no existe';
END IF;

SELECT idArticulo, estado INTO v_idArticulo, v_estadoArticulo
FROM ARTICULO WHERE nombre = TRIM(p_nombre);

IF v_idArticulo IS NULL THEN
        INSERT INTO ARTICULO (nombre, categoria, estado)
        VALUES (TRIM(p_nombre), 'Sin clasificar', 'ACTIVO');
        SET v_idArticulo = LAST_INSERT_ID();
    ELSEIF v_estadoArticulo = 'INACTIVO' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El articulo esta inactivo en el catalogo';
END IF;

SELECT idItem INTO v_idItem FROM ITEM_INVENTARIO
WHERE idEspacio = p_idEspacio AND idArticulo = v_idArticulo;

IF v_idItem IS NOT NULL THEN
IF (SELECT cantidad FROM ITEM_INVENTARIO WHERE idItem = v_idItem) + p_cantidad > 65535 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad total del articulo en el espacio no puede superar 65535';
END IF;
UPDATE ITEM_INVENTARIO SET cantidad = cantidad + p_cantidad WHERE idItem = v_idItem;
SET p_idItem = v_idItem;
ELSE
        INSERT INTO ITEM_INVENTARIO (idEspacio, idArticulo, cantidad, estado)
        VALUES (p_idEspacio, v_idArticulo, p_cantidad, COALESCE(p_estado,'DISPONIBLE'));
        SET p_idItem = LAST_INSERT_ID();
END IF;
END$$

CREATE PROCEDURE sp_modificar_item_inventario(
    IN p_idItem   INT,
    IN p_nombre   VARCHAR(80),
    IN p_cantidad INT,
    IN p_estado   VARCHAR(50)
)
BEGIN
    DECLARE v_idArticulo     INT DEFAULT NULL;
    DECLARE v_estadoArticulo VARCHAR(20) DEFAULT NULL;
    DECLARE v_idEspacio      INT DEFAULT NULL;

    IF p_cantidad IS NULL OR p_cantidad < 0 OR p_cantidad > 65535 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad debe estar entre 0 y 65535';
END IF;
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;
    IF COALESCE(p_estado,'DISPONIBLE') NOT IN ('DISPONIBLE','EN_MANTENIMIENTO','DANIADO','DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del item no valido';
END IF;

SELECT idEspacio INTO v_idEspacio FROM ITEM_INVENTARIO WHERE idItem = p_idItem;
IF v_idEspacio IS NULL THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El item de inventario no existe';
END IF;

SELECT idArticulo, estado INTO v_idArticulo, v_estadoArticulo
FROM ARTICULO WHERE nombre = TRIM(p_nombre);

IF v_idArticulo IS NULL THEN
        INSERT INTO ARTICULO (nombre, categoria, estado)
        VALUES (TRIM(p_nombre), 'Sin clasificar', 'ACTIVO');
        SET v_idArticulo = LAST_INSERT_ID();
    ELSEIF v_estadoArticulo = 'INACTIVO'
           AND v_idArticulo <> (SELECT idArticulo FROM ITEM_INVENTARIO WHERE idItem = p_idItem) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El articulo esta inactivo en el catalogo';
END IF;

    IF EXISTS (SELECT 1 FROM ITEM_INVENTARIO
               WHERE idEspacio = v_idEspacio AND idArticulo = v_idArticulo AND idItem <> p_idItem) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ese articulo ya esta registrado en el espacio';
END IF;

UPDATE ITEM_INVENTARIO
SET idArticulo = v_idArticulo,
    cantidad   = p_cantidad,
    estado     = COALESCE(p_estado, estado)
WHERE idItem = p_idItem;
END$$

CREATE PROCEDURE sp_eliminar_item_inventario(IN p_idItem INT)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM ITEM_INVENTARIO WHERE idItem = p_idItem) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El item de inventario no existe';
END IF;
DELETE FROM ITEM_INVENTARIO WHERE idItem = p_idItem;
END$$

CREATE PROCEDURE sp_obtener_item_inventario_por_id(IN p_idItem INT)
BEGIN
SELECT i.idItem, i.idEspacio, i.idArticulo, i.cantidad, i.estado, a.nombre
FROM ITEM_INVENTARIO i
         INNER JOIN ARTICULO a ON a.idArticulo = i.idArticulo
WHERE i.idItem = p_idItem;
END$$

CREATE PROCEDURE sp_listar_items_por_espacio(IN p_idEspacio INT)
BEGIN
SELECT i.idItem, i.idEspacio, i.idArticulo, i.cantidad, i.estado, a.nombre
FROM ITEM_INVENTARIO i
         INNER JOIN ARTICULO a ON a.idArticulo = i.idArticulo
WHERE i.idEspacio = p_idEspacio
ORDER BY a.nombre;
END$$

DROP PROCEDURE IF EXISTS sp_cancelar_eventos_por_mantenimiento$$
CREATE PROCEDURE sp_cancelar_eventos_por_mantenimiento(
    IN p_idEspacio INT,
    IN p_inicio    DATETIME,
    IN p_fin       DATETIME,
    IN p_motivo    VARCHAR(200)
)
BEGIN
    DECLARE v_fin            INT DEFAULT 0;
    DECLARE v_idEvento       VARCHAR(20);
    DECLARE v_nombre         VARCHAR(150);
    DECLARE v_idOrganizador  INT UNSIGNED;
    DECLARE v_fechaTxt       VARCHAR(40);
    DECLARE v_espacio        VARCHAR(100);
    DECLARE v_cerca          INT DEFAULT 0;
    DECLARE v_primerEvento   VARCHAR(200) DEFAULT NULL;
    DECLARE v_msg            VARCHAR(500) DEFAULT NULL;
    DECLARE cur CURSOR FOR
        SELECT ev.idEvento, ev.nombre, ev.idOrganizador,
               CONCAT(DATE_FORMAT(ev.fecha, '%d/%m/%Y'), ' ', DATE_FORMAT(ev.horaInicio, '%H:%i'))
          FROM EVENTO ev
         WHERE ev.idEspacio = p_idEspacio
           AND ev.tipoEstadoEvento IN ('PENDIENTE','APROBADO','REPROGRAMADO')
           AND TIMESTAMP(ev.fecha, ev.horaInicio) < p_fin
           AND p_inicio < TIMESTAMP(ev.fecha, ev.horaFin);
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_fin = 1;

    SELECT COUNT(*), MIN(CONCAT(ev.nombre, ' (', DATE_FORMAT(ev.fecha, '%d/%m/%Y'), ')'))
      INTO v_cerca, v_primerEvento
      FROM EVENTO ev
     WHERE ev.idEspacio = p_idEspacio
       AND ev.tipoEstadoEvento IN ('PENDIENTE','APROBADO','REPROGRAMADO')
       AND TIMESTAMP(ev.fecha, ev.horaInicio) < p_fin
       AND p_inicio < TIMESTAMP(ev.fecha, ev.horaFin)
       AND TIMESTAMP(ev.fecha, ev.horaInicio) < NOW() + INTERVAL 48 HOUR;
    IF v_cerca > 0 THEN
        SET v_msg = CONCAT('No se puede programar el mantenimiento: hay ', v_cerca,
                ' evento(s) que empiezan en menos de 48 horas, por ejemplo ', v_primerEvento,
                '. El mantenimiento solo puede cancelar reservas con 48 horas o mas de anticipacion');
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
    END IF;

    SELECT nombre INTO v_espacio FROM ESPACIO WHERE idEspacio = p_idEspacio;

    OPEN cur;
    leer: LOOP
        FETCH cur INTO v_idEvento, v_nombre, v_idOrganizador, v_fechaTxt;
        IF v_fin = 1 THEN LEAVE leer; END IF;

        INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono, rol)
        SELECT 'Evento cancelado por mantenimiento',
               CONCAT('«', v_nombre, '» (', v_fechaTxt, ') se canceló porque el espacio ', v_espacio, ' entra en mantenimiento.'),
               NOW(), 'ENVIADA', i.idAsistente, v_idEvento, CONCAT('eventos/ver/', v_idEvento), 'bi-tools', 'ASISTENTE'
          FROM INSCRIPCION i
         WHERE i.idEvento = v_idEvento
           AND i.idAsistente <> v_idOrganizador
           AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA', 'REPROGRAMADA', 'EN_ESPERA');

        UPDATE EVENTO
           SET tipoEstadoEvento  = 'CANCELADO',
               motivoCancelacion = CONCAT('Espacio en mantenimiento: ', TRIM(p_motivo))
         WHERE idEvento = v_idEvento;
        UPDATE INSCRIPCION SET estadoInscripcion = 'CANCELADA'
         WHERE idEvento = v_idEvento AND estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA', 'REPROGRAMADA', 'EN_ESPERA');
        DELETE FROM REGISTRO_APROBACION WHERE idEvento = v_idEvento AND estadoAprobacion = 'PENDIENTE';

        CALL sp_notificar(v_idOrganizador, 'Tu evento fue cancelado por mantenimiento',
            CONCAT('«', v_nombre, '» (', v_fechaTxt, ') se canceló porque el espacio ', v_espacio,
                   ' entra en mantenimiento. Puedes reprogramarlo en otra fecha u otro espacio.'),
            v_idEvento, CONCAT('eventos/reprogramar/', v_idEvento), 'bi-tools', 'ORGANIZADOR');
    END LOOP;
    CLOSE cur;
END$$

CREATE PROCEDURE sp_insertar_bloqueo_mantenimiento(
    OUT p_idBloqueo       INT,
    IN  p_idEspacio       INT,
    IN  p_motivo          VARCHAR(200),
    IN  p_fechaHoraInicio DATETIME,
    IN  p_fechaHoraFin    DATETIME,
    IN  p_estado          VARCHAR(50)
)
BEGIN
    DECLARE v_conflictos INT DEFAULT 0;
    DECLARE v_primerEvento VARCHAR(200) DEFAULT NULL;
    DECLARE v_msg VARCHAR(500) DEFAULT NULL;
    IF NOT EXISTS (SELECT 1 FROM ESPACIO WHERE idEspacio = p_idEspacio) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El espacio no existe';
END IF;
    IF NULLIF(TRIM(p_motivo),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El motivo del mantenimiento es obligatorio';
END IF;
    IF p_fechaHoraInicio IS NULL OR p_fechaHoraFin IS NULL OR p_fechaHoraFin <= p_fechaHoraInicio THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha fin debe ser posterior a la fecha inicio';
END IF;

    IF COALESCE(p_estado,'ACTIVO') = 'ACTIVO' THEN
        CALL sp_cancelar_eventos_por_mantenimiento(p_idEspacio, p_fechaHoraInicio, p_fechaHoraFin, p_motivo);
    END IF;
    IF COALESCE(p_estado,'ACTIVO') NOT IN ('ACTIVO','INACTIVO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del bloqueo no valido';
END IF;

INSERT INTO BLOQUEO_MANTENIMIENTO (idEspacio, motivo, fechaHoraInicio, fechaHoraFin, estado)
VALUES (p_idEspacio, TRIM(p_motivo), p_fechaHoraInicio, p_fechaHoraFin, COALESCE(p_estado,'ACTIVO'));
SET p_idBloqueo = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_bloqueo_mantenimiento(
    IN p_idBloqueo       INT,
    IN p_motivo          VARCHAR(200),
    IN p_fechaHoraInicio DATETIME,
    IN p_fechaHoraFin    DATETIME
)
BEGIN
    DECLARE v_estado VARCHAR(20) DEFAULT NULL;
    DECLARE v_idEspacio INT DEFAULT NULL;
    DECLARE v_conflictos INT DEFAULT 0;
    DECLARE v_primerEvento VARCHAR(200) DEFAULT NULL;
    DECLARE v_msg VARCHAR(500) DEFAULT NULL;

SELECT estado, idEspacio INTO v_estado, v_idEspacio FROM BLOQUEO_MANTENIMIENTO WHERE idBloqueo = p_idBloqueo;
IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El bloqueo no existe';
END IF;
    IF v_estado = 'INACTIVO' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se puede modificar un bloqueo cancelado';
END IF;
    IF NULLIF(TRIM(p_motivo),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El motivo del mantenimiento es obligatorio';
END IF;
    IF p_fechaHoraInicio IS NULL OR p_fechaHoraFin IS NULL OR p_fechaHoraFin <= p_fechaHoraInicio THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha fin debe ser posterior a la fecha inicio';
END IF;

    CALL sp_cancelar_eventos_por_mantenimiento(v_idEspacio, p_fechaHoraInicio, p_fechaHoraFin, p_motivo);

UPDATE BLOQUEO_MANTENIMIENTO
SET motivo = TRIM(p_motivo), fechaHoraInicio = p_fechaHoraInicio, fechaHoraFin = p_fechaHoraFin
WHERE idBloqueo = p_idBloqueo;
END$$

CREATE PROCEDURE sp_cancelar_bloqueo_mantenimiento(IN p_idBloqueo INT)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM BLOQUEO_MANTENIMIENTO WHERE idBloqueo = p_idBloqueo) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El bloqueo no existe';
END IF;
UPDATE BLOQUEO_MANTENIMIENTO SET estado = 'INACTIVO' WHERE idBloqueo = p_idBloqueo;
END$$

CREATE PROCEDURE sp_obtener_bloqueo_por_id(IN p_idBloqueo INT)
BEGIN
SELECT idBloqueo, idEspacio, motivo, fechaHoraInicio, fechaHoraFin, estado
FROM BLOQUEO_MANTENIMIENTO
WHERE idBloqueo = p_idBloqueo;
END$$

CREATE PROCEDURE sp_insertar_articulo(
    OUT p_idArticulo INT,
    IN  p_nombre     VARCHAR(80),
    IN  p_categoria  VARCHAR(50),
    IN  p_estado     VARCHAR(20)
)
BEGIN
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;
    IF COALESCE(p_estado,'ACTIVO') NOT IN ('ACTIVO','INACTIVO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del articulo no valido';
END IF;
    IF EXISTS (SELECT 1 FROM ARTICULO WHERE nombre = TRIM(p_nombre)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un articulo con ese nombre';
END IF;

INSERT INTO ARTICULO (nombre, categoria, estado)
VALUES (TRIM(p_nombre), COALESCE(TRIM(p_categoria),''), COALESCE(p_estado,'ACTIVO'));
SET p_idArticulo = LAST_INSERT_ID();
END$$

CREATE PROCEDURE sp_modificar_articulo(
    IN p_idArticulo INT,
    IN p_nombre     VARCHAR(80),
    IN p_categoria  VARCHAR(50),
    IN p_estado     VARCHAR(20)
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM ARTICULO WHERE idArticulo = p_idArticulo) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El articulo no existe';
END IF;
    IF NULLIF(TRIM(p_nombre),'') IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del articulo es obligatorio';
END IF;
    IF COALESCE(p_estado,'ACTIVO') NOT IN ('ACTIVO','INACTIVO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado del articulo no valido';
END IF;
    IF EXISTS (SELECT 1 FROM ARTICULO WHERE nombre = TRIM(p_nombre) AND idArticulo <> p_idArticulo) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un articulo con ese nombre';
END IF;

UPDATE ARTICULO
SET nombre = TRIM(p_nombre),
    categoria = COALESCE(TRIM(p_categoria),''),
    estado = COALESCE(p_estado,'ACTIVO')
WHERE idArticulo = p_idArticulo;
END$$

CREATE PROCEDURE sp_eliminar_articulo(IN p_idArticulo INT)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM ARTICULO WHERE idArticulo = p_idArticulo) THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'El articulo no existe';
END IF;
    IF EXISTS (SELECT 1 FROM ITEM_INVENTARIO WHERE idArticulo = p_idArticulo) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede eliminar: el articulo esta en el inventario de algun espacio';
END IF;
DELETE FROM ARTICULO WHERE idArticulo = p_idArticulo;
END$$

CREATE PROCEDURE sp_listar_articulos()
BEGIN
SELECT a.idArticulo, a.nombre, a.categoria, a.estado,
       (SELECT COUNT(DISTINCT ii.idEspacio) FROM ITEM_INVENTARIO ii
        WHERE ii.idArticulo = a.idArticulo) AS espaciosQueLoUsan
FROM ARTICULO a
ORDER BY a.categoria, a.nombre;
END$$

CREATE PROCEDURE sp_obtener_articulo_por_id(IN p_idArticulo INT)
BEGIN
SELECT a.idArticulo, a.nombre, a.categoria, a.estado,
       (SELECT COUNT(DISTINCT ii.idEspacio) FROM ITEM_INVENTARIO ii
        WHERE ii.idArticulo = a.idArticulo) AS espaciosQueLoUsan
FROM ARTICULO a
WHERE a.idArticulo = p_idArticulo;
END$$

CREATE PROCEDURE sp_buscar_articulos(IN p_texto VARCHAR(80))
BEGIN
SELECT a.idArticulo, a.nombre, a.categoria, a.estado,
       (SELECT COUNT(DISTINCT ii.idEspacio) FROM ITEM_INVENTARIO ii
        WHERE ii.idArticulo = a.idArticulo) AS espaciosQueLoUsan
FROM ARTICULO a
WHERE a.estado = 'ACTIVO'
  AND (NULLIF(p_texto,'') IS NULL OR a.nombre LIKE CONCAT('%', p_texto, '%'))
ORDER BY a.nombre
    LIMIT 15;
END$$

DELIMITER ;

UPDATE ARTICULO SET categoria = CASE
                                    WHEN nombre IN ('Proyector multimedia','Microfono inalambrico','Sistema de sonido','Pantalla LED','Ecran de proyeccion') THEN 'Audiovisual'
                                    WHEN nombre IN ('Computadora de escritorio','Laptop de apoyo','Punto de red cableado') THEN 'Tecnologia'
                                    WHEN nombre IN ('Silla apilable','Butaca','Carpeta','Mesa plegable','Podio','Pizarra acrilica') THEN 'Mobiliario'
                                    WHEN nombre IN ('Aire acondicionado','Ventilador de techo') THEN 'Climatizacion'
                                    WHEN nombre IN ('Extintor','Senaletica de evacuacion') THEN 'Seguridad'
                                    WHEN nombre IN ('Arco de futbol','Tablero de basquet') THEN 'Deportes'
                                    ELSE categoria END
WHERE categoria = '';

USE eventia;
SET NAMES utf8mb4;

ALTER TABLE EVENTO
    MODIFY COLUMN tipoEstadoEvento ENUM('PENDIENTE','APROBADO','RECHAZADO','CANCELADO','REPROGRAMADO','TERMINADO')
    NOT NULL DEFAULT 'PENDIENTE';

DROP PROCEDURE IF EXISTS _tmp_i3_agregar_columna;
DELIMITER $$
CREATE PROCEDURE _tmp_i3_agregar_columna(IN p_tabla VARCHAR(64), IN p_columna VARCHAR(64), IN p_definicion VARCHAR(200))
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_tabla AND COLUMN_NAME = p_columna) THEN
        SET @sql_i3 = CONCAT('ALTER TABLE ', p_tabla, ' ADD COLUMN ', p_columna, ' ', p_definicion);
        PREPARE st FROM @sql_i3;
        EXECUTE st;
        DEALLOCATE PREPARE st;
    END IF;
END$$
DELIMITER ;

CALL _tmp_i3_agregar_columna('EVENTO', 'capacidad',         'INT UNSIGNED NOT NULL DEFAULT 50');
CALL _tmp_i3_agregar_columna('EVENTO', 'urlTransmision',    'VARCHAR(255) NULL');
CALL _tmp_i3_agregar_columna('EVENTO', 'motivoCancelacion', 'TEXT NULL');
DROP PROCEDURE IF EXISTS _tmp_i3_agregar_columna;

CREATE TABLE IF NOT EXISTS PONENTE (
    idPonente  INT UNSIGNED NOT NULL AUTO_INCREMENT,
    idEvento   VARCHAR(20)  NOT NULL,
    nombre     VARCHAR(120) NOT NULL,
    afiliacion VARCHAR(150) NULL,
    biografia  TEXT         NULL,
    foto       MEDIUMBLOB   NULL,
    fotoTipo   VARCHAR(40)  NULL,
    PRIMARY KEY (idPonente),
    KEY idx_ponente_evento (idEvento),
    CONSTRAINT fk_ponente_evento FOREIGN KEY (idEvento)
        REFERENCES EVENTO (idEvento) ON DELETE CASCADE
) ENGINE=InnoDB;

DROP FUNCTION IF EXISTS fn_id_asistente;
DROP FUNCTION IF EXISTS fn_id_administrador_espacio;

DROP PROCEDURE IF EXISTS sp_cancelar_evento;
DELIMITER $$
CREATE PROCEDURE sp_cancelar_evento(
    IN p_idEvento         VARCHAR(20),
    IN p_identificador    VARCHAR(100),
    IN p_porAdministrador BOOLEAN,
    IN p_motivo           TEXT
)
BEGIN
    DECLARE v_estado        VARCHAR(20);
    DECLARE v_idOrganizador INT UNSIGNED;
    DECLARE v_idEspacio     INT UNSIGNED;
    DECLARE v_inicio        DATETIME;
    DECLARE v_idUsuario     INT UNSIGNED;
    DECLARE v_inscripciones INT DEFAULT 0;
    DECLARE v_aprobaciones  INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET time_zone = '-05:00';

    IF p_motivo IS NULL OR CHAR_LENGTH(TRIM(p_motivo)) < 5 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Indica el motivo de la cancelación (al menos 5 caracteres).';
    END IF;

    START TRANSACTION;

    SELECT tipoEstadoEvento, idOrganizador, idEspacio, TIMESTAMP(fecha, horaInicio)
      INTO v_estado, v_idOrganizador, v_idEspacio, v_inicio
      FROM EVENTO WHERE idEvento = p_idEvento
       FOR UPDATE;

    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el evento indicado.';
    END IF;
    IF v_estado NOT IN ('PENDIENTE', 'APROBADO', 'REPROGRAMADO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se pueden cancelar eventos pendientes, aprobados o reprogramados.';
    END IF;

    SET v_idUsuario = (SELECT a_x.idAsistente FROM ASISTENTE a_x WHERE a_x.codigoPUCP = TRIM(p_identificador) OR a_x.correoElectronico = TRIM(p_identificador) LIMIT 1);

    IF p_porAdministrador THEN
        IF v_idUsuario IS NULL OR v_idUsuario <> IFNULL((SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = v_idEspacio ORDER BY ad_x.idAsistente LIMIT 1), 0) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el administrador de la oficina dueña del espacio puede cancelar este evento.';
        END IF;
        IF v_inicio < NOW() + INTERVAL 48 HOUR THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El administrador solo puede cancelar con al menos 48 horas de anticipación.';
        END IF;
    ELSE
        IF v_idUsuario IS NULL OR v_idUsuario <> v_idOrganizador THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el organizador del evento puede cancelarlo.';
        END IF;
    END IF;

    UPDATE EVENTO
       SET tipoEstadoEvento  = 'CANCELADO',
           motivoCancelacion = TRIM(p_motivo)
     WHERE idEvento = p_idEvento;

    UPDATE INSCRIPCION
       SET estadoInscripcion = 'CANCELADA'
     WHERE idEvento = p_idEvento
       AND estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA', 'REPROGRAMADA', 'EN_ESPERA');
    SET v_inscripciones = ROW_COUNT();

    DELETE FROM REGISTRO_APROBACION
     WHERE idEvento = p_idEvento AND estadoAprobacion = 'PENDIENTE';
    SET v_aprobaciones = ROW_COUNT();

    COMMIT;

    SELECT v_estado AS estadoAnterior,
           v_inscripciones AS inscripcionesCanceladas,
           v_aprobaciones AS aprobacionesRetiradas;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_reprogramar_evento;
DELIMITER $$
CREATE PROCEDURE sp_reprogramar_evento(
    IN p_idEvento         VARCHAR(20),
    IN p_identificador    VARCHAR(100),
    IN p_porAdministrador BOOLEAN,
    IN p_idEspacio        INT UNSIGNED,
    IN p_fecha            DATE,
    IN p_horaInicio       TIME,
    IN p_horaFin          TIME,
    IN p_motivo           TEXT
)
BEGIN
    DECLARE v_estado        VARCHAR(20);
    DECLARE v_idOrganizador INT UNSIGNED;
    DECLARE v_idEspacioAnt  INT UNSIGNED;
    DECLARE v_capacidad     INT UNSIGNED;
    DECLARE v_idUsuario     INT UNSIGNED;
    DECLARE v_estadoEsp     VARCHAR(20);
    DECLARE v_capMax        INT UNSIGNED;
    DECLARE v_nivel         TINYINT UNSIGNED;
    DECLARE v_inscritos     INT DEFAULT 0;
    DECLARE v_idAdmin       INT UNSIGNED;
    DECLARE v_tipo          VARCHAR(30);
    DECLARE v_ruta          VARCHAR(20);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET time_zone = '-05:00';

    IF p_fecha IS NULL OR p_horaInicio IS NULL OR p_horaFin IS NULL OR p_idEspacio IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Indica el espacio, la fecha y el horario nuevos.';
    END IF;
    IF p_horaFin <= p_horaInicio THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La hora de fin debe ser posterior a la hora de inicio.';
    END IF;
    IF TIME_TO_SEC(TIMEDIFF(p_horaFin, p_horaInicio)) > 14400 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La reserva puede durar como máximo 4 horas.';
    END IF;
    IF TIMESTAMP(p_fecha, p_horaInicio) <= NOW() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La nueva fecha y hora deben ser posteriores a este momento.';
    END IF;
    IF p_motivo IS NULL OR CHAR_LENGTH(TRIM(p_motivo)) < 5 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Indica el motivo de la reprogramación (al menos 5 caracteres).';
    END IF;

    START TRANSACTION;

    SELECT tipoEstadoEvento, idOrganizador, idEspacio, capacidad
      INTO v_estado, v_idOrganizador, v_idEspacioAnt, v_capacidad
      FROM EVENTO WHERE idEvento = p_idEvento
       FOR UPDATE;

    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el evento indicado.';
    END IF;
    IF v_estado NOT IN ('APROBADO', 'REPROGRAMADO', 'CANCELADO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se reprograman eventos aprobados, reprogramados o cancelados. Si sigue pendiente, edita la solicitud.';
    END IF;

    SET v_idUsuario = (SELECT a_x.idAsistente FROM ASISTENTE a_x WHERE a_x.codigoPUCP = TRIM(p_identificador) OR a_x.correoElectronico = TRIM(p_identificador) LIMIT 1);
    IF p_porAdministrador THEN
        IF v_idUsuario IS NULL OR v_idUsuario <> IFNULL((SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = v_idEspacioAnt ORDER BY ad_x.idAsistente LIMIT 1), 0) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el administrador de la oficina dueña del espacio puede reprogramar este evento.';
        END IF;
    ELSEIF v_idUsuario IS NULL OR v_idUsuario <> v_idOrganizador THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el organizador del evento puede reprogramarlo.';
    END IF;

    SELECT estado, capacidadMaxima INTO v_estadoEsp, v_capMax
      FROM ESPACIO WHERE idEspacio = p_idEspacio;
    IF v_estadoEsp IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el espacio indicado.';
    END IF;
    IF v_estadoEsp IN ('DANIADO', 'DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio elegido no está disponible (dañado o dado de baja).';
    END IF;
    IF EXISTS (SELECT 1 FROM BLOQUEO_MANTENIMIENTO b
                WHERE b.idEspacio = p_idEspacio AND b.estado = 'ACTIVO'
                  AND b.fechaHoraInicio < TIMESTAMP(p_fecha, p_horaFin)
                  AND TIMESTAMP(p_fecha, p_horaInicio) < b.fechaHoraFin) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio elegido está bloqueado por mantenimiento en ese horario.';
    END IF;

    SELECT COUNT(*) INTO v_inscritos
      FROM INSCRIPCION WHERE idEvento = p_idEvento AND estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA');
    IF v_inscritos > v_capMax THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio elegido no alcanza para las personas ya inscritas. Elige un espacio más grande.';
    END IF;

    SELECT c.nivelPrioridad INTO v_nivel
      FROM ASISTENTE a JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
     WHERE a.idAsistente = v_idOrganizador;

    SET v_idAdmin = (SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = p_idEspacio ORDER BY ad_x.idAsistente LIMIT 1);
    IF v_idAdmin IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La oficina dueña del nuevo espacio no tiene administrador: nadie podría aprobar la reserva.';
    END IF;

    UPDATE EVENTO
       SET idEspacio        = p_idEspacio,
           fecha            = p_fecha,
           horaInicio       = p_horaInicio,
           horaFin          = p_horaFin,
           capacidad        = LEAST(capacidad, v_capMax),
           tipoEstadoEvento = 'PENDIENTE',
           motivoCancelacion = NULL
     WHERE idEvento = p_idEvento;

    DELETE FROM REGISTRO_APROBACION WHERE idEvento = p_idEvento;
    CALL sp_ruta_aprobacion(v_idOrganizador, p_idEspacio, v_ruta);
    SET v_tipo = IF(v_ruta = 'ADMIN', 'ADMINISTRADOR_ESPACIO', 'AUTORIDAD');
    INSERT INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria, fechaEmision, idResponsable)
    VALUES (p_idEvento, v_tipo, 'PENDIENTE', TRUE, NOW(), IF(v_tipo = 'AUTORIDAD', NULL, v_idAdmin));

    COMMIT;

    SELECT v_estado AS estadoAnterior, v_tipo AS tipoAprobacion;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_cambiar_horario_evento;
DELIMITER $$
CREATE PROCEDURE sp_cambiar_horario_evento(
    IN p_idEvento        VARCHAR(20),
    IN p_nuevaFecha      DATE,
    IN p_nuevaHoraInicio TIME,
    IN p_nuevaHoraFin    TIME
)
BEGIN
    UPDATE EVENTO
       SET fecha            = p_nuevaFecha,
           horaInicio       = p_nuevaHoraInicio,
           horaFin          = p_nuevaHoraFin,
           tipoEstadoEvento = 'PENDIENTE'
     WHERE idEvento = p_idEvento;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_destinatarios_evento;
DELIMITER $$
CREATE PROCEDURE sp_destinatarios_evento(IN p_idEvento VARCHAR(20))
BEGIN
    SELECT e.idOrganizador AS idAsistente, 'ORGANIZADOR' AS rol
      FROM EVENTO e WHERE e.idEvento = p_idEvento
    UNION
    SELECT i.idAsistente, 'INSCRITO'
      FROM INSCRIPCION i
     WHERE i.idEvento = p_idEvento AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA', 'EN_ESPERA')
    UNION
    SELECT (SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = e.idEspacio ORDER BY ad_x.idAsistente LIMIT 1), 'ADMINISTRADOR'
      FROM EVENTO e WHERE e.idEvento = p_idEvento AND (SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = e.idEspacio ORDER BY ad_x.idAsistente LIMIT 1) IS NOT NULL
    UNION
    SELECT au.idAsistente, 'AUTORIDAD'
      FROM AUTORIDAD au JOIN ASISTENTE a ON a.idAsistente = au.idAsistente AND a.esActivo = 'ACTIVO'
     WHERE NOT EXISTS (SELECT 1
                         FROM EVENTO ev
                         JOIN DIRECCION_OFICINA dof ON dof.idOficina = (SELECT es.idOficina FROM ESPACIO es WHERE es.idEspacio = ev.idEspacio)
                         JOIN DIRECCION d ON d.idDireccion = dof.idDireccion
                        WHERE ev.idEvento = p_idEvento AND d.idAutoridad IS NOT NULL)
        OR EXISTS (SELECT 1
                     FROM EVENTO ev
                     JOIN DIRECCION_OFICINA dof ON dof.idOficina = (SELECT es.idOficina FROM ESPACIO es WHERE es.idEspacio = ev.idEspacio)
                     JOIN DIRECCION d ON d.idDireccion = dof.idDireccion
                    WHERE ev.idEvento = p_idEvento AND d.idAutoridad = au.idAsistente);
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_listar_ponentes_evento;
DROP PROCEDURE IF EXISTS sp_obtener_ponente;
DROP PROCEDURE IF EXISTS sp_insertar_ponente;
DROP PROCEDURE IF EXISTS sp_actualizar_ponente;
DROP PROCEDURE IF EXISTS sp_eliminar_ponente;

DELIMITER $$

CREATE PROCEDURE sp_listar_ponentes_evento(IN p_idEvento VARCHAR(20))
BEGIN
    IF NOT EXISTS (SELECT 1 FROM EVENTO WHERE idEvento = p_idEvento) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el evento indicado.';
    END IF;
    SELECT idPonente, idEvento, nombre, afiliacion, biografia, foto, fotoTipo
      FROM PONENTE
     WHERE idEvento = p_idEvento
     ORDER BY nombre;
END$$

CREATE PROCEDURE sp_obtener_ponente(IN p_idPonente INT UNSIGNED)
BEGIN
    SELECT idPonente, idEvento, nombre, afiliacion, biografia, foto, fotoTipo
      FROM PONENTE
     WHERE idPonente = p_idPonente;
END$$

CREATE PROCEDURE sp_insertar_ponente(
    IN p_idEvento   VARCHAR(20),
    IN p_nombre     VARCHAR(120),
    IN p_afiliacion VARCHAR(150),
    IN p_biografia  TEXT,
    IN p_foto       MEDIUMBLOB,
    IN p_fotoTipo   VARCHAR(40)
)
BEGIN
    DECLARE v_estado VARCHAR(20);
    SELECT tipoEstadoEvento INTO v_estado FROM EVENTO WHERE idEvento = p_idEvento;
    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el evento indicado.';
    END IF;
    IF v_estado IN ('RECHAZADO', 'CANCELADO', 'TERMINADO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se pueden agregar ponentes a un evento rechazado, cancelado o terminado.';
    END IF;
    IF p_nombre IS NULL OR TRIM(p_nombre) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingresa el nombre del ponente.';
    END IF;

    INSERT INTO PONENTE (idEvento, nombre, afiliacion, biografia, foto, fotoTipo)
    VALUES (p_idEvento, TRIM(p_nombre), NULLIF(TRIM(p_afiliacion), ''), NULLIF(TRIM(p_biografia), ''),
            p_foto, IF(p_foto IS NULL, NULL, p_fotoTipo));

    SELECT LAST_INSERT_ID() AS idPonente;
END$$

CREATE PROCEDURE sp_actualizar_ponente(
    IN p_idPonente  INT UNSIGNED,
    IN p_nombre     VARCHAR(120),
    IN p_afiliacion VARCHAR(150),
    IN p_biografia  TEXT,
    IN p_foto       MEDIUMBLOB,
    IN p_fotoTipo   VARCHAR(40),
    IN p_quitarFoto BOOLEAN
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM PONENTE WHERE idPonente = p_idPonente) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el ponente indicado.';
    END IF;
    IF p_nombre IS NULL OR TRIM(p_nombre) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingresa el nombre del ponente.';
    END IF;

    UPDATE PONENTE
       SET nombre     = TRIM(p_nombre),
           afiliacion = NULLIF(TRIM(p_afiliacion), ''),
           biografia  = NULLIF(TRIM(p_biografia), ''),
           foto       = CASE WHEN p_quitarFoto THEN NULL WHEN p_foto IS NOT NULL THEN p_foto ELSE foto END,
           fotoTipo   = CASE WHEN p_quitarFoto THEN NULL WHEN p_foto IS NOT NULL THEN p_fotoTipo ELSE fotoTipo END
     WHERE idPonente = p_idPonente;
END$$

CREATE PROCEDURE sp_eliminar_ponente(IN p_idPonente INT UNSIGNED)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM PONENTE WHERE idPonente = p_idPonente) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el ponente indicado.';
    END IF;
    DELETE FROM PONENTE WHERE idPonente = p_idPonente;
END$$

DELIMITER ;

USE eventia;
SET NAMES utf8mb4;

DROP PROCEDURE IF EXISTS sp_listar_espacios_reservables;
DROP PROCEDURE IF EXISTS sp_registrar_solicitud;
DROP PROCEDURE IF EXISTS sp_actualizar_solicitud;
DROP PROCEDURE IF EXISTS sp_listar_solicitudes_organizador;
DROP PROCEDURE IF EXISTS sp_obtener_solicitud;
DROP PROCEDURE IF EXISTS sp_listar_pasos_aprobacion;
DROP PROCEDURE IF EXISTS _sp_i3_validar_reserva;
DROP PROCEDURE IF EXISTS _sp_i3_guardar_requisitos;

DELIMITER $$

CREATE PROCEDURE sp_listar_espacios_reservables(IN p_fecha DATE)
BEGIN
    SELECT e.idEspacio, e.nombre, e.tipoEspacio, e.ubicacion, e.capacidadMaxima, e.estado,
           o.nombre AS oficina,
           EXISTS (SELECT 1 FROM BLOQUEO_MANTENIMIENTO b
                    WHERE b.idEspacio = e.idEspacio AND b.estado = 'ACTIVO' AND p_fecha IS NOT NULL
                      AND DATE(b.fechaHoraInicio) <= p_fecha AND p_fecha <= DATE(b.fechaHoraFin)) AS enMantenimiento,
           (SELECT GROUP_CONCAT(CONCAT(ar.nombre, ' x', ii.cantidad) ORDER BY ar.nombre SEPARATOR '|')
              FROM ITEM_INVENTARIO ii JOIN ARTICULO ar ON ar.idArticulo = ii.idArticulo
             WHERE ii.idEspacio = e.idEspacio AND ii.cantidad > 0) AS inventario
      FROM ESPACIO e
      JOIN OFICINA o ON o.idOficina = e.idOficina
     WHERE e.estado <> 'DE_BAJA'
     ORDER BY e.nombre;
END$$

CREATE PROCEDURE _sp_i3_validar_reserva(
    IN p_idEspacio  INT UNSIGNED,
    IN p_fecha      DATE,
    IN p_horaInicio TIME,
    IN p_horaFin    TIME,
    IN p_capacidad  INT,
    IN p_nombre     VARCHAR(150),
    IN p_descripcion TEXT,
    IN p_modalidad  VARCHAR(20),
    IN p_url        VARCHAR(255)
)
BEGIN
    DECLARE v_estadoEsp VARCHAR(20);
    DECLARE v_capMax    INT UNSIGNED;
    DECLARE v_msg       VARCHAR(255);

    SET time_zone = '-05:00';

    IF p_nombre IS NULL OR TRIM(p_nombre) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingresa el título del evento.';
    END IF;
    IF CHAR_LENGTH(TRIM(p_nombre)) > 150 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El título admite como máximo 150 caracteres.';
    END IF;
    IF p_descripcion IS NULL OR TRIM(p_descripcion) = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingresa una descripción del evento.';
    END IF;
    IF p_horaFin <= p_horaInicio THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La hora de fin debe ser posterior a la hora de inicio.';
    END IF;
    IF TIME_TO_SEC(TIMEDIFF(p_horaFin, p_horaInicio)) > 14400 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La reserva puede durar como máximo 4 horas.';
    END IF;
    IF TIMESTAMP(p_fecha, p_horaInicio) <= NOW() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha y hora del evento deben ser posteriores a este momento.';
    END IF;
    IF p_modalidad IN ('VIRTUAL', 'HIBRIDO') AND (p_url IS NULL OR TRIM(p_url) = '') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Los eventos virtuales o híbridos necesitan la URL de la transmisión.';
    END IF;

    SELECT estado, capacidadMaxima INTO v_estadoEsp, v_capMax FROM ESPACIO WHERE idEspacio = p_idEspacio;
    IF v_estadoEsp IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Selecciona un espacio válido.';
    END IF;
    IF v_estadoEsp <> 'DISPONIBLE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio no está disponible para reservas (en mantenimiento, dañado o dado de baja).';
    END IF;
    IF EXISTS (SELECT 1 FROM BLOQUEO_MANTENIMIENTO b
                WHERE b.idEspacio = p_idEspacio AND b.estado = 'ACTIVO'
                  AND b.fechaHoraInicio < TIMESTAMP(p_fecha, p_horaFin)
                  AND TIMESTAMP(p_fecha, p_horaInicio) < b.fechaHoraFin) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio está bloqueado por mantenimiento en ese horario. Elige otra fecha u otro espacio.';
    END IF;

    IF p_capacidad IS NULL OR p_capacidad < 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La capacidad del evento debe ser mayor que cero.';
    END IF;
    IF p_capacidad > v_capMax THEN
        SET v_msg = CONCAT('La capacidad del evento (', p_capacidad, ') supera la capacidad máxima del espacio (', v_capMax, ' personas).');
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
    END IF;
END$$

CREATE PROCEDURE _sp_i3_guardar_requisitos(IN p_idEvento VARCHAR(20), IN p_requisitos TEXT)
BEGIN
    DECLARE v_resto TEXT;
    DECLARE v_item  VARCHAR(200);
    DECLARE v_pos   INT;

    DELETE FROM REQUISITO_EVENTO WHERE idEvento = p_idEvento;
    SET v_resto = REPLACE(IFNULL(p_requisitos, ''), '\r', '');

    WHILE CHAR_LENGTH(v_resto) > 0 DO
        SET v_pos = LOCATE('\n', v_resto);
        IF v_pos = 0 THEN
            SET v_item = LEFT(TRIM(v_resto), 200);
            SET v_resto = '';
        ELSE
            SET v_item = LEFT(TRIM(SUBSTRING(v_resto, 1, v_pos - 1)), 200);
            SET v_resto = SUBSTRING(v_resto, v_pos + 1);
        END IF;
        IF v_item <> '' THEN
            INSERT IGNORE INTO REQUISITO_EVENTO (idEvento, descripcion) VALUES (p_idEvento, v_item);
        END IF;
    END WHILE;
END$$

CREATE PROCEDURE sp_registrar_solicitud(
    IN p_identificador VARCHAR(100),
    IN p_idEspacio     INT UNSIGNED,
    IN p_fecha         DATE,
    IN p_horaInicio    TIME,
    IN p_horaFin       TIME,
    IN p_capacidad     INT,
    IN p_nombre        VARCHAR(150),
    IN p_descripcion   TEXT,
    IN p_tipoEvento    VARCHAR(20),
    IN p_modalidad     VARCHAR(20),
    IN p_url           VARCHAR(255),
    IN p_requisitos    TEXT
)
BEGIN
    DECLARE v_idOrganizador INT UNSIGNED;
    DECLARE v_esOrganizador BOOLEAN DEFAULT FALSE;
    DECLARE v_puedeReservar BOOLEAN;
    DECLARE v_oportunidad   BOOLEAN;
    DECLARE v_activo        VARCHAR(10);
    DECLARE v_nivel         TINYINT UNSIGNED;
    DECLARE v_idAdmin       INT UNSIGNED;
    DECLARE v_tipo          VARCHAR(30);
    DECLARE v_ruta          VARCHAR(20);
    DECLARE v_idEvento      VARCHAR(20);
    DECLARE v_siguiente     INT UNSIGNED;
    DECLARE v_conflictos    INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET time_zone = '-05:00';

    SET v_idOrganizador = (SELECT a_x.idAsistente FROM ASISTENTE a_x WHERE a_x.codigoPUCP = TRIM(p_identificador) OR a_x.correoElectronico = TRIM(p_identificador) LIMIT 1);
    SELECT (o.idAsistente IS NOT NULL), c.puedeReservar, IFNULL(o.tieneOportunidad, FALSE), a.esActivo, c.nivelPrioridad
      INTO v_esOrganizador, v_puedeReservar, v_oportunidad, v_activo, v_nivel
      FROM ASISTENTE a
      JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
      LEFT JOIN ORGANIZADOR o  ON o.idAsistente = a.idAsistente
     WHERE a.idAsistente = v_idOrganizador;

    IF v_idOrganizador IS NULL OR NOT v_esOrganizador THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo un organizador registrado puede solicitar espacios.';
    END IF;
    IF v_activo <> 'ACTIVO' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tu cuenta está inactiva: no puedes solicitar espacios.';
    END IF;
    IF NOT v_puedeReservar THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tu categoría de usuario no permite reservar espacios.';
    END IF;

    IF EXISTS (SELECT 1 FROM ESPACIO WHERE idEspacio = p_idEspacio AND estado IN ('DANIADO', 'DE_BAJA')) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio elegido no está disponible (dañado o dado de baja).';
    END IF;
    IF EXISTS (SELECT 1 FROM BLOQUEO_MANTENIMIENTO b
                WHERE b.idEspacio = p_idEspacio AND b.estado = 'ACTIVO'
                  AND b.fechaHoraInicio < TIMESTAMP(p_fecha, p_horaFin)
                  AND TIMESTAMP(p_fecha, p_horaInicio) < b.fechaHoraFin) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El espacio está en mantenimiento en esa fecha y horario. Elige otro horario u otro espacio.';
    END IF;
    IF NOT v_oportunidad THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No puedes reservar: tu última acta de salida quedó sin visto bueno.';
    END IF;

    CALL _sp_i3_validar_reserva(p_idEspacio, p_fecha, p_horaInicio, p_horaFin, p_capacidad,
                                p_nombre, p_descripcion, p_modalidad, p_url);

    SET v_idAdmin = (SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = p_idEspacio ORDER BY ad_x.idAsistente LIMIT 1);
    IF v_idAdmin IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La oficina dueña del espacio no tiene administrador: nadie podría aprobar la reserva.';
    END IF;
    CALL sp_ruta_aprobacion(v_idOrganizador, p_idEspacio, v_ruta);
    SET v_tipo = IF(v_ruta = 'ADMIN', 'ADMINISTRADOR_ESPACIO', 'AUTORIDAD');

    START TRANSACTION;

    SELECT IFNULL(MAX(CAST(SUBSTRING(idEvento, 4) AS UNSIGNED)), 0) + 1 INTO v_siguiente
      FROM EVENTO WHERE idEvento REGEXP '^EV-[0-9]+$'
       FOR UPDATE;
    SET v_idEvento = CONCAT('EV-', LPAD(v_siguiente, 3, '0'));

    INSERT INTO EVENTO (idEvento, nombre, descripcion, tipoEvento, tipoModalidad, tipoEstadoEvento,
                        fecha, horaInicio, horaFin, idEspacio, idOrganizador, capacidad, urlTransmision)
    VALUES (v_idEvento, TRIM(p_nombre), p_descripcion, p_tipoEvento, p_modalidad, 'PENDIENTE',
            p_fecha, p_horaInicio, p_horaFin, p_idEspacio, v_idOrganizador, p_capacidad, NULLIF(TRIM(p_url), ''));

    CALL _sp_i3_guardar_requisitos(v_idEvento, p_requisitos);

    INSERT INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria, fechaEmision, idResponsable)
    VALUES (v_idEvento, v_tipo, 'PENDIENTE', TRUE, NOW(), IF(v_tipo = 'AUTORIDAD', NULL, v_idAdmin));

    COMMIT;

    SELECT COUNT(*) INTO v_conflictos
      FROM EVENTO e
     WHERE e.idEspacio = p_idEspacio AND e.fecha = p_fecha AND e.idEvento <> v_idEvento
       AND e.tipoEstadoEvento NOT IN ('RECHAZADO', 'CANCELADO')
       AND p_horaInicio < e.horaFin AND e.horaInicio < p_horaFin;

    SELECT v_idEvento AS idEvento, v_tipo AS tipoAprobacion,
           IF(v_tipo = 'AUTORIDAD', NULL, v_idAdmin) AS idResponsable,
           v_conflictos AS enConflicto;
END$$

CREATE PROCEDURE sp_actualizar_solicitud(
    IN p_idEvento      VARCHAR(20),
    IN p_identificador VARCHAR(100),
    IN p_idEspacio     INT UNSIGNED,
    IN p_fecha         DATE,
    IN p_horaInicio    TIME,
    IN p_horaFin       TIME,
    IN p_capacidad     INT,
    IN p_nombre        VARCHAR(150),
    IN p_descripcion   TEXT,
    IN p_tipoEvento    VARCHAR(20),
    IN p_modalidad     VARCHAR(20),
    IN p_url           VARCHAR(255),
    IN p_requisitos    TEXT
)
BEGIN
    DECLARE v_estado        VARCHAR(20);
    DECLARE v_idOrganizador INT UNSIGNED;
    DECLARE v_idEspacioAnt  INT UNSIGNED;
    DECLARE v_idAdmin       INT UNSIGNED;
    DECLARE v_tipoNuevo     VARCHAR(30);
    DECLARE v_rutaNueva     VARCHAR(20);
    DECLARE v_rutaAnt       VARCHAR(20);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SELECT tipoEstadoEvento, idOrganizador, idEspacio INTO v_estado, v_idOrganizador, v_idEspacioAnt
      FROM EVENTO WHERE idEvento = p_idEvento;
    IF v_estado IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el evento indicado.';
    END IF;
    IF IFNULL((SELECT a_x.idAsistente FROM ASISTENTE a_x WHERE a_x.codigoPUCP = TRIM(p_identificador) OR a_x.correoElectronico = TRIM(p_identificador) LIMIT 1), 0) <> v_idOrganizador THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el organizador del evento puede editar la solicitud.';
    END IF;
    IF v_estado <> 'PENDIENTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se pueden editar solicitudes pendientes. Para un evento aprobado usa Reprogramar.';
    END IF;

    CALL _sp_i3_validar_reserva(p_idEspacio, p_fecha, p_horaInicio, p_horaFin, p_capacidad,
                                p_nombre, p_descripcion, p_modalidad, p_url);

    SET v_idAdmin = (SELECT ad_x.idAsistente FROM ESPACIO e_x JOIN ADMINISTRADOR ad_x ON ad_x.idOficina = e_x.idOficina JOIN ASISTENTE as_x ON as_x.idAsistente = ad_x.idAsistente AND as_x.esActivo = 'ACTIVO' WHERE e_x.idEspacio = p_idEspacio ORDER BY ad_x.idAsistente LIMIT 1);
    IF v_idAdmin IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La oficina dueña del espacio no tiene administrador: nadie podría aprobar la reserva.';
    END IF;

    START TRANSACTION;

    UPDATE EVENTO
       SET nombre         = TRIM(p_nombre),
           descripcion    = p_descripcion,
           tipoEvento     = p_tipoEvento,
           tipoModalidad  = p_modalidad,
           fecha          = p_fecha,
           horaInicio     = p_horaInicio,
           horaFin        = p_horaFin,
           idEspacio      = p_idEspacio,
           capacidad      = p_capacidad,
           urlTransmision = NULLIF(TRIM(p_url), '')
     WHERE idEvento = p_idEvento;

    CALL _sp_i3_guardar_requisitos(p_idEvento, p_requisitos);

    CALL sp_ruta_aprobacion(v_idOrganizador, p_idEspacio, v_rutaNueva);
    CALL sp_ruta_aprobacion(v_idOrganizador, v_idEspacioAnt, v_rutaAnt);
    IF p_idEspacio <> v_idEspacioAnt AND v_rutaNueva <> v_rutaAnt THEN
        SET v_tipoNuevo = IF(v_rutaNueva = 'ADMIN', 'ADMINISTRADOR_ESPACIO', 'AUTORIDAD');
        DELETE FROM REGISTRO_APROBACION WHERE idEvento = p_idEvento;
        INSERT INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria, fechaEmision, idResponsable)
        VALUES (p_idEvento, v_tipoNuevo, 'PENDIENTE', TRUE, NOW(), IF(v_tipoNuevo = 'AUTORIDAD', NULL, v_idAdmin));
    ELSEIF p_idEspacio <> v_idEspacioAnt THEN
        UPDATE REGISTRO_APROBACION
           SET idResponsable = v_idAdmin
         WHERE idEvento = p_idEvento AND tipoAprobacion = 'ADMINISTRADOR_ESPACIO' AND estadoAprobacion = 'PENDIENTE';
    END IF;

    COMMIT;

    SELECT p_idEvento AS idEvento;
END$$

CREATE PROCEDURE sp_listar_solicitudes_organizador(IN p_identificador VARCHAR(100))
BEGIN
    DECLARE v_id INT UNSIGNED;
    SET v_id = (SELECT a_x.idAsistente FROM ASISTENTE a_x WHERE a_x.codigoPUCP = TRIM(p_identificador) OR a_x.correoElectronico = TRIM(p_identificador) LIMIT 1);
    IF v_id IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el usuario indicado.';
    END IF;

    SELECT e.idEvento, e.nombre, e.tipoEvento, e.tipoModalidad, e.tipoEstadoEvento,
           e.fecha, e.horaInicio, e.horaFin, e.capacidad,
           e.idEspacio, es.nombre AS espacio, es.ubicacion,
           (SELECT MIN(r.fechaEmision) FROM REGISTRO_APROBACION r WHERE r.idEvento = e.idEvento) AS fechaSolicitud,
           (SELECT COUNT(*) FROM INSCRIPCION i
             WHERE i.idEvento = e.idEvento AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')) AS inscritos,
           (SELECT COUNT(*) FROM EVENTO x
             WHERE x.idEspacio = e.idEspacio AND x.fecha = e.fecha AND x.idEvento <> e.idEvento
               AND x.tipoEstadoEvento NOT IN ('RECHAZADO', 'CANCELADO')
               AND e.horaInicio < x.horaFin AND x.horaInicio < e.horaFin) AS enConflicto
      FROM EVENTO e
      JOIN ESPACIO es ON es.idEspacio = e.idEspacio
     WHERE e.idOrganizador = v_id
     ORDER BY e.fecha DESC, e.horaInicio DESC;
END$$

CREATE PROCEDURE sp_obtener_solicitud(IN p_idEvento VARCHAR(20))
BEGIN
    SELECT e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad, e.tipoEstadoEvento,
           e.fecha, e.horaInicio, e.horaFin, e.capacidad, e.urlTransmision, e.motivoCancelacion,
           e.idEspacio, es.nombre AS espacio, es.ubicacion, es.capacidadMaxima,
           e.idOrganizador,
           COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
           a.codigoPUCP AS codigoOrganizador, a.correoElectronico AS correoOrganizador,
           (SELECT MIN(r.fechaEmision) FROM REGISTRO_APROBACION r WHERE r.idEvento = e.idEvento) AS fechaSolicitud,
           (SELECT COUNT(*) FROM INSCRIPCION i
             WHERE i.idEvento = e.idEvento AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')) AS inscritos,
           (SELECT COUNT(*) FROM EVENTO x
             WHERE x.idEspacio = e.idEspacio AND x.fecha = e.fecha AND x.idEvento <> e.idEvento
               AND x.tipoEstadoEvento NOT IN ('RECHAZADO', 'CANCELADO')
               AND e.horaInicio < x.horaFin AND x.horaInicio < e.horaFin) AS enConflicto,
           (SELECT GROUP_CONCAT(rq.descripcion ORDER BY rq.descripcion SEPARATOR '\n')
              FROM REQUISITO_EVENTO rq WHERE rq.idEvento = e.idEvento) AS requisitos,
           rec.idActa AS idActaRecepcion, rec.fechaHoraRegistro AS fechaRecepcion, rec.estadoEspacio AS estadoEspacioRecepcion,
           sal.idActa AS idActaSalida, sal.fechaHoraRegistro AS fechaSalida,
           ss.puntaje, ss.vistado, ss.huboDanios, ss.detalleDanios
      FROM EVENTO e
      JOIN ESPACIO es          ON es.idEspacio = e.idEspacio
      JOIN ASISTENTE a         ON a.idAsistente = e.idOrganizador
      LEFT JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
      LEFT JOIN ACTA rec       ON rec.idEvento = e.idEvento AND rec.tipoActa = 'RECEPCION'
      LEFT JOIN ACTA sal       ON sal.idEvento = e.idEvento AND sal.tipoActa = 'SALIDA'
      LEFT JOIN ACTA_SALIDA ss ON ss.idActa = sal.idActa
     WHERE e.idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_listar_pasos_aprobacion(IN p_idEvento VARCHAR(20))
BEGIN
    SELECT r.idAprobacion, r.tipoAprobacion, r.estadoAprobacion, r.fechaEmision, r.fechaRespuesta,
           r.motivoRechazo, r.idResponsable,
           IF(a.idAsistente IS NULL, NULL, CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS responsable
      FROM REGISTRO_APROBACION r
      LEFT JOIN ASISTENTE a ON a.idAsistente = r.idResponsable
     WHERE r.idEvento = p_idEvento
     ORDER BY FIELD(r.tipoAprobacion, 'AUTORIDAD', 'ADMINISTRADOR_ESPACIO'), r.fechaEmision;
END$$

DELIMITER ;

USE eventia;

CREATE INDEX idx_aprobacion_tipo_estado ON REGISTRO_APROBACION (tipoAprobacion, estadoAprobacion);
CREATE INDEX idx_aprobacion_evento ON REGISTRO_APROBACION (idEvento);
CREATE INDEX idx_auditoria_entidad ON REGISTRO_AUDITORIA (entidadAfectada, fechaHora);
CREATE INDEX idx_auditoria_usuario_fecha ON REGISTRO_AUDITORIA (idUsuario, fechaHora);

DROP PROCEDURE IF EXISTS sp_listar_aprobaciones;
DROP PROCEDURE IF EXISTS sp_obtener_aprobacion;
DROP PROCEDURE IF EXISTS sp_registrar_decision;
DROP PROCEDURE IF EXISTS sp_historial_organizador;

DELIMITER $$

CREATE PROCEDURE sp_listar_aprobaciones(
    IN p_tipo   VARCHAR(30),
    IN p_estado VARCHAR(30)
)
BEGIN
    SELECT ra.idAprobacion,
           ra.idEvento,
           e.nombre                                                     AS nombreEvento,
           e.tipoEvento,
           e.tipoModalidad,
           e.fecha,
           e.horaInicio,
           e.horaFin,
           e.capacidad                                                  AS aforoEsperado,
           e.descripcion                                                AS descripcionEvento,
           esp.nombre                                                   AS espacio,
           esp.idEspacio,
           o.nombre                                                     AS oficina,
           a.idAsistente                                                AS idOrganizador,
           COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
           c.nombre                                                     AS categoria,
           c.nivelPrioridad,
           COALESCE((
               SELECT ROUND(AVG(actas.puntaje), 1)
               FROM ACTA_SALIDA actas
               JOIN ACTA act ON actas.idActa = act.idActa
               JOIN EVENTO ev ON act.idEvento = ev.idEvento
               WHERE ev.idOrganizador = a.idAsistente
           ), 5.0)                                                      AS ratingOrganizador,
           (SELECT COUNT(actas.idActa)
            FROM ACTA_SALIDA actas
            JOIN ACTA act ON actas.idActa = act.idActa
            JOIN EVENTO ev ON act.idEvento = ev.idEvento
            WHERE ev.idOrganizador = a.idAsistente)                     AS actasEvaluadasOrganizador,
           org.tieneOportunidad,
           ra.tipoAprobacion,
           ra.estadoAprobacion                                          AS estado,
           ra.esObligatoria,
           ra.fechaEmision,
           ra.fechaRespuesta,
           ra.motivoRechazo,
           ra.idResponsable,
           (SELECT CONCAT(resp.nombres, ' ', resp.apellidoPaterno)
            FROM ASISTENTE resp
            WHERE resp.idAsistente = ra.idResponsable)                 AS responsable,
           EXISTS(
               SELECT 1
               FROM EVENTO conf
               WHERE conf.idEspacio = e.idEspacio
                 AND conf.fecha = e.fecha
                 AND conf.idEvento <> e.idEvento
                 AND conf.tipoEstadoEvento IN ('APROBADO', 'PENDIENTE')
                 AND conf.horaInicio < e.horaFin
                 AND conf.horaFin > e.horaInicio
           )                                                            AS tieneConflicto
    FROM REGISTRO_APROBACION ra
    JOIN EVENTO e                  ON e.idEvento = ra.idEvento
    JOIN ESPACIO esp               ON esp.idEspacio = e.idEspacio
    LEFT JOIN OFICINA o            ON o.idOficina = esp.idOficina
    JOIN ASISTENTE a               ON a.idAsistente = e.idOrganizador
    JOIN CATEGORIA_USUARIO c       ON c.idCategoriaUsuario = a.idCategoriaUsuario
    JOIN ORGANIZADOR org           ON org.idAsistente = a.idAsistente
    WHERE (p_tipo IS NULL OR p_tipo = '' OR ra.tipoAprobacion = p_tipo)
      AND (p_estado IS NULL OR p_estado = '' OR ra.estadoAprobacion = p_estado)
    ORDER BY c.nivelPrioridad ASC, ra.fechaEmision ASC;
END$$

CREATE PROCEDURE sp_obtener_aprobacion(
    IN p_idAprobacion INT UNSIGNED
)
BEGIN
    SELECT ra.idAprobacion,
           ra.idEvento,
           e.nombre                                                     AS nombreEvento,
           e.tipoEvento,
           e.tipoModalidad,
           e.fecha,
           e.horaInicio,
           e.horaFin,
           e.capacidad                                                  AS aforoEsperado,
           e.descripcion                                                AS descripcionEvento,
           esp.nombre                                                   AS espacio,
           esp.idEspacio,
           o.nombre                                                     AS oficina,
           a.idAsistente                                                AS idOrganizador,
           COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
           c.nombre                                                     AS categoria,
           c.nivelPrioridad,
           COALESCE((
               SELECT ROUND(AVG(actas.puntaje), 1)
               FROM ACTA_SALIDA actas
               JOIN ACTA act ON actas.idActa = act.idActa
               JOIN EVENTO ev ON act.idEvento = ev.idEvento
               WHERE ev.idOrganizador = a.idAsistente
           ), 5.0)                                                      AS ratingOrganizador,
           (SELECT COUNT(actas.idActa)
            FROM ACTA_SALIDA actas
            JOIN ACTA act ON actas.idActa = act.idActa
            JOIN EVENTO ev ON act.idEvento = ev.idEvento
            WHERE ev.idOrganizador = a.idAsistente)                     AS actasEvaluadasOrganizador,
           org.tieneOportunidad,
           ra.tipoAprobacion,
           ra.estadoAprobacion                                          AS estado,
           ra.esObligatoria,
           ra.fechaEmision,
           ra.fechaRespuesta,
           ra.motivoRechazo,
           ra.idResponsable,
           (SELECT CONCAT(resp.nombres, ' ', resp.apellidoPaterno)
            FROM ASISTENTE resp
            WHERE resp.idAsistente = ra.idResponsable)                 AS responsable,
           EXISTS(
               SELECT 1
               FROM EVENTO conf
               WHERE conf.idEspacio = e.idEspacio
                 AND conf.fecha = e.fecha
                 AND conf.idEvento <> e.idEvento
                 AND conf.tipoEstadoEvento IN ('APROBADO', 'PENDIENTE')
                 AND conf.horaInicio < e.horaFin
                 AND conf.horaFin > e.horaInicio
           )                                                            AS tieneConflicto
    FROM REGISTRO_APROBACION ra
    JOIN EVENTO e                  ON e.idEvento = ra.idEvento
    JOIN ESPACIO esp               ON esp.idEspacio = e.idEspacio
    LEFT JOIN OFICINA o            ON o.idOficina = esp.idOficina
    JOIN ASISTENTE a               ON a.idAsistente = e.idOrganizador
    JOIN CATEGORIA_USUARIO c       ON c.idCategoriaUsuario = a.idCategoriaUsuario
    JOIN ORGANIZADOR org           ON org.idAsistente = a.idAsistente
    WHERE ra.idAprobacion = p_idAprobacion
    LIMIT 1;
END$$

CREATE PROCEDURE sp_registrar_decision(
    IN p_idAprobacion INT UNSIGNED,
    IN p_decision     VARCHAR(20),
    IN p_motivo       TEXT,
    IN p_responsable  INT UNSIGNED
)
BEGIN
    DECLARE v_idEvento VARCHAR(20);
    DECLARE v_tipo     VARCHAR(30);
    DECLARE v_estadoActual VARCHAR(30);
    DECLARE v_idOrganizador INT UNSIGNED;
    DECLARE v_idEspacio     INT UNSIGNED;
    DECLARE v_puede         TINYINT DEFAULT 0;
    DECLARE v_ruta          VARCHAR(20);
    DECLARE v_fechaEv       DATE;
    DECLARE v_inicioEv      TIME;
    DECLARE v_finEv         TIME;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET time_zone = '-05:00';
    START TRANSACTION;

    SELECT idEvento, tipoAprobacion, estadoAprobacion
    INTO v_idEvento, v_tipo, v_estadoActual
    FROM REGISTRO_APROBACION
    WHERE idAprobacion = p_idAprobacion
    FOR UPDATE;

    IF v_idEvento IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe la aprobacion especificada.';
    END IF;

    IF v_estadoActual <> 'PENDIENTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La solicitud ya fue evaluada previamente.';
    END IF;

    SELECT idOrganizador, idEspacio, fecha, horaInicio, horaFin 
      INTO v_idOrganizador, v_idEspacio, v_fechaEv, v_inicioEv, v_finEv 
      FROM EVENTO WHERE idEvento = v_idEvento;

    IF v_tipo = 'AUTORIDAD' THEN
        CALL sp_autoridad_puede_aprobar(p_responsable, v_idEvento, v_puede);
    ELSE
        CALL sp_administrador_puede_aprobar(p_responsable, v_idEvento, v_puede);
    END IF;
    IF v_tipo = 'AUTORIDAD' AND v_puede = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo la Autoridad de la dirección a la que pertenece el espacio puede dar el visto bueno.';
    END IF;
    IF v_tipo = 'ADMINISTRADOR_ESPACIO' AND v_puede = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el administrador de la oficina a cargo del espacio puede aprobar su uso.';
    END IF;

    IF p_decision = 'APROBADO' THEN
        IF EXISTS (
            SELECT 1 FROM EVENTO e2
             WHERE e2.idEspacio = v_idEspacio
               AND e2.idEvento <> v_idEvento
               AND e2.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
               AND e2.fecha = v_fechaEv
               AND e2.horaInicio < v_finEv
               AND v_inicioEv < e2.horaFin
        ) OR (
            v_tipo = 'AUTORIDAD' AND EXISTS (
                SELECT 1 FROM EVENTO e2
                  JOIN REGISTRO_APROBACION ra2 ON ra2.idEvento = e2.idEvento
                 WHERE e2.idEspacio = v_idEspacio
                   AND e2.idEvento <> v_idEvento
                   AND ra2.tipoAprobacion = 'AUTORIDAD'
                   AND ra2.estadoAprobacion = 'APROBADO'
                   AND e2.tipoEstadoEvento NOT IN ('RECHAZADO', 'CANCELADO')
                   AND e2.fecha = v_fechaEv
                   AND e2.horaInicio < v_finEv
                   AND v_inicioEv < e2.horaFin
            )
        ) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Conflicto de horario: ya existe otra solicitud o reserva aprobada para este mismo espacio y horario.';
        END IF;

        UPDATE REGISTRO_APROBACION
        SET estadoAprobacion = 'APROBADO',
            fechaRespuesta   = NOW(),
            idResponsable    = p_responsable,
            motivoRechazo    = NULL
        WHERE idAprobacion = p_idAprobacion;

        CALL sp_ruta_aprobacion(v_idOrganizador, v_idEspacio, v_ruta);
        IF v_tipo = 'AUTORIDAD' AND v_ruta = 'AUTORIDAD' THEN
            UPDATE EVENTO SET tipoEstadoEvento = 'APROBADO' WHERE idEvento = v_idEvento;
            CALL sp_generar_borradores_actas(v_idEvento);
        ELSEIF v_tipo = 'AUTORIDAD' THEN
            INSERT INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria, fechaEmision)
            VALUES (v_idEvento, 'ADMINISTRADOR_ESPACIO', 'PENDIENTE', TRUE, NOW())
            ON DUPLICATE KEY UPDATE
                estadoAprobacion = 'PENDIENTE',
                fechaEmision     = NOW(),
                fechaRespuesta   = NULL,
                idResponsable    = NULL;
        ELSEIF v_tipo = 'ADMINISTRADOR_ESPACIO' THEN
            UPDATE EVENTO
            SET tipoEstadoEvento = 'APROBADO'
            WHERE idEvento = v_idEvento;
            CALL sp_generar_borradores_actas(v_idEvento);
        END IF;

        IF (SELECT tipoEstadoEvento FROM EVENTO WHERE idEvento = v_idEvento) = 'APROBADO' THEN
            UPDATE REGISTRO_APROBACION ra
              JOIN EVENTO e2 ON e2.idEvento = ra.idEvento
               SET ra.estadoAprobacion = 'RECHAZADO',
                   ra.fechaRespuesta   = NOW(),
                   ra.idResponsable    = p_responsable,
                   ra.motivoRechazo    = 'El espacio fue asignado a otra solicitud en conflicto de horario.'
             WHERE ra.estadoAprobacion = 'PENDIENTE'
               AND e2.idEspacio       = v_idEspacio
               AND e2.idEvento       <> v_idEvento
               AND e2.tipoEstadoEvento = 'PENDIENTE'
               AND e2.fecha           = v_fechaEv
               AND e2.horaInicio      < v_finEv
               AND v_inicioEv         < e2.horaFin;

            INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono, rol)
            SELECT 'No fue posible reservar el espacio',
                   CONCAT('«', e2.nombre, '» no obtuvo el espacio: se aprobó otra solicitud en conflicto para el mismo horario. Puedes reprogramarla a otra fecha u horario.'),
                   NOW(), 'ENVIADA', e2.idOrganizador, e2.idEvento,
                   CONCAT('solicitudes/seguimiento/', e2.idEvento), 'bi-x-octagon', 'ORGANIZADOR'
              FROM EVENTO e2
             WHERE e2.idEspacio       = v_idEspacio
               AND e2.idEvento       <> v_idEvento
               AND e2.tipoEstadoEvento = 'PENDIENTE'
               AND e2.fecha           = v_fechaEv
               AND e2.horaInicio      < v_finEv
               AND v_inicioEv         < e2.horaFin;

            UPDATE EVENTO e2
               SET e2.tipoEstadoEvento = 'RECHAZADO'
             WHERE e2.idEspacio       = v_idEspacio
               AND e2.idEvento       <> v_idEvento
               AND e2.tipoEstadoEvento = 'PENDIENTE'
               AND e2.fecha           = v_fechaEv
               AND e2.horaInicio      < v_finEv
               AND v_inicioEv         < e2.horaFin;
        END IF;

    ELSEIF p_decision = 'RECHAZADO' THEN
        IF p_motivo IS NULL OR TRIM(p_motivo) = '' THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El motivo de rechazo es obligatorio.';
        END IF;

        UPDATE REGISTRO_APROBACION
        SET estadoAprobacion = 'RECHAZADO',
            fechaRespuesta   = NOW(),
            idResponsable    = p_responsable,
            motivoRechazo    = TRIM(p_motivo)
        WHERE idAprobacion = p_idAprobacion;

        UPDATE EVENTO
        SET tipoEstadoEvento = 'RECHAZADO'
        WHERE idEvento = v_idEvento;
    ELSE
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Decision invalida. Debe ser APROBADO o RECHAZADO.';
    END IF;

    COMMIT;
END$$

CREATE PROCEDURE sp_historial_organizador(
    IN p_idOrganizador INT UNSIGNED
)
BEGIN
    SET time_zone = '-05:00';

    SELECT a.idAsistente                                                          AS idOrganizador,
           COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS nombre,
           org.cargo,
           a.correoElectronico                                                    AS correo,
           org.descripcion,
           c.nombre                                                               AS categoria,
           c.nivelPrioridad,
           org.tieneOportunidad,
           (SELECT COUNT(*) FROM EVENTO ev WHERE ev.idOrganizador = a.idAsistente) AS eventosOrganizados,
           (SELECT COUNT(*) FROM EVENTO ev
             WHERE ev.idOrganizador = a.idAsistente
               AND ev.tipoEstadoEvento NOT IN ('RECHAZADO', 'CANCELADO', 'PENDIENTE')
               AND (ev.tipoEstadoEvento = 'TERMINADO'
                    OR TIMESTAMP(ev.fecha, ev.horaFin) <= NOW()))                 AS eventosTerminados,
           (SELECT COUNT(actas.idActa)
            FROM ACTA_SALIDA actas
            JOIN ACTA act ON act.idActa = actas.idActa
            JOIN EVENTO ev ON ev.idEvento = act.idEvento
            WHERE ev.idOrganizador = a.idAsistente)                               AS actasEvaluadas,
           (SELECT COUNT(actas.idActa)
            FROM ACTA_SALIDA actas
            JOIN ACTA act ON act.idActa = actas.idActa
            JOIN EVENTO ev ON ev.idEvento = act.idEvento
            WHERE ev.idOrganizador = a.idAsistente
              AND actas.huboDanios = TRUE)                                        AS incidentesRegistrados,
           COALESCE((
               SELECT ROUND(AVG(actas.puntaje), 1)
               FROM ACTA_SALIDA actas
               JOIN ACTA act ON actas.idActa = act.idActa
               JOIN EVENTO ev ON act.idEvento = ev.idEvento
               WHERE ev.idOrganizador = a.idAsistente
           ), 5.0)                                                                AS ratingTotal
    FROM ASISTENTE a
    JOIN ORGANIZADOR org     ON org.idAsistente = a.idAsistente
    JOIN CATEGORIA_USUARIO c ON c.idCategoriaUsuario = a.idCategoriaUsuario
    WHERE a.idAsistente = p_idOrganizador
    LIMIT 1;

    SELECT e.idEvento,
           e.nombre                                                               AS nombreEvento,
           e.tipoEvento,
           e.tipoModalidad,
           e.tipoEstadoEvento                                                     AS estado,
           e.fecha,
           e.horaInicio,
           e.horaFin,
           esp.nombre                                                             AS espacio,
           act.idActa,
           actas.puntaje,
           actas.huboDanios,
           actas.detalleDanios,
           actas.estadoEquipamientoFinal,
           act.observaciones                                                      AS comentarios
    FROM EVENTO e
    JOIN ESPACIO esp                  ON esp.idEspacio = e.idEspacio
    LEFT JOIN ACTA act                ON act.idEvento = e.idEvento AND act.tipoActa = 'SALIDA'
    LEFT JOIN ACTA_SALIDA actas       ON actas.idActa = act.idActa
    WHERE e.idOrganizador = p_idOrganizador
    ORDER BY e.fecha DESC, e.horaInicio DESC;
END$$

DELIMITER ;

USE eventia;

ALTER TABLE EVENTO
    MODIFY COLUMN tipoEstadoEvento ENUM('PENDIENTE','APROBADO','RECHAZADO','CANCELADO','REPROGRAMADO','TERMINADO')
    NOT NULL DEFAULT 'PENDIENTE';

DROP PROCEDURE IF EXISTS _tmp_agregar_capacidad;
DELIMITER $$
CREATE PROCEDURE _tmp_agregar_capacidad()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'EVENTO' AND COLUMN_NAME = 'capacidad'
    ) THEN
        ALTER TABLE EVENTO ADD COLUMN capacidad INT UNSIGNED NOT NULL DEFAULT 50;
    END IF;
END$$
DELIMITER ;
CALL _tmp_agregar_capacidad();
DROP PROCEDURE IF EXISTS _tmp_agregar_capacidad;

CREATE TABLE IF NOT EXISTS ENCUESTA (
    idEncuesta          INT UNSIGNED NOT NULL AUTO_INCREMENT,
    idInscripcion       INT UNSIGNED NOT NULL,
    puntajeContenido    TINYINT UNSIGNED NOT NULL,
    puntajePonentes     TINYINT UNSIGNED NOT NULL,
    puntajeOrganizacion TINYINT UNSIGNED NOT NULL,
    puntajeEspacio      TINYINT UNSIGNED NOT NULL,
    comentario          TEXT NULL,
    fechaRegistro       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (idEncuesta),
    UNIQUE KEY uq_encuesta_inscripcion (idInscripcion),
    CONSTRAINT fk_encuesta_inscripcion FOREIGN KEY (idInscripcion)
        REFERENCES INSCRIPCION (idInscripcion) ON DELETE CASCADE,
    CONSTRAINT chk_encuesta_contenido CHECK (puntajeContenido BETWEEN 1 AND 5),
    CONSTRAINT chk_encuesta_ponentes CHECK (puntajePonentes BETWEEN 1 AND 5),
    CONSTRAINT chk_encuesta_organizacion CHECK (puntajeOrganizacion BETWEEN 1 AND 5),
    CONSTRAINT chk_encuesta_espacio CHECK (puntajeEspacio BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP PROCEDURE IF EXISTS _tmp_agregar_uq_inscripcion;
DELIMITER $$
CREATE PROCEDURE _tmp_agregar_uq_inscripcion()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'INSCRIPCION' AND INDEX_NAME = 'uq_inscripcion_persona_evento'
    ) THEN
        ALTER TABLE INSCRIPCION ADD UNIQUE KEY uq_inscripcion_persona_evento (idAsistente, idEvento);
    END IF;
END$$
DELIMITER ;
CALL _tmp_agregar_uq_inscripcion();
DROP PROCEDURE IF EXISTS _tmp_agregar_uq_inscripcion;


DROP PROCEDURE IF EXISTS sp_panel_eventos;
DELIMITER $$
CREATE PROCEDURE sp_panel_eventos(
    IN p_estado VARCHAR(20)
)
BEGIN
    SELECT 
        e.idEvento,
        e.nombre,
        e.descripcion,
        e.tipoEvento,
        e.tipoModalidad,
        e.tipoEstadoEvento AS estado,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        e.idEspacio,
        esp.nombre AS espacio,
        esp.ubicacion,
        e.idOrganizador,
        COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
        COALESCE(NULLIF(org.unidad, ''), o.nombre, 'Comunidad PUCP') AS facultad,
        COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS capacidad,
        (
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS cantidadInscritos,
        GREATEST(0, CAST(COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS SIGNED) - CAST((
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS SIGNED)) AS vacantesDisponibles
    FROM EVENTO e
    JOIN ESPACIO esp ON esp.idEspacio = e.idEspacio
    JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
    JOIN ASISTENTE a ON a.idAsistente = org.idAsistente
    LEFT JOIN OFICINA o ON o.idOficina = (SELECT MIN(ad.idOficina) FROM ADMINISTRADOR ad WHERE ad.idAsistente = a.idAsistente)
    WHERE (p_estado IS NULL OR p_estado = '' OR e.tipoEstadoEvento = p_estado)
    ORDER BY e.fecha DESC, e.idEvento;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_catalogo_eventos;
DELIMITER $$
CREATE PROCEDURE sp_catalogo_eventos(
    IN p_organizador VARCHAR(100),
    IN p_facultad    VARCHAR(100),
    IN p_lugar       VARCHAR(100),
    IN p_tipo        VARCHAR(20),
    IN p_modalidad   VARCHAR(20),
    IN p_texto       VARCHAR(100)
)
BEGIN
    SELECT 
        e.idEvento,
        e.nombre,
        e.descripcion,
        e.tipoEvento,
        e.tipoModalidad,
        e.tipoEstadoEvento AS estado,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        e.idEspacio,
        esp.nombre AS espacio,
        esp.ubicacion,
        e.idOrganizador,
        COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
        COALESCE(NULLIF(org.unidad, ''), o.nombre, 'Comunidad PUCP') AS facultad,
        COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS capacidad,
        (
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS cantidadInscritos,
        GREATEST(0, CAST(COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS SIGNED) - CAST((
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS SIGNED)) AS vacantesDisponibles
    FROM EVENTO e
    JOIN ESPACIO esp ON esp.idEspacio = e.idEspacio
    JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
    JOIN ASISTENTE a ON a.idAsistente = org.idAsistente
    LEFT JOIN OFICINA o ON o.idOficina = (SELECT MIN(ad.idOficina) FROM ADMINISTRADOR ad WHERE ad.idAsistente = a.idAsistente)
    WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
      AND TIMESTAMP(e.fecha, e.horaInicio) > NOW()
      AND (p_organizador IS NULL OR p_organizador = '' OR
           LOWER(COALESCE(org.unidad, '')) LIKE LOWER(CONCAT('%', p_organizador, '%')) OR
           LOWER(CONCAT(a.nombres, ' ', a.apellidoPaterno)) LIKE LOWER(CONCAT('%', p_organizador, '%')))
      AND (p_facultad IS NULL OR p_facultad = '' OR 
           LOWER(COALESCE(org.unidad, '')) LIKE LOWER(CONCAT('%', p_facultad, '%')) OR
           LOWER(COALESCE(o.nombre, '')) LIKE LOWER(CONCAT('%', p_facultad, '%')))
      AND (p_lugar IS NULL OR p_lugar = '' OR 
           LOWER(esp.nombre) LIKE LOWER(CONCAT('%', p_lugar, '%')) OR
           LOWER(esp.ubicacion) LIKE LOWER(CONCAT('%', p_lugar, '%')))
      AND (p_tipo IS NULL OR p_tipo = '' OR e.tipoEvento = p_tipo)
      AND (p_modalidad IS NULL OR p_modalidad = '' OR e.tipoModalidad = p_modalidad)
      AND (p_texto IS NULL OR p_texto = '' OR 
           LOWER(e.nombre) LIKE LOWER(CONCAT('%', p_texto, '%')) OR 
           LOWER(COALESCE(e.descripcion, '')) LIKE LOWER(CONCAT('%', p_texto, '%')) OR
           LOWER(esp.nombre) LIKE LOWER(CONCAT('%', p_texto, '%')))
    ORDER BY e.fecha ASC, e.horaInicio ASC;
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_obtener_evento_catalogo;
DELIMITER $$
CREATE PROCEDURE sp_obtener_evento_catalogo(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT 
        e.idEvento,
        e.nombre,
        e.descripcion,
        e.tipoEvento,
        e.tipoModalidad,
        e.tipoEstadoEvento AS estado,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        e.idEspacio,
        esp.nombre AS espacio,
        esp.ubicacion,
        e.idOrganizador,
        COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
        COALESCE(NULLIF(org.unidad, ''), o.nombre, 'Comunidad PUCP') AS facultad,
        COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS capacidad,
        (
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS cantidadInscritos,
        GREATEST(0, CAST(COALESCE(e.capacidad, esp.capacidadMaxima, 50) AS SIGNED) - CAST((
            SELECT COUNT(*) 
            FROM INSCRIPCION i 
            WHERE i.idEvento = e.idEvento 
              AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
        ) AS SIGNED)) AS vacantesDisponibles
    FROM EVENTO e
    JOIN ESPACIO esp ON esp.idEspacio = e.idEspacio
    JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
    JOIN ASISTENTE a ON a.idAsistente = org.idAsistente
    LEFT JOIN OFICINA o ON o.idOficina = (SELECT MIN(ad.idOficina) FROM ADMINISTRADOR ad WHERE ad.idAsistente = a.idAsistente)
    WHERE e.idEvento = p_idEvento
      AND e.tipoEstadoEvento NOT IN ('PENDIENTE', 'RECHAZADO');
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_resolver_asistente;
DELIMITER $$
CREATE PROCEDURE sp_resolver_asistente(
    IN  p_identificador VARCHAR(100),
    OUT p_idAsistente   INT UNSIGNED
)
BEGIN
    SELECT idAsistente INTO p_idAsistente
    FROM ASISTENTE
    WHERE codigoPUCP = p_identificador OR LOWER(correoElectronico) = LOWER(p_identificador)
    LIMIT 1;

    IF p_idAsistente IS NULL AND p_identificador REGEXP '^[0-9]+$' THEN
        SELECT idAsistente INTO p_idAsistente
        FROM ASISTENTE
        WHERE idAsistente = CAST(p_identificador AS UNSIGNED)
        LIMIT 1;
    END IF;
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_inscribir_evento;
DELIMITER $$
CREATE PROCEDURE sp_inscribir_evento(
    IN  p_identificador VARCHAR(100),
    IN  p_idEvento      VARCHAR(20),
    OUT p_idInscripcion INT UNSIGNED,
    OUT p_mensajeAviso  VARCHAR(255)
)
BEGIN
    DECLARE v_idAsistente INT UNSIGNED;
    DECLARE v_capacidad INT UNSIGNED;
    DECLARE v_inscritos INT UNSIGNED;
    DECLARE v_fecha DATE;
    DECLARE v_horaInicio TIME;
    DECLARE v_horaFin TIME;
    DECLARE v_idExistente INT UNSIGNED;
    DECLARE v_estadoExistente VARCHAR(20);
    DECLARE v_eventoCruce VARCHAR(150);
    DECLARE v_nombreEvento VARCHAR(150);
    DECLARE v_enEspera TINYINT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET p_mensajeAviso = NULL;

    CALL sp_resolver_asistente(p_identificador, v_idAsistente);
    IF v_idAsistente IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Usuario o asistente no encontrado en el sistema.';
    END IF;

    START TRANSACTION;

    SELECT COALESCE(capacidad, 50), fecha, horaInicio, horaFin, nombre
    INTO v_capacidad, v_fecha, v_horaInicio, v_horaFin, v_nombreEvento
    FROM EVENTO
    WHERE idEvento = p_idEvento
      AND tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
    LIMIT 1
    FOR UPDATE;

    IF v_fecha IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El evento no existe o no se encuentra publicado para inscripciones.';
    END IF;

    IF TIMESTAMP(v_fecha, v_horaInicio) <= NOW() THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El evento ya comenzó o finalizó: las inscripciones están cerradas.';
    END IF;

    SELECT idInscripcion, estadoInscripcion
    INTO v_idExistente, v_estadoExistente
    FROM INSCRIPCION
    WHERE idAsistente = v_idAsistente AND idEvento = p_idEvento
    LIMIT 1
    FOR UPDATE;

    IF v_estadoExistente IN ('PENDIENTE', 'CONFIRMADA') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ya te encuentras inscrito en este evento.';
    END IF;

    IF v_estadoExistente = 'EN_ESPERA' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ya estás en la lista de espera de este evento.';
    END IF;

    SELECT COUNT(*) INTO v_inscritos
    FROM INSCRIPCION
    WHERE idEvento = p_idEvento AND estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA');

    IF v_inscritos >= v_capacidad THEN
        SET v_enEspera = 1;
    END IF;

    SELECT ev2.nombre INTO v_eventoCruce
    FROM INSCRIPCION i2
    JOIN EVENTO ev2 ON ev2.idEvento = i2.idEvento
    WHERE i2.idAsistente = v_idAsistente
      AND i2.idEvento <> p_idEvento
      AND i2.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
      AND ev2.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
      AND ev2.fecha = v_fecha
      AND (v_horaInicio < ev2.horaFin AND ev2.horaInicio < v_horaFin)
    LIMIT 1;

    IF v_eventoCruce IS NOT NULL THEN
        SET p_mensajeAviso = CONCAT('Aviso: Este evento se cruza con tu inscripción en el evento "', v_eventoCruce, '".');
    END IF;

    IF v_idExistente IS NOT NULL THEN
        UPDATE INSCRIPCION
        SET estadoInscripcion = IF(v_enEspera = 1, 'EN_ESPERA', 'CONFIRMADA'),
            fechaInscripcion = NOW(),
            asistioAlEvento = FALSE
        WHERE idInscripcion = v_idExistente;
        SET p_idInscripcion = v_idExistente;
    ELSE
        INSERT INTO INSCRIPCION (idAsistente, idEvento, fechaInscripcion, estadoInscripcion, asistioAlEvento)
        VALUES (v_idAsistente, p_idEvento, NOW(), IF(v_enEspera = 1, 'EN_ESPERA', 'CONFIRMADA'), FALSE);
        SET p_idInscripcion = LAST_INSERT_ID();
    END IF;

    IF v_enEspera = 1 THEN
        SET p_mensajeAviso = CONCAT('El evento está lleno: quedaste en la lista de espera (puesto ',
            (SELECT COUNT(*) FROM INSCRIPCION w WHERE w.idEvento = p_idEvento AND w.estadoInscripcion = 'EN_ESPERA'),
            '). Si se libera un cupo, te inscribimos y te avisamos.');
        CALL sp_notificar(v_idAsistente, 'Estás en la lista de espera',
            CONCAT('«', v_nombreEvento, '» está lleno. Te inscribiremos automáticamente si se libera un cupo.'),
            p_idEvento, CONCAT('eventos/ver/', p_idEvento), 'bi-hourglass-split', 'ASISTENTE');
    ELSE
        CALL sp_notificar(v_idAsistente, 'Inscripción confirmada',
            CONCAT('Quedaste inscrito en «', v_nombreEvento, '» del ', DATE_FORMAT(v_fecha, '%d/%m/%Y'),
                   ' a las ', TIME_FORMAT(v_horaInicio, '%H:%i'), '.'),
            p_idEvento, CONCAT('eventos/ver/', p_idEvento), 'bi-ticket-perforated', 'ASISTENTE');
    END IF;

    COMMIT;
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_anular_inscripcion;
DELIMITER $$
CREATE PROCEDURE sp_anular_inscripcion(
    IN p_idInscripcion  INT UNSIGNED,
    IN p_identificador  VARCHAR(100)
)
BEGIN
    DECLARE v_idAsistente INT UNSIGNED;
    DECLARE v_inscripcionValida INT UNSIGNED;
    DECLARE v_idEvento VARCHAR(20) DEFAULT NULL;
    DECLARE v_estadoPrevio VARCHAR(20) DEFAULT NULL;
    DECLARE v_idSiguiente INT UNSIGNED DEFAULT NULL;
    DECLARE v_asistenteSiguiente INT UNSIGNED DEFAULT NULL;
    DECLARE v_nombreEvento VARCHAR(150) DEFAULT NULL;

    IF p_identificador IS NOT NULL AND p_identificador <> '' THEN
        CALL sp_resolver_asistente(p_identificador, v_idAsistente);
    END IF;

    IF v_idAsistente IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se pudo identificar al usuario que anula la inscripción.';
    END IF;

    SELECT idInscripcion, idEvento, estadoInscripcion
      INTO v_inscripcionValida, v_idEvento, v_estadoPrevio
    FROM INSCRIPCION
    WHERE idInscripcion = p_idInscripcion
      AND idAsistente = v_idAsistente
      AND estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA', 'EN_ESPERA')
    LIMIT 1;

    IF v_inscripcionValida IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se encontró una inscripción vigente que anular.';
    END IF;

    UPDATE INSCRIPCION
    SET estadoInscripcion = 'CANCELADA'
    WHERE idInscripcion = p_idInscripcion;

    SELECT nombre INTO v_nombreEvento FROM EVENTO WHERE idEvento = v_idEvento;
    CALL sp_notificar(v_idAsistente, 'Inscripción cancelada',
        CONCAT('Cancelaste tu inscripción a «', v_nombreEvento, '».'),
        v_idEvento, CONCAT('eventos/ver/', v_idEvento), 'bi-x-circle', 'ASISTENTE');

    IF v_estadoPrevio IN ('PENDIENTE', 'CONFIRMADA')
       AND EXISTS (SELECT 1 FROM EVENTO
                    WHERE idEvento = v_idEvento
                      AND tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
                      AND TIMESTAMP(fecha, horaInicio) > NOW()) THEN
        SELECT idInscripcion, idAsistente INTO v_idSiguiente, v_asistenteSiguiente
          FROM INSCRIPCION
         WHERE idEvento = v_idEvento AND estadoInscripcion = 'EN_ESPERA'
         ORDER BY fechaInscripcion, idInscripcion
         LIMIT 1;

        IF v_idSiguiente IS NOT NULL THEN
            UPDATE INSCRIPCION SET estadoInscripcion = 'CONFIRMADA' WHERE idInscripcion = v_idSiguiente;
            SELECT nombre INTO v_nombreEvento FROM EVENTO WHERE idEvento = v_idEvento;
            CALL sp_notificar(v_asistenteSiguiente, '¡Se liberó un cupo!',
                CONCAT('Quedaste inscrito en «', v_nombreEvento, '»: era tu turno en la lista de espera.'),
                v_idEvento, CONCAT('eventos/ver/', v_idEvento), 'bi-ticket-perforated', 'ASISTENTE');
        END IF;
    END IF;
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_listar_mis_inscripciones;
DELIMITER $$
CREATE PROCEDURE sp_listar_mis_inscripciones(
    IN p_identificador VARCHAR(100)
)
BEGIN
    DECLARE v_idAsistente INT UNSIGNED;
    CALL sp_resolver_asistente(p_identificador, v_idAsistente);

    SELECT 
        i.idInscripcion,
        i.idEvento,
        e.nombre AS nombreEvento,
        e.descripcion AS descripcionEvento,
        e.tipoEvento,
        e.tipoModalidad,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        esp.nombre AS espacio,
        esp.ubicacion,
        COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
        i.fechaInscripcion,
        i.estadoInscripcion AS estado,
        i.asistioAlEvento
    FROM INSCRIPCION i
    JOIN EVENTO e ON e.idEvento = i.idEvento
    JOIN ESPACIO esp ON esp.idEspacio = e.idEspacio
    JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
    JOIN ASISTENTE a ON a.idAsistente = org.idAsistente
    WHERE i.idAsistente = v_idAsistente
      AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
    ORDER BY e.fecha ASC, e.horaInicio ASC;
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_listar_eventos_asistidos;
DELIMITER $$
CREATE PROCEDURE sp_listar_eventos_asistidos(
    IN p_identificador VARCHAR(100)
)
BEGIN
    DECLARE v_idAsistente INT UNSIGNED;
    SET time_zone = '-05:00';
    CALL sp_resolver_asistente(p_identificador, v_idAsistente);

    SELECT 
        i.idInscripcion,
        i.idEvento,
        e.nombre AS nombreEvento,
        e.tipoEvento,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        esp.nombre AS espacio,
        COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
        TRUE AS asistioAlEvento,
        CASE 
            WHEN enc.idEncuesta IS NOT NULL THEN 'ENVIADA'
            WHEN DATEDIFF(CURDATE(), e.fecha) > 7 THEN 'CERRADA'
            ELSE 'PENDIENTE'
        END AS estadoEncuesta,
        enc.idEncuesta,
        enc.fechaRegistro AS fechaEncuesta
    FROM INSCRIPCION i
    JOIN EVENTO e ON e.idEvento = i.idEvento
    JOIN ESPACIO esp ON esp.idEspacio = e.idEspacio
    JOIN ORGANIZADOR org ON org.idAsistente = e.idOrganizador
    JOIN ASISTENTE a ON a.idAsistente = org.idAsistente
    LEFT JOIN ENCUESTA enc ON enc.idInscripcion = i.idInscripcion
    WHERE i.idAsistente = v_idAsistente
      AND i.estadoInscripcion = 'CONFIRMADA'
      AND (
          e.tipoEstadoEvento = 'TERMINADO'
          OR e.fecha < CURDATE()
          OR (e.fecha = CURDATE() AND e.horaFin <= CURTIME())
      )
    ORDER BY e.fecha DESC, e.horaInicio DESC;
END$$
DELIMITER ;


DROP PROCEDURE IF EXISTS sp_registrar_encuesta;
DELIMITER $$
CREATE PROCEDURE sp_registrar_encuesta(
    IN  p_idInscripcion       INT UNSIGNED,
    IN  p_identificador       VARCHAR(100),
    IN  p_puntajeContenido    TINYINT UNSIGNED,
    IN  p_puntajePonentes     TINYINT UNSIGNED,
    IN  p_puntajeOrganizacion TINYINT UNSIGNED,
    IN  p_puntajeEspacio      TINYINT UNSIGNED,
    IN  p_comentario          TEXT,
    OUT p_idEncuesta          INT UNSIGNED
)
BEGIN
    DECLARE v_idAsistente INT UNSIGNED;
    DECLARE v_idAsistenteInscrito INT UNSIGNED;
    DECLARE v_asistioAlEvento BOOLEAN;
    DECLARE v_estadoInscripcion VARCHAR(20);
    DECLARE v_idEvento VARCHAR(20);
    DECLARE v_fechaEvento DATE;
    DECLARE v_horaFin TIME;
    DECLARE v_estadoEvento VARCHAR(20);

    SELECT i.idAsistente, i.asistioAlEvento, i.estadoInscripcion, i.idEvento,
           e.fecha, e.horaFin, e.tipoEstadoEvento
    INTO v_idAsistenteInscrito, v_asistioAlEvento, v_estadoInscripcion, v_idEvento,
         v_fechaEvento, v_horaFin, v_estadoEvento
    FROM INSCRIPCION i
    JOIN EVENTO e ON e.idEvento = i.idEvento
    WHERE i.idInscripcion = p_idInscripcion
    LIMIT 1;

    IF v_idEvento IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se encontró la inscripción para registrar la encuesta.';
    END IF;

    IF p_identificador IS NOT NULL AND p_identificador <> '' THEN
        CALL sp_resolver_asistente(p_identificador, v_idAsistente);
        IF v_idAsistente IS NOT NULL AND v_idAsistente <> v_idAsistenteInscrito THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'No tienes permiso para responder una encuesta ajena.';
        END IF;
    END IF;

    IF v_estadoInscripcion <> 'CONFIRMADA' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Solo los participantes con inscripción confirmada pueden responder la encuesta.';
    END IF;

    IF NOT (v_fechaEvento < CURDATE() OR (v_fechaEvento = CURDATE() AND v_horaFin <= CURTIME()) OR v_estadoEvento = 'TERMINADO') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se puede responder la encuesta de un evento que aún no ha concluido.';
    END IF;

    IF DATEDIFF(CURDATE(), v_fechaEvento) > 7 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El plazo de 7 días para responder la encuesta ha expirado.';
    END IF;

    IF EXISTS (SELECT 1 FROM ENCUESTA WHERE idInscripcion = p_idInscripcion) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Ya has respondido la encuesta de satisfacción para este evento.';
    END IF;

    IF p_puntajeContenido < 1 OR p_puntajeContenido > 5 OR
       p_puntajePonentes < 1 OR p_puntajePonentes > 5 OR
       p_puntajeOrganizacion < 1 OR p_puntajeOrganizacion > 5 OR
       p_puntajeEspacio < 1 OR p_puntajeEspacio > 5 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Debes asignar al menos 1 estrella (entre 1 y 5) en cada uno de los conceptos evaluados.';
    END IF;

    INSERT INTO ENCUESTA (idInscripcion, puntajeContenido, puntajePonentes, puntajeOrganizacion, puntajeEspacio, comentario, fechaRegistro)
    VALUES (p_idInscripcion, p_puntajeContenido, p_puntajePonentes, p_puntajeOrganizacion, p_puntajeEspacio, p_comentario, NOW());

    SET p_idEncuesta = LAST_INSERT_ID();
END$$
DELIMITER ;


UPDATE EVENTO SET capacidad = 40 WHERE idEvento = 'EV-001' AND (capacidad IS NULL OR capacidad = 0);
UPDATE EVENTO SET capacidad = 250 WHERE idEvento = 'EV-002' AND (capacidad IS NULL OR capacidad = 0);
UPDATE EVENTO SET capacidad = 300 WHERE idEvento = 'EV-003' AND (capacidad IS NULL OR capacidad = 0);
UPDATE EVENTO SET capacidad = 60 WHERE idEvento = 'EV-004' AND (capacidad IS NULL OR capacidad = 0);
UPDATE EVENTO SET capacidad = 80 WHERE idEvento = 'EV-005' AND (capacidad IS NULL OR capacidad = 0);
UPDATE EVENTO SET capacidad = 50 WHERE capacidad IS NULL OR capacidad = 0;

USE eventia;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS ACTA_ITEM (
    idActaItem         INT UNSIGNED      NOT NULL AUTO_INCREMENT,
    idActa             VARCHAR(30)       NOT NULL,
    idArticulo         INT UNSIGNED      NULL,
    nombreArticulo     VARCHAR(80)       NOT NULL,
    cantidadEsperada   SMALLINT UNSIGNED NOT NULL,
    cantidadVerificada SMALLINT UNSIGNED NOT NULL,
    estado             ENUM('DISPONIBLE','DANIADO','EN_MANTENIMIENTO','FALTANTE') NOT NULL DEFAULT 'DISPONIBLE',
    observacion        VARCHAR(255)      NULL,
    PRIMARY KEY (idActaItem),
    UNIQUE KEY uq_actaitem_nombre (idActa, nombreArticulo),
    CONSTRAINT fk_actaitem_acta FOREIGN KEY (idActa)
        REFERENCES ACTA (idActa) ON DELETE CASCADE,
    CONSTRAINT fk_actaitem_articulo FOREIGN KEY (idArticulo)
        REFERENCES ARTICULO (idArticulo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS FIRMA_ACTA (
    idFirma            INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    idActa             VARCHAR(30)   NOT NULL,
    rolFirmante        ENUM('ADMINISTRADOR','ORGANIZADOR') NOT NULL,
    idFirmante         INT UNSIGNED  NOT NULL,
    nombreFirmante     VARCHAR(150)  NOT NULL,
    cargo              VARCHAR(120)  NOT NULL,
    fechaHora          DATETIME      NOT NULL,
    codigoVerificacion CHAR(12)      NOT NULL,
    observacion        TEXT          NULL,
    PRIMARY KEY (idFirma),
    UNIQUE KEY uq_firma_acta_rol (idActa, rolFirmante),
    CONSTRAINT fk_firma_acta FOREIGN KEY (idActa)
        REFERENCES ACTA (idActa) ON DELETE CASCADE,
    CONSTRAINT fk_firma_firmante FOREIGN KEY (idFirmante)
        REFERENCES ASISTENTE (idAsistente)
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW vw_evento_acta AS
SELECT e.idEvento,
       e.nombre,
       e.fecha,
       e.horaInicio,
       e.horaFin,
       e.tipoEstadoEvento                                           AS estado,
       es.idEspacio,
       es.nombre                                                    AS espacio,
       es.ubicacion,
       es.idOficina,
       ofi.nombre                                                   AS oficina,
       e.idOrganizador,
       COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS organizador,
       (SELECT COUNT(*) FROM INSCRIPCION i
         WHERE i.idEvento = e.idEvento
           AND i.estadoInscripcion IN ('CONFIRMADA','REPROGRAMADA'))  AS inscritos,
       IF(fra.idFirma IS NOT NULL, ar.idActa, NULL)                 AS idActaRecepcion,
       (fro.idFirma IS NOT NULL)                                    AS recepcionFirmadaOrganizador,
       IF(fsa.idFirma IS NOT NULL, sa.idActa, NULL)                 AS idActaSalida
  FROM EVENTO e
  JOIN ESPACIO es       ON es.idEspacio    = e.idEspacio
  JOIN OFICINA ofi      ON ofi.idOficina   = es.idOficina
  JOIN ORGANIZADOR org  ON org.idAsistente = e.idOrganizador
  JOIN ASISTENTE a      ON a.idAsistente   = e.idOrganizador
  LEFT JOIN ACTA ar     ON ar.idEvento = e.idEvento AND ar.tipoActa = 'RECEPCION'
  LEFT JOIN FIRMA_ACTA fro ON fro.idActa = ar.idActa AND fro.rolFirmante = 'ORGANIZADOR'
  LEFT JOIN ACTA sa     ON sa.idEvento = e.idEvento AND sa.tipoActa = 'SALIDA'
  LEFT JOIN FIRMA_ACTA fra ON fra.idActa = ar.idActa AND fra.rolFirmante = 'ADMINISTRADOR'
  LEFT JOIN FIRMA_ACTA fsa ON fsa.idActa = sa.idActa AND fsa.rolFirmante = 'ADMINISTRADOR';

CREATE OR REPLACE VIEW vw_acta AS
SELECT ac.idActa,
       ac.tipoActa,
       ac.idEvento,
       ve.nombre            AS evento,
       ve.fecha             AS fechaEvento,
       ve.horaInicio,
       ve.horaFin,
       ve.espacio,
       ve.ubicacion,
       ve.idOficina,
       ve.idOrganizador,
       ve.organizador,
       ac.estadoEspacio,
       ac.observaciones,
       ac.fechaHoraRegistro,
       COALESCE(rec.mobiliarioCompleto, FALSE) AS mobiliarioCompleto,
       rec.observacionesEntrega,
       sal.estadoEquipamientoFinal,
       COALESCE(sal.huboDanios, FALSE)         AS huboDanios,
       sal.detalleDanios,
       COALESCE(sal.puntaje, 0)                AS puntaje,
       COALESCE(sal.vistado, FALSE)            AS vistado,
       fa.idFirmante         AS adminId,
       fa.nombreFirmante     AS adminFirmante,
       fa.cargo              AS adminCargo,
       fa.fechaHora          AS adminFecha,
       fa.codigoVerificacion AS adminCodigo,
       fo.nombreFirmante     AS orgFirmante,
       fo.cargo              AS orgCargo,
       fo.fechaHora          AS orgFecha,
       fo.codigoVerificacion AS orgCodigo,
       fo.observacion        AS orgObservacion
  FROM ACTA ac
  JOIN vw_evento_acta ve     ON ve.idEvento = ac.idEvento
  LEFT JOIN ACTA_RECEPCION rec ON rec.idActa = ac.idActa
  LEFT JOIN ACTA_SALIDA sal    ON sal.idActa = ac.idActa
  LEFT JOIN FIRMA_ACTA fa      ON fa.idActa = ac.idActa AND fa.rolFirmante = 'ADMINISTRADOR'
  LEFT JOIN FIRMA_ACTA fo      ON fo.idActa = ac.idActa AND fo.rolFirmante = 'ORGANIZADOR';

CREATE OR REPLACE VIEW vw_rating_organizador AS
SELECT o.idAsistente                         AS idOrganizador,
       ROUND(COALESCE(AVG(s.puntaje), 5), 2) AS rating,
       COUNT(s.idActa)                       AS actasEvaluadas,
       COALESCE(SUM(s.huboDanios), 0)        AS incidentes,
       o.tieneOportunidad
  FROM ORGANIZADOR o
  LEFT JOIN EVENTO e      ON e.idOrganizador = o.idAsistente
  LEFT JOIN ACTA a        ON a.idEvento = e.idEvento AND a.tipoActa = 'SALIDA'
  LEFT JOIN ACTA_SALIDA s ON s.idActa = a.idActa
 GROUP BY o.idAsistente, o.tieneOportunidad;

DROP PROCEDURE IF EXISTS sp_listar_eventos_para_acta;
DROP PROCEDURE IF EXISTS sp_obtener_evento_para_acta;
DROP PROCEDURE IF EXISTS sp_listar_inventario_de_evento;
DROP PROCEDURE IF EXISTS sp_listar_actas;
DROP PROCEDURE IF EXISTS sp_obtener_acta;
DROP PROCEDURE IF EXISTS sp_listar_items_acta;
DROP PROCEDURE IF EXISTS sp_insertar_item_acta;
DROP PROCEDURE IF EXISTS sp_firmar_acta;

DELIMITER $$

CREATE PROCEDURE sp_listar_eventos_para_acta()
BEGIN
    SELECT * FROM vw_evento_acta
     WHERE estado IN ('APROBADO', 'REPROGRAMADO')
     ORDER BY fecha, horaInicio;
END$$

CREATE PROCEDURE sp_obtener_evento_para_acta(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT * FROM vw_evento_acta WHERE idEvento = p_idEvento;
END$$

CREATE PROCEDURE sp_listar_inventario_de_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT ar.idArticulo, ar.nombre AS nombreArticulo, it.cantidad
      FROM EVENTO e
      JOIN ITEM_INVENTARIO it ON it.idEspacio = e.idEspacio
      JOIN ARTICULO ar        ON ar.idArticulo = it.idArticulo
     WHERE e.idEvento = p_idEvento
     ORDER BY ar.nombre;
END$$

CREATE PROCEDURE sp_listar_actas()
BEGIN
    SELECT * FROM vw_acta ORDER BY fechaHoraRegistro DESC;
END$$

CREATE PROCEDURE sp_obtener_acta(
    IN p_idActa VARCHAR(30)
)
BEGIN
    SELECT * FROM vw_acta WHERE idActa = p_idActa;
END$$

CREATE PROCEDURE sp_listar_items_acta(
    IN p_idActa VARCHAR(30)
)
BEGIN
    SELECT idActaItem, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado, observacion
      FROM ACTA_ITEM
     WHERE idActa = p_idActa
     ORDER BY nombreArticulo;
END$$

CREATE PROCEDURE sp_insertar_item_acta(
    IN p_idActa             VARCHAR(30),
    IN p_idArticulo         INT UNSIGNED,
    IN p_nombreArticulo     VARCHAR(80),
    IN p_cantidadEsperada   SMALLINT UNSIGNED,
    IN p_cantidadVerificada SMALLINT UNSIGNED,
    IN p_estado             VARCHAR(20),
    IN p_observacion        VARCHAR(255)
)
BEGIN
    INSERT INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado, observacion)
    VALUES (p_idActa, p_idArticulo, p_nombreArticulo, p_cantidadEsperada, p_cantidadVerificada,
            p_estado, NULLIF(TRIM(p_observacion), ''));
END$$

CREATE PROCEDURE sp_firmar_acta(
    IN p_idActa             VARCHAR(30),
    IN p_rol                VARCHAR(20),
    IN p_idFirmante         INT UNSIGNED,
    IN p_nombreFirmante     VARCHAR(150),
    IN p_cargo              VARCHAR(120),
    IN p_codigoVerificacion CHAR(12),
    IN p_observacion        TEXT
)
BEGIN
    DECLARE v_idOrganizador INT UNSIGNED;

    SELECT e.idOrganizador INTO v_idOrganizador
      FROM ACTA a JOIN EVENTO e ON e.idEvento = a.idEvento
     WHERE a.idActa = p_idActa;

    IF v_idOrganizador IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No existe el acta indicada.';
    END IF;

    IF EXISTS (SELECT 1 FROM FIRMA_ACTA WHERE idActa = p_idActa AND rolFirmante = p_rol) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El acta ya tiene la firma de ese rol.';
    END IF;

    IF p_rol = 'ORGANIZADOR' THEN
        IF NOT EXISTS (SELECT 1 FROM FIRMA_ACTA WHERE idActa = p_idActa AND rolFirmante = 'ADMINISTRADOR') THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El administrador del espacio debe firmar primero.';
        END IF;
        IF p_idFirmante <> v_idOrganizador THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el organizador del evento puede firmar como organizador.';
        END IF;
    END IF;

    INSERT INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion, observacion)
    VALUES (p_idActa, p_rol, p_idFirmante, p_nombreFirmante, p_cargo, NOW(), p_codigoVerificacion,
            NULLIF(TRIM(p_observacion), ''));
END$$

DELIMITER ;

INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-005', 'ADMINISTRADOR', 1, 'Rosa Elena Quispe', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '09:45:00'), 'A1B2C3D4E5F6'),
    ('REC-EV-005', 'ORGANIZADOR',   4, 'Lucia Torres',      'Organizador responsable',   TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '10:05:00'), 'B2C3D4E5F6A1'),
    ('SAL-EV-005', 'ADMINISTRADOR', 1, 'Rosa Elena Quispe', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '14:20:00'), 'C3D4E5F6A1B2'),
    ('SAL-EV-005', 'ORGANIZADOR',   4, 'Lucia Torres',      'Organizador responsable',   TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '14:40:00'), 'D4E5F6A1B2C3');

INSERT IGNORE INTO EVENTO (idEvento, nombre, descripcion, tipoEvento, tipoModalidad, tipoEstadoEvento,
                           fecha, horaInicio, horaFin, idEspacio, idOrganizador) VALUES
    ('EV-501', 'Taller de Inteligencia Artificial Generativa', 'Taller practico de IA generativa.',
        'TALLER',   'PRESENCIAL', 'APROBADO', DATE_SUB(CURDATE(), INTERVAL 3 DAY), '15:00', '18:00', 2, 11),
    ('EV-502', 'Meetup de Machine Learning', 'Charlas cortas y networking.',
        'CHARLA',   'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 5 DAY), '17:00', '19:00', 2, 11),
    ('EV-503', 'Congreso de Derecho Constitucional 2026', 'Ponencias sobre reforma constitucional.',
        'CONGRESO', 'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:00', '13:00', 1, 12);

CALL sp_insertar_acta_recepcion('REC-EV-501', 'EV-501', 'BUENO', 'Laboratorio limpio y ordenado.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:40:00'), TRUE, 'Se entregan las 30 computadoras operativas.');
CALL sp_insertar_acta_salida('SAL-EV-501', 'EV-501', 'BUENO', 'Devuelto a tiempo.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '18:20:00'), 'Equipos operativos', FALSE, NULL, 5, TRUE);

INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado) VALUES
    ('REC-EV-501', 3,  'Computadora de escritorio', 30, 30, 'DISPONIBLE'),
    ('REC-EV-501', 1,  'Proyector multimedia',       1,  1, 'DISPONIBLE'),
    ('SAL-EV-501', 3,  'Computadora de escritorio', 30, 30, 'DISPONIBLE'),
    ('SAL-EV-501', 1,  'Proyector multimedia',       1,  1, 'DISPONIBLE');

INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-501', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:40:00'), 'E5F6A1B2C3D4'),
    ('REC-EV-501', 'ORGANIZADOR',   11, 'Círculo de IA PUCP', 'Organizador responsable',   TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:55:00'), 'F6A1B2C3D4E5'),
    ('SAL-EV-501', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '18:20:00'), 'A2B3C4D5E6F1');

CALL sp_insertar_acta_recepcion('REC-EV-503', 'EV-503', 'BUENO', 'Auditorio listo para el congreso.',
     NOW(), TRUE, 'Se entrega con sistema de sonido y proyector.');

INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-503', 'ADMINISTRADOR', 1, 'Rosa Elena Quispe', 'Administrador del espacio', NOW(), 'B3C4D5E6F1A2');

INSERT IGNORE INTO EVENTO (idEvento, nombre, descripcion, tipoEvento, tipoModalidad, tipoEstadoEvento,
                           fecha, horaInicio, horaFin, idEspacio, idOrganizador) VALUES
    ('EV-504', 'Charla de Ciberseguridad para Estudiantes', 'Buenas practicas de seguridad digital.',
        'CHARLA',   'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 3 DAY), '10:00', '12:00', 2, 11),
    ('EV-505', 'Hackaton de Datos Abiertos', 'Competencia de analisis de datos con casos reales.',
        'HACKATON', 'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 7 DAY), '09:00', '13:00', 2, 12),
    ('EV-506', 'Taller de Python para Ciencia de Datos', 'Introduccion practica con notebooks.',
        'TALLER',   'PRESENCIAL', 'APROBADO', DATE_SUB(CURDATE(), INTERVAL 2 DAY), '14:00', '17:00', 2, 11),
    ('EV-507', 'Seminario de Derecho Digital', 'Proteccion de datos y firma digital.',
        'CHARLA',   'PRESENCIAL', 'APROBADO', DATE_SUB(CURDATE(), INTERVAL 1 DAY), '09:00', '12:00', 2, 12),
    ('EV-508', 'Workshop de Robotica Educativa', 'Armado y programacion de robots.',
        'TALLER',   'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 4 DAY), '15:00', '17:00', 2, 11),
    ('EV-509', 'Feria de Emprendimiento TI', 'Stands de proyectos y startups de la facultad.',
        'FERIA',    'PRESENCIAL', 'APROBADO', DATE_SUB(CURDATE(), INTERVAL 6 DAY), '10:00', '14:00', 2, 11),
    ('EV-510', 'Conferencia de Inteligencia Artificial Aplicada', 'Casos reales de IA en la industria peruana.',
        'CHARLA',   'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 6 DAY), '16:00', '18:00', 2, 11),
    ('EV-511', 'Taller de Diseno de Bases de Datos', 'Modelado relacional y buenas practicas con MySQL.',
        'TALLER',   'PRESENCIAL', 'APROBADO', DATE_ADD(CURDATE(), INTERVAL 8 DAY), '14:00', '16:00', 2, 12);

INSERT IGNORE INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria,
                                        fechaEmision, fechaRespuesta, motivoRechazo, idResponsable) VALUES
    ('EV-504', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 8 DAY, NULL, 3),
    ('EV-504', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 7 DAY, NULL, 2),
    ('EV-505', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 8 DAY, NULL, 3),
    ('EV-505', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 7 DAY, NULL, 2),
    ('EV-506', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 11 DAY, NULL, 3),
    ('EV-506', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 10 DAY, NULL, 2),
    ('EV-507', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 11 DAY, NULL, 3),
    ('EV-507', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 11 DAY, NOW() - INTERVAL 10 DAY, NULL, 2),
    ('EV-508', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 8 DAY, NULL, 3),
    ('EV-508', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 7 DAY, NULL, 2),
    ('EV-509', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 14 DAY, NOW() - INTERVAL 13 DAY, NULL, 3),
    ('EV-509', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 13 DAY, NOW() - INTERVAL 12 DAY, NULL, 2),
    ('EV-510', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 4 DAY, NULL, 3),
    ('EV-510', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY, NULL, 2),
    ('EV-511', 'AUTORIDAD', 'APROBADO', TRUE, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 4 DAY, NULL, 3),
    ('EV-511', 'ADMINISTRADOR_ESPACIO', 'APROBADO', TRUE, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY, NULL, 2);

CALL sp_insertar_acta_recepcion('REC-EV-506', 'EV-506', 'BUENO', 'Laboratorio listo para el taller.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '13:40:00'), TRUE,
     'Se entregan las 30 computadoras y el proyector operativos.');
INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado) VALUES
    ('REC-EV-506', 3, 'Computadora de escritorio', 30, 30, 'DISPONIBLE'),
    ('REC-EV-506', 1, 'Proyector multimedia',       1,  1, 'DISPONIBLE'),
    ('REC-EV-506', 4, 'Pizarra acrilica',           2,  2, 'DISPONIBLE');
INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-506', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '13:40:00'), '1A2B3C4D5E6F'),
    ('REC-EV-506', 'ORGANIZADOR',   11, 'Círculo de IA PUCP', 'Organizador responsable',   TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '13:55:00'), '2B3C4D5E6F1A');

CALL sp_insertar_acta_recepcion('REC-EV-507', 'EV-507', 'BUENO', 'Laboratorio ordenado para el seminario.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '08:40:00'), TRUE,
     'Se entrega con proyector y computadoras operativas.');
INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado) VALUES
    ('REC-EV-507', 3, 'Computadora de escritorio', 30, 30, 'DISPONIBLE'),
    ('REC-EV-507', 1, 'Proyector multimedia',       1,  1, 'DISPONIBLE');
INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-507', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '08:40:00'), '3C4D5E6F1A2B'),
    ('REC-EV-507', 'ORGANIZADOR',   12, 'Valentino Ramírez',  'Autoridad responsable (Facultad de Derecho)', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '08:55:00'), '4D5E6F1A2B3C');

CALL sp_insertar_acta_recepcion('REC-EV-508', 'EV-508', 'BUENO', 'Laboratorio listo para el workshop.',
     NOW(), TRUE, 'Se entregan las computadoras y las pizarras operativas.');
INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado) VALUES
    ('REC-EV-508', 3, 'Computadora de escritorio', 30, 30, 'DISPONIBLE'),
    ('REC-EV-508', 4, 'Pizarra acrilica',           2,  2, 'DISPONIBLE');
INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-508', 'ADMINISTRADOR', 2, 'Jorge Luis Paredes', 'Administrador del espacio', NOW(), '5E6F1A2B3C4D');

CALL sp_insertar_acta_recepcion('REC-EV-509', 'EV-509', 'BUENO', 'Laboratorio listo para la feria.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '09:40:00'), TRUE, 'Equipos completos y operativos.');
CALL sp_insertar_acta_salida('SAL-EV-509', 'EV-509', 'REGULAR', 'Devolucion con observaciones.',
     TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '14:30:00'), 'Dos equipos con pantalla rota', TRUE,
     'Dos computadoras con la pantalla rota durante el armado de los stands.', 3, TRUE);
INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado, observacion) VALUES
    ('REC-EV-509', 3, 'Computadora de escritorio', 30, 30, 'DISPONIBLE', NULL),
    ('REC-EV-509', 1, 'Proyector multimedia',       1,  1, 'DISPONIBLE', NULL),
    ('SAL-EV-509', 3, 'Computadora de escritorio', 30, 28, 'DANIADO',    'Dos equipos con la pantalla rota'),
    ('SAL-EV-509', 1, 'Proyector multimedia',       1,  1, 'DISPONIBLE', NULL);
INSERT IGNORE INTO FIRMA_ACTA (idActa, rolFirmante, idFirmante, nombreFirmante, cargo, fechaHora, codigoVerificacion) VALUES
    ('REC-EV-509', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '09:40:00'), '6F1A2B3C4D5E'),
    ('REC-EV-509', 'ORGANIZADOR',   11, 'Círculo de IA PUCP', 'Organizador responsable',   TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '09:55:00'), 'A7B8C9D0E1F2'),
    ('SAL-EV-509', 'ADMINISTRADOR', 2,  'Jorge Luis Paredes', 'Administrador del espacio', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '14:30:00'), 'B8C9D0E1F2A7');

USE eventia;
SET NAMES utf8mb4;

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

CALL sp_tmp_agregar_columna('NOTIFICACION', 'fechaLectura', 'DATETIME NULL');
CALL sp_tmp_agregar_columna('NOTIFICACION', 'enlace',       'VARCHAR(200) NULL');
CALL sp_tmp_agregar_columna('NOTIFICACION', 'icono',        'VARCHAR(40) NULL');
CALL sp_tmp_agregar_columna('NOTIFICACION', 'rol',          "ENUM('ASISTENTE','ORGANIZADOR','AUTORIDAD','ADMINISTRADOR') NOT NULL DEFAULT 'ASISTENTE'");
DROP PROCEDURE IF EXISTS sp_tmp_agregar_columna;

DROP PROCEDURE IF EXISTS sp_listar_notificaciones_de;
DROP PROCEDURE IF EXISTS sp_listar_notificaciones_recientes;
DROP PROCEDURE IF EXISTS sp_contar_notificaciones_no_leidas;
DROP PROCEDURE IF EXISTS sp_marcar_notificacion_leida_de;
DROP PROCEDURE IF EXISTS sp_marcar_todas_notificaciones_leidas;
DROP PROCEDURE IF EXISTS sp_eliminar_notificacion_de;
DROP PROCEDURE IF EXISTS sp_notificar;

DELIMITER $$

CREATE PROCEDURE sp_listar_notificaciones_de(
    IN p_identificador VARCHAR(100),
    IN p_rol           VARCHAR(20)
)
BEGIN
    SELECT n.idNotificacion, n.asunto, n.mensaje, n.fechaEnvio, n.estadoNotificacion,
           n.idEvento, n.enlace, n.icono, n.fechaLectura
      FROM NOTIFICACION n
      JOIN vw_cuenta c ON c.idAsistente = n.idDestinatario
     WHERE (c.codigoPUCP = p_identificador OR LOWER(c.correoElectronico) = LOWER(p_identificador))
       AND n.estadoNotificacion <> 'PENDIENTE'
       AND n.rol = p_rol
     ORDER BY n.fechaEnvio DESC, n.idNotificacion DESC;
END$$

CREATE PROCEDURE sp_listar_notificaciones_recientes(
    IN p_identificador VARCHAR(100),
    IN p_rol           VARCHAR(20),
    IN p_limite        INT
)
BEGIN
    SELECT n.idNotificacion, n.asunto, n.mensaje, n.fechaEnvio, n.estadoNotificacion,
           n.idEvento, n.enlace, n.icono, n.fechaLectura
      FROM NOTIFICACION n
      JOIN vw_cuenta c ON c.idAsistente = n.idDestinatario
     WHERE (c.codigoPUCP = p_identificador OR LOWER(c.correoElectronico) = LOWER(p_identificador))
       AND n.estadoNotificacion <> 'PENDIENTE'
       AND n.rol = p_rol
     ORDER BY n.fechaEnvio DESC, n.idNotificacion DESC
     LIMIT p_limite;
END$$

CREATE PROCEDURE sp_contar_notificaciones_no_leidas(
    IN p_identificador VARCHAR(100),
    IN p_rol           VARCHAR(20)
)
BEGIN
    SELECT COUNT(*) AS cantidad
      FROM NOTIFICACION n
      JOIN vw_cuenta c ON c.idAsistente = n.idDestinatario
     WHERE (c.codigoPUCP = p_identificador OR LOWER(c.correoElectronico) = LOWER(p_identificador))
       AND n.estadoNotificacion = 'ENVIADA'
       AND n.rol = p_rol;
END$$

CREATE PROCEDURE sp_marcar_notificacion_leida_de(
    IN p_idNotificacion INT UNSIGNED,
    IN p_identificador  VARCHAR(100)
)
BEGIN
    DECLARE v_id INT UNSIGNED;
    SELECT idAsistente INTO v_id FROM ASISTENTE
     WHERE codigoPUCP = p_identificador OR LOWER(correoElectronico) = LOWER(p_identificador)
     LIMIT 1;

    UPDATE NOTIFICACION
       SET estadoNotificacion = 'LEIDA',
           fechaLectura       = COALESCE(fechaLectura, NOW())
     WHERE idNotificacion = p_idNotificacion
       AND idDestinatario = v_id;

    SELECT COUNT(*) AS filas
      FROM NOTIFICACION
     WHERE idNotificacion = p_idNotificacion
       AND idDestinatario = v_id;
END$$

CREATE PROCEDURE sp_marcar_todas_notificaciones_leidas(
    IN p_identificador VARCHAR(100),
    IN p_rol           VARCHAR(20)
)
BEGIN
    DECLARE v_id INT UNSIGNED;
    SELECT idAsistente INTO v_id FROM ASISTENTE
     WHERE codigoPUCP = p_identificador OR LOWER(correoElectronico) = LOWER(p_identificador)
     LIMIT 1;

    UPDATE NOTIFICACION
       SET estadoNotificacion = 'LEIDA',
           fechaLectura       = NOW()
     WHERE estadoNotificacion = 'ENVIADA'
       AND idDestinatario = v_id
       AND rol = p_rol;
    SELECT ROW_COUNT() AS filas;
END$$

CREATE PROCEDURE sp_eliminar_notificacion_de(
    IN p_idNotificacion INT UNSIGNED,
    IN p_identificador  VARCHAR(100)
)
BEGIN
    DECLARE v_id INT UNSIGNED;
    SELECT idAsistente INTO v_id FROM ASISTENTE
     WHERE codigoPUCP = p_identificador OR LOWER(correoElectronico) = LOWER(p_identificador)
     LIMIT 1;

    DELETE FROM NOTIFICACION
     WHERE idNotificacion = p_idNotificacion
       AND idDestinatario = v_id;
    SELECT ROW_COUNT() AS filas;
END$$

CREATE PROCEDURE sp_notificar(
    IN p_idDestinatario INT UNSIGNED,
    IN p_asunto         VARCHAR(150),
    IN p_mensaje        TEXT,
    IN p_idEvento       VARCHAR(20),
    IN p_enlace         VARCHAR(200),
    IN p_icono          VARCHAR(40),
    IN p_rol            VARCHAR(20)
)
BEGIN
    INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono, rol)
    VALUES (p_asunto, p_mensaje, NOW(), 'ENVIADA', p_idDestinatario, p_idEvento, p_enlace, COALESCE(p_icono, 'bi-bell'), COALESCE(p_rol, 'ASISTENTE'));
END$$

DELIMITER ;

INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono, rol)
SELECT 'Acta de salida pendiente de tu firma',
       'El administrador registró la devolución del Laboratorio V-201 (Taller de Inteligencia Artificial Generativa). Revísala y fírmala digitalmente.',
       NOW(), 'ENVIADA', 11, 'EV-501', 'actas/ver/SAL-EV-501', 'bi-pen', 'ORGANIZADOR'
  FROM DUAL
 WHERE NOT EXISTS (SELECT 1 FROM NOTIFICACION
                    WHERE idDestinatario = 11 AND asunto = 'Acta de salida pendiente de tu firma' AND idEvento = 'EV-501');

INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono, rol)
SELECT 'Acta de entrada pendiente de tu firma',
       'El administrador generó el acta de entrada del Auditorio de Ingeniería para el Congreso de Derecho Constitucional 2026.',
       NOW(), 'ENVIADA', 12, 'EV-503', 'actas/ver/REC-EV-503', 'bi-pen', 'ORGANIZADOR'
  FROM DUAL
 WHERE NOT EXISTS (SELECT 1 FROM NOTIFICACION
                    WHERE idDestinatario = 12 AND asunto = 'Acta de entrada pendiente de tu firma' AND idEvento = 'EV-503');

INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono, rol)
SELECT 'Bienvenido a la bandeja de notificaciones',
       'Desde aquí verás los avisos de actas firmadas y de nuevas solicitudes.',
       NOW(), 'ENVIADA', 2, NULL, NULL, 'bi-bell', 'ADMINISTRADOR'
  FROM DUAL
 WHERE NOT EXISTS (SELECT 1 FROM NOTIFICACION
                    WHERE idDestinatario = 2 AND asunto = 'Bienvenido a la bandeja de notificaciones');

DROP PROCEDURE IF EXISTS sp_tmp_sembrar_notificacion;
DELIMITER $$
CREATE PROCEDURE sp_tmp_sembrar_notificacion(
    IN p_idDestinatario INT UNSIGNED,
    IN p_asunto         VARCHAR(150),
    IN p_mensaje        TEXT,
    IN p_idEvento       VARCHAR(20),
    IN p_enlace         VARCHAR(200),
    IN p_icono          VARCHAR(40),
    IN p_leida          BOOLEAN,
    IN p_horasAtras     INT,
    IN p_rol            VARCHAR(20)
)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM NOTIFICACION
                    WHERE idDestinatario = p_idDestinatario
                      AND asunto = p_asunto
                      AND (idEvento <=> p_idEvento)) THEN
        INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario,
                                  idEvento, enlace, icono, fechaLectura, rol)
        VALUES (p_asunto, p_mensaje, NOW() - INTERVAL p_horasAtras HOUR,
                IF(p_leida, 'LEIDA', 'ENVIADA'), p_idDestinatario,
                p_idEvento, p_enlace, p_icono,
                IF(p_leida, NOW() - INTERVAL GREATEST(p_horasAtras - 1, 0) HOUR, NULL), p_rol);
    END IF;
END$$
DELIMITER ;

CALL sp_tmp_sembrar_notificacion(2, 'Nueva acta de entrada por registrar',
     'El evento Charla de Ciberseguridad para Estudiantes fue aprobado. Registra el acta de entrada de Laboratorio V-201 y fírmala como administrador.',
     'EV-504', 'actas/recepcion/registrar/EV-504', 'bi-box-arrow-in-right', FALSE, 2, 'ADMINISTRADOR');
CALL sp_tmp_sembrar_notificacion(2, 'Acta de salida por registrar',
     'El Taller de Python para Ciencia de Datos ya se realizó y el organizador firmó la entrada. Registra la devolución de Laboratorio V-201.',
     'EV-506', 'actas/salida/registrar/EV-506', 'bi-box-arrow-right', FALSE, 5, 'ADMINISTRADOR');
CALL sp_tmp_sembrar_notificacion(2, 'Devolución pendiente de registro',
     'El Seminario de Derecho Digital terminó ayer. Registra el acta de salida con el conteo del inventario.',
     'EV-507', 'actas/salida/registrar/EV-507', 'bi-box-arrow-right', FALSE, 20, 'ADMINISTRADOR');
CALL sp_tmp_sembrar_notificacion(2, 'Acta firmada por el organizador',
     'Círculo de IA PUCP firmó el acta de entrada del Taller de Inteligencia Artificial Generativa en conformidad.',
     'EV-501', 'actas/ver/REC-EV-501', 'bi-pen', TRUE, 72, 'ADMINISTRADOR');

CALL sp_tmp_sembrar_notificacion(11, 'Acta de entrada pendiente de tu firma',
     'El administrador generó el acta de entrada de Laboratorio V-201 para el Workshop de Robótica Educativa. Revísala y fírmala digitalmente.',
     'EV-508', 'actas/ver/REC-EV-508', 'bi-pen', FALSE, 3, 'ORGANIZADOR');
CALL sp_tmp_sembrar_notificacion(11, 'Acta de salida pendiente de tu firma',
     'El administrador registró la devolución de Laboratorio V-201 (Feria de Emprendimiento TI) con daños reportados. Revísala y fírmala digitalmente.',
     'EV-509', 'actas/ver/SAL-EV-509', 'bi-pen', FALSE, 30, 'ORGANIZADOR');
CALL sp_tmp_sembrar_notificacion(11, 'Acta de entrada firmada correctamente',
     'Tu firma quedó registrada en el acta de entrada del Taller de Python para Ciencia de Datos.',
     'EV-506', 'actas/ver/REC-EV-506', 'bi-patch-check', TRUE, 48, 'ORGANIZADOR');

CALL sp_tmp_sembrar_notificacion(12, 'Tu evento fue aprobado',
     'La Hackaton de Datos Abiertos fue aprobada. El administrador del espacio generará el acta de entrada antes del evento.',
     'EV-505', NULL, 'bi-calendar-check', FALSE, 6, 'ORGANIZADOR');
CALL sp_tmp_sembrar_notificacion(12, 'Acta de entrada firmada correctamente',
     'Tu firma como autoridad responsable quedó registrada en el acta de entrada del Seminario de Derecho Digital.',
     'EV-507', 'actas/ver/REC-EV-507', 'bi-patch-check', TRUE, 24, 'AUTORIDAD');

DROP PROCEDURE IF EXISTS sp_tmp_sembrar_notificacion;

USE eventia;

DROP PROCEDURE IF EXISTS sp_reporte_asistencia;
DROP PROCEDURE IF EXISTS sp_reporte_ocupacion;
DROP PROCEDURE IF EXISTS sp_reporte_volumen;
DROP PROCEDURE IF EXISTS sp_listar_auditorias_filtro;

DELIMITER $$

CREATE PROCEDURE sp_reporte_asistencia(
    IN p_desde   DATE,
    IN p_hasta   DATE,
    IN p_oficina VARCHAR(100)
)
BEGIN
    SET time_zone = '-05:00';
    SELECT e.tipoEvento,
           COUNT(DISTINCT e.idEvento)                                     AS totalEventos,
           COUNT(i.idInscripcion)                                         AS totalInscritos,
           SUM(CASE WHEN i.estadoInscripcion = 'CONFIRMADA' THEN 1 ELSE 0 END)         AS totalAsistentes,
           ROUND(CASE WHEN COUNT(i.idInscripcion) > 0
                THEN (SUM(CASE WHEN i.estadoInscripcion = 'CONFIRMADA' THEN 1 ELSE 0 END) * 100.0 / COUNT(i.idInscripcion))
                ELSE 0 END, 1)                                            AS tasaAsistencia
    FROM EVENTO e
    JOIN ESPACIO esp    ON esp.idEspacio = e.idEspacio
    LEFT JOIN OFICINA o ON o.idOficina = esp.idOficina
    LEFT JOIN INSCRIPCION i ON i.idEvento = e.idEvento AND i.estadoInscripcion <> 'CANCELADA'
    WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO', 'TERMINADO')
      AND (e.fecha < CURDATE() OR (e.fecha = CURDATE() AND e.horaFin <= CURTIME()))
      AND (p_desde IS NULL OR e.fecha >= p_desde)
      AND (p_hasta IS NULL OR e.fecha <= p_hasta)
      AND (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY e.tipoEvento
    ORDER BY totalEventos DESC;

    SELECT e.idEvento,
           e.nombre                                                       AS nombreEvento,
           e.tipoEvento,
           e.fecha,
           e.horaInicio,
           e.horaFin,
           esp.nombre                                                     AS espacio,
           esp.capacidadMaxima,
           o.nombre                                                       AS oficina,
           COUNT(i.idInscripcion)                                         AS inscritos,
           SUM(CASE WHEN i.estadoInscripcion = 'CONFIRMADA' THEN 1 ELSE 0 END)         AS asistentes,
           ROUND(CASE WHEN COUNT(i.idInscripcion) > 0
                THEN (SUM(CASE WHEN i.estadoInscripcion = 'CONFIRMADA' THEN 1 ELSE 0 END) * 100.0 / COUNT(i.idInscripcion))
                ELSE 0 END, 1)                                            AS tasaAsistencia
    FROM EVENTO e
    JOIN ESPACIO esp    ON esp.idEspacio = e.idEspacio
    LEFT JOIN OFICINA o ON o.idOficina = esp.idOficina
    LEFT JOIN INSCRIPCION i ON i.idEvento = e.idEvento AND i.estadoInscripcion <> 'CANCELADA'
    WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO', 'TERMINADO')
      AND (e.fecha < CURDATE() OR (e.fecha = CURDATE() AND e.horaFin <= CURTIME()))
      AND (p_desde IS NULL OR e.fecha >= p_desde)
      AND (p_hasta IS NULL OR e.fecha <= p_hasta)
      AND (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY e.idEvento, e.nombre, e.tipoEvento, e.fecha, e.horaInicio, e.horaFin, esp.nombre, esp.capacidadMaxima, o.nombre
    ORDER BY e.fecha DESC;
END$$

CREATE PROCEDURE sp_reporte_ocupacion(
    IN p_desde   DATE,
    IN p_hasta   DATE,
    IN p_oficina VARCHAR(100)
)
BEGIN
    SET time_zone = '-05:00';
    SELECT o.idOficina,
           o.nombre                                                       AS oficina,
           COUNT(DISTINCT esp.idEspacio)                                  AS espacios,
           COUNT(DISTINCT e.idEvento)                                     AS eventos,
           COALESCE(ROUND(AVG(CASE WHEN e.idEvento IS NOT NULL AND esp.capacidadMaxima > 0 THEN LEAST(100, COALESCE((SELECT COUNT(*) FROM INSCRIPCION ins WHERE ins.idEvento = e.idEvento AND ins.estadoInscripcion = 'CONFIRMADA'), 0) * 100.0 / esp.capacidadMaxima) END), 1), 0)                                            AS aforoPromedio
    FROM OFICINA o
    JOIN ESPACIO esp ON esp.idOficina = o.idOficina
    LEFT JOIN EVENTO e ON e.idEspacio = esp.idEspacio
                      AND e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO', 'TERMINADO')
                      AND (e.fecha < CURDATE() OR (e.fecha = CURDATE() AND e.horaFin <= CURTIME()))
                      AND (p_desde IS NULL OR e.fecha >= p_desde)
                      AND (p_hasta IS NULL OR e.fecha <= p_hasta)
    WHERE (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY o.idOficina, o.nombre
    ORDER BY eventos DESC, o.nombre ASC;

    SELECT esp.idEspacio,
           esp.nombre                                                     AS espacio,
           esp.tipoEspacio,
           o.nombre                                                       AS oficina,
           esp.capacidadMaxima,
           COUNT(DISTINCT e.idEvento)                                     AS usos,
           COALESCE(SUM(sub.asistentes), 0)                               AS asistentes,
           ROUND(CASE WHEN esp.capacidadMaxima > 0 AND COUNT(DISTINCT e.idEvento) > 0
                THEN LEAST(100, COALESCE(SUM(sub.asistentes), 0) * 100.0 / (esp.capacidadMaxima * COUNT(DISTINCT e.idEvento)))
                ELSE 0 END, 1)                                            AS aforoPromedio
    FROM ESPACIO esp
    LEFT JOIN OFICINA o ON o.idOficina = esp.idOficina
    LEFT JOIN EVENTO e  ON e.idEspacio = esp.idEspacio
                       AND e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO', 'TERMINADO')
                       AND (e.fecha < CURDATE() OR (e.fecha = CURDATE() AND e.horaFin <= CURTIME()))
                       AND (p_desde IS NULL OR e.fecha >= p_desde)
                       AND (p_hasta IS NULL OR e.fecha <= p_hasta)
    LEFT JOIN (
        SELECT idEvento, COUNT(*) AS asistentes
        FROM INSCRIPCION
        WHERE estadoInscripcion = 'CONFIRMADA'
        GROUP BY idEvento
    ) sub ON sub.idEvento = e.idEvento
    WHERE (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY esp.idEspacio, esp.nombre, esp.tipoEspacio, o.nombre, esp.capacidadMaxima
    ORDER BY usos DESC, esp.nombre ASC;
END$$

CREATE PROCEDURE sp_reporte_volumen(
    IN p_desde   DATE,
    IN p_hasta   DATE,
    IN p_oficina VARCHAR(100)
)
BEGIN
    SET time_zone = '-05:00';
    SELECT YEAR(e.fecha)                                                  AS anio,
           MONTH(e.fecha)                                                 AS mes,
           COUNT(DISTINCT e.idEvento)                                     AS totalEventos,
           COUNT(i.idInscripcion)                                         AS totalInscritos,
           SUM(CASE WHEN i.estadoInscripcion = 'CONFIRMADA' THEN 1 ELSE 0 END)         AS totalAsistentes
    FROM EVENTO e
    JOIN ESPACIO esp    ON esp.idEspacio = e.idEspacio
    LEFT JOIN OFICINA o ON o.idOficina = esp.idOficina
    LEFT JOIN INSCRIPCION i ON i.idEvento = e.idEvento AND i.estadoInscripcion <> 'CANCELADA'
    WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO', 'TERMINADO')
      AND (e.fecha < CURDATE() OR (e.fecha = CURDATE() AND e.horaFin <= CURTIME()))
      AND (p_desde IS NULL OR e.fecha >= p_desde)
      AND (p_hasta IS NULL OR e.fecha <= p_hasta)
      AND (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY YEAR(e.fecha), MONTH(e.fecha)
    ORDER BY anio ASC, mes ASC;

    SELECT COALESCE(NULLIF(org.unidad, ''), c.nombre, 'Sin organizacion') AS facultad,
           COUNT(DISTINCT e.idEvento)                                     AS totalEventos,
           COUNT(i.idInscripcion)                                         AS totalInscritos,
           SUM(CASE WHEN i.estadoInscripcion = 'CONFIRMADA' THEN 1 ELSE 0 END)         AS totalAsistentes,
           ROUND(CASE WHEN COUNT(DISTINCT e.idEvento) > 0
                THEN (SUM(CASE WHEN i.estadoInscripcion = 'CONFIRMADA' THEN 1 ELSE 0 END) * 1.0 / COUNT(DISTINCT e.idEvento))
                ELSE 0 END, 1)                                            AS promedioPorEvento
    FROM EVENTO e
    JOIN ESPACIO esp           ON esp.idEspacio = e.idEspacio
    LEFT JOIN OFICINA o        ON o.idOficina = esp.idOficina
    LEFT JOIN ASISTENTE a           ON a.idAsistente = e.idOrganizador
    LEFT JOIN CATEGORIA_USUARIO c   ON c.idCategoriaUsuario = a.idCategoriaUsuario
    LEFT JOIN ORGANIZADOR org       ON org.idAsistente = a.idAsistente
    LEFT JOIN INSCRIPCION i    ON i.idEvento = e.idEvento AND i.estadoInscripcion <> 'CANCELADA'
    WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO', 'TERMINADO')
      AND (e.fecha < CURDATE() OR (e.fecha = CURDATE() AND e.horaFin <= CURTIME()))
      AND (p_desde IS NULL OR e.fecha >= p_desde)
      AND (p_hasta IS NULL OR e.fecha <= p_hasta)
      AND (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY COALESCE(NULLIF(org.unidad, ''), c.nombre, 'Sin organizacion')
    ORDER BY totalEventos DESC;
END$$

CREATE PROCEDURE sp_listar_auditorias_filtro(
    IN p_texto  VARCHAR(150),
    IN p_accion VARCHAR(100),
    IN p_desde  DATETIME,
    IN p_hasta  DATETIME,
    IN p_limite INT
)
BEGIN
    SELECT ra.idRegistro,
           ra.idUsuario,
           COALESCE(CONCAT(a.nombres, ' ', a.apellidoPaterno), 'Sistema') AS usuario,
           COALESCE(cu.nombre, 'Sistema')                                 AS rol,
           ra.accionRealizada                                             AS accion,
           ra.entidadAfectada,
           ra.idEntidadAfectada,
           COALESCE(e.idEvento, CAST(ra.idEntidadAfectada AS CHAR), '')   AS idEvento,
           COALESCE(e.nombre, '')                                         AS nombreEvento,
           ra.estadoAnterior,
           ra.estadoNuevo,
           ra.motivo,
           ra.fechaHora,
           ra.hashPrevio,
           ra.hashRegistro
    FROM REGISTRO_AUDITORIA ra
    LEFT JOIN USUARIO u            ON u.idUsuario = ra.idUsuario
    LEFT JOIN ASISTENTE a          ON a.idAsistente = u.idAsistente
    LEFT JOIN CATEGORIA_USUARIO cu ON cu.idCategoriaUsuario = a.idCategoriaUsuario
    LEFT JOIN EVENTO e             ON ra.entidadAfectada = 'EVENTO'
                                  AND e.idEvento = CONCAT('EV-', LPAD(ra.idEntidadAfectada, 3, '0'))
    WHERE (p_accion IS NULL OR p_accion = '' OR ra.accionRealizada = p_accion)
      AND (p_desde IS NULL OR ra.fechaHora >= p_desde)
      AND (p_hasta IS NULL OR ra.fechaHora <= p_hasta)
      AND (p_texto IS NULL OR p_texto = '' OR (
          ra.motivo LIKE CONCAT('%', p_texto, '%')
          OR a.nombres LIKE CONCAT('%', p_texto, '%')
          OR a.apellidoPaterno LIKE CONCAT('%', p_texto, '%')
          OR e.nombre LIKE CONCAT('%', p_texto, '%')
          OR e.idEvento LIKE CONCAT('%', p_texto, '%')
          OR CAST(ra.idEntidadAfectada AS CHAR) LIKE CONCAT('%', p_texto, '%')
      ))
    ORDER BY ra.fechaHora DESC, ra.idRegistro DESC
    LIMIT p_limite;
END$$

DELIMITER ;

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

USE eventia;
SET NAMES utf8mb4;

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

DROP TRIGGER IF EXISTS trg_auditoria_no_update;
DROP TRIGGER IF EXISTS trg_auditoria_no_delete;

CALL sp_tmp_agregar_columna('REGISTRO_AUDITORIA', 'hashPrevio',   'CHAR(64) NULL');
CALL sp_tmp_agregar_columna('REGISTRO_AUDITORIA', 'hashRegistro', 'CHAR(64) NULL');
DROP PROCEDURE IF EXISTS sp_tmp_agregar_columna;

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
            SET v_sinsello = v_sinsello + 1;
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

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS AUTO_AVISO (
    tipo           VARCHAR(30)  NOT NULL,
    referencia     VARCHAR(60)  NOT NULL,
    idDestinatario INT UNSIGNED NOT NULL,
    fechaEnvio     DATETIME     NOT NULL,
    PRIMARY KEY (tipo, referencia, idDestinatario),
    CONSTRAINT fk_autoaviso_destinatario FOREIGN KEY (idDestinatario)
        REFERENCES ASISTENTE (idAsistente) ON DELETE CASCADE
) ENGINE=InnoDB;

ALTER TABLE INSCRIPCION
    MODIFY COLUMN estadoInscripcion ENUM('PENDIENTE','CONFIRMADA','REPROGRAMADA','CANCELADA','EN_ESPERA')
        NOT NULL DEFAULT 'PENDIENTE';

CREATE OR REPLACE VIEW vw_administrador_de_oficina AS
SELECT ad.idOficina, MIN(ad.idAsistente) AS idAdministrador
  FROM ADMINISTRADOR ad
  JOIN ASISTENTE a ON a.idAsistente = ad.idAsistente AND a.esActivo = 'ACTIVO'
 GROUP BY ad.idOficina;

CREATE OR REPLACE VIEW vw_autoridad_de_espacio AS
SELECT es.idEspacio, au.idAsistente AS idAutoridad
  FROM ESPACIO es
 CROSS JOIN AUTORIDAD au
  JOIN ASISTENTE a ON a.idAsistente = au.idAsistente AND a.esActivo = 'ACTIVO'
 WHERE NOT EXISTS (SELECT 1 FROM DIRECCION_OFICINA dof JOIN DIRECCION d ON d.idDireccion = dof.idDireccion
                    WHERE dof.idOficina = es.idOficina AND d.idAutoridad IS NOT NULL)
    OR EXISTS (SELECT 1 FROM DIRECCION_OFICINA dof JOIN DIRECCION d ON d.idDireccion = dof.idDireccion
                WHERE dof.idOficina = es.idOficina AND d.idAutoridad = au.idAsistente);

DROP PROCEDURE IF EXISTS sp_generar_borradores_actas;
DROP PROCEDURE IF EXISTS sp_aplicar_salida_a_inventario;
DROP PROCEDURE IF EXISTS sp_publicar_avisos_automaticos;
DROP PROCEDURE IF EXISTS sp_ejecutar_automatizaciones;

DELIMITER $$

CREATE PROCEDURE sp_generar_borradores_actas(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    INSERT IGNORE INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro)
    SELECT CONCAT('REC-', e.idEvento), 'RECEPCION', e.idEvento, 'BUENO', '', NOW()
      FROM EVENTO e
     WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
       AND e.fecha >= CURDATE()
       AND (p_idEvento IS NULL OR e.idEvento = p_idEvento)
       AND NOT EXISTS (SELECT 1 FROM ACTA r WHERE r.idEvento = e.idEvento AND r.tipoActa = 'RECEPCION');

    INSERT IGNORE INTO ACTA_RECEPCION (idActa, mobiliarioCompleto, observacionesEntrega)
    SELECT a.idActa, TRUE, NULL
      FROM ACTA a
     WHERE a.tipoActa = 'RECEPCION'
       AND (p_idEvento IS NULL OR a.idEvento = p_idEvento)
       AND NOT EXISTS (SELECT 1 FROM ACTA_RECEPCION x WHERE x.idActa = a.idActa)
       AND NOT EXISTS (SELECT 1 FROM FIRMA_ACTA f WHERE f.idActa = a.idActa);

    INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado)
    SELECT a.idActa, ar.idArticulo, ar.nombre, it.cantidad, it.cantidad, 'DISPONIBLE'
      FROM ACTA a
      JOIN EVENTO e            ON e.idEvento = a.idEvento
      JOIN ITEM_INVENTARIO it  ON it.idEspacio = e.idEspacio
      JOIN ARTICULO ar         ON ar.idArticulo = it.idArticulo
     WHERE a.tipoActa = 'RECEPCION'
       AND (p_idEvento IS NULL OR a.idEvento = p_idEvento)
       AND NOT EXISTS (SELECT 1 FROM FIRMA_ACTA f WHERE f.idActa = a.idActa)
       AND NOT EXISTS (SELECT 1 FROM ACTA_ITEM x WHERE x.idActa = a.idActa);

    INSERT IGNORE INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro)
    SELECT CONCAT('SAL-', e.idEvento), 'SALIDA', e.idEvento, 'BUENO', '', NOW()
      FROM EVENTO e
     WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
       AND TIMESTAMP(e.fecha, e.horaFin) <= NOW()
       AND e.fecha >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
       AND (p_idEvento IS NULL OR e.idEvento = p_idEvento)
       AND EXISTS (SELECT 1 FROM ACTA r JOIN FIRMA_ACTA fo ON fo.idActa = r.idActa AND fo.rolFirmante = 'ORGANIZADOR'
                    WHERE r.idEvento = e.idEvento AND r.tipoActa = 'RECEPCION')
       AND NOT EXISTS (SELECT 1 FROM ACTA s WHERE s.idEvento = e.idEvento AND s.tipoActa = 'SALIDA');

    INSERT IGNORE INTO ACTA_ITEM (idActa, idArticulo, nombreArticulo, cantidadEsperada, cantidadVerificada, estado)
    SELECT s.idActa, ai.idArticulo, ai.nombreArticulo, ai.cantidadVerificada, ai.cantidadVerificada, 'DISPONIBLE'
      FROM ACTA s
      JOIN ACTA r       ON r.idEvento = s.idEvento AND r.tipoActa = 'RECEPCION'
      JOIN ACTA_ITEM ai ON ai.idActa = r.idActa
     WHERE s.tipoActa = 'SALIDA'
       AND (p_idEvento IS NULL OR s.idEvento = p_idEvento)
       AND NOT EXISTS (SELECT 1 FROM FIRMA_ACTA f WHERE f.idActa = s.idActa)
       AND NOT EXISTS (SELECT 1 FROM ACTA_ITEM x WHERE x.idActa = s.idActa);

    DELETE a FROM ACTA a
      JOIN EVENTO e ON e.idEvento = a.idEvento
     WHERE e.tipoEstadoEvento IN ('CANCELADO', 'RECHAZADO')
       AND (p_idEvento IS NULL OR a.idEvento = p_idEvento)
       AND NOT EXISTS (SELECT 1 FROM FIRMA_ACTA f WHERE f.idActa = a.idActa);
END$$

CREATE PROCEDURE sp_aplicar_salida_a_inventario(
    IN p_idActa VARCHAR(30)
)
BEGIN
    DECLARE v_incidencias INT DEFAULT 0;

    SELECT COUNT(*) INTO v_incidencias
      FROM ACTA_ITEM ai
     WHERE ai.idActa = p_idActa
       AND (ai.cantidadVerificada < ai.cantidadEsperada OR ai.estado <> 'DISPONIBLE');

    UPDATE ITEM_INVENTARIO it
      JOIN ACTA a       ON a.idActa = p_idActa AND a.tipoActa = 'SALIDA'
      JOIN EVENTO e     ON e.idEvento = a.idEvento AND e.idEspacio = it.idEspacio
      JOIN ACTA_ITEM ai ON ai.idActa = a.idActa AND ai.idArticulo = it.idArticulo
       SET it.cantidad = ai.cantidadVerificada
     WHERE ai.cantidadVerificada < ai.cantidadEsperada;

    IF v_incidencias > 0 THEN
        INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono, rol)
        SELECT 'Daños o faltantes en un espacio',
               CONCAT('La devolución de ', es.nombre, ' (', e.nombre, ') reportó ', v_incidencias,
                      ' artículo(s) con daños o faltantes. El inventario del espacio quedó con lo contado: repón o da de baja lo que corresponda.'),
               NOW(), 'ENVIADA', va.idAutoridad, e.idEvento, CONCAT('actas/ver/', p_idActa), 'bi-exclamation-triangle', 'AUTORIDAD'
          FROM ACTA a
          JOIN EVENTO e ON e.idEvento = a.idEvento
          JOIN ESPACIO es ON es.idEspacio = e.idEspacio
          JOIN vw_autoridad_de_espacio va ON va.idEspacio = es.idEspacio
         WHERE a.idActa = p_idActa;
    END IF;
END$$

CREATE PROCEDURE sp_publicar_avisos_automaticos()
BEGIN
    INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono, rol)
    SELECT t.asunto, t.mensaje, NOW(), 'ENVIADA', t.idDestinatario, t.idEvento, t.enlace, t.icono, t.rol
      FROM tmp_avisos t
     WHERE NOT EXISTS (SELECT 1 FROM AUTO_AVISO x
                        WHERE x.tipo = t.tipo AND x.referencia = t.referencia AND x.idDestinatario = t.idDestinatario);

    INSERT IGNORE INTO AUTO_AVISO (tipo, referencia, idDestinatario, fechaEnvio)
    SELECT DISTINCT t.tipo, t.referencia, t.idDestinatario, NOW() FROM tmp_avisos t;

    DELETE FROM tmp_avisos;
END$$

CREATE PROCEDURE sp_ejecutar_automatizaciones()
BEGIN
    SET time_zone = '-05:00';

    UPDATE EVENTO
       SET tipoEstadoEvento = 'TERMINADO'
     WHERE tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
       AND (fecha < CURDATE() OR (fecha = CURDATE() AND horaFin <= CURTIME()));

    CREATE TEMPORARY TABLE IF NOT EXISTS tmp_avisos (
        tipo           VARCHAR(30)  NOT NULL,
        referencia     VARCHAR(60)  NOT NULL,
        idDestinatario INT UNSIGNED NOT NULL,
        asunto         VARCHAR(150) NOT NULL,
        mensaje        TEXT         NOT NULL,
        idEvento       VARCHAR(20)  NULL,
        enlace         VARCHAR(200) NULL,
        icono          VARCHAR(40)  NULL,
        rol            VARCHAR(20)  NOT NULL DEFAULT 'ASISTENTE'
    );
    DELETE FROM tmp_avisos;

    CALL sp_generar_borradores_actas(NULL);

    INSERT INTO tmp_avisos
    SELECT 'REC24', CONCAT(e.idEvento, '|', e.fecha, '|', e.horaInicio), i.idAsistente,
           'Recordatorio: tu evento empieza pronto',
           CONCAT('«', e.nombre, '» es el ', DATE_FORMAT(e.fecha, '%d/%m/%Y'), ' a las ',
                  TIME_FORMAT(e.horaInicio, '%H:%i'), ' en ', es.nombre, '.'),
           e.idEvento, CONCAT('eventos/ver/', e.idEvento), 'bi-alarm', 'ASISTENTE'
      FROM EVENTO e
      JOIN ESPACIO es    ON es.idEspacio = e.idEspacio
      JOIN INSCRIPCION i ON i.idEvento = e.idEvento AND i.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')
     WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
       AND TIMESTAMP(e.fecha, e.horaInicio) > NOW()
       AND TIMESTAMP(e.fecha, e.horaInicio) <= NOW() + INTERVAL 24 HOUR
    UNION ALL
    SELECT 'REC24', CONCAT(e.idEvento, '|', e.fecha, '|', e.horaInicio), e.idOrganizador,
           'Recordatorio: tu evento empieza pronto',
           CONCAT('«', e.nombre, '» es el ', DATE_FORMAT(e.fecha, '%d/%m/%Y'), ' a las ',
                  TIME_FORMAT(e.horaInicio, '%H:%i'), ' en ', es.nombre, '. Hay ',
                  (SELECT COUNT(*) FROM INSCRIPCION i2 WHERE i2.idEvento = e.idEvento
                      AND i2.estadoInscripcion IN ('PENDIENTE', 'CONFIRMADA')), ' inscritos.'),
           e.idEvento, CONCAT('solicitudes/seguimiento/', e.idEvento), 'bi-alarm', 'ORGANIZADOR'
      FROM EVENTO e
      JOIN ESPACIO es ON es.idEspacio = e.idEspacio
     WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
       AND TIMESTAMP(e.fecha, e.horaInicio) > NOW()
       AND TIMESTAMP(e.fecha, e.horaInicio) <= NOW() + INTERVAL 24 HOUR;

    INSERT INTO tmp_avisos
    SELECT 'FIRMA48', ac.idActa, e.idOrganizador,
           'Tienes un acta sin firmar',
           CONCAT('El acta ', ac.idActa, ' de «', e.nombre, '» espera tu firma desde hace más de 48 horas.'),
           e.idEvento, CONCAT('actas/ver/', ac.idActa), 'bi-pen', 'ORGANIZADOR'
      FROM ACTA ac
      JOIN EVENTO e ON e.idEvento = ac.idEvento
      JOIN FIRMA_ACTA fa ON fa.idActa = ac.idActa AND fa.rolFirmante = 'ADMINISTRADOR'
     WHERE fa.fechaHora <= NOW() - INTERVAL 48 HOUR
       AND e.tipoEstadoEvento NOT IN ('CANCELADO', 'RECHAZADO')
       AND NOT EXISTS (SELECT 1 FROM FIRMA_ACTA fo WHERE fo.idActa = ac.idActa AND fo.rolFirmante = 'ORGANIZADOR');

    INSERT INTO tmp_avisos
    SELECT 'ADM_SALIDA', e.idEvento, va.idAdministrador,
           'Acta de salida por registrar',
           CONCAT('«', e.nombre, '» ya terminó. Cuenta el inventario de ', es.nombre,
                  ' y completa el acta de salida (el borrador está listo).'),
           e.idEvento, CONCAT('actas/salida/registrar/', e.idEvento), 'bi-box-arrow-right', 'ADMINISTRADOR'
      FROM EVENTO e
      JOIN ESPACIO es ON es.idEspacio = e.idEspacio
      JOIN vw_administrador_de_oficina va ON va.idOficina = es.idOficina
     WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO', 'TERMINADO')
       AND (e.fecha < CURDATE() OR (e.fecha = CURDATE() AND e.horaFin <= CURTIME()))
       AND e.fecha >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
       AND EXISTS (SELECT 1 FROM ACTA r JOIN FIRMA_ACTA fo ON fo.idActa = r.idActa AND fo.rolFirmante = 'ORGANIZADOR'
                    WHERE r.idEvento = e.idEvento AND r.tipoActa = 'RECEPCION')
       AND NOT EXISTS (SELECT 1 FROM ACTA s JOIN FIRMA_ACTA fa ON fa.idActa = s.idActa AND fa.rolFirmante = 'ADMINISTRADOR'
                        WHERE s.idEvento = e.idEvento AND s.tipoActa = 'SALIDA');

    INSERT INTO tmp_avisos
    SELECT 'ENCUESTA', e.idEvento, i.idAsistente,
           'Cuéntanos cómo estuvo el evento',
           CONCAT('«', e.nombre, '» ya terminó. Responde la encuesta de satisfacción: tienes 7 días.'),
           e.idEvento, CONCAT('encuestas/registrar/', i.idInscripcion), 'bi-star', 'ASISTENTE'
      FROM EVENTO e
      JOIN INSCRIPCION i ON i.idEvento = e.idEvento
     WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO', 'TERMINADO')
       AND (e.fecha < CURDATE() OR (e.fecha = CURDATE() AND e.horaFin <= CURTIME()))
       AND e.fecha >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)
       AND i.estadoInscripcion = 'CONFIRMADA'
       AND NOT EXISTS (SELECT 1 FROM ENCUESTA enc WHERE enc.idInscripcion = i.idInscripcion);

    CALL sp_publicar_avisos_automaticos();
END$$

DELIMITER ;


USE eventia;
SET NAMES utf8mb4;
SET SQL_SAFE_UPDATES = 0;

INSERT IGNORE INTO DIRECCION (nombre) VALUES
    ('Direccion de Infraestructura y Servicios Generales'),
    ('Direccion de Biblioteca y Recursos de Informacion'),
    ('Direccion Academica'),
    ('Direccion de Comunicaciones e Imagen Institucional');

INSERT IGNORE INTO OFICINA (nombre) VALUES
    ('Oficina de Eventos y Protocolo'),
    ('Oficina de Deportes'),
    ('Oficina de Biblioteca'),
    ('Oficina de Mantenimiento y Areas Verdes'),
    ('Oficina de Laboratorios de Ciencias');

DELETE dof FROM DIRECCION_OFICINA dof
  JOIN OFICINA o ON o.idOficina = dof.idOficina
 WHERE o.nombre IN ('Oficina de Infraestructura', 'Oficina de Servicios Informaticos', 'Oficina de Eventos y Protocolo',
                    'Oficina de Deportes', 'Oficina de Biblioteca', 'Oficina de Mantenimiento y Areas Verdes',
                    'Oficina de Laboratorios de Ciencias');

INSERT INTO DIRECCION_OFICINA (idDireccion, idOficina)
SELECT d.idDireccion, o.idOficina
  FROM (SELECT 'Oficina de Deportes' AS ofi, 'Direccion de Asuntos Estudiantiles' AS dir
        UNION ALL SELECT 'Oficina de Servicios Informaticos',        'Direccion de Tecnologias de Informacion'
        UNION ALL SELECT 'Oficina de Infraestructura',               'Direccion de Infraestructura y Servicios Generales'
        UNION ALL SELECT 'Oficina de Mantenimiento y Areas Verdes',  'Direccion de Infraestructura y Servicios Generales'
        UNION ALL SELECT 'Oficina de Biblioteca',                    'Direccion de Biblioteca y Recursos de Informacion'
        UNION ALL SELECT 'Oficina de Laboratorios de Ciencias',      'Direccion Academica'
        UNION ALL SELECT 'Oficina de Eventos y Protocolo',           'Direccion de Comunicaciones e Imagen Institucional') m
  JOIN OFICINA o   ON o.nombre = m.ofi
  JOIN DIRECCION d ON d.nombre = m.dir;

UPDATE ESPACIO SET ubicacion = 'Facultad de Ciencias e Ingenieria'
 WHERE nombre = 'Auditorio de Ingenieria' AND ubicacion = 'Pabellon V - 1er piso';

INSERT IGNORE INTO ESPACIO (nombre, tipoEspacio, ubicacion, capacidadMaxima, idOficina)
SELECT m.nombre, m.tipo, m.ubicacion, m.capacidad, o.idOficina
  FROM (
        SELECT 'Auditorio de Ingenieria' AS nombre, 'AUDITORIO' AS tipo, 'Facultad de Ciencias e Ingenieria' AS ubicacion, 120 AS capacidad, 'Oficina de Eventos y Protocolo' AS ofi
  UNION ALL SELECT 'Laboratorio V-201',             'LABORATORIO',         'Pabellon V - 2do piso',               30,  'Oficina de Laboratorios de Ciencias'
  UNION ALL SELECT 'Sala de usos multiples A',      'SALA_USOS_MULTIPLES', 'Complejo Mac Gregor',                 60,  'Oficina de Eventos y Protocolo'
  UNION ALL SELECT 'Aula H-203',                    'SALON',               'Pabellon H - 2do piso',               45,  'Oficina de Infraestructura'
  UNION ALL SELECT 'Cancha de futbol',              'CANCHA_DEPORTIVA',    'Complejo Polideportivo',              200, 'Oficina de Deportes'
  UNION ALL SELECT 'Sala de estudio BC-301',        'SALA_ESTUDIO',        'Biblioteca Central',                  35,  'Oficina de Biblioteca'
  UNION ALL SELECT 'Explanada de Letras',           'AREA_VERDE',          'Frente a Letras',                     500, 'Oficina de Mantenimiento y Areas Verdes'
  UNION ALL SELECT 'Auditorio Principal',           'AUDITORIO',           'Campus Central - Edificio Principal', 400, 'Oficina de Eventos y Protocolo'
  UNION ALL SELECT 'Auditorio de Letras',           'AUDITORIO',           'Facultad de Letras - 1er piso',       250, 'Oficina de Eventos y Protocolo'
  UNION ALL SELECT 'Auditorio de Ciencias Sociales','AUDITORIO',           'Facultad de Ciencias Sociales',       180, 'Oficina de Eventos y Protocolo'
  UNION ALL SELECT 'Aula H-101',                    'SALON',               'Pabellon H - 1er piso',               40,  'Oficina de Infraestructura'
  UNION ALL SELECT 'Aula H-305',                    'SALON',               'Pabellon H - 3er piso',               50,  'Oficina de Infraestructura'
  UNION ALL SELECT 'Aula V-102',                    'SALON',               'Pabellon V - 1er piso',               60,  'Oficina de Infraestructura'
  UNION ALL SELECT 'Aula magna de Derecho',         'SALON',               'Facultad de Derecho - 2do piso',      90,  'Oficina de Infraestructura'
  UNION ALL SELECT 'Laboratorio V-202',             'LABORATORIO',         'Pabellon V - 2do piso',               30,  'Oficina de Laboratorios de Ciencias'
  UNION ALL SELECT 'Laboratorio de Computo L-01',   'LABORATORIO',         'Pabellon L - 1er piso',               40,  'Oficina de Servicios Informaticos'
  UNION ALL SELECT 'Laboratorio de Computo L-02',   'LABORATORIO',         'Pabellon L - 1er piso',               40,  'Oficina de Servicios Informaticos'
  UNION ALL SELECT 'Laboratorio de Fisica',         'LABORATORIO',         'Pabellon de Ciencias - 2do piso',     25,  'Oficina de Laboratorios de Ciencias'
  UNION ALL SELECT 'Laboratorio de Quimica',        'LABORATORIO',         'Pabellon de Ciencias - 1er piso',     25,  'Oficina de Laboratorios de Ciencias'
  UNION ALL SELECT 'Sala de usos multiples B',      'SALA_USOS_MULTIPLES', 'Complejo Mac Gregor',                 80,  'Oficina de Eventos y Protocolo'
  UNION ALL SELECT 'Sala de reuniones Rectorado',   'SALA_USOS_MULTIPLES', 'Edificio Principal - 3er piso',       20,  'Oficina de Eventos y Protocolo'
  UNION ALL SELECT 'Sala de conferencias CISE',     'SALA_USOS_MULTIPLES', 'Pabellon de Ingenieria - 3er piso',   70,  'Oficina de Servicios Informaticos'
  UNION ALL SELECT 'Sala de estudio BC-302',        'SALA_ESTUDIO',        'Biblioteca Central',                  35,  'Oficina de Biblioteca'
  UNION ALL SELECT 'Sala de estudio grupal BC-101', 'SALA_ESTUDIO',        'Biblioteca Central - 1er piso',       12,  'Oficina de Biblioteca'
  UNION ALL SELECT 'Cancha de basquet',             'CANCHA_DEPORTIVA',    'Complejo Polideportivo',              150, 'Oficina de Deportes'
  UNION ALL SELECT 'Cancha de voley',               'CANCHA_DEPORTIVA',    'Complejo Polideportivo',              120, 'Oficina de Deportes'
  UNION ALL SELECT 'Losa multiuso',                 'CANCHA_DEPORTIVA',    'Complejo Polideportivo',              100, 'Oficina de Deportes'
  UNION ALL SELECT 'Jardin de Ciencias',            'AREA_VERDE',          'Frente a Pabellon de Ciencias',       300, 'Oficina de Mantenimiento y Areas Verdes'
  UNION ALL SELECT 'Plaza Central',                 'AREA_VERDE',          'Campus Central',                      800, 'Oficina de Mantenimiento y Areas Verdes'
  UNION ALL SELECT 'Patio de Derecho',              'AREA_VERDE',          'Facultad de Derecho',                 200, 'Oficina de Mantenimiento y Areas Verdes'
       ) m
  JOIN OFICINA o ON o.nombre = m.ofi;

UPDATE ESPACIO e
  JOIN (SELECT 'Auditorio de Ingenieria' AS nombre, 'Oficina de Eventos y Protocolo' AS ofi
  UNION ALL SELECT 'Laboratorio V-201',        'Oficina de Laboratorios de Ciencias'
  UNION ALL SELECT 'Sala de usos multiples A', 'Oficina de Eventos y Protocolo'
  UNION ALL SELECT 'Cancha de futbol',         'Oficina de Deportes'
  UNION ALL SELECT 'Sala de estudio BC-301',   'Oficina de Biblioteca'
  UNION ALL SELECT 'Explanada de Letras',      'Oficina de Mantenimiento y Areas Verdes') m ON m.nombre = e.nombre
  JOIN OFICINA o ON o.nombre = m.ofi
   SET e.idOficina = o.idOficina;

INSERT IGNORE INTO ITEM_INVENTARIO (idEspacio, idArticulo, cantidad)
SELECT e.idEspacio, a.idArticulo, v.cantidad
  FROM (
        SELECT 'Auditorio Principal' AS espacio, 'Butaca' AS articulo, 400 AS cantidad
  UNION ALL SELECT 'Auditorio Principal',            'Proyector multimedia',       2
  UNION ALL SELECT 'Auditorio Principal',            'Microfono inalambrico',      6
  UNION ALL SELECT 'Auditorio Principal',            'Sistema de sonido',          1
  UNION ALL SELECT 'Auditorio de Letras',            'Butaca',                     250
  UNION ALL SELECT 'Auditorio de Letras',            'Proyector multimedia',       1
  UNION ALL SELECT 'Auditorio de Letras',            'Microfono inalambrico',      4
  UNION ALL SELECT 'Auditorio de Ciencias Sociales', 'Butaca',                     180
  UNION ALL SELECT 'Auditorio de Ciencias Sociales', 'Proyector multimedia',       1
  UNION ALL SELECT 'Auditorio de Ciencias Sociales', 'Podio',                      1
  UNION ALL SELECT 'Aula H-101',                     'Carpeta',                    40
  UNION ALL SELECT 'Aula H-101',                     'Pizarra acrilica',           1
  UNION ALL SELECT 'Aula H-305',                     'Carpeta',                    50
  UNION ALL SELECT 'Aula H-305',                     'Proyector multimedia',       1
  UNION ALL SELECT 'Aula V-102',                     'Carpeta',                    60
  UNION ALL SELECT 'Aula V-102',                     'Pizarra acrilica',           2
  UNION ALL SELECT 'Aula magna de Derecho',          'Butaca',                     90
  UNION ALL SELECT 'Aula magna de Derecho',          'Proyector multimedia',       1
  UNION ALL SELECT 'Laboratorio V-202',              'Computadora de escritorio',  30
  UNION ALL SELECT 'Laboratorio V-202',              'Pizarra acrilica',           2
  UNION ALL SELECT 'Laboratorio de Computo L-01',    'Computadora de escritorio',  40
  UNION ALL SELECT 'Laboratorio de Computo L-01',    'Punto de red cableado',      40
  UNION ALL SELECT 'Laboratorio de Computo L-02',    'Computadora de escritorio',  40
  UNION ALL SELECT 'Laboratorio de Computo L-02',    'Punto de red cableado',      40
  UNION ALL SELECT 'Laboratorio de Fisica',          'Pizarra acrilica',           1
  UNION ALL SELECT 'Laboratorio de Fisica',          'Extintor',                   2
  UNION ALL SELECT 'Laboratorio de Quimica',         'Pizarra acrilica',           1
  UNION ALL SELECT 'Laboratorio de Quimica',         'Extintor',                   2
  UNION ALL SELECT 'Sala de usos multiples B',       'Silla apilable',             80
  UNION ALL SELECT 'Sala de usos multiples B',       'Mesa plegable',              20
  UNION ALL SELECT 'Sala de reuniones Rectorado',    'Silla apilable',             20
  UNION ALL SELECT 'Sala de reuniones Rectorado',    'Pantalla LED',               1
  UNION ALL SELECT 'Sala de conferencias CISE',      'Silla apilable',             70
  UNION ALL SELECT 'Sala de conferencias CISE',      'Proyector multimedia',       1
  UNION ALL SELECT 'Sala de estudio BC-302',         'Mesa plegable',              8
  UNION ALL SELECT 'Sala de estudio BC-302',         'Punto de red cableado',      10
  UNION ALL SELECT 'Sala de estudio grupal BC-101',  'Mesa plegable',              2
  UNION ALL SELECT 'Sala de estudio grupal BC-101',  'Pizarra acrilica',           1
  UNION ALL SELECT 'Cancha de basquet',              'Tablero de basquet',         2
  UNION ALL SELECT 'Cancha de voley',                'Extintor',                   1
  UNION ALL SELECT 'Losa multiuso',                  'Extintor',                   1
  UNION ALL SELECT 'Jardin de Ciencias',             'Silla apilable',             100
  UNION ALL SELECT 'Plaza Central',                  'Sistema de sonido',          1
  UNION ALL SELECT 'Plaza Central',                  'Silla apilable',             200
  UNION ALL SELECT 'Patio de Derecho',               'Silla apilable',             80
       ) v
  JOIN ESPACIO e  ON e.nombre = v.espacio
  JOIN ARTICULO a ON a.nombre = v.articulo;

INSERT IGNORE INTO ASISTENTE (documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                              correoElectronico, idCategoriaUsuario, tipoCuenta, rolExterno)
SELECT '20205831', '20205831', 'Carlos Eduardo', 'Vargas', 'Reyes', 'a20205831@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA', 'AUTORIDAD' FROM CATEGORIA_USUARIO WHERE nombre = 'AUTORIDADES_UNIDAD_ACADEMICA'
UNION ALL
SELECT '20214725', '20214725', 'Ana Lucía', 'Castillo', 'Diaz', 'a20214725@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA', 'AUTORIDAD' FROM CATEGORIA_USUARIO WHERE nombre = 'AUTORIDADES_UNIDAD_ACADEMICA'
UNION ALL
SELECT '19800401', '19800401', 'Baptiste', 'Masseline', 'Magnan', 'a19800401@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA', 'AUTORIDAD' FROM CATEGORIA_USUARIO WHERE nombre = 'ALTAS_AUTORIDADES'
UNION ALL
SELECT '20209218', '20209218', 'Sebastián Mateo', 'Torres', 'Gutierrez', 'a20209218@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA', 'ADMINISTRADOR' FROM CATEGORIA_USUARIO WHERE nombre = 'CARGOS_ADMINISTRATIVOS'
UNION ALL
SELECT '20216504', '20216504', 'Gabriel Alejandro', 'Herrera', 'Espinoza', 'a20216504@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA', 'ADMINISTRADOR' FROM CATEGORIA_USUARIO WHERE nombre = 'CARGOS_ADMINISTRATIVOS'
UNION ALL
SELECT '20057238', '20057238', 'César Augusto', 'Ruiz', 'Vergara', 'a20057238@pucp.edu.pe',
       idCategoriaUsuario, 'PERSONA', 'ADMINISTRADOR' FROM CATEGORIA_USUARIO WHERE nombre = 'CARGOS_ADMINISTRATIVOS';

SET @id := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20205831');
CALL sp_sincronizar_roles_asistente(@id);
SET @id := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20214725');
CALL sp_sincronizar_roles_asistente(@id);
SET @id := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '19800401');
CALL sp_sincronizar_roles_asistente(@id);

SET @dir := (SELECT idDireccion FROM DIRECCION WHERE nombre = 'Direccion Academica');
SET @aut := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20205831');
CALL sp_asignar_autoridad_direccion(@dir, @aut);
SET @dir := (SELECT idDireccion FROM DIRECCION WHERE nombre = 'Direccion de Tecnologias de Informacion');
SET @aut := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20205831');
CALL sp_asignar_autoridad_direccion(@dir, @aut);
SET @dir := (SELECT idDireccion FROM DIRECCION WHERE nombre = 'Direccion de Asuntos Estudiantiles');
SET @aut := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20214725');
CALL sp_asignar_autoridad_direccion(@dir, @aut);
SET @dir := (SELECT idDireccion FROM DIRECCION WHERE nombre = 'Direccion de Infraestructura y Servicios Generales');
SET @aut := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20214725');
CALL sp_asignar_autoridad_direccion(@dir, @aut);
SET @dir := (SELECT idDireccion FROM DIRECCION WHERE nombre = 'Direccion de Comunicaciones e Imagen Institucional');
SET @aut := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '19800401');
CALL sp_asignar_autoridad_direccion(@dir, @aut);
SET @dir := (SELECT idDireccion FROM DIRECCION WHERE nombre = 'Direccion de Biblioteca y Recursos de Informacion');
SET @aut := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '19800401');
CALL sp_asignar_autoridad_direccion(@dir, @aut);

DELETE ad FROM ADMINISTRADOR ad
  JOIN ASISTENTE a ON a.idAsistente = ad.idAsistente
 WHERE a.codigoPUCP IN ('19950001', '19950002');

INSERT IGNORE INTO ADMINISTRADOR (idAsistente, cargo, idOficina)
SELECT a.idAsistente, m.cargo, o.idOficina
  FROM (SELECT '20209218' AS codigo, 'Administrador del Sistema' AS cargo, 'Oficina de Infraestructura' AS ofi
  UNION ALL SELECT '20209218', 'Administrador del Sistema', 'Oficina de Mantenimiento y Areas Verdes'
  UNION ALL SELECT '20209218', 'Administrador del Sistema', 'Oficina de Biblioteca'
  UNION ALL SELECT '20216504', 'Soporte TI FCI',            'Oficina de Servicios Informaticos'
  UNION ALL SELECT '20216504', 'Soporte TI FCI',            'Oficina de Laboratorios de Ciencias'
  UNION ALL SELECT '20057238', 'Organizador',               'Oficina de Eventos y Protocolo'
  UNION ALL SELECT '20057238', 'Organizador',               'Oficina de Deportes') m
  JOIN ASISTENTE a ON a.codigoPUCP = m.codigo
  JOIN OFICINA o   ON o.nombre = m.ofi;

SET @id := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20209218');
CALL sp_sincronizar_roles_asistente(@id);
SET @id := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20216504');
CALL sp_sincronizar_roles_asistente(@id);
SET @id := (SELECT idAsistente FROM ASISTENTE WHERE codigoPUCP = '20057238');
CALL sp_sincronizar_roles_asistente(@id);

UPDATE REGISTRO_APROBACION ra
  JOIN EVENTO ev        ON ev.idEvento = ra.idEvento
  JOIN ESPACIO es       ON es.idEspacio = ev.idEspacio
  JOIN ADMINISTRADOR ad ON ad.idOficina = es.idOficina
   SET ra.idResponsable = ad.idAsistente
 WHERE ra.tipoAprobacion = 'ADMINISTRADOR_ESPACIO' AND ra.estadoAprobacion = 'PENDIENTE';

UPDATE REGISTRO_APROBACION ra
  JOIN EVENTO ev             ON ev.idEvento = ra.idEvento
  JOIN ESPACIO es            ON es.idEspacio = ev.idEspacio
  JOIN DIRECCION_OFICINA dof ON dof.idOficina = es.idOficina
  JOIN DIRECCION d           ON d.idDireccion = dof.idDireccion AND d.idAutoridad IS NOT NULL
   SET ra.idResponsable = d.idAutoridad
 WHERE ra.tipoAprobacion = 'AUTORIDAD' AND ra.estadoAprobacion = 'PENDIENTE';

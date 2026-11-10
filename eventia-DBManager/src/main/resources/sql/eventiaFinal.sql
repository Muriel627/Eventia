
-- =====================================================================
-- 1. BASE DE DATOS
-- =====================================================================
DROP DATABASE IF EXISTS eventia;
CREATE DATABASE eventia CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE eventia;


-- =====================================================================
-- 2. TABLAS
-- =====================================================================

-- ---------------------------------------------------------------------
-- Catalogos y personas
-- ---------------------------------------------------------------------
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
    -- claves candidatas declaradas: se conservan aunque la PK sea subrogada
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

-- ---------------------------------------------------------------------
-- Estructura institucional
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- Espacios
-- ---------------------------------------------------------------------
CREATE TABLE ESPACIO (
                         idEspacio       INT UNSIGNED      NOT NULL AUTO_INCREMENT,
                         nombre          VARCHAR(100)      NOT NULL,
    -- RF-03: tipologia alineada con el catalogo de requisitos y con el enum Java TipoEspacio.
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

-- ---------------------------------------------------------------------
-- Eventos e inscripciones
-- ---------------------------------------------------------------------
CREATE TABLE EVENTO (
                        idEvento         VARCHAR(20)  NOT NULL,   -- codigo de negocio, igual que en el Java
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
                             estadoInscripcion ENUM('PENDIENTE','CONFIRMADA','REPROGRAMADA','CANCELADA')
                      NOT NULL DEFAULT 'PENDIENTE',
                             asistioAlEvento   BOOLEAN      NOT NULL DEFAULT FALSE,  -- asistencia efectiva (sp_marcar_asistencia_evento)
                             PRIMARY KEY (idInscripcion),
                             KEY idx_inscripcion_evento_estado (idEvento, estadoInscripcion),
                             CONSTRAINT fk_inscripcion_asistente FOREIGN KEY (idAsistente)
                                 REFERENCES ASISTENTE (idAsistente),
                             CONSTRAINT fk_inscripcion_evento FOREIGN KEY (idEvento)
                                 REFERENCES EVENTO (idEvento) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Aprobaciones
-- ---------------------------------------------------------------------
CREATE TABLE REGISTRO_APROBACION (
                                     idAprobacion     INT UNSIGNED NOT NULL AUTO_INCREMENT,
                                     idEvento         VARCHAR(20)  NOT NULL,
                                     tipoAprobacion   ENUM('AUTORIDAD','ADMINISTRADOR_ESPACIO') NOT NULL,
                                     estadoAprobacion ENUM('PENDIENTE','APROBADO','RECHAZADO') NOT NULL DEFAULT 'PENDIENTE',
                                     esObligatoria    BOOLEAN      NOT NULL DEFAULT TRUE,
                                     fechaEmision     DATETIME     NOT NULL,
                                     fechaRespuesta   DATETIME     NULL,
                                     motivoRechazo    TEXT         NULL,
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

-- ---------------------------------------------------------------------
-- Actas
-- ---------------------------------------------------------------------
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
                             puntaje                 TINYINT UNSIGNED NOT NULL DEFAULT 0,  -- calificacion 0-5 dada por el Admin
                             vistado                 BOOLEAN          NOT NULL DEFAULT FALSE,  -- visto bueno para futuras aprobaciones
                             PRIMARY KEY (idActa),
                             CONSTRAINT fk_actasalida_acta FOREIGN KEY (idActa)
                                 REFERENCES ACTA (idActa) ON DELETE CASCADE,
                             CONSTRAINT chk_salida_danios CHECK (
                                 (huboDanios = FALSE AND detalleDanios IS NULL) OR
                                 (huboDanios = TRUE  AND detalleDanios IS NOT NULL)
                                 ),
                             CONSTRAINT chk_salida_puntaje CHECK (puntaje BETWEEN 0 AND 5)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Notificaciones (el estado LEIDA ya viene incluido en el ENUM)
-- ---------------------------------------------------------------------
CREATE TABLE NOTIFICACION (
                              idNotificacion     INT UNSIGNED  NOT NULL AUTO_INCREMENT,
                              asunto             VARCHAR(150)  NOT NULL,
                              mensaje            TEXT          NOT NULL,
                              fechaEnvio         DATETIME      NULL,
                              estadoNotificacion ENUM('PENDIENTE','ENVIADA','LEIDA','FALLIDA') NOT NULL DEFAULT 'PENDIENTE',
                              idDestinatario     INT UNSIGNED  NOT NULL,
                              idEvento           VARCHAR(20)   NULL,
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

-- ---------------------------------------------------------------------
-- Usuario (login institucional PUCP: solo se guarda el HASH SHA-256 del token)
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- Auditoria (se crea despues de USUARIO porque la referencia)
-- ---------------------------------------------------------------------
CREATE TABLE REGISTRO_AUDITORIA (
                                    idRegistro        INT UNSIGNED NOT NULL AUTO_INCREMENT,
                                    idUsuario         INT UNSIGNED NULL,          -- NULL = accion del sistema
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


-- =====================================================================
-- 3. DATOS INICIALES
-- =====================================================================
INSERT INTO CATEGORIA_USUARIO (nombre, nivelPrioridad, puedeReservar) VALUES
                                                                          ('ALTAS_AUTORIDADES',            1, TRUE),
                                                                          ('AUTORIDADES_UNIDAD_ACADEMICA', 2, TRUE),
                                                                          ('CARGOS_ACADEMICOS',            3, TRUE),
                                                                          ('CARGOS_ADMINISTRATIVOS',       3, TRUE),
                                                                          ('AGRUPACION_ESTUDIANTIL',       4, TRUE),
                                                                          ('PERSONAL_ADMINISTRATIVO',      4, TRUE),
                                                                          ('ESTUDIANTE',                   5, FALSE);


-- =====================================================================
-- 4. VISTAS
-- =====================================================================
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


-- =====================================================================
-- 5. PROCEDIMIENTOS ALMACENADOS
-- (no llevan DROP PROCEDURE porque la base se recrea desde cero arriba)
-- =====================================================================
DELIMITER $$

-- ---------------------------------------------------------------------
-- 5.1 DIRECCION
-- ---------------------------------------------------------------------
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

-- Lista solo las direcciones activas
CREATE PROCEDURE sp_listar_direcciones()
BEGIN
SELECT idDireccion, nombre, tipoEstado
FROM DIRECCION
WHERE tipoEstado = 'ACTIVO'
ORDER BY nombre;
END$$

-- Devuelve la direccion aunque este INACTIVA (para poder reactivarla)
CREATE PROCEDURE sp_obtener_direccion_por_id(
    IN p_idDireccion INT
)
BEGIN
SELECT idDireccion, nombre, tipoEstado
FROM DIRECCION
WHERE idDireccion = p_idDireccion;
END$$

-- ---------------------------------------------------------------------
-- 5.2 OFICINA
-- ---------------------------------------------------------------------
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
UPDATE OFICINA
SET nombre            = p_nombre,
    telefonoAnexo     = p_telefonoAnexo,
    sitioWebUrl       = p_sitioWebUrl,
    correoElectronico = p_correoElectronico,
    tipoEstado        = p_tipoEstado
WHERE idOficina = p_idOficina;
END$$

CREATE PROCEDURE sp_eliminar_oficina(
    IN p_idOficina INT
)
BEGIN
UPDATE OFICINA
SET tipoEstado = 'INACTIVO'
WHERE idOficina = p_idOficina;
END$$

-- Lista solo las oficinas activas
CREATE PROCEDURE sp_listar_oficinas()
BEGIN
SELECT idOficina, nombre, telefonoAnexo, sitioWebUrl, correoElectronico, tipoEstado
FROM OFICINA
WHERE tipoEstado = 'ACTIVO'
ORDER BY nombre;
END$$

-- Devuelve la oficina aunque este INACTIVA (para poder reactivarla)
CREATE PROCEDURE sp_obtener_oficina_por_id(
    IN p_idOficina INT
)
BEGIN
SELECT idOficina, nombre, telefonoAnexo, sitioWebUrl, correoElectronico, tipoEstado
FROM OFICINA
WHERE idOficina = p_idOficina;
END$$

-- ---------------------------------------------------------------------
-- 5.3 DIRECCION_OFICINA (relacion muchos a muchos)
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_asignar_oficina_a_direccion(
    IN p_idDireccion INT,
    IN p_idOficina   INT
)
BEGIN
    -- INSERT IGNORE: si la relacion ya existe no lanza error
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

-- ---------------------------------------------------------------------
-- 5.4 ESPACIO
-- ---------------------------------------------------------------------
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

-- Baja logica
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

-- ---------------------------------------------------------------------
-- 5.5 ITEM_INVENTARIO
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_item_inventario(
    OUT p_idItem   INT,
    IN  p_idEspacio INT,
    IN  p_nombre   VARCHAR(80),
    IN  p_cantidad INT
)
BEGIN
    DECLARE v_idArticulo INT DEFAULT NULL;

    -- Si el ARTICULO no existe, se crea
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

-- ---------------------------------------------------------------------
-- 5.6 BLOQUEO_MANTENIMIENTO
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 5.7 ASISTENTE
-- ---------------------------------------------------------------------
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

-- Eliminacion logica: desactiva a la persona (y con ella sus roles de Organizador,
-- Autoridad y Administrador, que dependen de ASISTENTE); conserva inscripciones y eventos.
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

-- ---------------------------------------------------------------------
-- 5.8 ORGANIZADOR (subtipo de Asistente: idAsistente es PK y FK a la vez)
-- ---------------------------------------------------------------------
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

-- Solo quita el rol; el Asistente base se conserva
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

-- ---------------------------------------------------------------------
-- 5.9 ADMINISTRADOR (mismo patron de subtipo)
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 5.10 AUTORIDAD
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 5.11 EVENTO y REQUISITO_EVENTO
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 5.12 INSCRIPCION
-- ---------------------------------------------------------------------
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

CREATE PROCEDURE sp_marcar_asistencia_evento(
    IN p_idInscripcion INT UNSIGNED
)
BEGIN
    -- Marca la asistencia efectiva sin tocar el estado de la inscripcion.
    -- No aplica a inscripciones CANCELADAS (no pueden haber asistido).
UPDATE INSCRIPCION
SET asistioAlEvento = TRUE
WHERE idInscripcion = p_idInscripcion
  AND estadoInscripcion <> 'CANCELADA';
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

-- ---------------------------------------------------------------------
-- 5.13 NOTIFICACION
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_insertar_notificacion(
    IN p_asunto             VARCHAR(150),
    IN p_mensaje            TEXT,
    IN p_fechaEnvio         DATETIME,
    IN p_estadoNotificacion VARCHAR(20),
    IN p_idDestinatario     INT UNSIGNED,
    IN p_idEvento           VARCHAR(20)
)
BEGIN
INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento)
VALUES (p_asunto, p_mensaje, p_fechaEnvio, p_estadoNotificacion, p_idDestinatario, p_idEvento);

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

-- ---------------------------------------------------------------------
-- 5.14 ACTAS (RF-11)
-- Los SP que hacen varias escrituras se llaman dentro de una transaccion
-- desde el BL (TransaccionalContext).
-- ---------------------------------------------------------------------

-- ACTA DE RECEPCION (ACTA + ACTA_RECEPCION)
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

-- Borra el acta; ACTA_RECEPCION se borra sola por ON DELETE CASCADE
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

-- ACTA DE SALIDA (ACTA + ACTA_SALIDA + ORGANIZADOR.tieneOportunidad)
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
ELSE
        SET v_detalleDanios = IF(p_detalleDanios IS NULL OR TRIM(p_detalleDanios) = '',
                                 'Se registraron danos durante el evento.', p_detalleDanios);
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

-- RF-11: el visto bueno del acta decide si el organizador puede volver a reservar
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
ELSE
        SET v_detalleDanios = IF(p_detalleDanios IS NULL OR TRIM(p_detalleDanios) = '',
                                 'Se registraron danos durante el evento.', p_detalleDanios);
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

-- Borra el acta; ACTA_SALIDA se borra sola por ON DELETE CASCADE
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

-- Rating del organizador = promedio de puntajes (0-5) de sus actas de salida.
-- Sin actas evaluadas devuelve 5.00 (igual que el valor inicial en Java).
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

-- ---------------------------------------------------------------------
-- 5.15 REGISTRO_APROBACION
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 5.16 REGISTRO_AUDITORIA (RF-12)
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 5.17 USUARIO (login institucional PUCP, RF-01, RNF-04, RNF-07)
-- ---------------------------------------------------------------------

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
-- Devuelve el idUsuario, o 0 si el correo no pertenece a ningun asistente activo.
CREATE PROCEDURE sp_registrar_usuario_por_correo(
    OUT p_idUsuario INT,
    IN  p_correo    VARCHAR(100)
)
BEGIN
    DECLARE v_idAsistente INT DEFAULT NULL;

    -- Solo asistentes ACTIVOS: quien fue eliminado (logicamente) ya no puede iniciar sesion.
SELECT idAsistente INTO v_idAsistente
FROM ASISTENTE WHERE correoElectronico = p_correo AND esActivo = 'ACTIVO' LIMIT 1;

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

-- =====================================================================
-- EVENTIA - Datos de ejemplo (el mismo escenario de PruebaFlujoEventia)
--
-- Ejecutar DESPUES de todos los scripts (paso 10 del LEEME.txt), sobre la BD
-- recien creada con 01_Eventia_Tablas.sql. Las fechas son relativas a HOY,
-- asi los eventos "futuros" siempre quedan en el futuro.
--
-- Escenario:
--   EV-001  Taller de Java        APROBADO   (autoridad y administrador aprobaron) con inscritos
--   EV-002  Charla de IA          PENDIENTE  (esperando a la AUTORIDAD - paso 1)
--   EV-003  Congreso de Software  PENDIENTE  (autoridad aprobo, esperando al ADMINISTRADOR - paso 2)
--   EV-004  Hackaton nocturna     RECHAZADO  (la autoridad rechazo con motivo)
--   EV-005  Feria de clubes       APROBADO y YA REALIZADO (con acta de recepcion y de salida 4/5)
-- =====================================================================
USE eventia;

-- ---------------------------------------------------------------------
-- 1. Estructura: direcciones, oficinas y espacios
-- ---------------------------------------------------------------------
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

-- Catalogo maestro de equipamiento: alimenta el autocompletado del inventario (RF-03).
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

-- ---------------------------------------------------------------------
-- 2. Personas y roles
--    Categorias: 2 = AUTORIDADES_UNIDAD_ACADEMICA, 4 = CARGOS_ADMINISTRATIVOS,
--                5 = AGRUPACION_ESTUDIANTIL, 7 = ESTUDIANTE (no puede reservar)
-- ---------------------------------------------------------------------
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

-- Administradores: cada uno encargado de una oficina (dan el 2do visto bueno de sus espacios)
INSERT INTO ADMINISTRADOR (idAsistente, cargo, idOficina) VALUES
                                                              (1, 'Jefa de Infraestructura',        1),
                                                              (2, 'Coordinador de Laboratorios TI', 2);

-- Autoridad: da el 1er visto bueno
INSERT INTO AUTORIDAD (idAsistente) VALUES (3);

-- Organizadores: Lucia (agrupacion, puede reservar) y Diego (estudiante, NO puede reservar)
INSERT INTO ORGANIZADOR (idAsistente, cargo, telefonoContacto, descripcion, tieneOportunidad) VALUES
                                                                                                  (4, 'Presidenta del Club de Programacion', '987654321', 'Agrupacion estudiantil de la FCI', TRUE),
                                                                                                  (5, 'Estudiante',                          '912345678', 'Estudiante sin permiso de reserva', TRUE);

-- USUARIO no se inserta: la cuenta se crea sola en el primer login PUCP (RF-01).

-- ---------------------------------------------------------------------
-- 3. Eventos (fechas relativas a hoy)
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 4. Aprobaciones (RF-08): paso 1 AUTORIDAD (Carlos = 3), paso 2 ADMINISTRADOR del espacio
--    Espacio 2 -> oficina 2 -> Jorge (2) | Espacios 1 y 3 -> oficina 1 -> Rosa (1)
-- ---------------------------------------------------------------------
INSERT INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria,
                                 fechaEmision, fechaRespuesta, motivoRechazo, idResponsable) VALUES
                                                                                                 -- EV-001: aprobado en ambos pasos
                                                                                                 ('EV-001', 'AUTORIDAD',             'APROBADO',  TRUE, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 5 DAY, NULL, 3),
                                                                                                 ('EV-001', 'ADMINISTRADOR_ESPACIO', 'APROBADO',  TRUE, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 4 DAY, NULL, 2),
                                                                                                 -- EV-002: esperando a la autoridad
                                                                                                 ('EV-002', 'AUTORIDAD',             'PENDIENTE', TRUE, NOW() - INTERVAL 1 DAY, NULL, NULL, 3),
                                                                                                 -- EV-003: la autoridad aprobo, falta el administrador del auditorio (Rosa)
                                                                                                 ('EV-003', 'AUTORIDAD',             'APROBADO',  TRUE, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY, NULL, 3),
                                                                                                 ('EV-003', 'ADMINISTRADOR_ESPACIO', 'PENDIENTE', TRUE, NOW() - INTERVAL 2 DAY, NULL, NULL, 1),
                                                                                                 -- EV-004: rechazado por la autoridad
                                                                                                 ('EV-004', 'AUTORIDAD',             'RECHAZADO', TRUE, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY,
                                                                                                  'El horario excede el permitido en el campus', 3),
                                                                                                 -- EV-005: aprobado (ya se realizo)
                                                                                                 ('EV-005', 'AUTORIDAD',             'APROBADO',  TRUE, NOW() - INTERVAL 20 DAY, NOW() - INTERVAL 19 DAY, NULL, 3),
                                                                                                 ('EV-005', 'ADMINISTRADOR_ESPACIO', 'APROBADO',  TRUE, NOW() - INTERVAL 19 DAY, NOW() - INTERVAL 18 DAY, NULL, 1);

-- ---------------------------------------------------------------------
-- 5. Inscripciones (solo en eventos APROBADOS)
-- ---------------------------------------------------------------------
INSERT INTO INSCRIPCION (idAsistente, idEvento, fechaInscripcion, estadoInscripcion, asistioAlEvento) VALUES
                                                                                                          (6, 'EV-001', NOW() - INTERVAL 3 DAY,  'CONFIRMADA', FALSE),
                                                                                                          (7, 'EV-001', NOW() - INTERVAL 2 DAY,  'CONFIRMADA', FALSE),
                                                                                                          (8, 'EV-001', NOW() - INTERVAL 1 DAY,  'CANCELADA',  FALSE),
                                                                                                          (6, 'EV-005', NOW() - INTERVAL 15 DAY, 'CONFIRMADA', TRUE),   -- asistio
                                                                                                          (8, 'EV-005', NOW() - INTERVAL 14 DAY, 'CONFIRMADA', FALSE);  -- no asistio

-- ---------------------------------------------------------------------
-- 6. Actas del evento ya realizado (EV-005): recepcion y salida con calificacion 4/5
-- ---------------------------------------------------------------------
INSERT INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro) VALUES
                                                                                                   ('REC-EV-005', 'RECEPCION', 'EV-005', 'BUENO',   'Se entrega la sala limpia y ordenada',
                                                                                                    TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '09:45:00')),
                                                                                                   ('SAL-EV-005', 'SALIDA',    'EV-005', 'BUENO',   'Se devolvio a tiempo; una silla con rayones leves',
                                                                                                    TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '14:20:00'));

INSERT INTO ACTA_RECEPCION (idActa, mobiliarioCompleto, observacionesEntrega) VALUES
    ('REC-EV-005', TRUE, 'Proyector y 60 sillas');

INSERT INTO ACTA_SALIDA (idActa, estadoEquipamientoFinal, huboDanios, detalleDanios, puntaje, vistado) VALUES
    ('SAL-EV-005', 'Proyector operativo', TRUE, 'Una silla con rayones leves', 4, TRUE);

-- ---------------------------------------------------------------------
-- 7. Notificaciones (RF-10) y auditoria (RF-12)
-- ---------------------------------------------------------------------
INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento) VALUES
                                                                                                         ('Evento aprobado',   'Tu evento ''Taller de Java con BD'' fue APROBADO y ya es publico.',
                                                                                                          NOW() - INTERVAL 4 DAY, 'ENVIADA', 4, 'EV-001'),
                                                                                                         ('Evento rechazado',  'Tu evento ''Hackaton nocturna'' fue RECHAZADO. Motivo: El horario excede el permitido en el campus',
                                                                                                          NOW() - INTERVAL 3 DAY, 'ENVIADA', 4, 'EV-004'),
                                                                                                         ('Inscripcion confirmada', 'Te inscribiste en ''Taller de Java con BD''.',
                                                                                                          NOW() - INTERVAL 3 DAY, 'ENVIADA', 6, 'EV-001'),
                                                                                                         ('Recordatorio', 'Manana es el ''Taller de Java con BD''. Te esperamos en el Laboratorio V-201.',
                                                                                                          NULL, 'PENDIENTE', 7, 'EV-001');

INSERT INTO REGISTRO_AUDITORIA (idUsuario, accionRealizada, entidadAfectada, idEntidadAfectada,
                                estadoAnterior, estadoNuevo, motivo, fechaHora) VALUES
                                                                                    (NULL, 'SOLICITAR_EVENTO',              'Evento',             0, NULL,        'PENDIENTE', 'Evento EV-001 enviado a la autoridad 3',  NOW() - INTERVAL 6 DAY),
                                                                                    (NULL, 'APROBAR_AUTORIDAD',             'RegistroAprobacion', 1, 'PENDIENTE', 'APROBADO',  'Evento EV-001 aprobado por el asistente 3', NOW() - INTERVAL 5 DAY),
                                                                                    (NULL, 'APROBAR_ADMINISTRADOR_ESPACIO', 'RegistroAprobacion', 2, 'PENDIENTE', 'APROBADO',  'Evento EV-001 aprobado por el asistente 2', NOW() - INTERVAL 4 DAY),
                                                                                    (NULL, 'RECHAZAR_AUTORIDAD',            'RegistroAprobacion', 6, 'PENDIENTE', 'RECHAZADO', 'Evento EV-004: El horario excede el permitido en el campus', NOW() - INTERVAL 3 DAY),
                                                                                    (NULL, 'REGISTRAR_ACTA_SALIDA',         'ActaDeSalida',       0, NULL,        'puntaje=4, vistado=true', 'Acta SAL-EV-005 del evento EV-005', NOW() - INTERVAL 5 DAY);


-- =====================================================================
-- 6. PROCEDIMIENTOS COMPLEMENTARIOS
--    Se agregaron despues de la seccion 5 porque dependen de los datos
--    iniciales ya insertados. Forman parte de ESTE mismo script: no existe
--    ningun otro archivo .sql del proyecto.
-- =====================================================================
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
-- ==========================================================================================
-- PROYECTO EVENTIA - PONTIFICIA UNIVERSIDAD CATÓLICA DEL PERÚ
-- SCRIPT DDL COMPLETO + PROCEDIMIENTOS ALMACENADOS (PERSONA 6 - COORDINADOR GENERAL)
-- ==========================================================================================

DROP DATABASE IF EXISTS eventia;
CREATE DATABASE eventia CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE eventia;

-- ==========================================================================================
-- 1. TABLAS PRINCIPALES DEL SISTEMA
-- ==========================================================================================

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
    idOficina                 INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre                    VARCHAR(100) NOT NULL,
    telefonoAnexo             VARCHAR(10)  NULL,
    sitioWebUrl               VARCHAR(200) NULL,
    correoElectronico         VARCHAR(100) NULL,
    tipoEstado                ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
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
    idEspacio       INT UNSIGNED     NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(100)     NOT NULL,
    tipoEspacio     ENUM('SALON','LABORATORIO','SALA_USOS_MULTIPLES','AUDITORIO','AREA_VERDE') NOT NULL,
    ubicacion       VARCHAR(150)     NOT NULL,
    capacidadMaxima SMALLINT UNSIGNED NOT NULL,
    estado          ENUM('DISPONIBLE','EN_MANTENIMIENTO','DE_BAJA') NOT NULL DEFAULT 'DISPONIBLE',
    idOficina       INT UNSIGNED     NOT NULL,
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
    idActa                  VARCHAR(30)  NOT NULL,
    estadoEquipamientoFinal VARCHAR(100) NOT NULL,
    huboDanios              BOOLEAN      NOT NULL DEFAULT FALSE,
    detalleDanios           TEXT         NULL,
    puntaje                 TINYINT UNSIGNED NOT NULL DEFAULT 0,  -- calificacion 0-5 dada por el Admin
    vistado                 BOOLEAN      NOT NULL DEFAULT FALSE,  -- visto bueno para futuras aprobaciones
    PRIMARY KEY (idActa),
    CONSTRAINT fk_actasalida_acta FOREIGN KEY (idActa)
        REFERENCES ACTA (idActa) ON DELETE CASCADE,
    CONSTRAINT chk_salida_danios CHECK (
        (huboDanios = FALSE AND detalleDanios IS NULL) OR
        (huboDanios = TRUE  AND detalleDanios IS NOT NULL)
    ),
    CONSTRAINT chk_salida_puntaje CHECK (puntaje BETWEEN 0 AND 5)
) ENGINE=InnoDB;

CREATE TABLE ACTA_ITEM_INVENTARIO (
    idActa             VARCHAR(30)       NOT NULL,
    idItem             INT UNSIGNED      NOT NULL,
    cantidadRegistrada SMALLINT UNSIGNED NOT NULL,
    PRIMARY KEY (idActa, idItem),
    CONSTRAINT chk_actaitem_cantidad CHECK (cantidadRegistrada >= 0),
    CONSTRAINT fk_actaitem_acta FOREIGN KEY (idActa)
        REFERENCES ACTA (idActa) ON DELETE CASCADE,
    CONSTRAINT fk_actaitem_item FOREIGN KEY (idItem)
        REFERENCES ITEM_INVENTARIO (idItem)
) ENGINE=InnoDB;

CREATE TABLE NOTIFICACION (
    idNotificacion     INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    asunto             VARCHAR(150)  NOT NULL,
    mensaje            TEXT          NOT NULL,
    fechaEnvio         DATETIME      NULL,   
    estadoNotificacion ENUM('PENDIENTE','ENVIADA','FALLIDA') NOT NULL DEFAULT 'PENDIENTE',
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

-- ------------------------------------------------------------------------------------------
-- TABLA DE REGISTRO DE AUDITORÍA (PERSONA 6)
-- ------------------------------------------------------------------------------------------
CREATE TABLE REGISTRO_AUDITORIA (
    idRegistro        INT UNSIGNED NOT NULL AUTO_INCREMENT,
    idUsuario         INT UNSIGNED NULL,
    accionRealizada   VARCHAR(100) NOT NULL,
    entidadAfectada   VARCHAR(100) NOT NULL,
    idEntidadAfectada INT NOT NULL,
    estadoAnterior    VARCHAR(200) NULL,
    estadoNuevo       VARCHAR(200) NULL,
    motivo            TEXT NULL,
    fechaHora         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (idRegistro),
    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (idUsuario)
        REFERENCES ASISTENTE (idAsistente) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ==========================================================================================
-- 2. INSERCIÓN DE DATOS SEMILLA (CATEGORÍA USUARIO)
-- ==========================================================================================

INSERT INTO CATEGORIA_USUARIO (nombre, nivelPrioridad, puedeReservar) VALUES
    ('ALTAS_AUTORIDADES',            1, TRUE),
    ('AUTORIDADES_UNIDAD_ACADEMICA', 2, TRUE),
    ('CARGOS_ACADEMICOS',            3, TRUE),
    ('CARGOS_ADMINISTRATIVOS',       3, TRUE),
    ('AGRUPACION_ESTUDIANTIL',       4, TRUE),
    ('PERSONAL_ADMINISTRATIVO',      4, TRUE),
    ('ESTUDIANTE',                   5, FALSE);

-- ==========================================================================================
-- 3. VISTAS DEL SISTEMA
-- ==========================================================================================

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
JOIN EVENTO e  ON e.idEvento  = a.idEvento
JOIN ESPACIO es ON es.idEspacio = e.idEspacio;

-- ==========================================================================================
-- 4. PROCEDIMIENTOS ALMACENADOS SOLICITADOS PARA PERSONA 6
-- ==========================================================================================

-- ------------------------------------------------------------------------------------------
-- 4.1 sp_insertar_acta_recepcion
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_insertar_acta_recepcion;
DELIMITER //
CREATE PROCEDURE sp_insertar_acta_recepcion(
    IN p_idActa VARCHAR(30),
    IN p_idEvento VARCHAR(20),
    IN p_estadoEspacio VARCHAR(50),
    IN p_observaciones TEXT,
    IN p_fechaHoraRegistro DATETIME,
    IN p_mobiliarioCompleto BOOLEAN,
    IN p_observacionesEntrega TEXT
)
BEGIN
    INSERT INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro)
    VALUES (p_idActa, 'RECEPCION', p_idEvento, p_estadoEspacio, IFNULL(p_observaciones, ''), IFNULL(p_fechaHoraRegistro, NOW()))
    ON DUPLICATE KEY UPDATE
        estadoEspacio = p_estadoEspacio,
        observaciones = IFNULL(p_observaciones, observaciones),
        fechaHoraRegistro = IFNULL(p_fechaHoraRegistro, fechaHoraRegistro);

    INSERT INTO ACTA_RECEPCION (idActa, mobiliarioCompleto, observacionesEntrega)
    VALUES (p_idActa, p_mobiliarioCompleto, p_observacionesEntrega)
    ON DUPLICATE KEY UPDATE
        mobiliarioCompleto = p_mobiliarioCompleto,
        observacionesEntrega = p_observacionesEntrega;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.2 sp_obtener_acta_recepcion_por_evento
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_obtener_acta_recepcion_por_evento;
DELIMITER //
CREATE PROCEDURE sp_obtener_acta_recepcion_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT 
        a.idActa,
        a.tipoActa,
        a.idEvento,
        a.estadoEspacio,
        a.observaciones,
        a.fechaHoraRegistro,
        ar.mobiliarioCompleto,
        ar.observacionesEntrega
    FROM ACTA a
    INNER JOIN ACTA_RECEPCION ar ON a.idActa = ar.idActa
    WHERE a.idEvento = p_idEvento AND a.tipoActa = 'RECEPCION'
    ORDER BY a.fechaHoraRegistro DESC
    LIMIT 1;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.3 sp_obtener_acta_recepcion_por_id
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_obtener_acta_recepcion_por_id;
DELIMITER //
CREATE PROCEDURE sp_obtener_acta_recepcion_por_id(
    IN p_idActa VARCHAR(30)
)
BEGIN
    SELECT 
        a.idActa,
        a.tipoActa,
        a.idEvento,
        a.estadoEspacio,
        a.observaciones,
        a.fechaHoraRegistro,
        ar.mobiliarioCompleto,
        ar.observacionesEntrega
    FROM ACTA a
    INNER JOIN ACTA_RECEPCION ar ON a.idActa = ar.idActa
    WHERE a.idActa = p_idActa;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.4 sp_insertar_acta_salida
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_insertar_acta_salida;
DELIMITER //
CREATE PROCEDURE sp_insertar_acta_salida(
    IN p_idActa VARCHAR(30),
    IN p_idEvento VARCHAR(20),
    IN p_estadoEspacio VARCHAR(50),
    IN p_observaciones TEXT,
    IN p_fechaHoraRegistro DATETIME,
    IN p_estadoEquipamientoFinal VARCHAR(100),
    IN p_huboDanios BOOLEAN,
    IN p_detalleDanios TEXT,
    IN p_puntaje TINYINT UNSIGNED,
    IN p_vistado BOOLEAN
)
BEGIN
    DECLARE v_detalleDanios TEXT;
    IF p_huboDanios = FALSE THEN
        SET v_detalleDanios = NULL;
    ELSE
        SET v_detalleDanios = IF(p_detalleDanios IS NULL OR TRIM(p_detalleDanios) = '', 'Se registraron daños durante el evento.', p_detalleDanios);
    END IF;

    INSERT INTO ACTA (idActa, tipoActa, idEvento, estadoEspacio, observaciones, fechaHoraRegistro)
    VALUES (p_idActa, 'SALIDA', p_idEvento, p_estadoEspacio, IFNULL(p_observaciones, ''), IFNULL(p_fechaHoraRegistro, NOW()))
    ON DUPLICATE KEY UPDATE
        estadoEspacio = p_estadoEspacio,
        observaciones = IFNULL(p_observaciones, observaciones),
        fechaHoraRegistro = IFNULL(p_fechaHoraRegistro, fechaHoraRegistro);

    INSERT INTO ACTA_SALIDA (idActa, estadoEquipamientoFinal, huboDanios, detalleDanios, puntaje, vistado)
    VALUES (p_idActa, p_estadoEquipamientoFinal, p_huboDanios, v_detalleDanios, p_puntaje, p_vistado)
    ON DUPLICATE KEY UPDATE
        estadoEquipamientoFinal = p_estadoEquipamientoFinal,
        huboDanios = p_huboDanios,
        detalleDanios = v_detalleDanios,
        puntaje = p_puntaje,
        vistado = p_vistado;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.5 sp_obtener_acta_salida_por_evento
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_obtener_acta_salida_por_evento;
DELIMITER //
CREATE PROCEDURE sp_obtener_acta_salida_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT 
        a.idActa,
        a.tipoActa,
        a.idEvento,
        a.estadoEspacio,
        a.observaciones,
        a.fechaHoraRegistro,
        asl.estadoEquipamientoFinal,
        asl.huboDanios,
        asl.detalleDanios,
        asl.puntaje,
        asl.vistado
    FROM ACTA a
    INNER JOIN ACTA_SALIDA asl ON a.idActa = asl.idActa
    WHERE a.idEvento = p_idEvento AND a.tipoActa = 'SALIDA'
    ORDER BY a.fechaHoraRegistro DESC
    LIMIT 1;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.6 sp_obtener_acta_salida_por_id
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_obtener_acta_salida_por_id;
DELIMITER //
CREATE PROCEDURE sp_obtener_acta_salida_por_id(
    IN p_idActa VARCHAR(30)
)
BEGIN
    SELECT 
        a.idActa,
        a.tipoActa,
        a.idEvento,
        a.estadoEspacio,
        a.observaciones,
        a.fechaHoraRegistro,
        asl.estadoEquipamientoFinal,
        asl.huboDanios,
        asl.detalleDanios,
        asl.puntaje,
        asl.vistado
    FROM ACTA a
    INNER JOIN ACTA_SALIDA asl ON a.idActa = asl.idActa
    WHERE a.idActa = p_idActa;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.7 sp_actualizar_acta_salida
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_actualizar_acta_salida;
DELIMITER //
CREATE PROCEDURE sp_actualizar_acta_salida(
    IN p_idActa VARCHAR(30),
    IN p_estadoEspacio VARCHAR(50),
    IN p_observaciones TEXT,
    IN p_estadoEquipamientoFinal VARCHAR(100),
    IN p_huboDanios BOOLEAN,
    IN p_detalleDanios TEXT,
    IN p_puntaje TINYINT UNSIGNED,
    IN p_vistado BOOLEAN
)
BEGIN
    DECLARE v_detalleDanios TEXT;
    IF p_huboDanios = FALSE THEN
        SET v_detalleDanios = NULL;
    ELSE
        SET v_detalleDanios = IF(p_detalleDanios IS NULL OR TRIM(p_detalleDanios) = '', 'Se registraron daños durante el evento.', p_detalleDanios);
    END IF;

    UPDATE ACTA
    SET estadoEspacio = p_estadoEspacio,
        observaciones = IFNULL(p_observaciones, observaciones)
    WHERE idActa = p_idActa;

    UPDATE ACTA_SALIDA
    SET estadoEquipamientoFinal = p_estadoEquipamientoFinal,
        huboDanios = p_huboDanios,
        detalleDanios = v_detalleDanios,
        puntaje = p_puntaje,
        vistado = p_vistado
    WHERE idActa = p_idActa;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.8 sp_eliminar_acta_salida
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_eliminar_acta_salida;
DELIMITER //
CREATE PROCEDURE sp_eliminar_acta_salida(
    IN p_idActa VARCHAR(30)
)
BEGIN
    DELETE FROM ACTA WHERE idActa = p_idActa;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.9 sp_listar_actas_salida
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_listar_actas_salida;
DELIMITER //
CREATE PROCEDURE sp_listar_actas_salida()
BEGIN
    SELECT 
        a.idActa,
        a.tipoActa,
        a.idEvento,
        a.estadoEspacio,
        a.observaciones,
        a.fechaHoraRegistro,
        asl.estadoEquipamientoFinal,
        asl.huboDanios,
        asl.detalleDanios,
        asl.puntaje,
        asl.vistado
    FROM ACTA a
    INNER JOIN ACTA_SALIDA asl ON a.idActa = asl.idActa
    ORDER BY a.fechaHoraRegistro DESC;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.10 sp_insertar_aprobacion
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_insertar_aprobacion;
DELIMITER //
CREATE PROCEDURE sp_insertar_aprobacion(
    OUT p_idAprobacion INT UNSIGNED,
    IN p_idEvento VARCHAR(20),
    IN p_tipoAprobacion ENUM('AUTORIDAD','ADMINISTRADOR_ESPACIO'),
    IN p_estadoAprobacion ENUM('PENDIENTE','APROBADO','RECHAZADO'),
    IN p_esObligatoria BOOLEAN,
    IN p_fechaEmision DATETIME,
    IN p_idResponsable INT UNSIGNED
)
BEGIN
    INSERT INTO REGISTRO_APROBACION(
        idEvento,
        tipoAprobacion,
        estadoAprobacion,
        esObligatoria,
        fechaEmision,
        fechaRespuesta,
        motivoRechazo,
        idResponsable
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
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.11 sp_actualizar_estado_aprobacion
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_actualizar_estado_aprobacion;
DELIMITER //
CREATE PROCEDURE sp_actualizar_estado_aprobacion(
    IN p_idAprobacion INT UNSIGNED,
    IN p_nuevoEstado ENUM('PENDIENTE','APROBADO','RECHAZADO'),
    IN p_motivoRechazo TEXT,
    IN p_fechaRespuesta DATETIME
)
BEGIN
    DECLARE v_fechaRespuesta DATETIME;
    DECLARE v_motivoRechazo TEXT;

    SET v_fechaRespuesta = IFNULL(p_fechaRespuesta, NOW());

    IF p_nuevoEstado = 'APROBADO' THEN
        SET v_motivoRechazo = NULL;
    ELSEIF p_nuevoEstado = 'RECHAZADO' THEN
        SET v_motivoRechazo = IFNULL(p_motivoRechazo, 'Rechazo emitido sin justificación detallada.');
    ELSE
        SET v_fechaRespuesta = NULL;
        SET v_motivoRechazo = NULL;
    END IF;

    UPDATE REGISTRO_APROBACION
    SET estadoAprobacion = p_nuevoEstado,
        motivoRechazo = v_motivoRechazo,
        fechaRespuesta = v_fechaRespuesta
    WHERE idAprobacion = p_idAprobacion;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.12 sp_listar_aprobaciones_por_evento
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_listar_aprobaciones_por_evento;
DELIMITER //
CREATE PROCEDURE sp_listar_aprobaciones_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT 
        idAprobacion,
        idEvento,
        tipoAprobacion,
        estadoAprobacion,
        esObligatoria,
        fechaEmision,
        fechaRespuesta,
        motivoRechazo,
        idResponsable
    FROM REGISTRO_APROBACION
    WHERE idEvento = p_idEvento
    ORDER BY fechaEmision ASC;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.13 sp_obtener_aprobacion_por_id
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_obtener_aprobacion_por_id;
DELIMITER //
CREATE PROCEDURE sp_obtener_aprobacion_por_id(
    IN p_idAprobacion INT UNSIGNED
)
BEGIN
    SELECT 
        idAprobacion,
        idEvento,
        tipoAprobacion,
        estadoAprobacion,
        esObligatoria,
        fechaEmision,
        fechaRespuesta,
        motivoRechazo,
        idResponsable
    FROM REGISTRO_APROBACION
    WHERE idAprobacion = p_idAprobacion;
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.14 sp_insertar_auditoria
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_insertar_auditoria;
DELIMITER //
CREATE PROCEDURE sp_insertar_auditoria(
    OUT p_idRegistro INT UNSIGNED,
    IN p_idUsuario INT UNSIGNED,
    IN p_accionRealizada VARCHAR(100),
    IN p_entidadAfectada VARCHAR(100),
    IN p_idEntidadAfectada INT,
    IN p_estadoAnterior VARCHAR(200),
    IN p_estadoNuevo VARCHAR(200),
    IN p_motivo TEXT,
    IN p_fechaHora DATETIME
)
BEGIN
    INSERT INTO REGISTRO_AUDITORIA(
        idUsuario,
        accionRealizada,
        entidadAfectada,
        idEntidadAfectada,
        estadoAnterior,
        estadoNuevo,
        motivo,
        fechaHora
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
END //
DELIMITER ;

-- ------------------------------------------------------------------------------------------
-- 4.15 sp_listar_auditorias
-- ------------------------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_listar_auditorias;
DELIMITER //
CREATE PROCEDURE sp_listar_auditorias()
BEGIN
    SELECT 
        idRegistro,
        idUsuario,
        accionRealizada,
        entidadAfectada,
        idEntidadAfectada,
        estadoAnterior,
        estadoNuevo,
        motivo,
        fechaHora
    FROM REGISTRO_AUDITORIA
    ORDER BY fechaHora DESC;
END //
DELIMITER ;

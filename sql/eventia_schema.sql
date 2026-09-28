DROP DATABASE IF EXISTS eventia;
CREATE DATABASE eventia CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE eventia;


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
JOIN EVENTO e  ON e.idEvento  = a.idEvento
JOIN ESPACIO es ON es.idEspacio = e.idEspacio;

USE eventia;

DROP PROCEDURE IF EXISTS sp_insertar_evento;
DROP PROCEDURE IF EXISTS sp_modificar_evento;
DROP PROCEDURE IF EXISTS sp_eliminar_evento;
DROP PROCEDURE IF EXISTS sp_cancelar_evento;
DROP PROCEDURE IF EXISTS sp_reprogramar_evento;
DROP PROCEDURE IF EXISTS sp_obtener_evento_por_id;
DROP PROCEDURE IF EXISTS sp_listar_eventos;
DROP PROCEDURE IF EXISTS sp_listar_eventos_por_estado;
DROP PROCEDURE IF EXISTS sp_insertar_requisito_evento;
DROP PROCEDURE IF EXISTS sp_listar_requisitos_por_evento;
DROP PROCEDURE IF EXISTS sp_eliminar_requisitos_por_evento;

DELIMITER //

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
        idEvento,
        nombre,
        descripcion,
        tipoEvento,
        tipoModalidad,
        tipoEstadoEvento,
        fecha,
        horaInicio,
        horaFin,
        idEspacio,
        idOrganizador
    ) VALUES (
        p_idEvento,
        p_nombre,
        p_descripcion,
        p_tipoEvento,
        p_tipoModalidad,
        IFNULL(p_tipoEstadoEvento, 'PENDIENTE'),
        p_fecha,
        p_horaInicio,
        p_horaFin,
        p_idEspacio,
        p_idOrganizador
    );
END //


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
END //


CREATE PROCEDURE sp_eliminar_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    UPDATE EVENTO
    SET tipoEstadoEvento = 'CANCELADO'
    WHERE idEvento = p_idEvento;
END //


CREATE PROCEDURE sp_cancelar_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    UPDATE EVENTO
    SET tipoEstadoEvento = 'CANCELADO'
    WHERE idEvento = p_idEvento;
END //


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
END //


CREATE PROCEDURE sp_obtener_evento_por_id(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT 
        e.idEvento,
        e.nombre,
        e.descripcion,
        e.tipoEvento,
        e.tipoModalidad,
        e.tipoEstadoEvento,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        e.idEspacio,
        e.idOrganizador,
        COUNT(i.idInscripcion) AS cantidadInscritos
    FROM EVENTO e
    LEFT JOIN INSCRIPCION i 
           ON i.idEvento = e.idEvento 
          AND i.estadoInscripcion = 'CONFIRMADA'
    WHERE e.idEvento = p_idEvento
    GROUP BY 
        e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad,
        e.tipoEstadoEvento, e.fecha, e.horaInicio, e.horaFin, e.idEspacio, e.idOrganizador;
END //


CREATE PROCEDURE sp_listar_eventos()
BEGIN
    SELECT 
        e.idEvento,
        e.nombre,
        e.descripcion,
        e.tipoEvento,
        e.tipoModalidad,
        e.tipoEstadoEvento,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        e.idEspacio,
        e.idOrganizador,
        COUNT(i.idInscripcion) AS cantidadInscritos
    FROM EVENTO e
    LEFT JOIN INSCRIPCION i 
           ON i.idEvento = e.idEvento 
          AND i.estadoInscripcion = 'CONFIRMADA'
    GROUP BY 
        e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad,
        e.tipoEstadoEvento, e.fecha, e.horaInicio, e.horaFin, e.idEspacio, e.idOrganizador
    ORDER BY e.fecha DESC, e.horaInicio ASC;
END //


CREATE PROCEDURE sp_listar_eventos_por_estado(
    IN p_estado VARCHAR(50)
)
BEGIN
    SELECT 
        e.idEvento,
        e.nombre,
        e.descripcion,
        e.tipoEvento,
        e.tipoModalidad,
        e.tipoEstadoEvento,
        e.fecha,
        e.horaInicio,
        e.horaFin,
        e.idEspacio,
        e.idOrganizador,
        COUNT(i.idInscripcion) AS cantidadInscritos
    FROM EVENTO e
    LEFT JOIN INSCRIPCION i 
           ON i.idEvento = e.idEvento 
          AND i.estadoInscripcion = 'CONFIRMADA'
    WHERE e.tipoEstadoEvento = p_estado
    GROUP BY 
        e.idEvento, e.nombre, e.descripcion, e.tipoEvento, e.tipoModalidad,
        e.tipoEstadoEvento, e.fecha, e.horaInicio, e.horaFin, e.idEspacio, e.idOrganizador
    ORDER BY e.fecha ASC, e.horaInicio ASC;
END //


CREATE PROCEDURE sp_insertar_requisito_evento(
    IN p_idEvento    VARCHAR(20),
    IN p_descripcion VARCHAR(200)
)
BEGIN
    INSERT INTO REQUISITO_EVENTO (idEvento, descripcion)
    VALUES (p_idEvento, p_descripcion);
END //

CREATE PROCEDURE sp_listar_requisitos_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    SELECT descripcion
    FROM REQUISITO_EVENTO
    WHERE idEvento = p_idEvento;
END //

CREATE PROCEDURE sp_eliminar_requisitos_por_evento(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    DELETE FROM REQUISITO_EVENTO
    WHERE idEvento = p_idEvento;
END //

DELIMITER ;
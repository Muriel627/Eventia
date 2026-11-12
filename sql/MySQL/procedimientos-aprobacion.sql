-- =====================================================================
-- EVENTIA - procedimientos-aprobacion.sql       (Integrante 4: RF-08, RF-12)
-- Aprobaciones, evaluacion de organizador, bitacora e indices.
-- =====================================================================
USE eventia;

-- ---------------------------------------------------------------------
-- Indices en aprobaciones y bitacora para optimizar busquedas
-- ---------------------------------------------------------------------
CREATE INDEX idx_aprobacion_tipo_estado ON REGISTRO_APROBACION (tipoAprobacion, estadoAprobacion);
CREATE INDEX idx_aprobacion_evento ON REGISTRO_APROBACION (idEvento);
CREATE INDEX idx_auditoria_entidad ON REGISTRO_AUDITORIA (entidadAfectada, fechaHora);
CREATE INDEX idx_auditoria_usuario_fecha ON REGISTRO_AUDITORIA (idUsuario, fechaHora);

-- ---------------------------------------------------------------------
-- Procedimientos de Aprobaciones
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_listar_aprobaciones;
DROP PROCEDURE IF EXISTS sp_obtener_aprobacion;
DROP PROCEDURE IF EXISTS sp_registrar_decision;
DROP PROCEDURE IF EXISTS sp_historial_organizador;

DELIMITER $$

-- RF-08: Lista las solicitudes de aprobacion filtradas por tipo y estado,
-- incluyendo el puntaje actual del organizador para permitir ordenar por el.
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

-- Obtiene el detalle completo de una aprobacion por su id.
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

-- RF-08: Registra la decision de una solicitud de aprobacion en una transaccion.
-- Si la Autoridad aprueba, crea el paso ADMINISTRADOR_ESPACIO (salvo que la ruta sea de una sola
-- aprobación: Administrador que reserva en su propia dirección; entonces el evento queda APROBADO).
-- Solo la Autoridad de la dirección del espacio puede dar el visto bueno (sp_autoridad_puede_aprobar).
-- Si el Administrador aprueba, el evento pasa a APROBADO.
-- Si cualquiera rechaza, el evento pasa a RECHAZADO (motivo obligatorio).
CREATE PROCEDURE sp_registrar_decision(
    IN p_idAprobacion INT UNSIGNED,
    IN p_decision     VARCHAR(20),     -- 'APROBADO' o 'RECHAZADO'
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

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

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

    SELECT idOrganizador, idEspacio INTO v_idOrganizador, v_idEspacio FROM EVENTO WHERE idEvento = v_idEvento;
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
        UPDATE REGISTRO_APROBACION
        SET estadoAprobacion = 'APROBADO',
            fechaRespuesta   = NOW(),
            idResponsable    = p_responsable,
            motivoRechazo    = NULL
        WHERE idAprobacion = p_idAprobacion;

        CALL sp_ruta_aprobacion(v_idOrganizador, v_idEspacio, v_ruta);
        IF v_tipo = 'AUTORIDAD' AND v_ruta = 'AUTORIDAD' THEN
            -- Administrador que reserva en SU dirección: la Autoridad es la única aprobación.
            UPDATE EVENTO SET tipoEstadoEvento = 'APROBADO' WHERE idEvento = v_idEvento;
        ELSEIF v_tipo = 'AUTORIDAD' THEN
            -- Crear el paso de ADMINISTRADOR_ESPACIO si no existe ya
            INSERT INTO REGISTRO_APROBACION (idEvento, tipoAprobacion, estadoAprobacion, esObligatoria, fechaEmision)
            VALUES (v_idEvento, 'ADMINISTRADOR_ESPACIO', 'PENDIENTE', TRUE, NOW())
            ON DUPLICATE KEY UPDATE
                estadoAprobacion = 'PENDIENTE',
                fechaEmision     = NOW(),
                fechaRespuesta   = NULL,
                idResponsable    = NULL;
        ELSEIF v_tipo = 'ADMINISTRADOR_ESPACIO' THEN
            -- Administrador aprueba: evento pasa a APROBADO
            UPDATE EVENTO
            SET tipoEstadoEvento = 'APROBADO'
            WHERE idEvento = v_idEvento;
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

        -- Cualquiera rechaza: evento pasa a RECHAZADO
        UPDATE EVENTO
        SET tipoEstadoEvento = 'RECHAZADO'
        WHERE idEvento = v_idEvento;
    ELSE
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Decision invalida. Debe ser APROBADO o RECHAZADO.';
    END IF;

    COMMIT;
END$$

-- C4 / RF-08: Historial del organizador: todos sus eventos (en cualquier estado),
-- con puntaje de cada acta de salida, idActa y rating total.
CREATE PROCEDURE sp_historial_organizador(
    IN p_idOrganizador INT UNSIGNED
)
BEGIN
    -- Primer conjunto de resultados: datos de cabecera y metricas del organizador
    SELECT a.idAsistente                                                          AS idOrganizador,
           COALESCE(NULLIF(org.unidad, ''), CONCAT(a.nombres, ' ', a.apellidoPaterno)) AS nombre,
           org.cargo,
           a.correoElectronico                                                    AS correo,
           org.descripcion,
           c.nombre                                                               AS categoria,
           c.nivelPrioridad,
           org.tieneOportunidad,
           (SELECT COUNT(*) FROM EVENTO ev WHERE ev.idOrganizador = a.idAsistente) AS eventosOrganizados,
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

    -- Segundo conjunto de resultados: lista de todos sus eventos con su acta de salida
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


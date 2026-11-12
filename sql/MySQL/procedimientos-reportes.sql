-- =====================================================================
-- EVENTIA - procedimientos-reportes.sql         (Integrante 4: RF-12)
-- Reportes estadisticos de asistencia, ocupacion de espacios y volumen mensual.
-- Bitacora de auditoria filtrada y persistente.
-- =====================================================================
USE eventia;

DROP PROCEDURE IF EXISTS sp_reporte_asistencia;
DROP PROCEDURE IF EXISTS sp_reporte_ocupacion;
DROP PROCEDURE IF EXISTS sp_reporte_volumen;
DROP PROCEDURE IF EXISTS sp_listar_auditorias_filtro;

DELIMITER $$

-- ---------------------------------------------------------------------
-- 1. Reporte de Asistencia (por tipo de evento y detalle de eventos)
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_reporte_asistencia(
    IN p_desde   DATE,
    IN p_hasta   DATE,
    IN p_oficina VARCHAR(100)
)
BEGIN
    -- Conjunto 1: Agrupado por tipo de evento
    SELECT e.tipoEvento,
           COUNT(DISTINCT e.idEvento)                                     AS totalEventos,
           COUNT(i.idInscripcion)                                         AS totalInscritos,
           SUM(CASE WHEN i.asistioAlEvento = 1 THEN 1 ELSE 0 END)         AS totalAsistentes,
           ROUND(CASE WHEN COUNT(i.idInscripcion) > 0
                THEN (SUM(CASE WHEN i.asistioAlEvento = 1 THEN 1 ELSE 0 END) * 100.0 / COUNT(i.idInscripcion))
                ELSE 0 END, 1)                                            AS tasaAsistencia
    FROM EVENTO e
    JOIN ESPACIO esp    ON esp.idEspacio = e.idEspacio
    LEFT JOIN OFICINA o ON o.idOficina = esp.idOficina
    LEFT JOIN INSCRIPCION i ON i.idEvento = e.idEvento AND i.estadoInscripcion <> 'CANCELADA'
    WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
      AND e.fecha <= CURDATE()   -- solo eventos ya realizados
      AND (p_desde IS NULL OR e.fecha >= p_desde)
      AND (p_hasta IS NULL OR e.fecha <= p_hasta)
      AND (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY e.tipoEvento
    ORDER BY totalEventos DESC;

    -- Conjunto 2: Detalle por evento realizado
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
           SUM(CASE WHEN i.asistioAlEvento = 1 THEN 1 ELSE 0 END)         AS asistentes,
           ROUND(CASE WHEN COUNT(i.idInscripcion) > 0
                THEN (SUM(CASE WHEN i.asistioAlEvento = 1 THEN 1 ELSE 0 END) * 100.0 / COUNT(i.idInscripcion))
                ELSE 0 END, 1)                                            AS tasaAsistencia
    FROM EVENTO e
    JOIN ESPACIO esp    ON esp.idEspacio = e.idEspacio
    LEFT JOIN OFICINA o ON o.idOficina = esp.idOficina
    LEFT JOIN INSCRIPCION i ON i.idEvento = e.idEvento AND i.estadoInscripcion <> 'CANCELADA'
    WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
      AND e.fecha <= CURDATE()   -- solo eventos ya realizados
      AND (p_desde IS NULL OR e.fecha >= p_desde)
      AND (p_hasta IS NULL OR e.fecha <= p_hasta)
      AND (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY e.idEvento, e.nombre, e.tipoEvento, e.fecha, e.horaInicio, e.horaFin, esp.nombre, esp.capacidadMaxima, o.nombre
    ORDER BY e.fecha DESC;
END$$

-- ---------------------------------------------------------------------
-- 2. Reporte de Ocupacion de Espacios y Uso por Oficina
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_reporte_ocupacion(
    IN p_desde   DATE,
    IN p_hasta   DATE,
    IN p_oficina VARCHAR(100)
)
BEGIN
    -- Conjunto 1: Uso agrupado por oficina
    SELECT o.idOficina,
           o.nombre                                                       AS oficina,
           COUNT(DISTINCT esp.idEspacio)                                  AS espacios,
           COUNT(DISTINCT e.idEvento)                                     AS eventos,
           COALESCE(ROUND(AVG(CASE WHEN e.idEvento IS NOT NULL AND esp.capacidadMaxima > 0 THEN LEAST(100, COALESCE((SELECT COUNT(*) FROM INSCRIPCION ins WHERE ins.idEvento = e.idEvento AND ins.asistioAlEvento = 1), 0) * 100.0 / esp.capacidadMaxima) END), 1), 0)                                            AS aforoPromedio
    FROM OFICINA o
    JOIN ESPACIO esp ON esp.idOficina = o.idOficina
    LEFT JOIN EVENTO e ON e.idEspacio = esp.idEspacio
                      AND e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
                      AND e.fecha <= CURDATE()
                      AND (p_desde IS NULL OR e.fecha >= p_desde)
                      AND (p_hasta IS NULL OR e.fecha <= p_hasta)
    WHERE (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY o.idOficina, o.nombre
    ORDER BY eventos DESC, o.nombre ASC;

    -- Conjunto 2: Ocupacion y frecuencia por espacio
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
                       AND e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
                       AND e.fecha <= CURDATE()
                       AND (p_desde IS NULL OR e.fecha >= p_desde)
                       AND (p_hasta IS NULL OR e.fecha <= p_hasta)
    LEFT JOIN (
        SELECT idEvento, COUNT(*) AS asistentes
        FROM INSCRIPCION
        WHERE asistioAlEvento = 1
        GROUP BY idEvento
    ) sub ON sub.idEvento = e.idEvento
    WHERE (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY esp.idEspacio, esp.nombre, esp.tipoEspacio, o.nombre, esp.capacidadMaxima
    ORDER BY usos DESC, esp.nombre ASC;
END$$

-- ---------------------------------------------------------------------
-- 3. Reporte de Volumen de Eventos (Evolucion mensual y por organizacion)
-- ---------------------------------------------------------------------
CREATE PROCEDURE sp_reporte_volumen(
    IN p_desde   DATE,
    IN p_hasta   DATE,
    IN p_oficina VARCHAR(100)
)
BEGIN
    -- Conjunto 1: Evolucion mensual de eventos
    SELECT YEAR(e.fecha)                                                  AS anio,
           MONTH(e.fecha)                                                 AS mes,
           COUNT(DISTINCT e.idEvento)                                     AS totalEventos,
           COUNT(i.idInscripcion)                                         AS totalInscritos,
           SUM(CASE WHEN i.asistioAlEvento = 1 THEN 1 ELSE 0 END)         AS totalAsistentes
    FROM EVENTO e
    JOIN ESPACIO esp    ON esp.idEspacio = e.idEspacio
    LEFT JOIN OFICINA o ON o.idOficina = esp.idOficina
    LEFT JOIN INSCRIPCION i ON i.idEvento = e.idEvento AND i.estadoInscripcion <> 'CANCELADA'
    WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
      AND (p_desde IS NULL OR e.fecha >= p_desde)
      AND (p_hasta IS NULL OR e.fecha <= p_hasta)
      AND (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY YEAR(e.fecha), MONTH(e.fecha)
    ORDER BY anio ASC, mes ASC;

    -- Conjunto 2: Volumen agrupado por Facultad / Organizacion
    SELECT COALESCE(NULLIF(org.unidad, ''), c.nombre, 'Sin organizacion') AS facultad,
           COUNT(DISTINCT e.idEvento)                                     AS totalEventos,
           COUNT(i.idInscripcion)                                         AS totalInscritos,
           SUM(CASE WHEN i.asistioAlEvento = 1 THEN 1 ELSE 0 END)         AS totalAsistentes,
           ROUND(CASE WHEN COUNT(DISTINCT e.idEvento) > 0
                THEN (SUM(CASE WHEN i.asistioAlEvento = 1 THEN 1 ELSE 0 END) * 1.0 / COUNT(DISTINCT e.idEvento))
                ELSE 0 END, 1)                                            AS promedioPorEvento
    FROM EVENTO e
    JOIN ESPACIO esp           ON esp.idEspacio = e.idEspacio
    LEFT JOIN OFICINA o        ON o.idOficina = esp.idOficina
    LEFT JOIN ASISTENTE a           ON a.idAsistente = e.idOrganizador
    LEFT JOIN CATEGORIA_USUARIO c   ON c.idCategoriaUsuario = a.idCategoriaUsuario
    LEFT JOIN ORGANIZADOR org       ON org.idAsistente = a.idAsistente
    LEFT JOIN INSCRIPCION i    ON i.idEvento = e.idEvento AND i.estadoInscripcion <> 'CANCELADA'
    WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
      AND (p_desde IS NULL OR e.fecha >= p_desde)
      AND (p_hasta IS NULL OR e.fecha <= p_hasta)
      AND (p_oficina IS NULL OR p_oficina = '' OR o.nombre = p_oficina)
    GROUP BY COALESCE(NULLIF(org.unidad, ''), c.nombre, 'Sin organizacion')
    ORDER BY totalEventos DESC;
END$$

-- ---------------------------------------------------------------------
-- 4. Auditoria con filtros
-- ---------------------------------------------------------------------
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


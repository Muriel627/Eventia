-- =====================================================================
-- EVENTIA - procedimientos-automatizacion.sql
-- Tareas que el sistema hace solo para ahorrar clics:
--   1. Borrador del ACTA DE ENTRADA al aprobarse la reserva (y de SALIDA al terminar el evento).
--   2. Recordatorios y escalamientos (24 h antes, acta sin firmar, salida por registrar, encuesta).
--   3. Los danos y faltantes del acta de salida ajustan el inventario y avisan a la Autoridad.
--   4. Lista de espera: ver sp_inscribir_evento / sp_anular_inscripcion (procedimientos-inscripcion.sql).
--
-- Un acta en BORRADOR es un ACTA sin la firma del administrador (FIRMA_ACTA ADMINISTRADOR).
-- El administrador la revisa, la completa y la firma desde la pantalla de siempre; los
-- borradores no cuentan como "acta registrada" (ver vw_evento_acta).
--
-- Ejecutar DESPUES de procedimientos-acta.sql, procedimientos-notificacion.sql y
-- procedimientos-inscripcion.sql. Se puede ejecutar varias veces.
-- El backend llama a sp_ejecutar_automatizaciones() cada pocos minutos (TareasProgramadas).
-- =====================================================================
USE eventia;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. Avisos automaticos ya enviados (evita repetirlos)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS AUTO_AVISO (
    tipo           VARCHAR(30)  NOT NULL,
    referencia     VARCHAR(60)  NOT NULL,
    idDestinatario INT UNSIGNED NOT NULL,
    fechaEnvio     DATETIME     NOT NULL,
    PRIMARY KEY (tipo, referencia, idDestinatario),
    CONSTRAINT fk_autoaviso_destinatario FOREIGN KEY (idDestinatario)
        REFERENCES ASISTENTE (idAsistente) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Lista de espera de los eventos llenos.
ALTER TABLE INSCRIPCION
    MODIFY COLUMN estadoInscripcion ENUM('PENDIENTE','CONFIRMADA','REPROGRAMADA','CANCELADA','EN_ESPERA')
        NOT NULL DEFAULT 'PENDIENTE';

-- ---------------------------------------------------------------------
-- 2. Vistas de apoyo
-- ---------------------------------------------------------------------

-- Administrador responsable de cada oficina (el mismo que usa sp_destinatarios_evento).
CREATE OR REPLACE VIEW vw_administrador_de_oficina AS
SELECT ad.idOficina, MIN(ad.idAsistente) AS idAdministrador
  FROM ADMINISTRADOR ad
  JOIN ASISTENTE a ON a.idAsistente = ad.idAsistente AND a.esActivo = 'ACTIVO'
 GROUP BY ad.idOficina;

-- Autoridad que supervisa cada espacio: la de la direccion de su oficina (si la direccion no
-- tiene autoridad asignada, cualquiera). Misma regla que sp_autoridad_puede_aprobar.
CREATE OR REPLACE VIEW vw_autoridad_de_espacio AS
SELECT es.idEspacio, au.idAsistente AS idAutoridad
  FROM ESPACIO es
 CROSS JOIN AUTORIDAD au
  JOIN ASISTENTE a ON a.idAsistente = au.idAsistente AND a.esActivo = 'ACTIVO'
 WHERE NOT EXISTS (SELECT 1 FROM DIRECCION_OFICINA dof JOIN DIRECCION d ON d.idDireccion = dof.idDireccion
                    WHERE dof.idOficina = es.idOficina AND d.idAutoridad IS NOT NULL)
    OR EXISTS (SELECT 1 FROM DIRECCION_OFICINA dof JOIN DIRECCION d ON d.idDireccion = dof.idDireccion
                WHERE dof.idOficina = es.idOficina AND d.idAutoridad = au.idAsistente);

-- ---------------------------------------------------------------------
-- 3. Procedimientos
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_generar_borradores_actas;
DROP PROCEDURE IF EXISTS sp_aplicar_salida_a_inventario;
DROP PROCEDURE IF EXISTS sp_publicar_avisos_automaticos;
DROP PROCEDURE IF EXISTS sp_ejecutar_automatizaciones;

DELIMITER $$

-- Crea los borradores que falten. p_idEvento = NULL revisa todos los eventos.
--   ENTRADA: evento aprobado que todavia no ocurre y no tiene acta de entrada.
--            Inventario del espacio ya cargado (esperado = contado) y estado BUENO.
--   SALIDA:  evento aprobado que ya termino, con la entrada firmada por el organizador y sin acta
--            de salida. Inventario = lo verificado en la entrada. NO se crea ACTA_SALIDA: el puntaje,
--            los danos y el visto bueno los decide el administrador al completarla.
CREATE PROCEDURE sp_generar_borradores_actas(
    IN p_idEvento VARCHAR(20)
)
BEGIN
    -- ENTRADA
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

    -- SALIDA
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

    -- Un borrador de un evento cancelado o rechazado ya no sirve.
    DELETE a FROM ACTA a
      JOIN EVENTO e ON e.idEvento = a.idEvento
     WHERE e.tipoEstadoEvento IN ('CANCELADO', 'RECHAZADO')
       AND (p_idEvento IS NULL OR a.idEvento = p_idEvento)
       AND NOT EXISTS (SELECT 1 FROM FIRMA_ACTA f WHERE f.idActa = a.idActa);
END$$

-- Al firmarse un acta de salida: lo que falto o se danio sale del inventario disponible del espacio
-- (queda lo contado) y se avisa a la Autoridad del espacio.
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
        INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono)
        SELECT 'Daños o faltantes en un espacio',
               CONCAT('La devolución de ', es.nombre, ' (', e.nombre, ') reportó ', v_incidencias,
                      ' artículo(s) con daños o faltantes. El inventario del espacio quedó con lo contado: repón o da de baja lo que corresponda.'),
               NOW(), 'ENVIADA', va.idAutoridad, e.idEvento, CONCAT('actas/ver/', p_idActa), 'bi-exclamation-triangle'
          FROM ACTA a
          JOIN EVENTO e ON e.idEvento = a.idEvento
          JOIN ESPACIO es ON es.idEspacio = e.idEspacio
          JOIN vw_autoridad_de_espacio va ON va.idEspacio = es.idEspacio
         WHERE a.idActa = p_idActa;
    END IF;
END$$

-- Publica lo que haya en la tabla temporal tmp_avisos, una sola vez por (tipo, referencia, destinatario).
CREATE PROCEDURE sp_publicar_avisos_automaticos()
BEGIN
    INSERT INTO NOTIFICACION (asunto, mensaje, fechaEnvio, estadoNotificacion, idDestinatario, idEvento, enlace, icono)
    SELECT t.asunto, t.mensaje, NOW(), 'ENVIADA', t.idDestinatario, t.idEvento, t.enlace, t.icono
      FROM tmp_avisos t
     WHERE NOT EXISTS (SELECT 1 FROM AUTO_AVISO x
                        WHERE x.tipo = t.tipo AND x.referencia = t.referencia AND x.idDestinatario = t.idDestinatario);

    INSERT IGNORE INTO AUTO_AVISO (tipo, referencia, idDestinatario, fechaEnvio)
    SELECT DISTINCT t.tipo, t.referencia, t.idDestinatario, NOW() FROM tmp_avisos t;

    DELETE FROM tmp_avisos;
END$$

-- Lo que corre el backend cada pocos minutos.
CREATE PROCEDURE sp_ejecutar_automatizaciones()
BEGIN
    CREATE TEMPORARY TABLE IF NOT EXISTS tmp_avisos (
        tipo           VARCHAR(30)  NOT NULL,
        referencia     VARCHAR(60)  NOT NULL,
        idDestinatario INT UNSIGNED NOT NULL,
        asunto         VARCHAR(150) NOT NULL,
        mensaje        TEXT         NOT NULL,
        idEvento       VARCHAR(20)  NULL,
        enlace         VARCHAR(200) NULL,
        icono          VARCHAR(40)  NULL
    );
    DELETE FROM tmp_avisos;

    -- 1. Borradores de actas.
    CALL sp_generar_borradores_actas(NULL);

    -- 2. Recordatorio a inscritos y organizador: el evento empieza en menos de 24 horas.
    INSERT INTO tmp_avisos
    SELECT 'REC24', CONCAT(e.idEvento, '|', e.fecha, '|', e.horaInicio), i.idAsistente,
           'Recordatorio: tu evento empieza pronto',
           CONCAT('«', e.nombre, '» es el ', DATE_FORMAT(e.fecha, '%d/%m/%Y'), ' a las ',
                  TIME_FORMAT(e.horaInicio, '%H:%i'), ' en ', es.nombre, '.'),
           e.idEvento, CONCAT('eventos/ver/', e.idEvento), 'bi-alarm'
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
           e.idEvento, CONCAT('solicitudes/seguimiento/', e.idEvento), 'bi-alarm'
      FROM EVENTO e
      JOIN ESPACIO es ON es.idEspacio = e.idEspacio
     WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
       AND TIMESTAMP(e.fecha, e.horaInicio) > NOW()
       AND TIMESTAMP(e.fecha, e.horaInicio) <= NOW() + INTERVAL 24 HOUR;

    -- 3. Al administrador del espacio: hay un acta de entrada por firmar (el evento empieza en menos de 24 h).
    INSERT INTO tmp_avisos
    SELECT 'ADM_ENTRADA', e.idEvento, va.idAdministrador,
           'Acta de entrada por firmar',
           CONCAT('«', e.nombre, '» es el ', DATE_FORMAT(e.fecha, '%d/%m/%Y'), ' a las ',
                  TIME_FORMAT(e.horaInicio, '%H:%i'), ' en ', es.nombre,
                  '. Revisa el borrador del acta de entrada y fírmala.'),
           e.idEvento, CONCAT('actas/recepcion/registrar/', e.idEvento), 'bi-box-arrow-in-right'
      FROM EVENTO e
      JOIN ESPACIO es ON es.idEspacio = e.idEspacio
      JOIN vw_administrador_de_oficina va ON va.idOficina = es.idOficina
     WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
       AND TIMESTAMP(e.fecha, e.horaInicio) > NOW()
       AND TIMESTAMP(e.fecha, e.horaInicio) <= NOW() + INTERVAL 24 HOUR
       AND NOT EXISTS (SELECT 1 FROM ACTA r JOIN FIRMA_ACTA fa ON fa.idActa = r.idActa AND fa.rolFirmante = 'ADMINISTRADOR'
                        WHERE r.idEvento = e.idEvento AND r.tipoActa = 'RECEPCION');

    -- 4. Al organizador: acta firmada por el administrador que lleva mas de 48 horas esperandolo.
    INSERT INTO tmp_avisos
    SELECT 'FIRMA48', ac.idActa, e.idOrganizador,
           'Tienes un acta sin firmar',
           CONCAT('El acta ', ac.idActa, ' de «', e.nombre, '» espera tu firma desde hace más de 48 horas.'),
           e.idEvento, CONCAT('actas/ver/', ac.idActa), 'bi-pen'
      FROM ACTA ac
      JOIN EVENTO e ON e.idEvento = ac.idEvento
      JOIN FIRMA_ACTA fa ON fa.idActa = ac.idActa AND fa.rolFirmante = 'ADMINISTRADOR'
     WHERE fa.fechaHora <= NOW() - INTERVAL 48 HOUR
       AND e.tipoEstadoEvento NOT IN ('CANCELADO', 'RECHAZADO')
       AND NOT EXISTS (SELECT 1 FROM FIRMA_ACTA fo WHERE fo.idActa = ac.idActa AND fo.rolFirmante = 'ORGANIZADOR');

    -- 5. Al administrador: el evento ya termino y falta el acta de salida (el borrador ya esta listo).
    INSERT INTO tmp_avisos
    SELECT 'ADM_SALIDA', e.idEvento, va.idAdministrador,
           'Acta de salida por registrar',
           CONCAT('«', e.nombre, '» ya terminó. Cuenta el inventario de ', es.nombre,
                  ' y completa el acta de salida (el borrador está listo).'),
           e.idEvento, CONCAT('actas/salida/registrar/', e.idEvento), 'bi-box-arrow-right'
      FROM EVENTO e
      JOIN ESPACIO es ON es.idEspacio = e.idEspacio
      JOIN vw_administrador_de_oficina va ON va.idOficina = es.idOficina
     WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
       AND TIMESTAMP(e.fecha, e.horaFin) <= NOW() - INTERVAL 30 MINUTE
       AND e.fecha >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
       AND EXISTS (SELECT 1 FROM ACTA r JOIN FIRMA_ACTA fo ON fo.idActa = r.idActa AND fo.rolFirmante = 'ORGANIZADOR'
                    WHERE r.idEvento = e.idEvento AND r.tipoActa = 'RECEPCION')
       AND NOT EXISTS (SELECT 1 FROM ACTA s JOIN FIRMA_ACTA fa ON fa.idActa = s.idActa AND fa.rolFirmante = 'ADMINISTRADOR'
                        WHERE s.idEvento = e.idEvento AND s.tipoActa = 'SALIDA');

    -- 6. A quienes asistieron: el evento termino, ya pueden responder la encuesta (plazo de 7 dias).
    INSERT INTO tmp_avisos
    SELECT 'ENCUESTA', e.idEvento, i.idAsistente,
           'Cuéntanos cómo estuvo el evento',
           CONCAT('«', e.nombre, '» ya terminó. Responde la encuesta de satisfacción: tienes 7 días.'),
           e.idEvento, CONCAT('encuestas/registrar/', i.idInscripcion), 'bi-star'
      FROM EVENTO e
      JOIN INSCRIPCION i ON i.idEvento = e.idEvento
     WHERE e.tipoEstadoEvento IN ('APROBADO', 'REPROGRAMADO')
       AND TIMESTAMP(e.fecha, e.horaFin) <= NOW()
       AND e.fecha >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)
       AND (i.asistioAlEvento = TRUE OR i.estadoInscripcion = 'CONFIRMADA')
       AND i.estadoInscripcion <> 'CANCELADA'
       AND NOT EXISTS (SELECT 1 FROM ENCUESTA enc WHERE enc.idInscripcion = i.idInscripcion);

    CALL sp_publicar_avisos_automaticos();
END$$

DELIMITER ;

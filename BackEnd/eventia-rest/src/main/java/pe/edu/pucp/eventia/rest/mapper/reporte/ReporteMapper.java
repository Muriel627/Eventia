package pe.edu.pucp.eventia.rest.mapper.reporte;

import pe.edu.pucp.eventia.model.reporte.ReporteAsistencia;
import pe.edu.pucp.eventia.model.reporte.ReporteOcupacion;
import pe.edu.pucp.eventia.model.reporte.ReporteVolumen;
import pe.edu.pucp.eventia.rest.dto.reporte.ReporteAsistenciaDTO;
import pe.edu.pucp.eventia.rest.dto.reporte.ReporteOcupacionDTO;
import pe.edu.pucp.eventia.rest.dto.reporte.ReporteVolumenDTO;

public final class ReporteMapper {

    private ReporteMapper() {}

    public static ReporteAsistenciaDTO toDTO(ReporteAsistencia r) {
        if (r == null) return null;
        ReporteAsistenciaDTO dto = new ReporteAsistenciaDTO();
        dto.setTotalEventos(r.getTotalEventos());
        dto.setTotalInscritos(r.getTotalInscritos());
        dto.setTotalAsistentes(r.getTotalAsistentes());
        dto.setTasaAsistencia(r.getTasaAsistencia());
        dto.setAforoPromedio(r.getAforoPromedio());

        if (r.getGrupos() != null) {
            for (ReporteAsistencia.GrupoTipoEvento g : r.getGrupos()) {
                dto.getGrupos().add(new ReporteAsistenciaDTO.GrupoTipoEventoDTO(
                        g.getTipoEvento(), g.getEventos(), g.getInscritos(), g.getAsistentes(), g.getTasaAsistencia()
                ));
            }
        }
        if (r.getDetalle() != null) {
            for (ReporteAsistencia.DetalleEventoReporte d : r.getDetalle()) {
                ReporteAsistenciaDTO.DetalleEventoReporteDTO dd = new ReporteAsistenciaDTO.DetalleEventoReporteDTO();
                dd.setIdEvento(d.getIdEvento());
                dd.setNombreEvento(d.getNombreEvento());
                dd.setTipoEvento(d.getTipoEvento());
                dd.setFecha(d.getFecha());
                dd.setEspacio(d.getEspacio());
                dd.setOficina(d.getOficina());
                dd.setInscritos(d.getInscritos());
                dd.setAsistentes(d.getAsistentes());
                dd.setTasaAsistencia(d.getTasaAsistencia());
                dto.getDetalle().add(dd);
            }
        }
        return dto;
    }

    public static ReporteOcupacionDTO toDTO(ReporteOcupacion r) {
        if (r == null) return null;
        ReporteOcupacionDTO dto = new ReporteOcupacionDTO();
        if (r.getUsoOficinas() != null) {
            for (ReporteOcupacion.UsoOficina o : r.getUsoOficinas()) {
                dto.getUsoOficinas().add(new ReporteOcupacionDTO.UsoOficinaDTO(
                        o.getIdOficina(), o.getOficina(), o.getEspacios(), o.getEventos(), o.getAforoPromedio()
                ));
            }
        }
        if (r.getUsoEspacios() != null) {
            for (ReporteOcupacion.UsoEspacio e : r.getUsoEspacios()) {
                dto.getUsoEspacios().add(new ReporteOcupacionDTO.UsoEspacioDTO(
                        e.getIdEspacio(), e.getEspacio(), e.getTipoEspacio(), e.getOficina(),
                        e.getCapacidadMaxima(), e.getUsos(), e.getAsistentes(), e.getAforoPromedio()
                ));
            }
        }
        return dto;
    }

    public static ReporteVolumenDTO toDTO(ReporteVolumen r) {
        if (r == null) return null;
        ReporteVolumenDTO dto = new ReporteVolumenDTO();
        if (r.getEvolucionMensual() != null) {
            for (ReporteVolumen.EvolucionMes m : r.getEvolucionMensual()) {
                dto.getEvolucionMensual().add(new ReporteVolumenDTO.EvolucionMesDTO(
                        m.getAnio(), m.getMes(), m.getEventos(), m.getInscritos(), m.getAsistentes()
                ));
            }
        }
        if (r.getVolumenFacultades() != null) {
            for (ReporteVolumen.VolumenFacultad f : r.getVolumenFacultades()) {
                dto.getVolumenFacultades().add(new ReporteVolumenDTO.VolumenFacultadDTO(
                        f.getFacultad(), f.getEventos(), f.getInscritos(), f.getAsistentes(), f.getPromedioPorEvento()
                ));
            }
        }
        return dto;
    }
}


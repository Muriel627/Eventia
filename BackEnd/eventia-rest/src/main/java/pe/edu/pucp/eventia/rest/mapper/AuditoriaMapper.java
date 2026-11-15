package pe.edu.pucp.eventia.rest.mapper;

import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import pe.edu.pucp.eventia.rest.dto.AuditoriaDTO;

import java.util.ArrayList;
import java.util.List;

public final class AuditoriaMapper {

    private AuditoriaMapper() {}

    public static AuditoriaDTO toDTO(RegistroAuditoria a) {
        if (a == null) return null;
        AuditoriaDTO dto = new AuditoriaDTO();
        dto.setIdRegistro(a.getIdRegistro());
        dto.setIdUsuario(a.getIdUsuario() > 0 ? a.getIdUsuario() : null);
        dto.setUsuario(a.getNombreUsuario() != null ? a.getNombreUsuario() : (a.getUsuario() != null && a.getUsuario().getAsistente() != null ? a.getUsuario().getAsistente().getNombres() : "Sistema"));
        dto.setRol(a.getRolUsuario() != null ? a.getRolUsuario() : "Sistema");
        dto.setAccion(a.getAccionRealizada() != null ? a.getAccionRealizada() : "");
        dto.setIdEvento(idEvento(a));
        dto.setNombreEvento(a.getNombreEvento() != null ? a.getNombreEvento() : "");
        dto.setEstadoAnterior(a.getEstadoAnterior() != null ? a.getEstadoAnterior() : "");
        dto.setEstadoNuevo(a.getEstadoNuevo() != null ? a.getEstadoNuevo() : "");
        dto.setMotivo(a.getMotivo() != null ? a.getMotivo() : "");
        dto.setFechaHora(a.getFechaHora() != null ? a.getFechaHora().toString() : "");
        dto.setHashPrevio(a.getHashPrevio() != null ? a.getHashPrevio() : "");
        dto.setHash(a.getHashRegistro() != null ? a.getHashRegistro() : "");
        return dto;
    }

    /**
     * La auditoria guarda la entidad como numero (idEntidadAfectada), pero los eventos se identifican como
     * "EV-005". Se devuelve en ese formato para que el frontend pueda enlazar y mostrar el evento.
     */
    private static String idEvento(RegistroAuditoria a) {
        String id = a.getIdEvento() != null ? a.getIdEvento()
                : (a.getIdEntidadAfectada() > 0 ? String.valueOf(a.getIdEntidadAfectada()) : "");
        if (id.matches("[0-9]+") && "EVENTO".equalsIgnoreCase(a.getEntidadAfectada())) {
            return String.format("EV-%03d", Integer.parseInt(id));
        }
        return id;
    }

    /** Los sellos (hashPrevio y hash) son los que la base de datos guardo al insertar cada registro. */
    public static List<AuditoriaDTO> toDTOs(List<RegistroAuditoria> lista) {
        List<AuditoriaDTO> res = new ArrayList<>();
        if (lista == null) return res;
        for (RegistroAuditoria a : lista) {
            res.add(toDTO(a));
        }
        return res;
    }
}

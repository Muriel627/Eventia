package pe.edu.pucp.eventia.rest.mapper;

import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import pe.edu.pucp.eventia.rest.dto.AuditoriaDTO;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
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
        dto.setIdEvento(a.getIdEvento() != null ? a.getIdEvento() : (a.getIdEntidadAfectada() > 0 ? String.valueOf(a.getIdEntidadAfectada()) : ""));
        dto.setNombreEvento(a.getNombreEvento() != null ? a.getNombreEvento() : "");
        dto.setEstadoAnterior(a.getEstadoAnterior() != null ? a.getEstadoAnterior() : "");
        dto.setEstadoNuevo(a.getEstadoNuevo() != null ? a.getEstadoNuevo() : "");
        dto.setMotivo(a.getMotivo() != null ? a.getMotivo() : "");
        dto.setFechaHora(a.getFechaHora() != null ? a.getFechaHora().toString() : "");
        return dto;
    }

    public static List<AuditoriaDTO> toDTOsConCadena(List<RegistroAuditoria> lista) {
        List<AuditoriaDTO> res = new ArrayList<>();
        if (lista == null) return res;

        // Calcular la cadena de hashes SHA-256 (sello tipo blockchain que verifica BitacoraAuditoria)
        String hashPrevio = "";
        for (RegistroAuditoria a : lista) {
            AuditoriaDTO dto = toDTO(a);
            dto.setHashPrevio(hashPrevio);
            String sellarTexto = String.join("|",
                    String.valueOf(dto.getIdRegistro()),
                    dto.getFechaHora(),
                    dto.getUsuario(),
                    dto.getRol(),
                    dto.getAccion(),
                    dto.getIdEvento(),
                    dto.getEstadoAnterior(),
                    dto.getEstadoNuevo(),
                    dto.getMotivo(),
                    hashPrevio
            );
            String hash = sha256(sellarTexto);
            dto.setHash(hash);
            hashPrevio = hash;
            res.add(dto);
        }
        return res;
    }

    private static String sha256(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash).toUpperCase();
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }
}

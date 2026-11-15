package pe.edu.pucp.eventia.rest.mapper;

import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.impl.usuario.CuentaBLImpl;
import pe.edu.pucp.eventia.model.enums.TipoCuenta;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;
import pe.edu.pucp.eventia.rest.dto.CuentaDTO;
import pe.edu.pucp.eventia.rest.dto.UsuarioDTO;

import java.util.ArrayList;
import java.util.List;

/** Convierte CuentaEventia hacia los DTO de login y de usuarios, y UsuarioDTO hacia Asistente. */
public final class CuentaMapper {

    private CuentaMapper() {
    }

    public static CuentaDTO toCuentaDTO(CuentaEventia c, String token) {
        CuentaDTO dto = new CuentaDTO();
        dto.setToken(token);
        dto.setIdAsistente(c.idAsistente());
        dto.setCodigo(c.esOrganizacion() ? "" : c.codigoPUCP());   // las organizaciones no tienen codigo PUCP
        dto.setCorreo(c.correo());
        dto.setNombre(c.nombreCompleto());
        dto.setNombreCorto(c.esOrganizacion()
                ? c.nombres()
                : (c.nombres().trim().split("\s+")[0] + " " + c.apellidoPaterno()).trim());
        dto.setTipoCuenta(c.tipoCuenta());
        dto.setCargo(c.cargo());
        dto.setCategoria(c.categoria());
        dto.setOrganizacion(c.organizacion());
        dto.setFemenino(c.femenino());
        dto.setAdministraOficina(c.administraOficina());
        dto.setOficina(c.oficina() == null ? "" : c.oficina());
        dto.setRolMasAlto(c.rolMasAlto());
        dto.setRoles(c.roles());
        return dto;
    }

    public static UsuarioDTO toUsuarioDTO(CuentaEventia c) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setIdAsistente(c.idAsistente());
        dto.setCodigoPUCP(c.codigoPUCP());
        dto.setDocumentoIdentidad(c.documentoIdentidad());
        dto.setNombres(c.nombres());
        dto.setApellidoPaterno(c.apellidoPaterno());
        dto.setApellidoMaterno(c.apellidoMaterno());
        dto.setCorreo(c.correo());
        dto.setCategoria(c.categoria());
        dto.setEstado(c.estado());
        dto.setRol(c.rolMasAlto());
        dto.setOficina(c.oficina());
        dto.setTipoCuenta(c.tipoCuenta());
        dto.setFemenino(c.femenino());
        dto.setUltimoAcceso(c.ultimoAcceso() == null ? null : c.ultimoAcceso().toString());
        return dto;
    }

    public static List<UsuarioDTO> toUsuarioDTOs(List<CuentaEventia> cuentas) {
        List<UsuarioDTO> dtos = new ArrayList<>();
        for (CuentaEventia c : cuentas) {
            dtos.add(toUsuarioDTO(c));
        }
        return dtos;
    }

    public static Asistente toAsistente(UsuarioDTO dto) throws ValidacionException {
        Asistente a = new Asistente();
        a.setIdAsistente(dto.getIdAsistente());
        a.setCodigoPUCP(dto.getCodigoPUCP());
        a.setDocumentoIdentidad(dto.getDocumentoIdentidad());
        a.setNombres(dto.getNombres());
        a.setApellidoPaterno(dto.getApellidoPaterno());
        a.setApellidoMaterno(dto.getApellidoMaterno());
        a.setCorreoElectronico(dto.getCorreo());
        a.setCategoriaUsuario(CuentaBLImpl.categoria(dto.getCategoria()));
        if (dto.getTipoCuenta() != null && !dto.getTipoCuenta().isBlank()) {
            try {
                a.setTipoCuenta(TipoCuenta.valueOf(dto.getTipoCuenta().trim().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                throw new ValidacionException("Tipo de cuenta invalido: use PERSONA u ORGANIZACION_ESTUDIANTIL.");
            }
        }
        a.setFemenino(dto.getFemenino());   // null = conservar el valor actual
        // El estado del cuerpo NO se usa: se crea ACTIVO y solo cambia por PATCH /usuarios/{id}/estado.
        a.setEsActivo(TipoEstado.ACTIVO);
        return a;
    }
}
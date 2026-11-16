package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.espacio.EspacioBL;
import pe.edu.pucp.eventia.bl.espacio.ItemInventarioBL;
import pe.edu.pucp.eventia.bl.impl.espacio.EspacioBLImpl;
import pe.edu.pucp.eventia.bl.impl.espacio.ItemInventarioBLImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.espacio.BloqueoMantenimiento;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import pe.edu.pucp.eventia.rest.dto.*;
import pe.edu.pucp.eventia.rest.mapper.EspacioMapper;
import pe.edu.pucp.eventia.rest.seguridad.Identidad;

import java.time.LocalTime;
import java.util.Optional;

@Path("/espacios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EspaciosResource {

    private final EspacioBL espacioBL = new EspacioBLImpl();
    private final ItemInventarioBL itemBL = new ItemInventarioBLImpl();

    @Context
    private ContainerRequestContext peticion;

    /**
     * Inventario: lo gestiona el Administrador de la oficina DUENA del espacio
     * (el filtro ya dejo pasar a los administradores; aqui se comprueba que sea su oficina).
     */
    private void exigirGestionInventario(int idEspacio) throws pe.edu.pucp.eventia.bl.error.AccesoDenegadoException,
            pe.edu.pucp.eventia.bl.error.NoAutenticadoException {
        pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.exigirInventario(Identidad.cuenta(peticion), idEspacio);
    }

    /** Editar/dar de baja/bloquear: el Administrador de la oficina del espacio. */
    private void exigirGestionEspacio(int idEspacio) throws pe.edu.pucp.eventia.bl.error.NoAutenticadoException {
        pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.exigirEspacio(Identidad.cuenta(peticion), idEspacio);
    }

    private void exigirGestionOficina(int idOficina) throws pe.edu.pucp.eventia.bl.error.NoAutenticadoException {
        pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.exigirAdministradorDeOficina(Identidad.cuenta(peticion), idOficina);
    }

    private void exigirGestionBloqueo(int idBloqueo) {
        pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.exigirBloqueo(Identidad.cuenta(peticion), idBloqueo);
    }

    private void exigirItemDelEspacio(int idEspacio, int idItem) {
        boolean pertenece = itemBL.listarItemsPorEspacio(idEspacio).stream().anyMatch(i -> i.getIdItem() == idItem);
        if (!pertenece) {
            throw new IllegalArgumentException("No existe el item " + idItem + " en el inventario de este espacio.");
        }
    }

    // ---------- CRUD ----------
    @GET
    public Response listar(@QueryParam("texto") String texto,
                           @QueryParam("tipo") String tipo,
                           @QueryParam("estado") String estado,
                           @QueryParam("idOficina") Integer idOficina,
                           @QueryParam("incluirBaja") @DefaultValue("false") boolean incluirBaja) {
        var lista = espacioBL.listarConFiltros(texto,
                EspacioMapper.parsearTipoFiltro(tipo),
                EspacioMapper.parsearEstado(estado),
                idOficina, incluirBaja);
        return Response.ok(EspacioMapper.aDTOEspacios(lista)).build();
    }

    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") int id) {
        return Response.ok(EspacioMapper.aDTO(espacioBL.load(id))).build();
    }

    @POST
    public Response crear(EspacioEstadoRequestDTO dto) throws Exception {
        exigirGestionOficina(dto.getIdOficina());
        Espacio creado = espacioBL.save(EspacioMapper.aModelo(dto));
        return Response.status(Response.Status.CREATED)
                .entity(EspacioMapper.aDTO(creado)).build();
    }

    @PUT
    @Path("/{id}")
    public Response modificar(@PathParam("id") int id, EspacioEstadoRequestDTO dto) throws Exception {
        exigirGestionEspacio(id);
        if (dto.getIdOficina() != 0) {
            exigirGestionOficina(dto.getIdOficina());   // tampoco puede moverlo a una oficina ajena
        }
        Espacio espacio = EspacioMapper.aModelo(dto);
        espacio.setIdEspacio(id);
        return Response.ok(EspacioMapper.aDTO(espacioBL.update(espacio))).build();
    }

    // ---------- Estado ----------
    @PATCH
    @Path("/{id}/baja")
    public Response darDeBaja(@PathParam("id") int id) throws Exception {
        exigirGestionEspacio(id);
        espacioBL.remove(id);
        return Response.ok(EspacioMapper.aDTO(espacioBL.load(id))).build();
    }

    @PATCH
    @Path("/{id}/mantenimiento")
    public Response ponerEnMantenimiento(@PathParam("id") int id) throws Exception {
        exigirGestionEspacio(id);
        espacioBL.cambiarEstado(id, TipoEstadoRecurso.EN_MANTENIMIENTO);
        return Response.ok(EspacioMapper.aDTO(espacioBL.load(id))).build();
    }

    /** Habilitar (DISPONIBLE), DANIADO, etc. */
    @PATCH
    @Path("/{id}/estado")
    public Response cambiarEstado(@PathParam("id") int id, EspacioEstadoRequestDTO dto) throws Exception {
        exigirGestionEspacio(id);
        String valor = (dto == null) ? null : dto.getEstado();
        espacioBL.cambiarEstado(id, EspacioMapper.parsearEstado(valor));
        return Response.ok(EspacioMapper.aDTO(espacioBL.load(id))).build();
    }

    // ---------- Inventario ----------
    @GET
    @Path("/{id}/inventario")
    public Response listarInventario(@PathParam("id") int id) {
        return Response.ok(EspacioMapper.aDTOItems(itemBL.listarItemsPorEspacio(id))).build();
    }

    @POST
    @Path("/{id}/inventario")
    public Response agregarItem(@PathParam("id") int id, ItemInventarioDTO dto) throws Exception {
        exigirGestionInventario(id);
        ItemInventario item = itemBL.save(EspacioMapper.aModelo(dto), id);
        return Response.status(Response.Status.CREATED)
                .entity(EspacioMapper.aDTO(item)).build();
    }


    // ---------- Disponibilidad (C1) ----------
    @GET
    @Path("/disponibles")
    public Response disponibles(@QueryParam("fecha") String fecha,
                                @QueryParam("inicio") String inicio,
                                @QueryParam("fin") String fin,
                                @QueryParam("aforo") Integer aforo,
                                @QueryParam("idOficina") Integer idOficina) {
        var lista = espacioBL.buscarDisponibles(
                EspacioMapper.parsearFecha(fecha),
                EspacioMapper.parsearHora(inicio),
                EspacioMapper.parsearHora(fin),
                aforo, idOficina);
        return Response.ok(EspacioMapper.aDTOEspacios(lista)).build();
    }

    @GET
    @Path("/{id}/conflictos")
    public Response conflictos(@PathParam("id") int id,
                               @QueryParam("fecha") String fecha,
                               @QueryParam("inicio") String inicio,
                               @QueryParam("fin") String fin,
                               @QueryParam("excluir") String excluir) {
        var lista = espacioBL.conflictos(id,
                EspacioMapper.parsearFecha(fecha),
                EspacioMapper.parsearHora(inicio),
                EspacioMapper.parsearHora(fin),
                (excluir == null || excluir.isBlank()) ? null : excluir);
        return Response.ok(EspacioMapper.aDTOConflictos(lista)).build();
    }

    @GET
    @Path("/{id}/horario-sugerido")
    public Response horarioSugerido(@PathParam("id") int id,
                                    @QueryParam("fecha") String fecha,
                                    @QueryParam("inicio") String inicio,
                                    @QueryParam("fin") String fin) {
        Optional<LocalTime> hora = espacioBL.horarioSugerido(id,
                EspacioMapper.parsearFecha(fecha),
                EspacioMapper.parsearHora(inicio),
                EspacioMapper.parsearHora(fin));
        if (hora.isEmpty()) {
            return Response.noContent().build();   // 204 segun C1
        }
        return Response.ok(EspacioMapper.aDTO(hora.get())).build();
    }

    // ---------- Bloqueos por mantenimiento (con fechas) ----------
    @GET
    @Path("/{id}/bloqueos")
    public Response listarBloqueos(@PathParam("id") int id) {
        return Response.ok(EspacioMapper.aDTOBloqueos(espacioBL.listarBloqueos(id))).build();
    }

    @POST
    @Path("/{id}/bloqueos")
    public Response crearBloqueo(@PathParam("id") int id, BloqueoMantenimientoDTO dto) throws Exception {
        exigirGestionEspacio(id);
        BloqueoMantenimiento creado = espacioBL.programarMantenimiento(id,
                dto.getMotivo(),
                EspacioMapper.parsearFechaHora(dto.getFechaHoraInicio()),
                EspacioMapper.parsearFechaHora(dto.getFechaHoraFin()));
        return Response.status(Response.Status.CREATED)
                .entity(EspacioMapper.aDTO(creado)).build();
    }

    @PUT
    @Path("/bloqueos/{idBloqueo}")
    public Response modificarBloqueo(@PathParam("idBloqueo") int idBloqueo, BloqueoMantenimientoDTO dto) {
        exigirGestionBloqueo(idBloqueo);
        BloqueoMantenimiento modificado = espacioBL.modificarBloqueo(idBloqueo,
                dto.getMotivo(),
                EspacioMapper.parsearFechaHora(dto.getFechaHoraInicio()),
                EspacioMapper.parsearFechaHora(dto.getFechaHoraFin()));
        return Response.ok(EspacioMapper.aDTO(modificado)).build();
    }

    @PUT
    @Path("/{id}/inventario/{idItem}")
    public Response modificarItem(@PathParam("id") int id, @PathParam("idItem") int idItem,
                                  ItemInventarioDTO dto) throws Exception {
        exigirGestionInventario(id);
        exigirItemDelEspacio(id, idItem);
        ItemInventario item = EspacioMapper.aModelo(dto);
        item.setIdItem(idItem);
        return Response.ok(EspacioMapper.aDTO(itemBL.update(item))).build();
    }

    @DELETE
    @Path("/{id}/inventario/{idItem}")
    public Response quitarItem(@PathParam("id") int id, @PathParam("idItem") int idItem) throws Exception {
        exigirGestionInventario(id);
        exigirItemDelEspacio(id, idItem);
        itemBL.remove(idItem);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/bloqueos/{idBloqueo}")
    public Response cancelarBloqueo(@PathParam("idBloqueo") int idBloqueo) {
        exigirGestionBloqueo(idBloqueo);
        espacioBL.cancelarBloqueo(idBloqueo);
        return Response.noContent().build();
    }
}

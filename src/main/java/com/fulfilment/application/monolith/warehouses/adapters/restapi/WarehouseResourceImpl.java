package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.usecases.CreateWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ReplaceWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ArchiveWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;
import java.util.List;

@RequestScoped
@Path("/warehouses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WarehouseResourceImpl {

  @Inject WarehouseRepository warehouseRepository;
  @Inject CreateWarehouseUseCase createWarehouseUseCase;
  @Inject ReplaceWarehouseUseCase replaceWarehouseUseCase;
  @Inject ArchiveWarehouseUseCase archiveWarehouseUseCase;

  @GET
  public List<Warehouse> listAll() {
    return warehouseRepository.getAll();
  }

  @POST
  @Transactional
  public Response create(Warehouse warehouse) {
    createWarehouseUseCase.create(warehouse);
    return Response.status(Response.Status.CREATED).entity(warehouse).build();
  }

  @PUT
  @Path("/replace/{buCode}")
  public Response replace(@PathParam("buCode") String buCode, Warehouse warehouse) {
    replaceWarehouseUseCase.replace(buCode, warehouse);
    return Response.ok(warehouse).build();
  }

  @PUT
  @Path("/archive/{buCode}")
  public Response archive(@PathParam("buCode") String buCode) {
    Warehouse warehouse = warehouseRepository.findByBusinessUnitCode(buCode);
    if (warehouse != null) {
      archiveWarehouseUseCase.archive(warehouse);
    }
    return Response.noContent().build();
  }

  @Provider
  public static class WarehouseExceptionMapper implements ExceptionMapper<Exception> {

    private static final Logger LOGGER = Logger.getLogger(WarehouseExceptionMapper.class);

    @Inject ObjectMapper objectMapper;

    @Override
    public Response toResponse(Exception exception) {
      LOGGER.error("Failed to handle request", exception);

      int code = 500;
      
      // Return 400 Bad Request for validation errors (WarehouseException)
      if (exception instanceof WarehouseException) {
        code = 400;
      } else if (exception instanceof WebApplicationException) {
        code = ((WebApplicationException) exception).getResponse().getStatus();
      }

      ObjectNode exceptionJson = objectMapper.createObjectNode();
      exceptionJson.put("exceptionType", exception.getClass().getName());
      exceptionJson.put("code", code);

      if (exception.getMessage() != null) {
        exceptionJson.put("error", exception.getMessage());
      }

      return Response.status(code).entity(exceptionJson).build();
    }
  }
}

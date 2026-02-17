package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.products.domain.models.Product;
import com.fulfilment.application.monolith.stores.domain.models.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.domain.usecases.WarehouseProductAssignmentUseCase;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Path("/warehouse-assignments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WarehouseProductAssignmentResource {

    @Inject
    WarehouseProductAssignmentUseCase useCase;

    @POST
    public Response assignWarehouseToProduct(WarehouseProductAssignmentRequest request) {
        useCase.assignWarehouseToProductInStore(request.warehouse, request.product, request.store);
        return Response.status(Response.Status.CREATED).build();
    }
}

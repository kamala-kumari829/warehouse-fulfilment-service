package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.products.domain.models.Product;
import com.fulfilment.application.monolith.products.domain.ports.ProductStore;
import com.fulfilment.application.monolith.stores.domain.models.Store;
import com.fulfilment.application.monolith.stores.domain.ports.StoreRepository;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseProductAssignment;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.usecases.WarehouseProductAssignmentUseCase;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@RequestScoped
@Path("/warehouse-assignment")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WarehouseAssignmentResource {

    @Inject
    WarehouseRepository warehouseRepository;

    @Inject
    ProductStore productStore;

    @Inject
    StoreRepository storeRepository;

    @Inject
    WarehouseProductAssignmentUseCase assignmentUseCase;

    @POST
    public Response createAssignment(AssignmentRequest request) {
        // Validate that all entities exist
        DbWarehouse warehouse = warehouseRepository.findDbWarehouseByBusinessUnitCode(request.warehouseBuCode);
        if (warehouse == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Warehouse not found")
                    .build();
        }
        if (warehouse.archivedAt != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Warehouse is archived")
                    .build();
        }

        Product product = productStore.getById(request.productId);
        if (product == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Product not found")
                    .build();
        }

        Store store = storeRepository.getById(request.storeId);
        if (store == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Store not found")
                    .build();
        }

        // Delegate business rule validation to use case
        try {
            assignmentUseCase.assignWarehouseToProductInStore(warehouse, product, store);
            return Response.status(Response.Status.CREATED).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }

    @GET
    public List<WarehouseProductAssignment> getAllAssignments() {
        return WarehouseProductAssignment.listAll();
    }

    public static class AssignmentRequest {
        public String warehouseBuCode;
        public Long productId;
        public Long storeId;
    }
}
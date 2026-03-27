package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.products.domain.models.Product;
import com.fulfilment.application.monolith.stores.domain.models.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.domain.usecases.WarehouseProductAssignmentUseCase;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@QuarkusTest
class WarehouseProductAssignmentResourceTest {

    @InjectMock
    WarehouseProductAssignmentUseCase useCase;

    @Inject
    WarehouseProductAssignmentResource resource;

    @Test
    void assignWarehouseToProduct_callsUseCaseAndReturns201() {
        WarehouseProductAssignmentRequest request = new WarehouseProductAssignmentRequest();
        request.warehouse = new DbWarehouse();
        request.product = new Product();
        request.store = new Store();

        Response response = resource.assignWarehouseToProduct(request);

        verify(useCase, times(1)).assignWarehouseToProductInStore(request.warehouse, request.product, request.store);
        assertEquals(201, response.getStatus());
    }

    @Test
    void assignWarehouseProductRequest_defaultFields_areNull() {
        WarehouseProductAssignmentRequest request = new WarehouseProductAssignmentRequest();
        assertEquals(null, request.warehouse);
        assertEquals(null, request.product);
        assertEquals(null, request.store);
    }
}

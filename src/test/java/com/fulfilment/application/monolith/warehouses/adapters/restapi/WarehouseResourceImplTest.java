package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ArchiveWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.domain.usecases.CreateWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ReplaceWarehouseUseCase;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@QuarkusTest
class WarehouseResourceImplTest {

    @InjectMock
    WarehouseRepository warehouseRepository;

    @InjectMock
    CreateWarehouseUseCase createWarehouseUseCase;

    @InjectMock
    ReplaceWarehouseUseCase replaceWarehouseUseCase;

    @InjectMock
    ArchiveWarehouseUseCase archiveWarehouseUseCase;

    @Inject
    WarehouseResourceImpl resource;

    @Test
    void listAll_returnsWarehouses() {
        when(warehouseRepository.getAll()).thenReturn(List.of(new Warehouse()));
        List<Warehouse> warehouses = resource.listAll();
        assertEquals(1, warehouses.size());
    }

    @Test
    void create_callsUseCase() {
        Warehouse warehouse = new Warehouse();
        Response response = resource.create(warehouse);
        verify(createWarehouseUseCase, times(1)).create(warehouse);
        assertEquals(201, response.getStatus());
    }

    @Test
    void replace_callsUseCase() {
        Warehouse warehouse = new Warehouse();
        Response response = resource.replace("BU001", warehouse);
        verify(replaceWarehouseUseCase, times(1)).replace("BU001", warehouse);
        assertEquals(200, response.getStatus());
    }

    @Test
    void archive_callsUseCase() {
        Warehouse warehouse = new Warehouse();
        when(warehouseRepository.findWarehouseById(1L)).thenReturn(warehouse);
        Response response = resource.archive(1L);
        verify(archiveWarehouseUseCase, times(1)).archive(warehouse);
        assertEquals(204, response.getStatus());
    }

    @Test
    void archive_returnsNotFoundWhenMissing() {
        when(warehouseRepository.findWarehouseById(99L)).thenReturn(null);
        Response response = resource.archive(99L);
        assertEquals(404, response.getStatus());
    }

    @Test
    void getById_returnsWarehouse() {
        Warehouse warehouse = new Warehouse();
        when(warehouseRepository.findWarehouseById(1L)).thenReturn(warehouse);
        Response response = resource.getById(1L);
        assertEquals(200, response.getStatus());
    }

    @Test
    void getById_returnsNotFoundWhenMissing() {
        when(warehouseRepository.findWarehouseById(99L)).thenReturn(null);
        Response response = resource.getById(99L);
        assertEquals(404, response.getStatus());
    }

    @Test
    void exceptionMapper_warehouseException_returns400() {
        WarehouseResourceImpl.WarehouseExceptionMapper mapper = new WarehouseResourceImpl.WarehouseExceptionMapper();
        mapper.objectMapper = new ObjectMapper();

        Response response = mapper.toResponse(new WarehouseException("Business unit code already exists"));
        assertEquals(400, response.getStatus());
    }

    @Test
    void exceptionMapper_runtimeException_returns500() {
        WarehouseResourceImpl.WarehouseExceptionMapper mapper = new WarehouseResourceImpl.WarehouseExceptionMapper();
        mapper.objectMapper = new ObjectMapper();

        Response response = mapper.toResponse(new RuntimeException("Unexpected error"));
        assertEquals(500, response.getStatus());
    }
}

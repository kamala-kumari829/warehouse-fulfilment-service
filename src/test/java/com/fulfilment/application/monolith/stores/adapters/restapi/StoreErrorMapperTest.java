package com.fulfilment.application.monolith.stores.adapters.restapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StoreErrorMapperTest {

    private StoreResource.ErrorMapper newMapper() {
        StoreResource.ErrorMapper mapper = new StoreResource.ErrorMapper();
        mapper.objectMapper = new ObjectMapper();
        return mapper;
    }

    @Test
    void toResponse_webApplicationException_returnsCorrectStatus() {
        Response response = newMapper().toResponse(new WebApplicationException("Not found", 404));
        assertEquals(404, response.getStatus());
    }

    @Test
    void toResponse_webApplicationException422_returnsCorrectStatus() {
        Response response = newMapper().toResponse(new WebApplicationException("Id was invalidly set on request.", 422));
        assertEquals(422, response.getStatus());
    }

    @Test
    void toResponse_runtimeException_returns500() {
        Response response = newMapper().toResponse(new RuntimeException("Unexpected error"));
        assertEquals(500, response.getStatus());
    }

    @Test
    void toResponse_exceptionWithNullMessage_returns500() {
        Response response = newMapper().toResponse(new RuntimeException());
        assertEquals(500, response.getStatus());
    }
}

package com.fulfilment.application.monolith.stores.adapters.restapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fulfilment.application.monolith.stores.domain.models.Store;
import com.fulfilment.application.monolith.stores.domain.ports.StoreRepository;
import com.fulfilment.application.monolith.stores.LegacyStoreManagerGateway;
import com.fulfilment.application.monolith.stores.StoreEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.util.List;

@Path("store")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class StoreResource {

  @Inject
  StoreRepository storeRepository;

  @Inject
  LegacyStoreManagerGateway legacyStoreManagerGateway;

  @Inject
  jakarta.enterprise.event.Event<StoreEvent> storeEvents;


  private static final Logger LOGGER = Logger.getLogger(StoreResource.class.getName());

  @GET
  public List<Store> get() {
    return storeRepository.getAllStores();
  }

  @GET
  @Path("{id}")
  public Store getSingle(Long id) {
    Store entity = storeRepository.getById(id);
    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }
    return entity;
  }

  @POST
  @Transactional
  public Response create(Store store) {
    if (store.id != null) {
      throw new WebApplicationException("Id was invalidly set on request.", 422);
    }
    if (store.quantityProductsInStock != null && store.quantityProductsInStock < 0) {
      throw new WebApplicationException("Quantity of products in stock cannot be negative.", 422);
    }

    storeRepository.persist(store);

    // Run AFTER transaction commits
    storeEvents.fire(new StoreEvent(store, StoreEvent.Type.CREATED));
    return Response.ok(store).status(201).build();
  }

  @PUT
  @Path("{id}")
  @Transactional
  public Store update(Long id, Store updatedStore) {
    if (updatedStore.name == null) {
      throw new WebApplicationException("Store Name was not set on request.", 422);
    }
    if (updatedStore.quantityProductsInStock != null && updatedStore.quantityProductsInStock < 0) {
      throw new WebApplicationException("Quantity of products in stock cannot be negative.", 422);
    }

    Store entity = storeRepository.getById(id);
    if (entity == null) {
      throw new WebApplicationException("Store with id " + id + " does not exist.", 404);
    }

    entity.name = updatedStore.name;
    entity.quantityProductsInStock = updatedStore.quantityProductsInStock;
    storeRepository.update(entity);
    storeEvents.fire(new StoreEvent(entity, StoreEvent.Type.UPDATED));

    return entity;
  }

  @PATCH
  @Path("{id}")
  @Transactional
  public Store patch(Long id, Store updatedStore) {
    Store entity = storeRepository.getById(id);
    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }

    if (updatedStore.name != null) {
      entity.name = updatedStore.name;
    }

    if (updatedStore.quantityProductsInStock != null) {
      if (updatedStore.quantityProductsInStock < 0) {
        throw new WebApplicationException("Quantity of products in stock cannot be negative.", 422);
      }
      entity.quantityProductsInStock = updatedStore.quantityProductsInStock;
    }

    storeRepository.update(entity);
    storeEvents.fire(new StoreEvent(entity, StoreEvent.Type.UPDATED));

    return entity;
  }


  @DELETE
  @Path("{id}")
  @Transactional
  public Response delete(Long id) {
    Store entity = storeRepository.getById(id);
    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }
    storeRepository.delete(entity);
    return Response.status(204).build();
  }

  @Provider
  public static class ErrorMapper implements ExceptionMapper<Exception> {

    @Inject ObjectMapper objectMapper;

    @Override
    public Response toResponse(Exception exception) {
      LOGGER.error("Failed to handle request", exception);

      int code = exception instanceof WebApplicationException
              ? ((WebApplicationException) exception).getResponse().getStatus()
              : 500;

      ObjectNode json = objectMapper.createObjectNode();
      json.put("exceptionType", exception.getClass().getName());
      json.put("code", code);

      if (exception.getMessage() != null) {
        json.put("error", exception.getMessage());
      }

      return Response.status(code).entity(json).build();
    }
  }
}

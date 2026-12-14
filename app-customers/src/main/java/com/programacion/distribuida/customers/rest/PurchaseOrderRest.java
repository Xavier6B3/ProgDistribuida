package com.programacion.distribuida.customers.rest;

import com.programacion.distribuida.customers.db.PurchaseOrder;
import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;
import com.programacion.distribuida.customers.repo.PurchaseOrderRepository;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import io.smallrye.stork.Stork;
import io.smallrye.stork.api.Service;
import io.smallrye.stork.api.ServiceInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PurchaseOrderRest {

  final PurchaseOrderService purchaseOrderService;
  final PurchaseOrderRepository purchaseOrderRepository;

  @Inject
  public PurchaseOrderRest(PurchaseOrderService purchaseOrderService, PurchaseOrderRepository purchaseOrderRepository) {
    this.purchaseOrderService = purchaseOrderService;
    this.purchaseOrderRepository = purchaseOrderRepository;
  }

  @GET
  public List<PurchaseOrderDto> getAll() {
    return purchaseOrderService.findAll();
  }

  @GET
  @Path("/{id}")
  public Response getById(@PathParam("id") Integer id) {
    return purchaseOrderService.findByIdOptional(id)
        .map(Response::ok)
        .orElse(Response.status(Response.Status.NOT_FOUND))
        .build();
  }

  @GET
  @Path("/test")
  public String test() {

    Stork stork = Stork.getInstance();
    Map<String, Service> services = stork.getServices();
    services.forEach((name, service) -> {
      System.out.println(name + " ----------------");
      System.out.println("Service name: " + name);

      service.getInstances()
          .subscribe()
          .with(list -> {
            for (var it : list) {
              System.out.println("Instance: " + it.getHost() + ":" + it.getPort());
            }
          });
    });

    Service service = stork.getService("books-api");
    List<ServiceInstance> instancias = service.getInstances().await().indefinitely();

    ServiceInstance serviceInstance = service.getLoadBalancer().selectServiceInstance(instancias);

    var ser = "Selected instance : %s:%d"
        .formatted(serviceInstance.getHost(), serviceInstance.getPort());
    System.out.println(ser);
    return ser;
  }

  @GET
  @Path("/find/{customerId}")
  public List<PurchaseOrder> findByCustomer(@PathParam("customerId") Integer customerId) {
    return purchaseOrderRepository.findByCustomer(customerId);
  }

}

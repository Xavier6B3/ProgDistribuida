package com.programacion.distribuida.customers.rest;

import com.programacion.distribuida.customers.db.Customer;
import com.programacion.distribuida.customers.repo.CustomerRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerRest {

  final CustomerRepository customerRepository;

  @Inject
  public CustomerRest(CustomerRepository customerRepository) {
    this.customerRepository = customerRepository;
  }

  @GET
  public List<Customer> getAll() {
    return customerRepository.listAll();
  }

  @GET
  @Path("/{id}")
  public Response getById(@PathParam("id") Integer id) {
    return customerRepository.findByIdOptional(id)
        .map(Response::ok)
        .orElse(Response.status(Response.Status.NOT_FOUND))
        .build();
  }

}

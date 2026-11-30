package com.programacion.distribuida.books.rest;

import com.programacion.distribuida.books.db.Book;
import com.programacion.distribuida.books.dtos.BookDto;
import com.programacion.distribuida.books.repo.BookRepository;
import com.programacion.distribuida.books.services.interfaces.BookService;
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

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookRest {

  final BookService bookService;
  final BookRepository bookRepository;

  @Inject
  public BookRest(BookService bookService, BookRepository bookRepository) {
    this.bookService = bookService;
    this.bookRepository = bookRepository;
  }

  @GET
  public List<BookDto> getAll() {
    return bookService.findAll();
  }

  @GET
  @Path("/{isbn}")
  public Response getById(@PathParam("isbn") String isbn) {
    return bookService.findByIdOptional(isbn)
            .map(Response::ok)
            .orElse(Response.status(Response.Status.NOT_FOUND))
            .build();
  }

  @GET
  @Path("/test")
  public String test() {

    Stork stork = Stork.getInstance();
    //imprimir el contenido del registro de servicios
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

    //buscar un solo servicio: authors-api
    Service service = stork.getService("authors-api");
    List<ServiceInstance> instancias = service.getInstances().await().indefinitely();

    ServiceInstance serviceInstance = service.getLoadBalancer().selectServiceInstance(instancias);

    var ser = "Selected instance : %s:%d"
        .formatted(serviceInstance.getHost(), serviceInstance.getPort());
    System.out.println(ser);
    return ser;
  }

  

  @GET
  @Path("/find/{authorId}")
  public List<Book> findByAuthor(@PathParam("authorId") Integer authorId) {
    return bookRepository.findByAuthor(authorId);
  }

}

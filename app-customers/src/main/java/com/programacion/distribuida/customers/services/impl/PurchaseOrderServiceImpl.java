package com.programacion.distribuida.customers.services.impl;

import com.programacion.distribuida.customers.clients.BookRestClient;
import com.programacion.distribuida.customers.db.PurchaseOrder;
import com.programacion.distribuida.customers.dtos.BookDto;
import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;
import com.programacion.distribuida.customers.repo.PurchaseOrderRepository;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

  final PurchaseOrderRepository purchaseOrderRepository;
  final BookRestClient bookRestClient;

  @Inject
  public PurchaseOrderServiceImpl(PurchaseOrderRepository purchaseOrderRepository, @RestClient BookRestClient bookRestClient) {
    this.purchaseOrderRepository = purchaseOrderRepository;
    this.bookRestClient = bookRestClient;
  }

  private PurchaseOrderDto toDto(PurchaseOrder order) {
    var customer = order.getCustomer();
    return PurchaseOrderDto.builder()
        .id(order.getId())
        .placedOn(order.getPlacedOn())
        .deliveredOn(order.getDeliveredOn())
        .status(order.getStatus())
        .total(order.getTotal())
        .customerName(customer != null ? customer.getName() : null)
        .customerEmail(customer != null ? customer.getEmail() : null)
        .build();
  }

  @Override
  public List<PurchaseOrderDto> findAll() {
    return purchaseOrderRepository.streamAll()
        .map(this::toDto)
        .peek(it -> {
          var books = purchaseOrderRepository.findBookIsbnsByOrder(it.getId())
              .stream()
              .map(bookRestClient::findByIsbn)
              .toList();
          it.setBooks(books);
        })
        .toList();
  }

  @Override
  public Optional<PurchaseOrderDto> findByIdOptional(Integer id) {
    return purchaseOrderRepository.findByIdOptional(id)
        .map(this::toDto)
        .map(it -> {
          List<BookDto> books = purchaseOrderRepository.findBookIsbnsByOrder(id)
              .stream()
              .map(bookRestClient::findByIsbn)
              .toList();
          it.setBooks(books);
          return it;
        });
  }
}

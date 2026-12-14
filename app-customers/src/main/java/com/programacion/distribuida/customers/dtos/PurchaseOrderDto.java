package com.programacion.distribuida.customers.dtos;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
@Builder
public class PurchaseOrderDto implements Serializable {

  private Integer id;
  private LocalDateTime placedOn;
  private LocalDateTime deliveredOn;
  private Integer status;
  private Integer total;

  private String customerName;
  private String customerEmail;

  private List<BookDto> books;
}

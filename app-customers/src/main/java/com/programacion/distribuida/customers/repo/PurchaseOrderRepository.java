package com.programacion.distribuida.customers.repo;

import com.programacion.distribuida.customers.db.PurchaseOrder;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
@Transactional
public class PurchaseOrderRepository implements PanacheRepositoryBase<PurchaseOrder, Integer> {

  public List<PurchaseOrder> findByCustomer(Integer customerId) {
    var sql = "select o from PurchaseOrder o where o.customer.id = ?1";
    return this.find(sql, customerId).list();
  }

  public List<String> findBookIsbnsByOrder(Integer orderId) {
    var sql = "select o.bookIsbn from LineItem o where o.id.orderId = ?1";
    return this.getEntityManager().createQuery(sql, String.class)
        .setParameter(1, orderId)
        .getResultList();
  }

}

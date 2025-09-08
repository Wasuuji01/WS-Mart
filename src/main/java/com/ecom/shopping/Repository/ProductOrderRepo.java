package com.ecom.shopping.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.shopping.Models.ProductOrder;

public interface ProductOrderRepo extends JpaRepository<ProductOrder, Integer> {

    List<ProductOrder> findByUserId(int userId);
    
}

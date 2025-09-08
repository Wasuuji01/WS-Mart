package com.ecom.shopping.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.shopping.Models.Cart;

public interface CartRepo extends JpaRepository<Cart, Integer> {
    
    public Cart findByProductIdAndUserId(int productId, int userId);

    public int countByUserId(int userId);

    public List<Cart> findByUserId(int userId);

}

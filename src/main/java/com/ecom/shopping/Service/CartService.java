package com.ecom.shopping.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecom.shopping.Models.Cart;

@Service
public interface CartService {
    
    public Cart saveCart(int productId, int userId);

    public List<Cart> getCartsByUser(int userId);
    
    public int getCountCart(int userId);

    public void updateQuantity(String sy, int cid);
 
}

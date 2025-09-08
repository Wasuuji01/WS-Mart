package com.ecom.shopping.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecom.shopping.Models.OrderRequest;
import com.ecom.shopping.Models.ProductOrder;

@Service
public interface OrderService {
    
    public void saveOrder(int userId, OrderRequest orderRequest);

    public List<ProductOrder> getOrdersByUser(int userId);

    public Boolean updateOrderStatus(int id, String status);

    public List<ProductOrder> getAllOrders();

}

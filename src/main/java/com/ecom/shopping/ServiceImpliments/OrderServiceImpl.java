package com.ecom.shopping.ServiceImpliments;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecom.shopping.Models.Cart;
import com.ecom.shopping.Models.OrderAddress;
import com.ecom.shopping.Models.OrderRequest;
import com.ecom.shopping.Models.ProductOrder;
import com.ecom.shopping.Repository.CartRepo;
import com.ecom.shopping.Repository.ProductOrderRepo;
import com.ecom.shopping.Service.OrderService;
import com.ecom.shopping.util.OrderStatus;


@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private ProductOrderRepo orderRepo;

    @Autowired
    private CartRepo cartRepo;

    @Override
    public void saveOrder(int userId, OrderRequest orderRequest) {
        List<Cart> carts = cartRepo.findByUserId(userId);
        
        for (Cart cart : carts) {
            ProductOrder order = new ProductOrder();

            order.setOrderId(UUID.randomUUID().toString());
            order.setOrderDate(LocalDate.now());

            order.setProduct(cart.getProduct());
            order.setPrice(cart.getProduct().getDiscountPrice());

            order.setQuantity(cart.getQuantity());
            order.setUser(cart.getUser());

            order.setStatus(OrderStatus.IN_PROGRESS.getName());
            order.setPaymentType(orderRequest.getPaymentType());

    // personal details....        
            OrderAddress address = new OrderAddress();

            address.setFirstName(orderRequest.getFirstName());
            address.setLastName(orderRequest.getLastName());
            address.setEmail(orderRequest.getEmail());
            address.setMobileNo(orderRequest.getMobileNo());
            address.setAddress(orderRequest.getAddress());
            address.setCity(orderRequest.getCity());
            address.setState(orderRequest.getState());
            address.setPincode(orderRequest.getPincode());

            order.setOrderAddress(address);

            orderRepo.save(order);
        }
    }

    @Override
    public List<ProductOrder> getOrdersByUser(int userId) {
    List<ProductOrder> orders = orderRepo.findByUserId(userId);
        return orders;
    }

    @Override
    public Boolean updateOrderStatus(int id, String status) {
        Optional<ProductOrder> findById = orderRepo.findById(id);
        if (findById.isPresent()) {
            ProductOrder order = findById.get();
            order.setStatus(status);
            orderRepo.save(order);
            return true;
        }
        
        return false; 
    }

    @Override
    public List<ProductOrder> getAllOrders() {
        return orderRepo.findAll();
        
    }
    
}

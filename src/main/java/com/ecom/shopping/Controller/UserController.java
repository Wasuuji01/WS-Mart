package com.ecom.shopping.Controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecom.shopping.Models.Cart;
import com.ecom.shopping.Models.Category;
import com.ecom.shopping.Models.OrderRequest;
import com.ecom.shopping.Models.ProductOrder;
import com.ecom.shopping.Models.UserDtls;
import com.ecom.shopping.Service.CartService;
import com.ecom.shopping.Service.CategoryService;
import com.ecom.shopping.Service.OrderService;
import com.ecom.shopping.Service.UserService;
import com.ecom.shopping.util.OrderStatus;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CartService cartService;
    
    @GetMapping("/")
    public String home() {
        return "user/home";
    }

      @ModelAttribute
    public void getUserDetails(Principal p, Model m) {
        if (p != null) {
            String email = p.getName();
            UserDtls user = userService.getUserByEmail(email);
            m.addAttribute("user", user);
            int countCart = cartService.getCountCart(user.getId());
            m.addAttribute("countCart", countCart);
        }
        List<Category> categories = categoryService.getAllActiveCategory();
        m.addAttribute("categories", categories);
    }

    @GetMapping("/addCart")
    public String addToCart(@RequestParam int pid, @RequestParam int uid, HttpSession session) {
        Cart saveCart = cartService.saveCart(pid, uid);
        if (ObjectUtils.isEmpty(saveCart)) {
            session.setAttribute("errorMsg", "Product add to cart failed !");
        } else {
            session.setAttribute("successMsg", "Product added to your cart successfully !");
            
        }
        return "redirect:/product/" + pid;
    }

    @GetMapping("/cart")
    public String loadCartPage(Principal p, Model m, HttpSession session) {
            
        UserDtls user = getLoggedInUserDetails(p);
        List<Cart> carts = cartService.getCartsByUser(user.getId());
        m.addAttribute("carts", carts);
        if (carts.size() > 0) {
            Double totalOrderPrice = carts.get(carts.size()-1).getTotalOrderPrice();
            m.addAttribute("totalOrderPrice", totalOrderPrice); 
        }else{
            session.setAttribute("errorMsg", "Your cart is empty !");
        }
        return "/user/cart";
    }

    @GetMapping("/cartQuantityUpdate")
    public String updateCartQuantity(@RequestParam String sy, @RequestParam int cid) {
         cartService.updateQuantity(sy, cid);
        return "redirect:/user/cart";
    }
     
    
    private UserDtls getLoggedInUserDetails(Principal p) {
        String email = p.getName();
            UserDtls userDtls = userService.getUserByEmail(email);
            return userDtls;
    }

    @GetMapping("/orders")
    public String orderPage(Principal p, Model m) {
        UserDtls user = getLoggedInUserDetails(p);
        List<Cart> carts = cartService.getCartsByUser(user.getId());
        m.addAttribute("carts", carts);
        if (carts.size() > 0) {
            Double orderPrice = carts.get(carts.size()-1).getTotalOrderPrice();
            Double totalOrderPrice = carts.get(carts.size()-1).getTotalOrderPrice() + 249.99 + 49.99;
            m.addAttribute("orderPrice", orderPrice);
            m.addAttribute("totalOrderPrice", totalOrderPrice);
            
        }
        return "user/order";
    }

    @PostMapping("/save-order")
    public String saveOrder(@ModelAttribute OrderRequest request, Principal p) {
        // System.out.println(request);
        UserDtls user = getLoggedInUserDetails(p);
        orderService.saveOrder(user.getId(), request);
        return "redirect:/user/success";
    }


    @GetMapping("/success")
    public String loadSuccess() {
        return "/user/success";
    }

    @GetMapping("/user-orders")
    public String myOrder(Model m, Principal p) {
        UserDtls loginUser = getLoggedInUserDetails(p);
        List<ProductOrder> orders = orderService.getOrdersByUser(loginUser.getId());
        m.addAttribute("orders", orders);
        return "/user/my_orders";
    }

    @GetMapping("/update-status")
    public String updateOrderStatus(@RequestParam int id, @RequestParam int st, HttpSession session) {
        OrderStatus[] values = OrderStatus.values();
        String status = null;

        for (OrderStatus orderSt: values) {
            if (orderSt.getId() == st) {
                status = orderSt.getName();
            }
        }

        Boolean updateOrderStatus = orderService.updateOrderStatus(id, status);
        if (updateOrderStatus) {
            session.setAttribute("successMsg", "Order status updated successfully !");
        }else{
            session.setAttribute("errorMsg", "Order status update failed !");
        }
        return "redirect:/user/user-orders";
    } 

}

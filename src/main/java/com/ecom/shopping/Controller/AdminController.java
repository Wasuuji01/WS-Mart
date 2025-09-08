package com.ecom.shopping.Controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.shopping.Models.Category;
import com.ecom.shopping.Models.Product;
import com.ecom.shopping.Models.ProductOrder;
import com.ecom.shopping.Models.UserDtls;
import com.ecom.shopping.Service.CategoryService;
import com.ecom.shopping.Service.OrderService;
import com.ecom.shopping.Service.ProductService;
import com.ecom.shopping.Service.UserService;
import com.ecom.shopping.util.OrderStatus;

import jakarta.servlet.http.HttpSession;


@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService; 

    @ModelAttribute
    public void getUserDetails(Principal p, Model m) {
        if (p != null) {
            String email = p.getName();
            UserDtls user = userService.getUserByEmail(email);
            m.addAttribute("user", user);
        }
        List<Category> categories = categoryService.getAllActiveCategory();
        m.addAttribute("categories", categories);
    }
    
    @GetMapping("/")
    public String index() {
        return "admin/index";
    }

    @GetMapping("/loadAddProduct")
    public String loadAddProduct(Model model) {
        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);
        return "admin/add_product";
    }

    @GetMapping("/category")
    public String category(Model model) {
        model.addAttribute("categorys", categoryService.getAllCategories());
        return "admin/category";
    }

    @SuppressWarnings("null")
    @PostMapping("/saveCategory")
    public String saveCategory(@ModelAttribute Category category, @RequestParam MultipartFile file, HttpSession session) throws IOException {

        String imageName = file != null ? file.getOriginalFilename() : "default.jpg";
        category.setImageName(imageName);

        boolean existCategory = categoryService.existCategory(category.getName());

        if (existCategory) {
            session.setAttribute("errorMsg", "Category already exist");
        }else {
            Category saveCategory = categoryService.saveCategory(category);

            if (ObjectUtils.isEmpty(saveCategory)) {
                session.setAttribute("errorMsg", "Something went wrong");
            }else {

                File saveLocation = new ClassPathResource("static/images/Category_img").getFile();
                File saveFile = new File(saveLocation, imageName);
                Files.copy(file.getInputStream(), saveFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                

                session.setAttribute("successMsg", "Category saved successfully");
            }
        }
        return "redirect:/admin/category";
    }

    @GetMapping("/deleteCategory/{id}")
    public String deleteCategory(@PathVariable int id , HttpSession session) {
        Boolean deleteCategory = categoryService.deleteCategory(id);
        if (deleteCategory) {
            session.setAttribute("successMsg", "Category deleted successfully");
        }else {
            session.setAttribute("errorMsg", "Something went wrong");
        }
        return "redirect:/admin/category";
    }    

    @GetMapping("/editCategory/{id}")
    public String editCategory(@PathVariable int id , Model model) {
        Category category = categoryService.getCategoryById(id);
        model.addAttribute("category", category);
        return "admin/edit_category";
    }

    @PostMapping("/updateCategory")
    public String updateCategory(@ModelAttribute Category category, @RequestParam MultipartFile file, HttpSession session) throws IOException {
        Category updateCategory = categoryService.getCategoryById(category.getId());
        if (!ObjectUtils.isEmpty(category)) {
            updateCategory.setName(category.getName());
            updateCategory.setIsActive(category.getIsActive());
            updateCategory.setImageName(file.isEmpty() ? updateCategory.getImageName() :file.getOriginalFilename());
        }
        Category saveCategory = categoryService.saveCategory(updateCategory);
        if (!ObjectUtils.isEmpty(saveCategory)) {

            if (!file.isEmpty()) {
                File saveLocation = new ClassPathResource("static/images/Category_img").getFile();
                File saveFile = new File(saveLocation, file.getOriginalFilename());
                Files.copy(file.getInputStream(), saveFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            session.setAttribute("successMsg", "Category updated successfully");
        }else {
            session.setAttribute("errorMsg", "Something went wrong");
        }

        return "redirect:/admin/editCategory/" + category.getId();
    }

    @PostMapping("/saveProduct")
    public String saveProduct(@ModelAttribute Product product,@RequestParam("file") MultipartFile image, 
        HttpSession session) throws IOException {

        String imageName = image.isEmpty() ? "default.jpg" : image.getOriginalFilename();
        product.setImage(imageName);

        product.setDiscount(0);
        product.setDiscountPrice(product.getPrice());

        Product saveProduct = productService.saveProduct(product);
        if (!ObjectUtils.isEmpty(saveProduct)) {

            File saveLocation = new ClassPathResource("static/images/Product_img").getFile();
                File saveFile = new File(saveLocation, image.getOriginalFilename());
                Files.copy(image.getInputStream(), saveFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            session.setAttribute("successMsg", "Product saved successfully");
        }else {
            session.setAttribute("errorMsg", "Something wrong on server");
        }
        return "redirect:/admin/loadAddProduct";
    }  
    
    @GetMapping("/products")
    public String loadViewProduct(Model m) {
        m.addAttribute("products", productService.getAllProducts());
        return "admin/products";
    }

    @GetMapping("/deleteProduct/{id}")
    public String deleteProduct(@PathVariable int id, HttpSession session) {
    Boolean deleteProduct = productService.deleteProduct(id);
        if (deleteProduct) {
            session.setAttribute("successMsg", "Product deleted successfully");
        }else {
            session.setAttribute("errorMsg", "Something went wrong");
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/editProduct/{id}")
    public String editProduct(@PathVariable int id, Model m) {
        m.addAttribute("product", productService.getProductById(id));
        m.addAttribute("categories", categoryService.getAllCategories());
        return "admin/edit_product";
    }

    @PostMapping("/updateProduct")
    public String updateProduct(@ModelAttribute Product product, HttpSession session,@RequestParam("file") MultipartFile image, Model m) {

        if (product.getDiscount() < 0 || product.getDiscount() > 100) {
            session.setAttribute("errorMsg", "Discount must be between 0 to 100");
            
        }else {

       Product updateProduct = productService.updateProduct(product, image);

        if (!ObjectUtils.isEmpty(updateProduct)) {
            session.setAttribute("successMsg", "Product updated successfully");
        }else {
            session.setAttribute("errorMsg", "Something went wrong");
        }
    }
        return "redirect:/admin/editProduct/" + product.getId();
    }

    @GetMapping("/users")
    public String getAllUsers(Model m) {
        List<UserDtls> users = userService.getAllUsers("ROLE_USER");
        m.addAttribute("users", users);
        return "/admin/users";
    }

    @RequestMapping("/updateSts")
    public String updateUserAccountStatus(@RequestParam Boolean status, @RequestParam int id,
            HttpSession session) {
        Boolean update = userService.updateAccountStatus(id, status);
        if (update) {
            session.setAttribute("successMsg", "User status updated successfully");
        } else {
            session.setAttribute("errorMsg", "Something went wrong");
        }    
        return "redirect:/admin/users";
    }    

    @GetMapping("/orders")
    public String getAllOrders(Model m) {
        List<ProductOrder> allOrders = orderService.getAllOrders();
        m.addAttribute("orders", allOrders);
        return "/admin/orders";
    }

    @PostMapping("/update-order-status")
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
        return "redirect:/admin/orders";
    } 

}
 
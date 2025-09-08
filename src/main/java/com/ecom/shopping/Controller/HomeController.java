package com.ecom.shopping.Controller;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.shopping.Models.Category;
import com.ecom.shopping.Models.Product;
import com.ecom.shopping.Models.UserDtls;
import com.ecom.shopping.Service.CartService;
import com.ecom.shopping.Service.CategoryService;
import com.ecom.shopping.Service.ProductService;
import com.ecom.shopping.Service.UserService;
import com.ecom.shopping.util.CommonUtil;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;



@Controller
public class HomeController {

    @Autowired
    private CommonUtil commonUtil;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private CartService cartService;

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

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/signin")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }


    @GetMapping("/products")
    public String products(Model m, @RequestParam(defaultValue = "") String category) {
        // System.out.println("category = " + category);  
        List<Category> categories = categoryService.getAllActiveCategory();
        List<Product> products = productService.getAllActiveProducts(category);
        m.addAttribute("categories", categories);
        m.addAttribute("products", products);
        m.addAttribute("paramValue", category);
        return "products";
    }

    @GetMapping("/product/{id}")
    public String product(@PathVariable int id, Model m) {
        Product product = productService.getProductById(id);
        m.addAttribute("product", product);
        return "view_product";
    }

    @PostMapping("/saveUser")
    public String saveUser(@ModelAttribute UserDtls user, @RequestParam("img") MultipartFile file,
        HttpSession session) throws IOException {
        String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
        user.setProfileImage(imageName);
        UserDtls saveUser = userService.saveUser(user);
        if (!ObjectUtils.isEmpty(saveUser)) {
            if (!file.isEmpty()) {
                
                    File saveLocation = new ClassPathResource("static/images/Profile_img").getFile();
                File saveFile = new File(saveLocation, file.getOriginalFilename());
                Files.copy(file.getInputStream(), saveFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
               
            }
            session.setAttribute("successMsg", "Registered successfully");
        }else {
            session.setAttribute("errorMsg", "Something went wrong");
        }
        return "redirect:/register";
    }

    // forgot password code here.......

    @GetMapping("/forgot-password")
    public String showForgotPassword() {
    return "/forgot_password.html";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, HttpSession session,
        HttpServletRequest request) throws UnsupportedEncodingException, MessagingException {
        UserDtls userByEmail = userService.getUserByEmail(email);
        if (ObjectUtils.isEmpty(userByEmail)) {
        session.setAttribute("errorMsg", "Invalid email");
        }else {

            String resetToken = UUID.randomUUID().toString();
            userService.updateResetToken(email, resetToken);

            // generate url for sent mail...
            //String link = "http://localhost:8080/reset-password?token=" + resetToken;

            String url = CommonUtil.generateUrl(request) + "/reset-password?token=" + resetToken;

            Boolean sendMail = commonUtil.sendMail(url, email);

            if (sendMail) {
                session.setAttribute("successMsg", "Mail sent successfully to your email");
            }else {
                session.setAttribute("errorMsg", "Something wrong on server!! Mail not sent");
            }
        }  
    return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPassword(@RequestParam String token, Model m) {
        UserDtls userByToken =  userService.getUserByToken(token);
        if (ObjectUtils.isEmpty(userByToken)) {
            m.addAttribute("msg", "Your link is invalid or expired !!");
            return "message";
        }
        m.addAttribute("token", token);
        return "/reset_password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token, @RequestParam String password,HttpSession session, Model m) {
        UserDtls userByToken =  userService.getUserByToken(token);
        if (ObjectUtils.isEmpty(userByToken)) {
            session.setAttribute("errorMsg", "Your link is invalid or expired !!");
            return "message";
        }else {
            userByToken.setPassword(passwordEncoder.encode(password));
            userByToken.setResetToken(null);
            userService.updateUser(userByToken);
            //session.setAttribute("successMsg", "Password reset successfully");
            m.addAttribute("msg", "Password reset successfully !!");
            return "message";
        }
    }

}

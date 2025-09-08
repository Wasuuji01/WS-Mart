package com.ecom.shopping.ServiceImpliments;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.shopping.Models.Product;
import com.ecom.shopping.Repository.ProductRepo;
import com.ecom.shopping.Service.ProductService;

@Service
public class ProductServiceImp implements ProductService {

    @Autowired
    private ProductRepo productRepo;

    @Override
    public Product saveProduct(Product product) {
      return productRepo.save(product);
    }

    @Override
    public List<Product> getAllProducts() {
      return productRepo.findAll();
    }

    @Override
    public Boolean deleteProduct(int id) {
      Product product = productRepo.findById(id).orElse(null);
      if (!ObjectUtils.isEmpty(product)) {
        productRepo.delete(product);
        return true;
      }
      return false;
    }

    @Override
    public Product getProductById(int id) {
        Product product = productRepo.findById(id).orElse(null);
        return product;
    }

    @Override
    public Product updateProduct(Product product, MultipartFile image) {
      Product updateProduct = getProductById(product.getId());
      String imageName = image.isEmpty() ? updateProduct.getImage() : image.getOriginalFilename();
      updateProduct.setImage(imageName);
      updateProduct.setTitle(product.getTitle());
      updateProduct.setDescription(product.getDescription());
      updateProduct.setCategory(product.getCategory());
      updateProduct.setPrice(product.getPrice());
      updateProduct.setStock(product.getStock());
      updateProduct.setIsActive(product.getIsActive());

      updateProduct.setDiscount(product.getDiscount());
      Double discount = product.getPrice() *(product.getDiscount() / 100.0);
      Double discountPrice = product.getPrice() - discount;
      updateProduct.setDiscountPrice(discountPrice);

      Product saveProduct = productRepo.save(updateProduct);
      if (!ObjectUtils.isEmpty(saveProduct)) {
        if (!image.isEmpty()) {
          try {
            File saveLocation = new ClassPathResource("static/images/Product_img").getFile();
            File saveFile = new File(saveLocation, image.getOriginalFilename());
            Files.copy(image.getInputStream(), saveFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
          } catch (Exception e) {
            e.printStackTrace();
          }
         
        }

        return product;
      }
      return null;
    }

    @Override
    public List<Product> getAllActiveProducts(String category) {
      List<Product> products = null;
      if(ObjectUtils.isEmpty(category)) {
        products = productRepo.findByIsActiveTrue();
      }else {
          products = productRepo.findByCategory(category);
      }
        return products; 
    }
    
}
 
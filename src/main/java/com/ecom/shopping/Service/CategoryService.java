package com.ecom.shopping.Service;

import java.util.List;

import org.springframework.stereotype.Service;
import com.ecom.shopping.Models.Category;

@Service
public interface CategoryService {
    
    Category saveCategory(Category category);

    Boolean existCategory(String name);

    public List<Category> getAllCategories();

    public Boolean deleteCategory(int id);

    public Category getCategoryById(int id);

    public List<Category> getAllActiveCategory();

}

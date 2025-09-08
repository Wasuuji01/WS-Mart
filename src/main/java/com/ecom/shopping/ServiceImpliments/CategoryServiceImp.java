package com.ecom.shopping.ServiceImpliments;



import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import com.ecom.shopping.Models.Category;
import com.ecom.shopping.Repository.CategoryRepo;
import com.ecom.shopping.Service.CategoryService;

@Service
public class CategoryServiceImp implements CategoryService {

    @Autowired
    private CategoryRepo categoryRepo;

    @Override
    public Category saveCategory(Category category) {
    //     CategoryEntity categoryEntity = new CategoryEntity();
    //     BeanUtils.copyProperties(category, categoryEntity);
    //     categoryRepo.save(categoryEntity);
    //    return "Save Successfully";
         return categoryRepo.save(category);
       
    }

    @Override
    public List<Category> getAllCategories() {
        // List<CategoryEntity> categoryEntities = categoryRepo.findAll();
        // List<Category> categories = new ArrayList<>();
        // BeanUtils.copyProperties(categoryEntities, categories);
        // return categories;
        return categoryRepo.findAll();
        
    } 

    @Override
    public Boolean existCategory(String name) {
       return categoryRepo.existsByName(name);
    }

    @Override
    public Boolean deleteCategory(int id) {
        Category category = categoryRepo.findById(id).orElse(null);
        if (!ObjectUtils.isEmpty(category)) {
            categoryRepo.delete(category);
            return true;
        }
        return false;
        }

    @Override
    public Category getCategoryById(int id) {
        Category category = categoryRepo.findById(id).orElse(null);
        return category;
         }

    @Override
    public List<Category> getAllActiveCategory() {
        List<Category> categories = categoryRepo.findByIsActiveTrue();
        return categories;
    }
    
    
}

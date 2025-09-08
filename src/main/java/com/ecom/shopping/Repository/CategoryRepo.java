package com.ecom.shopping.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecom.shopping.Models.Category;


@Repository
public interface CategoryRepo extends JpaRepository<Category, Integer> {
    
    public boolean existsByName(String name);

    public List<Category> findByIsActiveTrue();

}

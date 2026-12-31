
package com.repairflow.repairflow.service;

import com.repairflow.repairflow.entity.ServiceCategory;
import com.repairflow.repairflow.repository.ServiceCategoryRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceCategoryService {

    private final ServiceCategoryRepository categoryRepository;

    public ServiceCategory addCategory(ServiceCategory category) {

        category.setCategoryCode(
                "CAT" + System.currentTimeMillis()
        );

        return categoryRepository.save(category);
    }


    public List<ServiceCategory> getAllCategories() {
        return categoryRepository.findAll();
    }


    public ServiceCategory getCategoryById(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found with ID: " + id)
                );
    }


    public ServiceCategory updateCategory(Long id, ServiceCategory updatedCategory) {

        ServiceCategory existingCategory = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found with ID: " + id)
                );

        existingCategory.setName(updatedCategory.getName());
        existingCategory.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(existingCategory);
    }


    public void deleteCategory(Long id) {

        ServiceCategory category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found with ID: " + id)
                );

        categoryRepository.delete(category);
    }
}

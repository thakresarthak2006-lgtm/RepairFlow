
package com.repairflow.repairflow.controller;

import com.repairflow.repairflow.entity.ServiceCategory;
import com.repairflow.repairflow.service.ServiceCategoryService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class ServiceCategoryController {

    private final ServiceCategoryService categoryService;

    // Only ADMIN can create categories
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ServiceCategory> addCategory(
            @RequestBody ServiceCategory category) {

        ServiceCategory savedCategory =
                categoryService.addCategory(category);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedCategory);
    }

    // Authenticated users can view categories
    @GetMapping
    public ResponseEntity<List<ServiceCategory>> getAllCategories() {

        List<ServiceCategory> categories =
                categoryService.getAllCategories();

        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceCategory> getCategoryById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                categoryService.getCategoryById(id)
        );
    }

    // Only ADMIN can update categories
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ServiceCategory> updateCategory(
            @PathVariable Long id,
            @RequestBody ServiceCategory category) {

        return ResponseEntity.ok(
                categoryService.updateCategory(id, category)
        );
    }

    // Only ADMIN can delete categories
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCategory(
            @PathVariable Long id) {

        categoryService.deleteCategory(id);

        return ResponseEntity.ok("Category deleted successfully!");
    }
}

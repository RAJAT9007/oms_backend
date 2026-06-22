package com.example.OMS_1.Controller;

import com.example.OMS_1.DTO.CategoryRequestDTO;
import com.example.OMS_1.DTO.CategoryResponseDTO;
import com.example.OMS_1.Service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CategoryResponseDTO> createCategory(@Valid @RequestBody CategoryRequestDTO request) {
       CategoryResponseDTO response = categoryService.crateCategory(request);
       return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/all")
    public List<CategoryResponseDTO> getAllCategory(){
        return categoryService.getAllCategory();
    }

    @PatchMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CategoryResponseDTO> updateCategory(@PathVariable UUID id,@RequestBody CategoryRequestDTO request) {
        CategoryResponseDTO responseDTO = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDTO> getCategoryByID(@PathVariable UUID id){
        CategoryResponseDTO responseDTO = categoryService.getCategoryById(id);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryResponseDTO> deleteCategory(@PathVariable UUID id){
        CategoryResponseDTO responseDTO = categoryService.deleteCategory(id);
        return ResponseEntity.ok(responseDTO);
    }
}
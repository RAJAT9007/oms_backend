package com.example.OMS_1.Service;


import com.example.OMS_1.DTO.CategoryRequestDTO;
import com.example.OMS_1.DTO.CategoryResponseDTO;
import com.example.OMS_1.Entity.CategoryEntity;
import com.example.OMS_1.Repository.CategoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryService {

    private CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryResponseDTO crateCategory(CategoryRequestDTO request){

        //exisitByNameignoreCase(name) -> true/false
        if(categoryRepository.findByName(request.getName()).isPresent()){
            throw new RuntimeException("Category with name " + request.getName() + " already exists");
        }

        CategoryEntity category = CategoryEntity.builder()
                .name(request.getName())
                .description((request.getDescription()))
                .build();

        CategoryEntity savedCategory= categoryRepository.save(category);

        CategoryResponseDTO response = CategoryResponseDTO.builder()
                .id(savedCategory.getId())
                .name(savedCategory.getName())
                .description(savedCategory.getDescription())
                .createdAt(savedCategory.getCreatedAt())
                .build();

        return response;
    }

    public CategoryResponseDTO getCategoryById(UUID id) {
        CategoryEntity category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        CategoryResponseDTO response = CategoryResponseDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .createdAt(category.getCreatedAt())
                .build();

        return response;
    }

    public List<CategoryResponseDTO> getAllCategory(){
        List<CategoryEntity> categories = categoryRepository.findAll();

        List<CategoryResponseDTO> response = categories.stream().map(category -> CategoryResponseDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .createdAt(category.getCreatedAt())
                .build()).toList();

        return response;
    }

    @Transactional
    public CategoryResponseDTO updateCategory(UUID id, CategoryRequestDTO requestDTO){
        CategoryEntity category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        if(requestDTO.getName() != null){
            category.setName(requestDTO.getName());
        }

        if(requestDTO.getDescription() != null){
            category.setDescription(requestDTO.getDescription());
        }

        CategoryEntity updatedCategory = categoryRepository.save(category);

        CategoryResponseDTO response = CategoryResponseDTO.builder()
                .id(updatedCategory.getId())
                .name(updatedCategory.getName())
                .description(updatedCategory.getDescription())
                .createdAt(updatedCategory.getCreatedAt())
                .build();

        return response;
    }

    public CategoryResponseDTO deleteCategory(UUID id){
        CategoryEntity category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        categoryRepository.delete(category);

        CategoryResponseDTO response = CategoryResponseDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .createdAt(category.getCreatedAt())
                .build();

        return response;
    }
}
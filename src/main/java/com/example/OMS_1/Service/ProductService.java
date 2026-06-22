package com.example.OMS_1.Service;

import com.example.OMS_1.DTO.CategoryResponseDTO;
import com.example.OMS_1.DTO.InventoryResponseDTO;
import com.example.OMS_1.DTO.ProductRequestDTO;
import com.example.OMS_1.DTO.ProductResponseDTO;
import com.example.OMS_1.Entity.CategoryEntity;
import com.example.OMS_1.Entity.InventoryEntity;
import com.example.OMS_1.Entity.ProductEntity;
import com.example.OMS_1.Repository.UserRepository;
import com.example.OMS_1.Entity.UserEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import com.example.OMS_1.Repository.CategoryRepository;
import com.example.OMS_1.Repository.InventoryRepository;
import com.example.OMS_1.Repository.ProductRepository;
import com.example.OMS_1.enums.ProductStatus;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;
    private final com.example.OMS_1.Repository.InventoryLogRepository inventoryLogRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          InventoryRepository inventoryRepository,
                          com.example.OMS_1.Repository.InventoryLogRepository inventoryLogRepository,
                          UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.inventoryLogRepository = inventoryLogRepository;
        this.userRepository = userRepository;
    }

    private UserEntity getLoggedInUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof com.example.OMS_1.Security.CustomUserDetails) {
            return ((com.example.OMS_1.Security.CustomUserDetails) principal).getUserEntity();
        }
        return null;
    }

    private ProductResponseDTO mapToProductResponseDTO(ProductEntity product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .categoryName(product.getCategory().getName())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .sku(product.getSku())
                .createdAt(product.getCreatedAt())
                .status(product.getStatus())
                .managerId(product.getManager() != null ? product.getManager().getId() : null)
                .managerName(product.getManager() != null ? product.getManager().getFullName() : null)
                .build();
    }

    public List<ProductResponseDTO> getAllProducts() {
        List<ProductEntity> products = productRepository.findAllWithCategory();

        UserEntity loggedInUser = getLoggedInUser();
        if (loggedInUser != null && loggedInUser.getRole() == com.example.OMS_1.enums.Role.MANAGER) {
            final UUID managerId = loggedInUser.getId();
            products = products.stream()
                    .filter(p -> p.getManager() != null && p.getManager().getId().equals(managerId))
                    .toList();
        }

        return products.stream().map(this::mapToProductResponseDTO).toList();
    }

    public org.springframework.data.domain.Page<ProductResponseDTO> getProductsPaginated(
            int page, int size, String search, String categoryName, ProductStatus status) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);

        UUID managerId = null;
        UserEntity loggedInUser = getLoggedInUser();
        if (loggedInUser != null && loggedInUser.getRole() == com.example.OMS_1.enums.Role.MANAGER) {
            managerId = loggedInUser.getId();
        }

        // Clean up parameters (empty strings to null)
        String searchParam = (search == null || search.trim().isEmpty()) ? null : search.trim();
        String categoryParam = (categoryName == null || categoryName.trim().isEmpty()) ? null : categoryName.trim();

        org.springframework.data.domain.Page<ProductEntity> productPage = productRepository.findProductsFiltered(
                managerId, searchParam, categoryParam, status, pageable);

        return productPage.map(this::mapToProductResponseDTO);
    }

    public ProductResponseDTO createProduct(ProductRequestDTO request) {

        if(request.getCategoryId() == null) {
            throw new RuntimeException("Category id is required");
        }

        CategoryEntity category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId()));

        UserEntity loggedInUser = getLoggedInUser();
        UserEntity targetManager = null;

        if (loggedInUser != null) {
            if (loggedInUser.getRole() == com.example.OMS_1.enums.Role.MANAGER) {
                targetManager = loggedInUser;
            } else if (loggedInUser.getRole() == com.example.OMS_1.enums.Role.ADMIN) {
                if (request.getManagerId() != null) {
                    targetManager = userRepository.findById(request.getManagerId())
                            .orElseThrow(() -> new RuntimeException("Manager not found with id: " + request.getManagerId()));
                }
            }
        }

        String sku = "PROD-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();

        ProductEntity product = ProductEntity.builder()
                .category(category)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .sku(sku)
                .manager(targetManager)
                .status(ProductStatus.ACTIVE)
                .build();

        ProductEntity savedProduct  = productRepository.save(product);

        InventoryEntity inventory = InventoryEntity.builder()
                .product(savedProduct)
                .availableQuantity(0)
                .reservedQuantity(0)
                .reorderLevel(5)
                .build();

        inventoryRepository.save(inventory);

        com.example.OMS_1.Entity.InventoryLogEntity log = com.example.OMS_1.Entity.InventoryLogEntity.builder()
                .productId(savedProduct.getId())
                .productName(savedProduct.getName())
                .type("INITIAL")
                .quantity(0)
                .resultingQuantity(0)
                .reference("Initial stock allocation")
                .build();
        inventoryLogRepository.save(log);

        return mapToProductResponseDTO(savedProduct);
    }

    public List<ProductResponseDTO> showAllProducts() {
        List<ProductEntity> products = productRepository.findAllWithCategory();

        UserEntity loggedInUser = getLoggedInUser();
        if (loggedInUser != null && loggedInUser.getRole() == com.example.OMS_1.enums.Role.MANAGER) {
            final UUID managerId = loggedInUser.getId();
            products = products.stream()
                    .filter(p -> p.getManager() != null && p.getManager().getId().equals(managerId))
                    .toList();
        }

        return products.stream().map(this::mapToProductResponseDTO).toList();
    }

    public ProductResponseDTO getProductById(UUID id){
        ProductEntity product  = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        return mapToProductResponseDTO(product);
    }

    @Transactional
    public ProductResponseDTO updateProduct(UUID id, ProductRequestDTO request) {
        ProductEntity product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        if(request.getCategoryId() != null) {
            CategoryEntity category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId()));
            product.setCategory(category);
        }

        if(request.getName() != null) {
            product.setName(request.getName());
        }

        if(request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }

        if(request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }

        UserEntity loggedInUser = getLoggedInUser();
        if (loggedInUser != null && loggedInUser.getRole() == com.example.OMS_1.enums.Role.ADMIN) {
            if (request.getManagerId() != null) {
                UserEntity manager = userRepository.findById(request.getManagerId())
                        .orElseThrow(() -> new RuntimeException("Manager not found with id: " + request.getManagerId()));
                product.setManager(manager);
            }
        }

        ProductEntity updatedProduct = productRepository.save(product);

        return mapToProductResponseDTO(updatedProduct);
    }

    public ProductResponseDTO deleteProduct(UUID id){
        ProductEntity product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        product.setStatus(ProductStatus.INACTIVE);
        ProductEntity deletedProduct = productRepository.save(product);

        return mapToProductResponseDTO(deletedProduct);
    }
}
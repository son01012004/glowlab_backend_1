package com.glowlab.backend.service;

import com.glowlab.backend.dto.response.ProductResponse;
import com.glowlab.backend.entity.Product;
import com.glowlab.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<ProductResponse> searchProducts(String keyword, String brand, String skinType, String category, Pageable pageable) {
        if (keyword != null && !keyword.isBlank()) {
            keyword = keyword.toLowerCase();
        } else {
            keyword = null;
        }

        Page<Product> productPage = productRepository.searchProducts(keyword, brand, skinType, category, pageable);
        
        // SỬA Ở ĐÂY: Dùng mapToListDTO để bỏ qua việc lấy danh sách thành phần
        return productPage.map(this::mapToListDTO);
    }

    public ProductResponse getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
                
        // SỬA Ở ĐÂY: Dùng mapToDetailDTO để lấy full thành phần
        return mapToDetailDTO(product);
    }

    // --- HÀM 1: Map cho Danh sách (Tránh lỗi Lazy) ---
    private ProductResponse mapToListDTO(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .brand(product.getBrand())
                .price(product.getPrice())
                .description(product.getDescription())
                .imageUrl(product.getImageUrl())
                .ratingAvg(product.getRatingAvg())
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : "Uncategorized")
                .ingredients(new ArrayList<>()) // Bỏ qua ingredients, trả về mảng rỗng
                .build();
    }

    // --- HÀM 2: Map cho Chi tiết 1 sản phẩm ---
    private ProductResponse mapToDetailDTO(Product product) {
        ProductResponse response = mapToListDTO(product);
        
        // Chỉ khi xem chi tiết mới móc vào getIngredients()
        if (product.getIngredients() != null) {
            response.setIngredients(product.getIngredients().stream().map(ing ->
                    ProductResponse.IngredientDTO.builder()
                            .name(ing.getName())
                            .functionTag(ing.getFunctionTag())
                            .riskLevel(ing.getRiskLevel())
                            .build()
            ).collect(Collectors.toList()));
        }
        return response;
    }
}
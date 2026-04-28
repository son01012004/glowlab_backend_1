package com.glowlab.backend.repository;

import com.glowlab.backend.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    // Xem chi tiết: Giữ nguyên việc kéo ingredients vì chỉ xem 1 sản phẩm
    @EntityGraph(attributePaths = {"category", "ingredients"})
    Optional<Product> findById(UUID id);

    // XEM DANH SÁCH: Đã bỏ 'ingredients' ra khỏi EntityGraph để chống tràn RAM
    @EntityGraph(attributePaths = {"category"})
    @Query("""
        SELECT p 
        FROM Product p 
        LEFT JOIN p.category c
        WHERE (CAST(:keyword AS String) IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS String), '%')))
        AND (CAST(:brand AS String) IS NULL OR LOWER(p.brand) = LOWER(CAST(:brand AS String)))
        AND (CAST(:skinType AS String) IS NULL OR LOWER(p.skinType) = LOWER(CAST(:skinType AS String)))
        AND (CAST(:category AS String) IS NULL OR LOWER(c.name) = LOWER(CAST(:category AS String)))
    """)
    Page<Product> searchProducts(
            @Param("keyword") String keyword,
            @Param("brand") String brand,
            @Param("skinType") String skinType,
            @Param("category") String category,
            Pageable pageable
    );
}
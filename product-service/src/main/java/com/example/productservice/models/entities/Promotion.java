package com.example.productservice.models.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

// Bảng do promotion-service ghi, product-service chỉ đọc
@Entity
@Immutable
@Table(name = "promotions")
@NoArgsConstructor
@Getter
public class Promotion {
    @Id
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "sale_price")
    private Double salePrice;
}

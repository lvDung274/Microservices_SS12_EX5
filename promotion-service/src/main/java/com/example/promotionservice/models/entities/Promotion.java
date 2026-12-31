package com.example.promotionservice.models.entities;

import jakarta.persistence.*;
import lombok.*;

// Mỗi sản phẩm có tối đa 1 khuyến mãi đang áp dụng
@Entity
@Table(name = "promotions")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class Promotion {
    @Id
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "sale_price")
    private Double salePrice;
}

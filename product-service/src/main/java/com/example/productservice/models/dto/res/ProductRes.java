package com.example.productservice.models.dto.res;

import com.example.productservice.models.entities.Product;

public record ProductRes(
        Long id,
        String name,
        String description,
        String imageUrl,
        Double price,
        Double salePrice,
        Integer stock
) {
    public static ProductRes from(Product product, Double salePrice) {
        return new ProductRes(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice(),
                salePrice,
                product.getStock()
        );
    }
}

package com.example.productservice.models.dto.req;

public record ProductReq(
        String name,
        String description,
        String imageUrl,
        Double price,
        Integer stock
) {
}

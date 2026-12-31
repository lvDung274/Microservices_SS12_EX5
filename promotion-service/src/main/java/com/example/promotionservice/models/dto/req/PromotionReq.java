package com.example.promotionservice.models.dto.req;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PromotionReq(
        @NotNull(message = "Sale Price must be not empty")
        @Positive(message = "Sale Price must be greater than 0")
        Double salePrice
) {
}

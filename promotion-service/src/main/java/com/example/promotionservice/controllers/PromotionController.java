package com.example.promotionservice.controllers;

import com.example.promotionservice.models.dto.req.PromotionReq;
import com.example.promotionservice.models.entities.Promotion;
import com.example.promotionservice.models.services.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/promotions")
@RequiredArgsConstructor
public class PromotionController {
    private final PromotionService promotionService;

    @PutMapping("/{productId}")
    public ResponseEntity<Promotion> apply(@PathVariable Long productId, @Valid @RequestBody PromotionReq req) {
        return ResponseEntity.ok(promotionService.apply(productId, req.salePrice()));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> remove(@PathVariable Long productId) {
        promotionService.remove(productId);
        return ResponseEntity.noContent().build();
    }
}

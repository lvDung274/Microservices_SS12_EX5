package com.example.productservice.controllers;

import com.example.productservice.models.dto.req.ProductReq;
import com.example.productservice.models.dto.res.ProductRes;
import com.example.productservice.models.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductRes> createProduct(@RequestBody ProductReq req) {
        return ResponseEntity.status(201).body(productService.createProduct(req));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductRes> findById(@PathVariable Long productId) {
        return ResponseEntity.ok(productService.findById(productId));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ProductRes> updateProduct(@PathVariable Long productId, @RequestBody ProductReq req) {
        return ResponseEntity.ok(productService.updateProduct(productId, req));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
        return ResponseEntity.ok("Delete Product Successfully");
    }
}

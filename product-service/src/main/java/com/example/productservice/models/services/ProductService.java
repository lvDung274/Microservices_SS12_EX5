package com.example.productservice.models.services;

import com.example.productservice.models.dto.req.ProductReq;
import com.example.productservice.models.dto.res.ProductRes;

public interface ProductService {
    // thêm mới
    ProductRes createProduct(ProductReq req);

    // lấy và lưu vào cache
    ProductRes findById(Long id);

    // cập nhật và xóa cache
    ProductRes updateProduct(Long id, ProductReq req);

    // xóa sản phẩm và cache
    void deleteProduct(Long id);
}

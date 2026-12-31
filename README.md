# Session12 EX4 - Đồng bộ khuyến mãi với Redis Pub/Sub

```
Admin -> promotion-service --lưu DB--> publish productId --> channel promotion-updates
                                                               -> product-service xóa cache products::{id}
```

| Service | Port |
|---|---|
| eureka-service | 8761 |
| product-service | 8081 |
| promotion-service | 8082 |

## Chạy
Cần PostgreSQL (database `demo_ss12_promotion`) và Redis (6379, password `rikkeiacademy`).
Chạy `./gradlew bootRun` trong từng thư mục, `eureka-service` trước.

## Kiểm tra
```
POST http://localhost:8081/api/v1/products     { "name": "iPhone", "price": 1000, "stock": 10 }
GET  http://localhost:8081/api/v1/products/1   -> salePrice: null (lần sau đọc từ cache)
PUT  http://localhost:8082/api/v1/promotions/1 { "salePrice": 800 }
GET  http://localhost:8081/api/v1/products/1   -> salePrice: 800
DELETE http://localhost:8082/api/v1/promotions/1
```

## Giới hạn
- Hai service dùng chung database: bảng `promotions` chỉ promotion-service ghi, product-service chỉ đọc.
- Pub/Sub không lưu tin nhắn: nếu product-service đang tắt, cache cũ còn đến khi hết TTL 30 phút.

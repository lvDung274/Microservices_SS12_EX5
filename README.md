# Session12 EX5 - Giao tiếp Shipping / Order / Notification qua Kafka

```
Shipper bấm "Đã giao hàng"
  -> shipping-service --ShippingStatusEvent--> topic shipping-status
                                                  |-> order-service         (DELIVERED -> đơn hàng COMPLETED)
                                                  |-> notification-service  (DELIVERED -> SMS chúc mừng, giả lập bằng log)
```

Các service không gọi API của nhau.

| Service | Port |
|---|---|
| shipping-service | 8083 |
| order-service | 8084 |
| notification-service | không mở port |

## Chạy
1. Kafka tại `localhost:9092`: `docker compose up -d` (bỏ qua nếu đã có Kafka chạy ở port này).
2. PostgreSQL: `create database demo_ss12_shipping;`
3. Chạy `./gradlew bootRun` trong từng thư mục service.

## Kiểm tra
```
POST http://localhost:8084/api/v1/orders              { "customerName": "An" }     -> id, status CREATED
POST http://localhost:8083/api/v1/shipments/1/status  { "status": "IN_TRANSIT" }   -> đơn vẫn CREATED
POST http://localhost:8083/api/v1/shipments/1/status  { "status": "DELIVERED" }
GET  http://localhost:8084/api/v1/orders/1            -> status COMPLETED
```
Log của notification-service có dòng `[SMS] Chúc mừng! ...`.

Test tự động (dùng Kafka nhúng, không cần Docker/PostgreSQL): `./gradlew test`.

## Thiết kế
- Mỗi service một consumer group nên đều nhận đủ sự kiện.
- Key = `orderId`: sự kiện của cùng một đơn giữ đúng thứ tự.
- Service nhận đang tắt thì khi bật lại vẫn đọc tiếp các sự kiện còn lại (trong thời hạn lưu của Kafka).

## Giới hạn
- Kafka có thể giao trùng: order-service không bị ảnh hưởng, nhưng notification-service có thể gửi SMS hai lần.
- shipping-service không lưu DB và không kiểm tra `orderId` có tồn tại hay không.

Thư mục `eureka-service`, `product-service`, `promotion-service` thuộc phần Redis Pub/Sub trước đó, luồng này không dùng tới.

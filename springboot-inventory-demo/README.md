# Spring Boot Inventory Demo

这是进销存后端的普通 Spring Boot 对照组，使用常见的 Controller、Service、Repository 分层。

## Architecture

```text
HTTP Request
  -> ProductController / StockController
  -> InventoryService
  -> ProductRepository / StockRecordRepository
  -> JdbcTemplate + HikariCP + H2
```

## Modules

```text
src/main/java/com/example/springinventory
├── SpringBootInventoryApplication.java
├── model       # record 请求/响应模型
├── repository  # JdbcTemplate 数据访问
├── service     # 业务规则与事务
└── web         # Controller、统一响应、异常处理
```

## Run

```bash
mvn spring-boot:run
```

服务默认监听 `http://localhost:8081`，数据库文件位于 `data/inventory.mv.db`。

测试页面：

```text
http://localhost:8081/index.html
```

H2 Console：

```text
http://localhost:8081/h2-console
```

## APIs

```bash
curl 'http://localhost:8081/api/products'

curl -X POST 'http://localhost:8081/api/products' \
  -H 'Content-Type: application/json' \
  -d '{"sku":"SKU-MOUSE-001","name":"Wireless Mouse","unit":"piece","costPrice":45.5,"salePrice":89}'

curl -X POST 'http://localhost:8081/api/purchases' \
  -H 'Content-Type: application/json' \
  -d '{"productId":2,"quantity":30,"remark":"first purchase"}'

curl -X POST 'http://localhost:8081/api/sales' \
  -H 'Content-Type: application/json' \
  -d '{"productId":2,"quantity":5,"remark":"retail order"}'

curl 'http://localhost:8081/api/stock-records?productId=2'
```

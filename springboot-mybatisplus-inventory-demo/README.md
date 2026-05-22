# MyBatis-Plus Inventory Demo

这是进销存后端的 Spring Boot + MyBatis-Plus 对照组。它保留 Spring Boot 的 Controller / Service 分层，但把数据库访问从手写 JdbcTemplate 升级为 MyBatis-Plus 的 `BaseMapper`。

## Architecture

```text
HTTP Request
  -> ProductController / StockController
  -> InventoryService
  -> ProductMapper / StockRecordMapper
  -> MyBatis-Plus + HikariCP + H2
```

## Modules

```text
src/main/java/com/example/mybatisplusinventory
├── MyBatisPlusInventoryApplication.java
├── mapper      # MyBatis-Plus BaseMapper
├── model       # 请求模型与 MyBatis-Plus 实体
├── service     # 业务规则与事务
└── web         # Controller、统一响应、异常处理
```

## Run

```bash
mvn spring-boot:run
```

服务默认监听 `http://localhost:8082`，数据库文件位于 `data/inventory.mv.db`。

测试页面：

```text
http://localhost:8082/index.html
```

H2 Console：

```text
http://localhost:8082/h2-console
```

## APIs

```bash
curl 'http://localhost:8082/api/products'

curl -X POST 'http://localhost:8082/api/products' \
  -H 'Content-Type: application/json' \
  -d '{"sku":"SKU-MOUSE-001","name":"Wireless Mouse","unit":"piece","costPrice":45.5,"salePrice":89}'

curl -X POST 'http://localhost:8082/api/purchases' \
  -H 'Content-Type: application/json' \
  -d '{"productId":2,"quantity":30,"remark":"first purchase"}'

curl -X POST 'http://localhost:8082/api/sales' \
  -H 'Content-Type: application/json' \
  -d '{"productId":2,"quantity":5,"remark":"retail order"}'

curl 'http://localhost:8082/api/stock-records?productId=2'
```

## Difference From JdbcTemplate Version

普通 Spring Boot 版需要自己写 SQL、RowMapper 和主键回填逻辑。MyBatis-Plus 版把这些交给 `BaseMapper`：

```java
productMapper.selectById(id);
productMapper.selectList(query);
productMapper.insert(product);
productMapper.updateById(product);
```

因此它比纯 JdbcTemplate 少一些数据访问样板代码，但仍然保留 Spring Boot 的标准 Web 分层。

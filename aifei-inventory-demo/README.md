# Aifei Inventory Demo

一个使用 Aifei 写的极简进销存后端示例。当前版本使用 H2 文件数据库，重点展示 Aifei 的 Just Service 写法。

## Architecture

项目按 Aifei 的核心思想组织：业务入口集中在 Service，HTTP、路由、参数转换和数据库访问保持在外层基础设施里。

```text
HTTP Request
  -> UndertowServer
  -> HttpDispatcher
  -> HttpInput / HttpOutput
  -> HttpHandler
  -> Aifei Router
  -> ProductService / PurchaseService / SaleService / StockService
  -> InventoryStore
  -> Aifei Db + HikariCP + H2
```

### Modules

```text
src/main/java/com/example/inventory
├── InventoryApp.java          # main 入口，调用 Aifei.start(...)
├── InventoryConfig.java       # Aifei 配置中心：Server、Routes、Plugins、H2 数据源
├── model                      # 请求表单与响应模型
├── service                    # 业务入口，@Path 类会被 Aifei 扫描成 action
├── store                      # 持久化访问，使用 Aifei Db 操作 H2
└── web                        # Undertow 到 Aifei HIO 的适配层
```

### Request Flow

`InventoryConfig` 配置 Undertow 作为底层 HTTP Server，并注册 `HttpDispatcher` 和 `HttpHandler`。请求进入后，`HttpInput` 负责读取 query/body/path 参数，Aifei Router 根据 URL 找到对应 Service 方法，执行结果再由 `HttpDispatcher` 包装成统一 JSON 响应。

Service 层只表达业务动作，例如：

```java
@Path("/sales")
public class SaleService {
    public StockRecord create(StockChangeForm form) {
        return InventoryStore.sale(form.getProductId(), form.getQuantity(), form.getRemark());
    }
}
```

### Persistence

数据库使用 H2 文件模式，连接池使用 HikariCP，由 Aifei 的 `AifeiDbPlugin` 管理生命周期。

```text
JDBC URL: jdbc:h2:file:./data/inventory;MODE=MySQL;DATABASE_TO_UPPER=false;AUTO_SERVER=TRUE
DB file:  data/inventory.mv.db
```

启动时会自动创建两张表：

```text
products       # 商品资料与当前库存
stock_records  # 入库、出库流水
```

`InventoryStore` 是当前项目唯一的数据访问入口，里面使用 Aifei DB API：

```java
Db.sql("select * from products order by id").find();

Row.of("stock_records")
    .set("product_id", productId)
    .set("type", "IN")
    .set("quantity", quantity)
    .insert();
```

### Route Convention

Aifei 会扫描 `com.example.inventory.service` 下带 `@Path` 的类，并把 public 方法映射成接口：

```text
@Path("/products") + index(...)  -> /products
@Path("/products") + create(...) -> /products/create
@Path("/products") + get(@Para(path = true) int id) -> /products/get/{id}
```

## Run

先把本地 Aifei 框架安装到 Maven 本地仓库：

```bash
mvn -f ../../aifei/pom.xml clean install -DskipTests
```

启动示例项目：

```bash
mvn exec:java
```

服务默认监听 `http://localhost:8080`，数据库文件位于 `data/inventory.mv.db`。

测试页面：

```text
http://localhost:8080/index.html
```

## APIs

```bash
curl 'http://localhost:8080/products'

curl -X POST 'http://localhost:8080/products/create' \
  -H 'Content-Type: application/json' \
  -d '{"sku":"SKU-MOUSE-001","name":"Wireless Mouse","unit":"piece","costPrice":45.5,"salePrice":89}'

# 假设上一步返回的商品 id 是 2
curl -X POST 'http://localhost:8080/purchases/create' \
  -H 'Content-Type: application/json' \
  -d '{"productId":2,"quantity":30,"remark":"first purchase"}'

curl -X POST 'http://localhost:8080/sales/create' \
  -H 'Content-Type: application/json' \
  -d '{"productId":2,"quantity":5,"remark":"retail order"}'

curl 'http://localhost:8080/stock/movements?productId=2'
```

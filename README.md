# Inventory Backend Comparison

这个仓库放了两个功能相近的进销存后端，用来对照 Aifei 和普通 Spring Boot 的组织方式。

## Projects

```text
aifei-inventory-demo       # Aifei 实现：Just Service + HIO 适配层 + Aifei Db
springboot-inventory-demo  # Spring Boot 实现：Controller + Service + Repository
```

两个项目都使用 H2 文件数据库，都包含商品、入库、出库、库存流水和一个简单测试页面。

## Quick Start

Aifei 版本：

```bash
cd aifei-inventory-demo
mvn -f ../../aifei/pom.xml clean install -DskipTests
mvn exec:java
```

访问：

```text
http://localhost:8080/index.html
```

Spring Boot 版本：

```bash
cd springboot-inventory-demo
mvn spring-boot:run
```

访问：

```text
http://localhost:8081/index.html
```

## Main Difference

Aifei 版本把业务入口集中在 `service`，由 `web` 适配层把 Undertow 请求翻译成 Aifei 的 HIO 抽象。

Spring Boot 版本采用常见分层：

```text
Controller -> Service -> Repository -> H2
```

因此 Spring Boot 版本更接近传统 Java Web 项目；Aifei 版本更适合观察“少控制器、少分层、Service 直接成为 action”的写法。

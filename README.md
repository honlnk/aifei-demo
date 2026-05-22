# Inventory Backend Comparison

这个仓库放了四个功能相近的进销存后端，用来对照 Aifei、普通 Spring Boot、Spring Boot + MyBatis-Plus 和 Flask 的组织方式。

## Projects

```text
aifei-inventory-demo       # Aifei 实现：Just Service + HIO 适配层 + Aifei Db
springboot-inventory-demo  # Spring Boot 实现：Controller + Service + Repository
springboot-mybatisplus-inventory-demo
                           # Spring Boot + MyBatis-Plus 实现：Controller + Service + Mapper
flask-inventory-demo       # Flask 实现：route function + sqlite3
```

四个项目都包含商品、入库、出库、库存流水和一个简单测试页面。三个 Java 版本使用 H2 文件数据库，Flask 版本使用 Python 生态中更常见的 SQLite 文件数据库。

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

Spring Boot + MyBatis-Plus 版本：

```bash
cd springboot-mybatisplus-inventory-demo
mvn spring-boot:run
```

访问：

```text
http://localhost:8082/index.html
```

Flask 版本：

```bash
cd flask-inventory-demo
python3 -m venv .venv
. .venv/bin/activate
pip install -r requirements.txt
python app.py
```

访问：

```text
http://localhost:5000/index.html
```

## Main Difference

Aifei 版本把业务入口集中在 `service`，由 `web` 适配层把 Undertow 请求翻译成 Aifei 的 HIO 抽象。

Spring Boot 版本采用常见分层：

```text
Controller -> Service -> Repository -> H2
```

Spring Boot + MyBatis-Plus 版本保留 Spring Boot Web 分层，但把数据访问换成 MyBatis-Plus：

```text
Controller -> Service -> Mapper -> H2
```

Flask 版本采用更轻的 Python Web 写法：

```text
Route Function -> Business Function -> sqlite3
```

因此 Spring Boot 版本更接近传统 Java Web 项目；Spring Boot + MyBatis-Plus 版本更接近国内常见 Java CRUD 项目；Aifei 版本更适合观察“少控制器、少分层、Service 直接成为 action”的写法；Flask 版本则展示轻量 route-first 框架在小后端里的直观形态。

## Notes

框架评价和对比结论见：

```text
AIFEI_EVALUATION.md
```

# Aifei Framework Evaluation

这份评价基于本仓库里的四个进销存对照实现：

```text
aifei-inventory-demo       # Aifei / Just Service
springboot-inventory-demo  # Spring Boot / Controller-Service-Repository
springboot-mybatisplus-inventory-demo
                           # Spring Boot / Controller-Service-Mapper
flask-inventory-demo       # Flask / route function
```

## Overall Impression

Aifei 是一个很有意思的 Java 轻量框架。它没有沿着“小号 Spring Boot”的方向设计，而是把重点放在 **Just Service**：让业务 Service 方法直接成为可调用 action。

这个方向对 AI Coding 确实有价值。因为 AI 修改代码时，最怕业务入口分散、跨层跳转太多、样板代码过重。Aifei 把项目形状压得更短：

```text
Service action -> Store / Db
```

而不是传统 Spring Boot 的：

```text
Controller -> Service -> Repository -> Mapper / Entity / DTO
```

所以在小型后端、内部工具、原型系统、AI 快速生成 CRUD 业务时，Aifei 的代码形状更容易被 AI 理解和修改。

## What Feels Advanced

### Service First Instead Of Route First

Flask、Javalin、Spark Java 这类轻量框架通常是 route first：

```text
先声明 HTTP 路由，再调用业务函数
```

Aifei 更像 service first：

```text
先声明业务动作，框架再把它暴露成 action
```

示例：

```java
@Path("/products")
public class ProductService {
    public List<Product> index(String keyword) { ... }
    public Product create(ProductForm form) { ... }
}
```

这种代码对 AI 很友好。AI 一看到 `ProductService`、`index`、`create`、`update`、`delete`，就能快速理解业务语义，而不需要先解析一堆 HTTP 路由细节。

### Less Cross-file Coordination

Spring Boot 的分层很成熟，但对 AI 来说，经常意味着一次功能变更要同时改很多文件：

```text
Controller
Service
Repository
DTO
Entity
Mapper
Exception
Test
```

Aifei 的核心理念是减少这种跳转，让业务动作集中在 service 中。对于 AI Coding，这会降低漏改、命名不一致、层间契约不一致的概率。

### Business Action As The Center

Aifei 当前更关注 action：

```text
products.index
products.create
purchases.create
sales.create
stock.movements
```

而不是一开始就围绕 HTTP method 设计：

```text
GET /api/products
POST /api/products
PUT /api/products/{id}
DELETE /api/products/{id}
```

这让它更像“业务动作调用框架”，而不只是传统 Web MVC 框架。

## Difference From Spring Boot

Spring Boot 的优势是完整生态，而不是少写几个接口。

它已经有成熟答案：

```text
依赖注入
事务管理
Spring Security
配置体系
测试体系
监控观测
缓存
消息队列
数据库迁移
云原生部署
团队协作规范
```

所以 Aifei 很难替代 Spring Boot 的企业级生态位。更合理的定位是：

```text
Spring Boot：企业工程默认底座
Aifei：AI 时代的 Java 小后端快速底座
```

也就是说，Aifei 的机会不在于“打掉 Spring”，而在于让 Java 写小服务、内部系统和原型时，获得更接近 Flask 的轻量直觉，同时保持 Java 类型系统和 JVM 生态。

## Difference From MyBatis-Plus

MyBatis-Plus 解决的是数据访问层的样板代码问题。它让 Spring Boot 项目里常见的 CRUD 访问更轻：

```java
productMapper.selectById(id);
productMapper.selectList(query);
productMapper.insert(product);
productMapper.updateById(product);
```

所以 MyBatis-Plus 更像是 Spring 生态里的“数据库效率插件”，而不是一个完整 Web 开发范式。

Aifei 的 Just Service 关注点更靠上：

```text
业务入口怎么组织
action 怎么暴露
AI 怎么定位和修改业务方法
```

因此两者并不是完全同类竞争。MyBatis-Plus 让 Repository / Mapper 层更省代码；Aifei 则试图减少 Controller / Service / Repository 之间的整体跳转。

这也是为什么 Aifei 看起来会有一点 MyBatis-Plus 的顺手感，但它真正想解决的问题更大：不是只简化 SQL CRUD，而是重塑小型 Java 后端的业务入口形状。

## Difference From Flask

Flask 的代码更少，也更直观：

```python
@app.get("/api/products")
def list_products():
    ...

@app.post("/api/products")
def create_product():
    ...
```

但是 Flask 仍然是 route first，HTTP method 是路由定义的一部分。

Aifei 的 Just Service 更进一步：它尝试让 service 方法成为第一入口。HTTP 只是外部适配层的一种输入方式。

这也是 Aifei 比普通轻量 Web 框架更 AI-native 的地方：它不是只追求少代码，而是在追求更稳定、更业务化的代码结构。

## Current Weak Points

### Web Semantics Need Stronger Conventions

当前 demo 里，Aifei service 方法没有显式声明 GET、POST、PUT、DELETE。路由主要根据 path 和 action 方法匹配。

这让业务 action 更轻，但也带来问题：

```text
HTTP method 约束不明显
RESTful 语义较弱
权限和审计不容易按 method 区分
误用 GET 执行写操作的风险更高
```

如果要用于真实 Web 项目，建议框架或项目约定补上：

```text
index/get/list/movements -> GET
create/update/delete     -> POST 或对应 REST method
```

### Complex Web Capabilities Need Adapters

Spring Boot 已经内置或成熟支持很多 Web 能力：

```text
CORS
统一异常处理
请求体解析
文件上传
过滤器和拦截器
登录鉴权
权限注解
参数校验
OpenAPI 文档
```

Aifei 如果继续保持轻量，就需要给这些能力提供清晰、稳定的适配点。否则小项目很舒服，复杂项目会逐渐依赖开发者自己理解框架内部链路。

### Ecosystem Is The Real Challenge

框架理念可以很先进，但工程生态需要长期积累。

Aifei 要真正成为“AI Coding 框架”，还需要补齐：

```text
稳定文档
明确路由规则
标准项目结构
认证授权范式
事务范式
测试范式
数据库迁移方案
错误处理规范
代码生成示例
更多真实项目样例
```

这些东西会直接决定 AI 是否真的能稳定生成正确代码。

## AI Coding Evaluation

从 AI Coding 角度看，Aifei 的优势主要是：

```text
业务入口集中
方法语义清楚
样板代码少
跨文件修改少
HTTP 细节被弱化
更容易形成统一代码形状
```

这些设计让 AI 更容易回答三个问题：

```text
我要改哪个业务动作？
这个动作的输入输出是什么？
数据最终在哪里读写？
```

这比单纯减少代码行数更重要。因为 AI Coding 的核心问题不是“少写几行”，而是“让 AI 更稳定地定位、理解和修改项目”。

## Conclusion

Aifei 的理念是有想象力的。

它不只是 Java 里的另一个轻量 Web 框架，而是在尝试回答一个新问题：

```text
AI Coding 时代，Java 后端项目应该长成什么样？
```

我的评价是：

```text
理念先进：是
小项目体验：有潜力
AI Coding 友好度：方向正确
替代 Spring Boot：不现实，也不必
成为轻量 Java 小后端底座：值得期待
```

如果后续能把 Just Service 的约定、Web 适配、事务、鉴权、测试和文档继续补齐，Aifei 有机会在 Java 生态里形成一个很清晰的位置：不是企业全家桶，而是 AI 友好的轻量业务服务框架。

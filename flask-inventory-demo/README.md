# Flask Inventory Demo

这是进销存后端的 Flask 对照组，使用 Python 生态中常见的轻量写法：Flask 路由函数直接承接 HTTP 请求，业务和数据访问保持在同一个小型应用模块里。

## Architecture

```text
HTTP Request
  -> Flask route
  -> app.py business function
  -> sqlite3
```

## Modules

```text
flask-inventory-demo
├── app.py             # Flask 应用、路由、业务函数、SQLite 访问
├── requirements.txt   # Python 依赖
└── static
    └── index.html     # 简单测试页面
```

## Run

```bash
python3 -m venv .venv
. .venv/bin/activate
pip install -r requirements.txt
python app.py
```

服务默认监听 `http://localhost:5000`，数据库文件位于 `data/inventory.db`。

测试页面：

```text
http://localhost:5000/index.html
```

## APIs

```bash
curl 'http://localhost:5000/api/products'

curl -X POST 'http://localhost:5000/api/products' \
  -H 'Content-Type: application/json' \
  -d '{"sku":"SKU-MOUSE-001","name":"Wireless Mouse","unit":"piece","costPrice":45.5,"salePrice":89}'

curl -X POST 'http://localhost:5000/api/purchases' \
  -H 'Content-Type: application/json' \
  -d '{"productId":2,"quantity":30,"remark":"first purchase"}'

curl -X POST 'http://localhost:5000/api/sales' \
  -H 'Content-Type: application/json' \
  -d '{"productId":2,"quantity":5,"remark":"retail order"}'

curl 'http://localhost:5000/api/stock-records?productId=2'
```

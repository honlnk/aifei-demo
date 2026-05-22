from __future__ import annotations

import sqlite3
import os
from contextlib import closing
from datetime import datetime
from decimal import Decimal, InvalidOperation
from pathlib import Path
from typing import Any

from flask import Flask, jsonify, request, send_from_directory


BASE_DIR = Path(__file__).resolve().parent
DATA_DIR = BASE_DIR / "data"
DB_PATH = DATA_DIR / "inventory.db"


class ApiError(Exception):
    def __init__(self, status_code: int, message: str) -> None:
        super().__init__(message)
        self.status_code = status_code
        self.message = message


def create_app() -> Flask:
    app = Flask(__name__, static_folder="static", static_url_path="")
    init_database()

    @app.errorhandler(ApiError)
    def handle_api_error(error: ApiError):
        return api_result(False, None, error.message), error.status_code

    @app.errorhandler(sqlite3.IntegrityError)
    def handle_integrity_error(error: sqlite3.IntegrityError):
        return api_result(False, None, str(error)), 400

    @app.get("/")
    def index():
        return send_from_directory(app.static_folder, "index.html")

    @app.get("/api/products")
    def list_products():
        keyword = request.args.get("keyword")
        return api_result(True, products(keyword))

    @app.get("/api/products/<int:product_id>")
    def get_product(product_id: int):
        return api_result(True, product_by_id(product_id))

    @app.post("/api/products")
    def create_product_route():
        return api_result(True, create_product(request.get_json(silent=True) or {}))

    @app.put("/api/products/<int:product_id>")
    def update_product_route(product_id: int):
        return api_result(True, update_product(product_id, request.get_json(silent=True) or {}))

    @app.delete("/api/products/<int:product_id>")
    def delete_product_route(product_id: int):
        delete_product(product_id)
        return api_result(True, None)

    @app.post("/api/purchases")
    def purchase_route():
        payload = request.get_json(silent=True) or {}
        return api_result(True, purchase(payload))

    @app.post("/api/sales")
    def sale_route():
        payload = request.get_json(silent=True) or {}
        return api_result(True, sale(payload))

    @app.get("/api/stock-records")
    def list_records_route():
        product_id = request.args.get("productId", type=int)
        return api_result(True, stock_records(product_id))

    return app


def api_result(success: bool, data: Any = None, message: str | None = None):
    return jsonify({"success": success, "message": message, "data": data})


def connection() -> sqlite3.Connection:
    DATA_DIR.mkdir(exist_ok=True)
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    conn.execute("pragma foreign_keys = on")
    return conn


def init_database() -> None:
    DATA_DIR.mkdir(exist_ok=True)
    with closing(connection()) as conn:
        conn.executescript(
            """
            create table if not exists products (
                id integer primary key autoincrement,
                sku text not null unique,
                name text not null,
                unit text not null,
                cost_price numeric not null,
                sale_price numeric not null,
                stock integer not null default 0
            );

            create table if not exists stock_records (
                id integer primary key autoincrement,
                product_id integer not null,
                type text not null,
                quantity integer not null,
                stock_after integer not null,
                remark text,
                created_at text not null,
                foreign key(product_id) references products(id)
            );
            """
        )
        count = conn.execute("select count(*) from products").fetchone()[0]
        if count == 0:
            product = insert_product(
                conn,
                {
                    "sku": "SKU-KEYBOARD-001",
                    "name": "Mechanical Keyboard",
                    "unit": "piece",
                    "costPrice": "180.00",
                    "salePrice": "299.00",
                },
            )
            change_stock(conn, product["id"], "IN", 20, "initial stock")
        conn.commit()


def products(keyword: str | None) -> list[dict[str, Any]]:
    with closing(connection()) as conn:
        if keyword and keyword.strip():
            like = f"%{keyword.strip().lower()}%"
            rows = conn.execute(
                "select * from products where lower(sku) like ? or lower(name) like ? order by id",
                (like, like),
            ).fetchall()
        else:
            rows = conn.execute("select * from products order by id").fetchall()
        return [product_dict(row) for row in rows]


def product_by_id(product_id: int, conn: sqlite3.Connection | None = None) -> dict[str, Any]:
    owns_conn = conn is None
    if conn is None:
        conn = connection()
    try:
        row = conn.execute("select * from products where id = ?", (product_id,)).fetchone()
        if row is None:
            raise ApiError(404, f"Product not found: {product_id}")
        return product_dict(row)
    finally:
        if owns_conn:
            conn.close()


def create_product(payload: dict[str, Any]) -> dict[str, Any]:
    with closing(connection()) as conn:
        product = insert_product(conn, payload)
        conn.commit()
        return product


def insert_product(conn: sqlite3.Connection, payload: dict[str, Any]) -> dict[str, Any]:
    require_product(payload)
    cursor = conn.execute(
        """
        insert into products(sku, name, unit, cost_price, sale_price, stock)
        values(?, ?, ?, ?, ?, 0)
        """,
        (
            payload["sku"],
            payload["name"],
            payload["unit"],
            str(parse_decimal(payload["costPrice"], "costPrice")),
            str(parse_decimal(payload["salePrice"], "salePrice")),
        ),
    )
    return product_by_id(cursor.lastrowid, conn)


def update_product(product_id: int, payload: dict[str, Any]) -> dict[str, Any]:
    require_product(payload)
    with closing(connection()) as conn:
        product_by_id(product_id, conn)
        conn.execute(
            """
            update products
            set sku = ?, name = ?, unit = ?, cost_price = ?, sale_price = ?
            where id = ?
            """,
            (
                payload["sku"],
                payload["name"],
                payload["unit"],
                str(parse_decimal(payload["costPrice"], "costPrice")),
                str(parse_decimal(payload["salePrice"], "salePrice")),
                product_id,
            ),
        )
        conn.commit()
        return product_by_id(product_id, conn)


def delete_product(product_id: int) -> None:
    with closing(connection()) as conn:
        product = product_by_id(product_id, conn)
        if product["stock"] != 0:
            raise ApiError(400, "Only products with zero stock can be deleted")
        conn.execute("delete from products where id = ?", (product_id,))
        conn.commit()


def purchase(payload: dict[str, Any]) -> dict[str, Any]:
    return stock_change(payload, "IN")


def sale(payload: dict[str, Any]) -> dict[str, Any]:
    return stock_change(payload, "OUT")


def stock_change(payload: dict[str, Any], change_type: str) -> dict[str, Any]:
    product_id = parse_int(payload.get("productId"), "productId")
    quantity = parse_int(payload.get("quantity"), "quantity")
    remark = payload.get("remark")
    with closing(connection()) as conn:
        if change_type == "OUT":
            product = product_by_id(product_id, conn)
            if product["stock"] < quantity:
                raise ApiError(400, "Insufficient stock")
        record = change_stock(conn, product_id, change_type, quantity, remark)
        conn.commit()
        return record


def change_stock(
    conn: sqlite3.Connection,
    product_id: int,
    change_type: str,
    quantity: int,
    remark: str | None,
) -> dict[str, Any]:
    if quantity <= 0:
        raise ApiError(400, "Quantity must be greater than 0")
    product = product_by_id(product_id, conn)
    delta = quantity if change_type == "IN" else -quantity
    stock_after = product["stock"] + delta
    conn.execute("update products set stock = ? where id = ?", (stock_after, product_id))
    cursor = conn.execute(
        """
        insert into stock_records(product_id, type, quantity, stock_after, remark, created_at)
        values(?, ?, ?, ?, ?, ?)
        """,
        (
            product_id,
            change_type,
            quantity,
            stock_after,
            remark,
            datetime.now().isoformat(timespec="seconds"),
        ),
    )
    row = conn.execute("select * from stock_records where id = ?", (cursor.lastrowid,)).fetchone()
    return stock_record_dict(row)


def stock_records(product_id: int | None) -> list[dict[str, Any]]:
    with closing(connection()) as conn:
        if product_id is None:
            rows = conn.execute("select * from stock_records order by id").fetchall()
        else:
            rows = conn.execute(
                "select * from stock_records where product_id = ? order by id",
                (product_id,),
            ).fetchall()
        return [stock_record_dict(row) for row in rows]


def require_product(payload: dict[str, Any]) -> None:
    for field in ("sku", "name", "unit"):
        if not str(payload.get(field, "")).strip():
            raise ApiError(400, "sku, name and unit are required")
    if "costPrice" not in payload or "salePrice" not in payload:
        raise ApiError(400, "costPrice and salePrice are required")
    parse_decimal(payload["costPrice"], "costPrice")
    parse_decimal(payload["salePrice"], "salePrice")


def parse_decimal(value: Any, field: str) -> Decimal:
    try:
        return Decimal(str(value))
    except (InvalidOperation, TypeError):
        raise ApiError(400, f"{field} must be a valid number") from None


def parse_int(value: Any, field: str) -> int:
    try:
        number = int(value)
    except (TypeError, ValueError):
        raise ApiError(400, f"{field} must be an integer") from None
    if number <= 0:
        raise ApiError(400, f"{field} must be greater than 0")
    return number


def product_dict(row: sqlite3.Row) -> dict[str, Any]:
    return {
        "id": row["id"],
        "sku": row["sku"],
        "name": row["name"],
        "unit": row["unit"],
        "costPrice": f"{Decimal(str(row['cost_price'])):.2f}",
        "salePrice": f"{Decimal(str(row['sale_price'])):.2f}",
        "stock": row["stock"],
    }


def stock_record_dict(row: sqlite3.Row) -> dict[str, Any]:
    return {
        "id": row["id"],
        "productId": row["product_id"],
        "type": row["type"],
        "quantity": row["quantity"],
        "stockAfter": row["stock_after"],
        "remark": row["remark"],
        "createdAt": row["created_at"],
    }


app = create_app()


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=int(os.environ.get("PORT", "5000")), debug=True)

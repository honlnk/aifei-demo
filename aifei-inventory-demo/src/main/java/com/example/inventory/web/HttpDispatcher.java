package com.example.inventory.web;

import cn.aifei.core.Handler;
import cn.aifei.json.Json;
import cn.aifei.server.Dispatcher;
import io.undertow.server.HttpServerExchange;
import io.undertow.util.Headers;
import io.undertow.util.StatusCodes;
import java.nio.charset.StandardCharsets;

public class HttpDispatcher implements Dispatcher<HttpServerExchange, Void, HttpInput, HttpOutput> {

    private Handler<HttpInput, HttpOutput> handler;

    @Override
    public void init(Handler<HttpInput, HttpOutput> handler) {
        this.handler = handler;
    }

    @Override
    public void dispatch(HttpServerExchange exchange, Void ignored) {
        HttpOutput output = new HttpOutput();
        try {
            HttpInput input = new HttpInput(exchange);
            handler.handle(exchange.getRequestPath(), input, output);
            writeJson(exchange, output.getStatus(), ApiResult.ok(output.getBody()));
        } catch (ApiException e) {
            writeJson(exchange, e.getStatus(), ApiResult.fail(e.getMessage()));
        } catch (Throwable e) {
            e.printStackTrace(System.err);
            writeJson(exchange, StatusCodes.INTERNAL_SERVER_ERROR, ApiResult.fail(e.getMessage()));
        }
    }

    private void writeJson(HttpServerExchange exchange, int status, Object body) {
        exchange.setStatusCode(status);
        exchange.getResponseHeaders().put(Headers.CONTENT_TYPE, "application/json; charset=utf-8");
        exchange.getResponseSender().send(Json.of(body).toJson(), StandardCharsets.UTF_8);
    }
}

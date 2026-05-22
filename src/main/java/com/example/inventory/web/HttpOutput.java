package com.example.inventory.web;

import cn.aifei.core.Output;
import io.undertow.util.StatusCodes;

public class HttpOutput implements Output {

    private int status = StatusCodes.OK;
    private Object body;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Object getBody() {
        return body;
    }

    public void setBody(Object body) {
        this.body = body;
    }
}

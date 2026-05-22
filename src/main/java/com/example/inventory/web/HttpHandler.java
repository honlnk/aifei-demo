package com.example.inventory.web;

import cn.aifei.aop.Aop;
import cn.aifei.aop.Invocation;
import cn.aifei.core.Handler;
import cn.aifei.router.Action;
import cn.aifei.router.RouterKit;
import io.undertow.util.StatusCodes;

public class HttpHandler extends Handler<HttpInput, HttpOutput> {

    @Override
    public void handle(String path, HttpInput input, HttpOutput output) throws Throwable {
        Action action = RouterKit.get().getRouter().getAction(path, input);
        if (action == null) {
            throw new ApiException(StatusCodes.NOT_FOUND, "No action for path: " + path);
        }

        Object target = Aop.get(action.getTargetClass());
        Invocation invocation = new Invocation(action, target, input, output);
        invocation.invoke();
        output.setBody(invocation.getReturnValue());
    }
}

package com.example.inventory.web;

import cn.aifei.core.Input;
import cn.aifei.json.Json;
import com.alibaba.fastjson2.JSON;
import io.undertow.server.HttpServerExchange;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HttpInput implements Input {

    private final Map<String, Object> values = new HashMap<String, Object>();
    private final List<String> pathParas = new ArrayList<String>();
    private final String bodyText;
    private final Map<String, Object> bodyMap;

    public HttpInput(HttpServerExchange exchange) {
        for (Map.Entry<String, Deque<String>> entry : exchange.getQueryParameters().entrySet()) {
            Deque<String> deque = entry.getValue();
            if (deque != null && !deque.isEmpty()) {
                values.put(entry.getKey(), deque.getFirst());
            }
        }
        this.bodyText = readBody(exchange);
        this.bodyMap = parseBodyMap(bodyText);
        values.putAll(bodyMap);
    }

    @Override
    public boolean has(String name) {
        if (name == null || name.isEmpty()) {
            return bodyText != null && !bodyText.trim().isEmpty();
        }
        return values.containsKey(name);
    }

    @Override
    public boolean has(int index) {
        return index >= 0 && index < pathParas.size();
    }

    @Override
    public void pathPara(String pathPara) {
        pathParas.clear();
        if (pathPara != null && !pathPara.isEmpty()) {
            String[] parts = pathPara.split("/");
            for (String part : parts) {
                if (!part.isEmpty()) {
                    pathParas.add(part);
                }
            }
        }
    }

    @Override
    public <T> T getBean(String name, Class<T> type) {
        if (name == null || name.isEmpty()) {
            if (bodyText != null && !bodyText.trim().isEmpty()) {
                return Json.of(bodyText).to(type);
            }
            return JSON.parseObject(JSON.toJSONString(values), type);
        }

        Object value = values.get(name);
        return value == null ? null : JSON.parseObject(JSON.toJSONString(value), type);
    }

    @Override
    public <T> List<T> getList(String name, Class<T> type) {
        Object value = name == null || name.isEmpty() ? bodyMap : values.get(name);
        if (value == null) {
            return null;
        }
        return JSON.parseArray(JSON.toJSONString(value), type);
    }

    @Override
    public <T> T[] getArray(String name, Class<T> type) {
        Object value = values.get(name);
        if (value == null) {
            return null;
        }
        List<T> list = JSON.parseArray(JSON.toJSONString(value), type);
        @SuppressWarnings("unchecked")
        T[] array = (T[]) java.lang.reflect.Array.newInstance(type, list.size());
        return list.toArray(array);
    }

    @Override
    public Map<String, Object> getMap(String name) {
        if (name == null || name.isEmpty()) {
            return new HashMap<String, Object>(bodyMap.isEmpty() ? values : bodyMap);
        }
        Object value = values.get(name);
        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) value;
            return map;
        }
        return null;
    }

    @Override
    public String getStr(String name) {
        Object value = values.get(name);
        return value == null ? null : String.valueOf(value);
    }

    @Override
    public String getStr(int index) {
        return has(index) ? pathParas.get(index) : null;
    }

    @Override
    public Integer getInt(String name) {
        return toInteger(values.get(name));
    }

    @Override
    public Integer getInt(int index) {
        return toInteger(getStr(index));
    }

    @Override
    public Long getLong(String name) {
        return toLong(values.get(name));
    }

    @Override
    public Long getLong(int index) {
        return toLong(getStr(index));
    }

    @Override
    public Double getDouble(String name) {
        return toDouble(values.get(name));
    }

    @Override
    public Double getDouble(int index) {
        return toDouble(getStr(index));
    }

    @Override
    public BigDecimal getBigDecimal(String name) {
        Object value = values.get(name);
        return value == null ? null : new BigDecimal(String.valueOf(value));
    }

    @Override
    public BigDecimal getBigDecimal(int index) {
        String value = getStr(index);
        return value == null ? null : new BigDecimal(value);
    }

    @Override
    public Boolean getBoolean(String name) {
        Object value = values.get(name);
        return value == null ? null : Boolean.valueOf(String.valueOf(value));
    }

    @Override
    public Boolean getBoolean(int index) {
        String value = getStr(index);
        return value == null ? null : Boolean.valueOf(value);
    }

    @Override
    public Date getDate(String name) {
        String value = getStr(name);
        return value == null ? null : JSON.parseObject(JSON.toJSONString(value), Date.class);
    }

    @Override
    public LocalDate getLocalDate(String name) {
        String value = getStr(name);
        return value == null ? null : LocalDate.parse(value);
    }

    @Override
    public LocalTime getLocalTime(String name) {
        String value = getStr(name);
        return value == null ? null : LocalTime.parse(value);
    }

    @Override
    public LocalDateTime getLocalDateTime(String name) {
        String value = getStr(name);
        return value == null ? null : LocalDateTime.parse(value);
    }

    private static String readBody(HttpServerExchange exchange) {
        try {
            InputStream inputStream = exchange.getInputStream();
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                output.write(buffer, 0, len);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new ApiException(400, "Invalid request body");
        }
    }

    private static Map<String, Object> parseBodyMap(String bodyText) {
        if (bodyText == null || bodyText.trim().isEmpty()) {
            return new HashMap<String, Object>();
        }
        return Json.of(bodyText).toMap();
    }

    private static Integer toInteger(Object value) {
        return value == null ? null : Integer.valueOf(String.valueOf(value));
    }

    private static Long toLong(Object value) {
        return value == null ? null : Long.valueOf(String.valueOf(value));
    }

    private static Double toDouble(Object value) {
        return value == null ? null : Double.valueOf(String.valueOf(value));
    }
}

package br.edu.rpg.http;

import br.edu.rpg.exception.ValidationException;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.util.Map;

public class RequestContext {

    private final HttpExchange exchange;
    private Map<String, String> pathParams = Map.of();
    private int status;

    public RequestContext(HttpExchange exchange) {
        this.exchange = exchange;
    }

    void setPathParams(Map<String, String> pathParams) {
        this.pathParams = pathParams;
    }

    public String method() {
        return exchange.getRequestMethod();
    }

    public String path() {
        return exchange.getRequestURI().getPath();
    }

    /** Status code already sent (0 if nothing was sent yet). */
    public int status() {
        return status;
    }

    public Long pathLong(String name) {
        String value = pathParams.get(name);
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new ValidationException("Path parameter '" + name + "' must be a number");
        }
    }

    public <T> T body(Class<T> type) {
        try {
            byte[] raw = exchange.getRequestBody().readAllBytes();
            if (raw.length == 0) {
                throw new ValidationException("Request body is required");
            }
            T value = JsonMapper.read(raw, type);
            if (value == null) {
                throw new ValidationException("Request body is required");
            }
            return value;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void json(int statusCode, Object body) {
        byte[] bytes = JsonMapper.write(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        send(statusCode, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void created(String location, Object body) {
        exchange.getResponseHeaders().set("Location", location);
        json(201, body);
    }

    public void noContent() {
        send(204, -1);
    }

    private void send(int statusCode, long length) {
        try {
            exchange.sendResponseHeaders(statusCode, length);
            this.status = statusCode;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

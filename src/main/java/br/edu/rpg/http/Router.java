package br.edu.rpg.http;

import br.edu.rpg.exception.MethodNotAllowedException;
import br.edu.rpg.exception.NotFoundException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Router implements HttpHandler {

    private record Route(String method, List<String> pattern, RouteHandler handler) {

        Map<String, String> match(List<String> segments) {
            if (segments.size() != pattern.size()) {
                return null;
            }
            Map<String, String> params = new HashMap<>();
            for (int i = 0; i < pattern.size(); i++) {
                String expected = pattern.get(i);
                String actual = segments.get(i);
                if (expected.startsWith("{") && expected.endsWith("}")) {
                    params.put(expected.substring(1, expected.length() - 1),
                            URLDecoder.decode(actual, StandardCharsets.UTF_8));
                } else if (!expected.equals(actual)) {
                    return null;
                }
            }
            return params;
        }
    }

    private final List<Route> routes = new ArrayList<>();

    public void get(String pattern, RouteHandler handler) {
        add("GET", pattern, handler);
    }

    public void post(String pattern, RouteHandler handler) {
        add("POST", pattern, handler);
    }

    public void put(String pattern, RouteHandler handler) {
        add("PUT", pattern, handler);
    }

    public void delete(String pattern, RouteHandler handler) {
        add("DELETE", pattern, handler);
    }

    private void add(String method, String pattern, RouteHandler handler) {
        routes.add(new Route(method, split(pattern), handler));
    }

    @Override
    public void handle(HttpExchange exchange) {
        long start = System.nanoTime();
        RequestContext context = new RequestContext(exchange);
        try {
            dispatch(exchange, context);
        } catch (Exception e) {
            ErrorHandler.handle(context, e);
        } finally {
            exchange.close();
            long millis = (System.nanoTime() - start) / 1_000_000;
            System.out.printf("%s %s -> %d (%d ms)%n", context.method(), context.path(), context.status(), millis);
        }
    }

    private void dispatch(HttpExchange exchange, RequestContext context) {
        String method = exchange.getRequestMethod();
        List<String> segments = split(exchange.getRequestURI().getPath());
        boolean pathExists = false;

        for (Route route : routes) {
            Map<String, String> params = route.match(segments);
            if (params == null) {
                continue;
            }
            pathExists = true;
            if (route.method().equals(method)) {
                context.setPathParams(params);
                route.handler().handle(context);
                return;
            }
        }
        if (pathExists) {
            throw new MethodNotAllowedException("Method " + method + " is not allowed for " + context.path());
        }
        throw new NotFoundException("No route for " + method + " " + context.path());
    }

    private static List<String> split(String path) {
        return Arrays.stream(path.split("/")).filter(part -> !part.isEmpty()).toList();
    }
}

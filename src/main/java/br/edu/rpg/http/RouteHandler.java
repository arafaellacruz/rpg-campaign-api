package br.edu.rpg.http;

@FunctionalInterface
public interface RouteHandler {

    void handle(RequestContext context);
}

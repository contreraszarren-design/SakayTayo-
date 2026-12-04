package sakaytayo.web;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** A small wrapper that makes an HTTP request easy to read: method, path pieces, JSON body, cookie. */
public class Request {
    public final HttpExchange exchange;
    public final String method;
    public final String[] path; // the pieces after the handler's own prefix, e.g. /api/rides/r1/seats -> [r1, seats]
    public final JsonObject body;

    public Request(HttpExchange exchange) throws IOException {
        this.exchange = exchange;
        this.method = exchange.getRequestMethod();
        String rest = exchange.getRequestURI().getPath().substring(exchange.getHttpContext().getPath().length()).replaceFirst("^/", "");
        this.path = rest.isEmpty() ? new String[0] : rest.split("/");
        String text = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        this.body = text.isBlank() ? new JsonObject() : JsonParser.parseString(text).getAsJsonObject();
    }

    public String str(String key) {
        return body.has(key) && !body.get(key).isJsonNull() ? body.get(key).getAsString() : "";
    }

    public int num(String key) {
        return body.has(key) && !body.get(key).isJsonNull() ? body.get(key).getAsInt() : 0;
    }

    /** The login token from the "sid" cookie, or null. */
    public String token() {
        String cookies = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookies == null) return null;
        for (String c : cookies.split(";")) {
            if (c.trim().startsWith("sid=")) return c.trim().substring(4);
        }
        return null;
    }
}

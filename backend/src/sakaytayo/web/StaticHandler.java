package sakaytayo.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;

/** Serves the front-end files (HTML, CSS, JS, images) from the frontend folder. */
public class StaticHandler implements HttpHandler {
    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8", "css", "text/css; charset=utf-8", "js", "text/javascript; charset=utf-8",
            "jpg", "image/jpeg", "png", "image/png", "svg", "image/svg+xml", "ico", "image/x-icon");
    private final File root;

    public StaticHandler(File root) {
        this.root = root.getAbsoluteFile();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        File file = new File(root, path.equals("/") ? "sakaytayolandingpage.html" : path).getCanonicalFile();
        if (!file.getPath().startsWith(root.getCanonicalPath()) || !file.isFile()) { // blocks ../ tricks
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
            return;
        }
        String name = file.getName();
        exchange.getResponseHeaders().set("Content-Type", TYPES.getOrDefault(name.substring(name.lastIndexOf('.') + 1), "application/octet-stream"));
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        byte[] bytes = Files.readAllBytes(file.toPath());
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}

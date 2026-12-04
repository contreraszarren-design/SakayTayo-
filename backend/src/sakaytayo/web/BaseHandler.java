package sakaytayo.web;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import sakaytayo.model.Account;
import sakaytayo.repo.AccountRepository;
import sakaytayo.util.ApiException;

/**
 * ABSTRACTION + INHERITANCE: the boring parts of every API call (read request, catch errors,
 * write JSON) are done once here. Each child handler only implements respond().
 */
public abstract class BaseHandler implements HttpHandler {
    protected static final Gson GSON = new Gson();
    protected final AccountRepository accounts;

    protected BaseHandler(AccountRepository accounts) {
        this.accounts = accounts;
    }

    /** Each child handler answers its own endpoints. The returned object is sent back as JSON. */
    protected abstract Object respond(Request req) throws Exception;

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        int status = 200;
        Object result;
        try {
            result = respond(new Request(exchange));
        } catch (ApiException e) {
            status = e.getStatus();
            result = Map.of("ok", false, "code", e.getCode(), "message", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            status = 500;
            result = Map.of("ok", false, "code", "SERVER", "message", "Something went wrong on the server.");
        }
        byte[] bytes = GSON.toJson(result).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    /** The account that is logged in, or null. */
    protected Account currentOrNull(Request req) {
        String[] session = SessionManager.get(req.token());
        return session == null ? null : accounts.findByEmail(session[0]).orElse(null);
    }

    protected Account loggedIn(Request req) {
        Account account = currentOrNull(req);
        if (account == null) throw new ApiException(401, "NOT_LOGGED_IN", "Please log in first.");
        return account;
    }

    protected String roleOf(Request req) {
        String[] session = SessionManager.get(req.token());
        return session == null ? "passenger" : session[1];
    }

    /** Logs the account in: makes a new token and hands it to the browser as a cookie. */
    protected Map<String, Object> startSession(Request req, Account account, String role) {
        SessionManager.end(req.token());
        String token = SessionManager.start(account.getEmail(), role);
        req.exchange.getResponseHeaders().add("Set-Cookie", "sid=" + token + "; Path=/; HttpOnly; SameSite=Lax");
        return accountReply(account, role);
    }

    /** The standard answer for anything about the logged-in account: { ok, account, role }. */
    protected Map<String, Object> accountReply(Account account, String role) {
        Map<String, Object> reply = new LinkedHashMap<>();
        reply.put("ok", true);
        reply.put("account", account == null ? null : account.publicView());
        reply.put("role", role);
        return reply;
    }

    protected ApiException notFound() {
        return new ApiException(404, "NOT_FOUND", "Unknown endpoint.");
    }
}

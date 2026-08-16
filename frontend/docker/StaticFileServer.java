import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class StaticFileServer {
    private static final List<String> HOP_BY_HOP_HEADERS = List.of(
            "connection",
            "keep-alive",
            "proxy-authenticate",
            "proxy-authorization",
            "te",
            "trailer",
            "transfer-encoding",
            "upgrade"
    );

    public static void main(String[] args) throws IOException {
        Path root = Path.of(args.length > 0 ? args[0] : "/usr/share/frenchmentor/html").toAbsolutePath().normalize();
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 80;
        String backendBaseUrl = args.length > 2 ? args[2] : "http://backend:8080";

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", exchange -> {
            if (exchange.getRequestURI().getPath().startsWith("/api/")) {
                proxy(exchange, backendBaseUrl);
                return;
            }
            serveStatic(exchange, root);
        });
        server.start();
    }

    private static void serveStatic(HttpExchange exchange, Path root) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod()) && !"HEAD".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String requestPath = exchange.getRequestURI().getPath();
        Path target = root.resolve(requestPath.substring(1)).normalize();
        if (!target.startsWith(root) || Files.isDirectory(target) || !Files.exists(target)) {
            target = root.resolve("index.html").normalize();
        }

        byte[] body = Files.readAllBytes(target);
        exchange.getResponseHeaders().set("Content-Type", contentType(target));
        exchange.sendResponseHeaders(200, "HEAD".equals(exchange.getRequestMethod()) ? -1 : body.length);
        if (!"HEAD".equals(exchange.getRequestMethod())) {
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(body);
            }
        }
    }

    private static void proxy(HttpExchange exchange, String backendBaseUrl) throws IOException {
        URI requestUri = exchange.getRequestURI();
        URL url = URI.create(backendBaseUrl + requestUri).toURL();
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(exchange.getRequestMethod());
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(30_000);

        exchange.getRequestHeaders().forEach((name, values) -> {
            if (!HOP_BY_HOP_HEADERS.contains(name.toLowerCase(Locale.ROOT))) {
                values.forEach(value -> connection.addRequestProperty(name, value));
            }
        });

        if (exchange.getRequestBody() != null && allowsRequestBody(exchange.getRequestMethod())) {
            connection.setDoOutput(true);
            try (InputStream input = exchange.getRequestBody(); OutputStream output = connection.getOutputStream()) {
                input.transferTo(output);
            }
        }

        int status = connection.getResponseCode();
        Headers responseHeaders = exchange.getResponseHeaders();
        connection.getHeaderFields().forEach((name, values) -> {
            if (name != null && !HOP_BY_HOP_HEADERS.contains(name.toLowerCase(Locale.ROOT))) {
                responseHeaders.put(name, values);
            }
        });

        InputStream responseBody = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
        byte[] body = responseBody == null ? new byte[0] : responseBody.readAllBytes();
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        } finally {
            connection.disconnect();
        }
    }

    private static boolean allowsRequestBody(String method) {
        return List.of("POST", "PUT", "PATCH", "DELETE").contains(method);
    }

    private static String contentType(Path path) {
        String filename = path.getFileName().toString();
        if (filename.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (filename.endsWith(".js")) {
            return "application/javascript; charset=utf-8";
        }
        if (filename.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (filename.endsWith(".json")) {
            return "application/json; charset=utf-8";
        }
        if (filename.endsWith(".svg")) {
            return "image/svg+xml";
        }
        return "application/octet-stream";
    }
}

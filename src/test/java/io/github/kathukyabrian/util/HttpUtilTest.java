package io.github.kathukyabrian.util;

import com.sun.net.httpserver.HttpServer;
import okhttp3.MediaType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HttpUtilTest {
    private HttpServer server;
    private String url;
    private final AtomicReference<String> requestMethod = new AtomicReference<>();
    private final AtomicReference<String> requestBody = new AtomicReference<>();
    private final AtomicReference<String> authorization = new AtomicReference<>();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            requestMethod.set(exchange.getRequestMethod());
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] response = "ok".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        url = "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void sendsGetAndPostRequestsWithHeadersAndPostBody() throws IOException {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer test");
        MediaType mediaType = MediaType.get("text/plain; charset=utf-8");

        assertEquals("ok", HttpUtil.get(url, headers, mediaType));
        assertEquals("GET", requestMethod.get());
        assertEquals("Bearer test", authorization.get());

        assertEquals("ok", HttpUtil.post(url, "request body", headers, mediaType));
        assertEquals("POST", requestMethod.get());
        assertEquals("request body", requestBody.get());
        assertEquals("Bearer test", authorization.get());
    }
}

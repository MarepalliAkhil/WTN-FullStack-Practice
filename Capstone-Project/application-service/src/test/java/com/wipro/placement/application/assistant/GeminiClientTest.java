package com.wipro.placement.application.assistant;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A fake Gemini server on localhost: checks what is sent and how the answer is read
class GeminiClientTest {

    private HttpServer server;
    private final AtomicReference<String> path = new AtomicReference<>();
    private final AtomicReference<String> key = new AtomicReference<>();
    private final AtomicReference<String> body = new AtomicReference<>();

    private String start(int status, String answer) throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            path.set(exchange.getRequestURI().toString());
            key.set(exchange.getRequestHeaders().getFirst("x-goog-api-key"));
            body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] out = answer.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, out.length);
            exchange.getResponseBody().write(out);
            exchange.close();
        });
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/v1beta";
    }

    @AfterEach
    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void off_withoutAKey() {
        GeminiClient client = new GeminiClient("", "gemini-flash-latest", "http://127.0.0.1:1");
        assertFalse(client.enabled());
        assertTrue(client.ask("system", "question").isEmpty());
    }

    @Test
    void sendsTheKeyInAHeader_andReadsTheAnswer() throws Exception {
        String url = start(200, """
                {"candidates":[{"content":{"parts":[{"text":"Practise "},{"text":"two problems a day."}]}}]}""");
        GeminiClient client = new GeminiClient("test-key-123", "gemini-flash-latest", url);

        assertEquals("Practise two problems a day.", client.ask("You are a placement assistant", "How to learn DSA?").orElseThrow());
        assertEquals("/v1beta/models/gemini-flash-latest:generateContent", path.get()); // no key in the URL
        assertEquals("test-key-123", key.get());
        assertTrue(body.get().contains("\"systemInstruction\""));
        assertTrue(body.get().contains("How to learn DSA?"));
    }

    @Test
    void anError_givesNoAnswer_soTheBuiltInAnswerIsUsed() throws Exception {
        String url = start(403, "{\"error\":{\"message\":\"API key not valid\"}}");
        assertTrue(new GeminiClient("bad", "gemini-flash-latest", url).ask("s", "q").isEmpty());
    }
}

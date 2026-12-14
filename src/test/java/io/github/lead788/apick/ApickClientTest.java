package io.github.lead788.apick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ApickClientTest {
    private static final String KEY = "test-key-1234567890";

    private static final class Seen {
        String method;
        String path;
        String query;
        Map<String, String> headers = new LinkedHashMap<>();
        String body;
    }

    private HttpServer server;
    private final AtomicReference<Seen> seen = new AtomicReference<>();

    @AfterEach
    void stop() {
        if (server != null) server.stop(0);
    }

    private ApickClient start(int status, String contentType, byte[] reply, Map<String, String> extraHeaders, long delayMs) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            Seen s = new Seen();
            s.method = exchange.getRequestMethod();
            s.path = exchange.getRequestURI().getPath();
            s.query = exchange.getRequestURI().getRawQuery();
            exchange.getRequestHeaders().forEach((k, v) -> s.headers.put(k.toLowerCase(), v.get(0)));
            s.body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            seen.set(s);
            if (delayMs > 0) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ignore) {
                    Thread.currentThread().interrupt();
                }
            }
            if (contentType != null) exchange.getResponseHeaders().set("Content-Type", contentType);
            if (extraHeaders != null) extraHeaders.forEach((k, v) -> exchange.getResponseHeaders().set(k, v));
            try {
                exchange.sendResponseHeaders(status, reply.length == 0 ? -1 : reply.length);
                if (reply.length > 0) exchange.getResponseBody().write(reply);
            } catch (IOException ignore) {
                // 클라이언트가 먼저 끊은 경우(시간 초과 시험). / client may have given up
            } finally {
                exchange.close();
            }
        });
        server.start();
        return new ApickClient(ApickOptions.builder().apiKey(KEY)
                .baseUrl("http://127.0.0.1:" + server.getAddress().getPort()).build());
    }

    private ApickClient json(int status, String body) throws IOException {
        return start(status, "application/json; charset=utf-8", body.getBytes(StandardCharsets.UTF_8), null, 0);
    }

    private static String firstJsonService() {
        for (Map.Entry<String, ApickServiceDef> e : ApickClient.services().entrySet()) {
            if (e.getValue().isJson() && "POST".equals(e.getValue().getMethod()) && "json".equals(e.getValue().getOutput())) {
                return e.getKey();
            }
        }
        throw new AssertionError("JSON 서비스가 없습니다");
    }

    @Test
    void servicesTableIsComplete() {
        assertEquals(220, ApickClient.services().size());
        assertEquals("/rest/biz_detail", ApickClient.services().get("businessDetails").getEndpoint());
    }

    @Test
    void sendsBearerKeyAndMultipartFields() throws Exception {
        ApickClient c = json(200, "{\"data\":{\"ok\":1,\"name\":\"한글\"},\"api\":{\"success\":true,\"cost\":5,\"ms\":12}}");
        Map<String, Object> nested = new LinkedHashMap<>();
        nested.put("b", 3.0);
        nested.put("c", List.of("x", "y"));
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("b_no", "1234567890");
        params.put("a", nested);
        params.put("skip", null);
        ApickResult r = c.businessDetails(params);
        Seen s = seen.get();
        assertEquals("POST", s.method);
        assertEquals("/rest/biz_detail", s.path);
        assertEquals("Bearer " + KEY, s.headers.get("authorization"));
        assertTrue(s.headers.get("content-type").startsWith("multipart/form-data; boundary="));
        assertTrue(s.body.contains("name=\"b_no\"\r\n\r\n1234567890\r\n"));
        assertTrue(s.body.contains("name=\"a[b]\"\r\n\r\n3\r\n"));
        assertTrue(s.body.contains("name=\"a[c][0]\"\r\n\r\nx\r\n"));
        assertTrue(s.body.contains("name=\"a[c][1]\"\r\n\r\ny\r\n"));
        assertFalse(s.body.contains("name=\"skip\""));
        assertEquals(1L, r.getDataAsMap().get("ok"));
        assertEquals("한글", r.getDataAsMap().get("name"));
        assertEquals(5.0, r.getCost());
        assertEquals(12L, r.getDurationMs());
        assertFalse(r.isBinary());
    }

    @Test
    void jsonServiceSendsJsonBody() throws Exception {
        ApickClient c = json(200, "{\"data\":[1,2,3],\"api\":{\"success\":true}}");
        String name = firstJsonService();
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("url", "https://example.com");
        params.put("limit", 3);
        ApickResult r = c.call(name, params);
        Seen s = seen.get();
        assertTrue(s.headers.get("content-type").startsWith("application/json"));
        assertTrue(s.body.contains("\"url\":\"https://example.com\""));
        assertTrue(s.body.contains("\"limit\":3"));
        assertEquals(3, r.getDataAsList().size());
    }

    @Test
    void getServiceUsesQueryString() throws Exception {
        ApickClient c = json(200, "{\"data\":{\"status\":\"done\"}}");
        c.getWebJob(Map.of("job_id", "web_1 a"));
        Seen s = seen.get();
        assertEquals("GET", s.method);
        assertEquals("/rest/web_jobs/status", s.path);
        assertEquals("job_id=web_1%20a", s.query);
    }

    @Test
    void pathServiceInsertsJobIdAndRejectsBadId() throws Exception {
        ApickClient c = json(200, "{\"data\":{\"state\":\"ok\"}}");
        c.courtAuctionJob(Map.of("jobId", "AB_12-x"));
        assertEquals("/rest/court_auction_jobs/AB_12-x", seen.get().path);
        assertThrows(IllegalArgumentException.class, () -> c.courtAuctionJob(Map.of("jobId", "../secret")));
        assertThrows(IllegalArgumentException.class, () -> c.courtAuctionJob(Map.of()));
    }

    @Test
    void mapsAuthErrorWithoutLeakingKey() throws Exception {
        ApickClient c = json(401, "{\"result\":{\"error\":\"invalid key " + KEY + "\",\"error_code\":\"AUTH_FAIL\"}}");
        ApickApiException e = assertThrows(ApickApiException.class, () -> c.businessDetails(Map.of("b_no", "1")));
        assertEquals(401, e.getStatus());
        assertEquals("APICK_AUTH_ERROR", e.getCode());
        assertEquals("AUTH_FAIL", e.getServiceCode());
        assertFalse(e.getMessage().contains(KEY));
    }

    @Test
    void bodyLevelErrorIsRaisedEvenOnHttp200() throws Exception {
        ApickClient c = json(200, "{\"data\":{\"error\":\"사업자 없음\",\"code\":\"NOT_FOUND\"},\"api\":{\"success\":false}}");
        ApickApiException e = assertThrows(ApickApiException.class, () -> c.businessDetails(Map.of("b_no", "1")));
        assertEquals("APICK_API_ERROR", e.getCode());
        assertEquals("NOT_FOUND", e.getServiceCode());
        assertEquals("사업자 없음", e.getMessage());
    }

    @Test
    void binaryServiceReturnsBytesAndFilename() throws Exception {
        byte[] pdf = "%PDF-1.4 test".getBytes(StandardCharsets.US_ASCII);
        ApickClient c = start(200, "application/pdf", pdf, Map.of("Content-Disposition", "attachment; filename=\"out.pdf\"", "cost", "30"), 0);
        ApickResult r = c.htmlToPdf(Map.of("html", "<p>hi</p>"));
        assertTrue(r.isBinary());
        assertEquals("application/pdf", r.getContentType());
        assertEquals("out.pdf", r.getFilename());
        assertEquals(30.0, r.getCost());
        assertEquals(new String(pdf, StandardCharsets.US_ASCII), new String(r.getBytes(), StandardCharsets.US_ASCII));
        assertEquals("*/*", seen.get().headers.get("accept"));
    }

    @Test
    void redirectsAreNotFollowed() throws Exception {
        ApickClient c = start(302, null, new byte[0], Map.of("Location", "https://example.com/steal"), 0);
        ApickApiException e = assertThrows(ApickApiException.class, () -> c.businessDetails(Map.of("b_no", "1")));
        assertEquals(302, e.getStatus());
    }

    @Test
    void invalidJsonIsReported() throws Exception {
        ApickClient c = json(200, "not json");
        ApickApiException e = assertThrows(ApickApiException.class, () -> c.businessDetails(Map.of("b_no", "1")));
        assertEquals("APICK_INVALID_RESPONSE", e.getCode());
    }

    @Test
    void idempotencyKeyIsSent() throws Exception {
        ApickClient c = json(200, "{\"data\":{}}");
        c.call("businessDetails", Map.of("b_no", "1"), "job-123");
        assertEquals("job-123", seen.get().headers.get("x-idempotency-key"));
        assertThrows(IllegalArgumentException.class, () -> c.call("businessDetails", Map.of(), ""));
    }

    @Test
    void timeoutIsMapped() throws Exception {
        server = null;
        ApickClient slow = start(200, "application/json", "{\"data\":{}}".getBytes(StandardCharsets.UTF_8), null, 800);
        ApickClient c = new ApickClient(ApickOptions.builder().apiKey(KEY)
                .baseUrl("http://127.0.0.1:" + server.getAddress().getPort()).timeout(Duration.ofMillis(150)).build());
        ApickApiException e = assertThrows(ApickApiException.class, () -> c.businessDetails(Map.of("b_no", "1")));
        assertEquals("APICK_TIMEOUT", e.getCode());
        assertNotNull(slow);
    }

    @Test
    void networkErrorDoesNotLeakKey() throws Exception {
        int port;
        try (ServerSocket ss = new ServerSocket(0)) {
            port = ss.getLocalPort();
        }
        ApickClient c = new ApickClient(ApickOptions.builder().apiKey(KEY).baseUrl("http://127.0.0.1:" + port).build());
        ApickApiException e = assertThrows(ApickApiException.class, () -> c.businessDetails(Map.of("b_no", "1")));
        assertEquals("APICK_NETWORK_ERROR", e.getCode());
        assertFalse(String.valueOf(e.getMessage()).contains(KEY));
    }

    @Test
    void validatesOptionsAndServiceName() {
        assertThrows(IllegalArgumentException.class,
                () -> new ApickClient(ApickOptions.builder().apiKey(KEY).baseUrl("http://example.com").build()));
        assertThrows(IllegalArgumentException.class,
                () -> new ApickClient(ApickOptions.builder().apiKey(KEY).baseUrl("https://user:pw@apick.app").build()));
        ApickClient c = new ApickClient(KEY);
        assertThrows(IllegalArgumentException.class, () -> c.call("noSuchService", Map.of()));
        if (System.getenv("APICK_API_KEY") == null) {
            assertThrows(IllegalArgumentException.class, () -> new ApickClient(ApickOptions.builder().build()));
        }
    }

    @Test
    void jsonRoundTripKeepsUnicodeAndNesting() {
        Object parsed = Json.parse("{\"a\":[1,2.5,\"\\u00e9\\n\"],\"b\":{\"c\":null,\"d\":true}}");
        assertEquals("{\"a\":[1,2.5,\"é\\n\"],\"b\":{\"c\":null,\"d\":true}}", Json.stringify(parsed));
        assertNull(((Map<?, ?>) ((Map<?, ?>) parsed).get("b")).get("c"));
    }
}

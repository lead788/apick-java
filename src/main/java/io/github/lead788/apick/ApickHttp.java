package io.github.lead788.apick;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 호출 한 번을 보내고 응답을 해석합니다. / Sends one call and interprets the response. */
final class ApickHttp {
    static final String DEFAULT_BASE_URL = "https://apick.app";
    private static final Pattern PATH_VAR = Pattern.compile("\\{([A-Za-z0-9_]+)}");
    private static final Pattern SAFE_ID = Pattern.compile("^[A-Za-z0-9_-]{1,128}$");

    private final String apiKey;
    private final String baseUrl;
    private final Duration timeout;
    private final HttpClient client;

    ApickHttp(ApickOptions options) {
        String key = options.apiKey;
        if (key == null || key.trim().isEmpty()) key = System.getenv("APICK_API_KEY");
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("API key is required: pass apiKey or set APICK_API_KEY.");
        }
        this.apiKey = key.trim();
        String base = options.baseUrl == null || options.baseUrl.trim().isEmpty() ? DEFAULT_BASE_URL : options.baseUrl.trim();
        URI u;
        try {
            u = URI.create(base);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("baseUrl must be a valid HTTPS URL.");
        }
        String host = u.getHost() == null ? "" : u.getHost().toLowerCase(Locale.ROOT);
        boolean loopback = host.equals("localhost") || host.equals("127.0.0.1") || host.equals("[::1]") || host.equals("::1");
        boolean https = "https".equalsIgnoreCase(u.getScheme());
        if ((!https && !(loopback && "http".equalsIgnoreCase(u.getScheme()))) || u.getUserInfo() != null || host.isEmpty()) {
            throw new IllegalArgumentException("baseUrl must be an HTTPS URL without embedded credentials.");
        }
        this.baseUrl = base.replaceAll("/+$", "");
        this.timeout = options.timeout;
        this.client = options.httpClient != null ? options.httpClient
                : HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER)
                        .connectTimeout(Duration.ofSeconds(15)).build();
    }

    private String redact(String text) {
        String t = text == null ? "" : text;
        t = t.replace(apiKey, "***");
        return t.replaceAll("(?i)(Authorization\\s*:\\s*Bearer\\s*)\\S+", "$1***");
    }

    private static String enc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8).replace("+", "%20");
    }

    ApickResult call(String name, ApickServiceDef def, Map<String, ?> params, String idempotencyKey) {
        String endpoint = def.endpoint;
        Map<String, Object> rest = new java.util.LinkedHashMap<>();
        if (params != null) rest.putAll(params);
        Matcher pv = PATH_VAR.matcher(endpoint);
        StringBuffer sb = new StringBuffer();
        while (pv.find()) {
            Object v = rest.remove(pv.group(1));
            String id = v == null ? "" : Values.text(v);
            if (!SAFE_ID.matcher(id).matches()) {
                throw new IllegalArgumentException(pv.group(1) + " has an invalid format.");
            }
            pv.appendReplacement(sb, Matcher.quoteReplacement(enc(id)));
        }
        pv.appendTail(sb);
        endpoint = sb.toString();

        boolean binaryLike = "binary".equals(def.output) || "registry".equals(def.output);
        Duration limit = timeout != null ? timeout : Duration.ofMillis(def.timeoutMs);
        String method = def.method;
        String url = baseUrl + endpoint;
        HttpRequest.Builder rb = HttpRequest.newBuilder().timeout(limit)
                .header("Accept", binaryLike ? "*/*" : "application/json")
                .header("Authorization", "Bearer " + apiKey);
        if (idempotencyKey != null) {
            if (idempotencyKey.isEmpty() || idempotencyKey.length() > 128) {
                throw new IllegalArgumentException("idempotencyKey must be 1-128 characters.");
            }
            rb.header("X-Idempotency-Key", idempotencyKey);
        }
        if ("GET".equals(method)) {
            Map<String, String> flat = Multipart.flatten(rest);
            if (!flat.isEmpty()) {
                StringBuilder q = new StringBuilder(url).append(url.indexOf('?') >= 0 ? '&' : '?');
                boolean first = true;
                for (Map.Entry<String, String> e : flat.entrySet()) {
                    if (!first) q.append('&');
                    first = false;
                    q.append(enc(e.getKey())).append('=').append(enc(e.getValue()));
                }
                url = q.toString();
            }
            rb.GET();
        } else if (def.json) {
            rb.header("Content-Type", "application/json");
            rb.POST(HttpRequest.BodyPublishers.ofString(Json.stringify(rest), StandardCharsets.UTF_8));
        } else {
            Multipart mp = Multipart.of(rest, def.endpoint);
            rb.header("Content-Type", mp.contentType());
            rb.POST(HttpRequest.BodyPublishers.ofByteArray(mp.body()));
        }
        HttpResponse<byte[]> response;
        try {
            response = client.send(rb.uri(URI.create(url)).build(), HttpResponse.BodyHandlers.ofByteArray());
        } catch (HttpTimeoutException e) {
            throw new ApickApiException("APICK request timed out after " + limit.toMillis() + " ms.", "APICK_TIMEOUT");
        } catch (IOException e) {
            throw new ApickApiException(redact(e.getMessage() == null ? "APICK network request failed." : e.getMessage()),
                    "APICK_NETWORK_ERROR");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApickApiException("APICK request was interrupted.", "APICK_NETWORK_ERROR");
        }
        return interpret(name, def, response);
    }

    private ApickResult interpret(String name, ApickServiceDef def, HttpResponse<byte[]> response) {
        int status = response.statusCode();
        boolean ok = status >= 200 && status < 300;
        String contentType = response.headers().firstValue("content-type").orElse("").toLowerCase(Locale.ROOT);
        boolean isJson = contentType.contains("application/json") || contentType.contains("+json");
        String jobHeader = response.headers().firstValue("x-apick-job-id").orElse(null);

        if (("registry".equals(def.output) || "binary".equals(def.output)) && !isJson && ok) {
            int semi = contentType.indexOf(';');
            String type = (semi >= 0 ? contentType.substring(0, semi) : contentType).trim();
            boolean registryIssue = "createRegistryRealestateJob".equals(name) || "createRegistryCorporateJob".equals(name);
            String job = "registry".equals(def.output) || registryIssue ? jobHeader : null;
            return new ApickResult(status, null, null, response.body(), type.isEmpty() ? "application/octet-stream" : type,
                    filename(response.headers().firstValue("content-disposition").orElse(null)),
                    number(response.headers().firstValue("cost").orElse(null)),
                    longNumber(response.headers().firstValue("ms").orElse(null)), job);
        }

        String raw = new String(response.body(), StandardCharsets.UTF_8);
        Object body;
        try {
            body = raw.trim().isEmpty() ? null : Json.parse(raw);
        } catch (IllegalArgumentException e) {
            throw new ApickApiException("APICK returned an unexpected response (HTTP " + status + ").", status,
                    "APICK_INVALID_RESPONSE", null, null, null);
        }
        Map<String, Object> top = map(body);
        Map<String, Object> data = map(top.get("data"));
        Map<String, Object> result = map(top.get("result"));
        Map<String, Object> api = map(top.get("api"));
        boolean bodyFailed = data.get("error") != null && !Boolean.FALSE.equals(data.get("error")) && !"".equals(data.get("error"))
                || result.get("error") != null && !"".equals(result.get("error"))
                || Boolean.FALSE.equals(api.get("success"));
        String message = firstText("APICK request failed.", data.get("error"), result.get("error"), top.get("error"),
                top.get("message"), top.get("msg"));
        String serviceCode = text(data.get("code"));
        if (serviceCode == null) serviceCode = text(data.get("error_code"));
        if (serviceCode == null) serviceCode = text(result.get("error_code"));
        String dataJob = text(data.get("job_id"));
        String jobId = dataJob != null ? dataJob : jobHeader;
        boolean registry = "registry".equals(def.output);
        boolean binary = "binary".equals(def.output);

        if (binary && ok && !bodyFailed && "preparing".equals(data.get("pdf"))) {
            throw new ApickApiException("APICK has accepted the job but the PDF is not ready yet.", status,
                    "APICK_PDF_PREPARING", "REGISTRY_PDF_PREPARING", null, dataJob);
        }
        boolean failed = !ok || bodyFailed || (registry && "failed".equals(data.get("status")));
        if (failed || binary) {
            Double retry = number(response.headers().firstValue("retry-after").orElse(null));
            throw new ApickApiException(redact(message), status, status == 401 ? "APICK_AUTH_ERROR" : "APICK_API_ERROR",
                    serviceCode, retry != null && retry > 0 ? retry : null, registry ? jobId : null);
        }
        Object value = top.containsKey("data") ? top.get("data") : body;
        Double cost = api.get("cost") instanceof Number ? Double.valueOf(((Number) api.get("cost")).doubleValue())
                : number(response.headers().firstValue("cost").orElse(null));
        Long ms = api.get("ms") instanceof Number ? Long.valueOf(((Number) api.get("ms")).longValue())
                : longNumber(response.headers().firstValue("ms").orElse(null));
        return new ApickResult(status, value, raw, null, contentType.isEmpty() ? null : contentType, null, cost, ms,
                registry ? jobId : null);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object v) {
        return v instanceof Map ? (Map<String, Object>) v : new java.util.LinkedHashMap<String, Object>();
    }

    private static String text(Object v) {
        return v instanceof String && !((String) v).trim().isEmpty() ? ((String) v).trim() : null;
    }

    private static String firstText(String fallback, Object... candidates) {
        for (Object c : candidates) {
            String t = text(c);
            if (t != null) return t;
        }
        return fallback;
    }

    private static Double number(String v) {
        if (v == null) return null;
        try {
            return Double.valueOf(v.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Long longNumber(String v) {
        Double d = number(v);
        return d == null ? null : Long.valueOf(d.longValue());
    }

    private static final Pattern STAR = Pattern.compile("filename\\*=UTF-8''([^;]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern PLAIN = Pattern.compile("filename=\"?([^\";]+)\"?", Pattern.CASE_INSENSITIVE);

    private static String filename(String header) {
        if (header == null) return null;
        Matcher m = STAR.matcher(header);
        if (m.find()) {
            try {
                return URLDecoder.decode(m.group(1).replace("+", "%2B"), StandardCharsets.UTF_8).replaceAll("[\\\\/]", "_");
            } catch (IllegalArgumentException ignore) {
                // 아래 일반 형식으로 다시 시도합니다. / fall back to the plain form
            }
        }
        Matcher p = PLAIN.matcher(header);
        return p.find() ? p.group(1).trim().replaceAll("[\\\\/]", "_") : null;
    }
}

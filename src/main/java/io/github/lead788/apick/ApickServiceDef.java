package io.github.lead788.apick;

/** 서비스 한 개의 호출 규격. / Call shape of one service. */
public final class ApickServiceDef {
    final String endpoint;
    final String output;
    final String method;
    final boolean json;
    final int timeoutMs;

    ApickServiceDef(String endpoint, String output, String method, boolean json, int timeoutMs) {
        this.endpoint = endpoint;
        this.output = output;
        this.method = method;
        this.json = json;
        this.timeoutMs = timeoutMs;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public String getOutput() {
        return output;
    }

    public String getMethod() {
        return method;
    }

    public boolean isJson() {
        return json;
    }

    public int getTimeoutMs() {
        return timeoutMs;
    }
}

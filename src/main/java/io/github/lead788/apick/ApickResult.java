package io.github.lead788.apick;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** 성공 응답. JSON 응답은 {@link #getData()}, 파일 응답은 {@link #getBytes()}. / A successful response. */
public final class ApickResult {
    private final int status;
    private final Object data;
    private final String rawBody;
    private final byte[] bytes;
    private final String contentType;
    private final String filename;
    private final Double cost;
    private final Long durationMs;
    private final String jobId;

    ApickResult(int status, Object data, String rawBody, byte[] bytes, String contentType, String filename,
                Double cost, Long durationMs, String jobId) {
        this.status = status;
        this.data = data;
        this.rawBody = rawBody;
        this.bytes = bytes;
        this.contentType = contentType;
        this.filename = filename;
        this.cost = cost;
        this.durationMs = durationMs;
        this.jobId = jobId;
    }

    public int getStatus() {
        return status;
    }

    /** 응답의 data 값(Map·List·String·Number·Boolean·null). / The response "data" value. */
    public Object getData() {
        return data;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getDataAsMap() {
        return data instanceof Map ? (Map<String, Object>) data : Collections.<String, Object>emptyMap();
    }

    @SuppressWarnings("unchecked")
    public List<Object> getDataAsList() {
        return data instanceof List ? (List<Object>) data : Collections.<Object>emptyList();
    }

    /** 응답 본문 원문(JSON 응답일 때). / Raw JSON body for JSON responses. */
    public String getRawBody() {
        return rawBody;
    }

    public boolean isBinary() {
        return bytes != null;
    }

    /** 파일 응답 바이트(JSON 응답이면 null). / File bytes, null for JSON responses. */
    public byte[] getBytes() {
        return bytes;
    }

    public String getContentType() {
        return contentType;
    }

    public String getFilename() {
        return filename;
    }

    /** 이 호출에 청구된 포인트(응답에 없으면 null). / Points charged, when reported. */
    public Double getCost() {
        return cost;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    /** 등기 작업 번호(없으면 null). / Registry job id, or null. */
    public String getJobId() {
        return jobId;
    }
}

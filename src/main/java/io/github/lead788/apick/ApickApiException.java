package io.github.lead788.apick;

/** 에이픽 API 호출 실패. / Raised when an APICK call fails. */
public class ApickApiException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final int status;
    private final String code;
    private final String serviceCode;
    private final Double retryAfter;
    private final String jobId;

    public ApickApiException(String message, int status, String code, String serviceCode, Double retryAfter, String jobId) {
        super(message);
        this.status = status;
        this.code = code == null ? "APICK_API_ERROR" : code;
        this.serviceCode = serviceCode;
        this.retryAfter = retryAfter;
        this.jobId = jobId;
    }

    public ApickApiException(String message, String code) {
        this(message, 0, code, null, null, null);
    }

    /** HTTP 상태 코드(네트워크 오류는 0). / HTTP status, 0 for network errors. */
    public int getStatus() {
        return status;
    }

    /** 클라이언트 오류 분류: APICK_API_ERROR, APICK_AUTH_ERROR, APICK_TIMEOUT, APICK_NETWORK_ERROR, APICK_INVALID_RESPONSE. */
    public String getCode() {
        return code;
    }

    /** 서버가 준 기계 판독 코드(없으면 null). / Machine-readable code from the service, or null. */
    public String getServiceCode() {
        return serviceCode;
    }

    /** Retry-After 초(없으면 null). / Retry-After in seconds, or null. */
    public Double getRetryAfter() {
        return retryAfter;
    }

    /** 접수된 작업 번호(없으면 null). / Job id when the service accepted a job, or null. */
    public String getJobId() {
        return jobId;
    }
}

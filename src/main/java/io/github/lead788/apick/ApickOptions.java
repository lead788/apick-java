package io.github.lead788.apick;

import java.net.http.HttpClient;
import java.time.Duration;

/** 클라이언트 설정. / Client options. */
public final class ApickOptions {
    final String apiKey;
    final String baseUrl;
    final Duration timeout;
    final HttpClient httpClient;

    private ApickOptions(Builder b) {
        this.apiKey = b.apiKey;
        this.baseUrl = b.baseUrl;
        this.timeout = b.timeout;
        this.httpClient = b.httpClient;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String apiKey;
        private String baseUrl;
        private Duration timeout;
        private HttpClient httpClient;

        /** API 키. 없으면 환경변수 APICK_API_KEY 를 읽습니다. / API key; falls back to APICK_API_KEY. */
        public Builder apiKey(String value) {
            this.apiKey = value;
            return this;
        }

        /** 기본 주소(HTTPS 만 허용). / Base URL, HTTPS only. */
        public Builder baseUrl(String value) {
            this.baseUrl = value;
            return this;
        }

        /** 호출당 제한 시간. 지정하지 않으면 서비스별 기본값. / Per-call timeout; defaults are per service. */
        public Builder timeout(Duration value) {
            this.timeout = value;
            return this;
        }

        /** 직접 만든 HttpClient(테스트·프록시용). / Custom HttpClient. */
        public Builder httpClient(HttpClient value) {
            this.httpClient = value;
            return this;
        }

        public ApickOptions build() {
            return new ApickOptions(this);
        }
    }
}

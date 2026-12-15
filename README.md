# apick-api (Java)

한국어 | [English](#english)

[에이픽(APICK)](https://apick.app) RESTful API를 자바에서 호출하는 클라이언트입니다. 사업자 조회, 본인·신분증 확인, OCR, 택배 조회, 부동산·등기, 웹 페이지 읽기·검색·크롤링, AI 도구 등 217개 서비스를 한 클래스로 부릅니다. 외부 라이브러리 없이 `java.net.http` 만 씁니다(Java 11+).

> API 키는 직접 발급받아 넣어야 합니다. 이 라이브러리는 키를 포함하지 않습니다. 키 발급: <https://apick.app>

## 설치

### Maven Central

```xml
<dependency>
  <groupId>io.github.lead788</groupId>
  <artifactId>apick-api</artifactId>
  <version>1.0.1</version>
</dependency>
```

Gradle:

```groovy
dependencies { implementation 'io.github.lead788:apick-api:1.0.1' }
```

### JitPack (대안, 계정 필요 없음)

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependency>
  <groupId>com.github.lead788</groupId>
  <artifactId>apick-java</artifactId>
  <version>1.0.1</version>
</dependency>
```

Gradle:

```groovy
repositories { maven { url 'https://jitpack.io' } }
dependencies { implementation 'com.github.lead788:apick-java:1.0.1' }
```

## 사용법

```java
import io.github.lead788.apick.*;
import java.util.Map;

ApickClient client = new ApickClient(System.getenv("APICK_API_KEY"));
// 또는 환경변수 APICK_API_KEY 만 설정하고 ApickClient.fromEnv()

ApickResult result = client.businessDetails(Map.of("b_no", "1234567890"));
System.out.println(result.getDataAsMap());
System.out.println("청구 포인트: " + result.getCost());
```

- 요청 값은 REST 필드 이름 그대로 `Map` 으로 넘깁니다. 중첩 `Map`·`List` 는 `a[b][0]` 형태로 펼쳐 보냅니다. 파일은 `ApickFile` 로 넘깁니다.
- 서비스 이름과 호출 규격은 `ApickClient.services()` 로 볼 수 있고, `client.call("서비스이름", params)` 로도 부를 수 있습니다.
- 파일을 돌려주는 서비스(PDF·이미지 등)는 `result.isBinary()` 가 참이며 `result.getBytes()`, `getFilename()`, `getContentType()` 을 씁니다.
- 같은 요청을 안전하게 다시 보내려면 `client.call(서비스, params, "멱등키")` 를 씁니다.

```java
ApickClient client = new ApickClient(ApickOptions.builder()
        .apiKey("내_키")
        .timeout(java.time.Duration.ofSeconds(60))
        .build());
```

## 오류

모든 실패는 `ApickApiException`(런타임 예외)입니다.

| 메서드 | 뜻 |
| --- | --- |
| `getStatus()` | HTTP 상태(네트워크 오류는 0) |
| `getCode()` | `APICK_API_ERROR`, `APICK_AUTH_ERROR`(401), `APICK_TIMEOUT`, `APICK_NETWORK_ERROR`, `APICK_INVALID_RESPONSE`, `APICK_PDF_PREPARING` |
| `getServiceCode()` | 서버가 준 기계 판독 코드(있을 때) |
| `getRetryAfter()` | 다시 시도하기까지 초(있을 때) |
| `getJobId()` | 접수된 작업 번호(있을 때) |

오류 메시지에서 API 키는 `***` 로 가려집니다.

## FAQ

- **키는 어디에 넣나요?** 생성자 인자나 환경변수 `APICK_API_KEY` 입니다. 코드·저장소에 키를 올리지 마세요.
- **HTTP 주소도 되나요?** 기본 주소는 HTTPS 만 허용합니다. 시험용으로 `localhost` 만 `http` 를 허용합니다. 리다이렉트는 따라가지 않습니다.
- **요금은?** 서비스마다 다르며 응답의 `getCost()` 로 확인합니다. 실패하면 차감되지 않습니다.
- **문제 제보:** [SECURITY.md](SECURITY.md) 와 저장소 이슈를 확인하세요.

## 개발

```bash
node tools/generate.js   # tools/services.json 에서 ApickClient·ApickServices 를 다시 만듭니다
mvn -B verify            # 시험 포함 빌드
```

라이선스: MIT

---

## English

A dependency-free Java 11+ client for the [APICK](https://apick.app) RESTful API (217 services: Korean business lookup, identity checks, OCR, parcel tracking, real estate, web reading/search/crawl, AI tools). It uses only `java.net.http`.

> You need your own API key. The library ships none. Get one at <https://apick.app>.

### Install

JitPack (no account needed):

```xml
<repositories><repository><id>jitpack.io</id><url>https://jitpack.io</url></repository></repositories>
<dependency>
  <groupId>com.github.lead788</groupId>
  <artifactId>apick-java</artifactId>
  <version>1.0.1</version>
</dependency>
```

Maven Central coordinates `io.github.lead788:apick-api` are prepared and become available once published.

### Use

```java
ApickClient client = new ApickClient(System.getenv("APICK_API_KEY"));
ApickResult result = client.businessDetails(Map.of("b_no", "1234567890"));
System.out.println(result.getDataAsMap());
```

- Pass request values as a `Map` using the REST field names. Nested maps/lists are flattened to `a[b][0]`. Use `ApickFile` for uploads.
- Services returning files (PDF, images) give `isBinary()` = true with `getBytes()`.
- `client.call(name, params, idempotencyKey)` makes retries safe.

### Errors

Failures throw `ApickApiException` with `getStatus()`, `getCode()` (`APICK_API_ERROR`, `APICK_AUTH_ERROR`, `APICK_TIMEOUT`, `APICK_NETWORK_ERROR`, `APICK_INVALID_RESPONSE`, `APICK_PDF_PREPARING`), `getServiceCode()`, `getRetryAfter()` and `getJobId()`. The API key is redacted from messages.

### FAQ

- Keys go in the constructor or `APICK_API_KEY`; never commit them.
- Only HTTPS base URLs are accepted (plain `http` only for `localhost` in tests); redirects are not followed.
- The charge per call is reported by `getCost()`; failed calls are not charged.

License: MIT

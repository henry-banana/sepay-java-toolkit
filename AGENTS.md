# AGENTS.md — sepay-java-toolkit

> File này định nghĩa rules bắt buộc cho AI agent làm việc trong repo `sepay-java-toolkit`.
> Đây là **Java SDK library** — Pure Java core + Spring Boot Starter.
> Đọc file này TRƯỚC KHI làm bất cứ việc gì.

---

## ⚠️ CRITICAL — Workflow bắt buộc

1. **Luôn trình bày kế hoạch trước** — liệt kê file sẽ tạo/sửa, chờ user xác nhận.
2. **Không tự sửa hàng loạt** khi chưa được phép.
3. **GATE bắt buộc:** `mvn clean test` phải XANH trước khi báo done.
4. **Repo này = Library** — KHÔNG có Spring Boot `main()` entrypoint ở module `sepay-core`.

---

## Project Identity

- **groupId:** `io.github.henry-banana`
- **artifactId root:** `sepay-java-toolkit`
- **version:** `0.1.0-SNAPSHOT`
- **Java:** 21
- **Spring Boot:** 3.3.x (chỉ ở `autoconfigure` + `starter` module, KHÔNG ở `core`)

---

## Module Structure (BẮT BUỘC giữ đúng)

```
sepay-java-toolkit/
├── pom.xml                            ← Parent POM, packaging=pom
├── sepay-core/                        ← PURE JAVA — KHÔNG Spring dependency
│   └── pom.xml
├── sepay-spring-boot-autoconfigure/   ← Spring auto-config beans
│   └── pom.xml
├── sepay-spring-boot-starter/         ← Aggregator POM only, KHÔNG có Java code
│   └── pom.xml
└── examples/
    └── sample-consumer/               ← Demo Spring Boot app dùng starter
```

---

## Package Convention

**Base package:** `com.github.henrybanana.sepay`

| Module | Package |
|---|---|
| `sepay-core` | `com.github.henrybanana.sepay.core.{model,security,util,exception}` |
| `sepay-spring-boot-autoconfigure` | `com.github.henrybanana.sepay.spring.autoconfigure` |
| `examples/sample-consumer` | `com.github.henrybanana.sepay.example` |

---

## Coding Rules

### ✅ PHẢI làm

```java
// Dùng Java records cho DTO/model (Java 21)
public record SepayWebhookPayload(Long id, String gateway, String code, ...) {}

// Constant-time comparison cho HMAC — chống timing attack
MessageDigest.isEqual(expected.getBytes(UTF_8), received.getBytes(UTF_8))

// Interface-first — impl có thể swap
public interface SepaySignatureVerifier {
    boolean verify(String rawBody, String sigHeader, String tsHeader, String secret);
}

// @ConditionalOnMissingBean cho auto-config — user override được
@Bean
@ConditionalOnMissingBean(SepaySignatureVerifier.class)
public SepaySignatureVerifier sepaySignatureVerifier(...) { ... }

// Mọi public API có Javadoc
```

### ❌ KHÔNG được làm

```java
// Dùng String.equals() để so sánh HMAC (timing attack)
expected.equals(received)  // ❌

// Spring dependency trong sepay-core
import org.springframework.*;  // ❌ trong sepay-core

// Hardcode secret/key bất kỳ đâu
String secret = "my-secret";  // ❌

// Log secret dù ở DEBUG
log.debug("secret={}", secret);  // ❌

// Log raw body nếu có PII
log.debug("body={}", rawBody);  // ❌

// Mutable state trong verifier
this.secret = secret;  // ❌ store secret trong field
```

---

## HMAC Signing Specification (SePay format)

```
signedPayload = timestamp + "." + rawBody
expected      = HMAC_SHA256(secret, signedPayload)  → hex lowercase
signatureHeader format: "sha256=<hex>"
```

**Lưu ý quan trọng:**
- `rawBody` = raw HTTP request body nguyên bản — KHÔNG trim, KHÔNG re-serialize
- `timestamp` = Unix seconds string từ `X-SePay-Timestamp` header
- Timestamp tolerance default: **300 giây** (configurable)
- Missing/null header → **return false** (KHÔNG throw, tránh timing leak)

---

## Security Rules (CRITICAL)

| Rule | Lý do |
|---|---|
| Dùng `MessageDigest.isEqual()` | Chống timing attack |
| Timestamp tolerance configurable | Không hardcode 300s |
| Missing header → `false` không throw | Exception = timing leak |
| KHÔNG log secret dù DEBUG | Secret leak |
| KHÔNG log raw body | PII leak |

---

## Test Requirements

### BẮT BUỘC — HmacSha256VerifierTest (7 cases tối thiểu)

```java
@Test void verify_whenValidSignature_thenReturnsTrue()
@Test void verify_whenWrongSecret_thenReturnsFalse()
@Test void verify_whenModifiedBody_thenReturnsFalse()
@Test void verify_whenTimestampExpired_thenReturnsFalse()
@Test void verify_whenTimestampTooFarFuture_thenReturnsFalse()
@Test void verify_whenMissingSignatureHeader_thenReturnsFalse()
@Test void verify_whenMissingTimestampHeader_thenReturnsFalse()
```

### BẮT BUỘC — ApiKeyVerifierTest (2 cases tối thiểu)

```java
@Test void verify_whenValidApiKey_thenReturnsTrue()
@Test void verify_whenInvalidApiKey_thenReturnsFalse()
```

### Test naming pattern
```
methodName_whenCondition_thenExpected
```

### Helper để tạo valid HMAC trong test
```java
private String computeHmac(String secret, String data) {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(secret.getBytes(UTF_8), "HmacSHA256"));
    return HexFormat.of().formatHex(mac.doFinal(data.getBytes(UTF_8)));
}

// Dùng trong test:
long ts = Instant.now().getEpochSecond();
String validSig = "sha256=" + computeHmac(secret, ts + "." + body);
```

---

## Build Commands

```bash
# Build + test tất cả modules
mvn clean install

# Test riêng module core
mvn clean test -pl sepay-core

# Test riêng autoconfigure
mvn clean test -pl sepay-spring-boot-autoconfigure

# Verify sample consumer compile
mvn -pl examples/sample-consumer compile -am

# Install không test (KHÔNG dùng khi báo done)
mvn install -DskipTests
```

---

## Spring Boot Starter Usage (target API)

Consumer app sử dụng starter như sau:

```xml
<!-- pom.xml -->
<dependency>
  <groupId>io.github.henry-banana</groupId>
  <artifactId>sepay-spring-boot-starter</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```

```yaml
# application.yml
sepay:
  webhook:
    enabled: true
    auth-mode: hmac-sha256      # hmac-sha256 | api-key | none
    secret: ${SEPAY_WEBHOOK_SECRET}
    timestamp-tolerance-seconds: 300
```

```java
// Implement interface này — Spring auto-wire
@Component
public class MyPaymentHandler implements SepayWebhookHandler {
    @Override
    public void handle(SepayNormalizedEvent event) {
        // event.paymentCode() → match với order
        // event.amount()      → validate số tiền
        // event.transferType() → chỉ xử lý "in"
    }
}
```

---

## Acceptance Criteria (GATE — báo done khi đủ)

```
✅ mvn clean test          → BUILD SUCCESS, 0 failures, 0 errors
✅ mvn clean install       → artifact available tại ~/.m2/repository/io/github/henry-banana/
✅ examples/sample-consumer: mvn compile → BUILD SUCCESS
✅ README.md có:
   - Quick Start (≥ 5 bước)
   - Maven dependency snippet
   - YAML config example
   - SepayWebhookHandler usage example
   - HMAC signing spec
✅ KHÔNG có secret/key hardcode trong bất kỳ file nào
✅ Mọi public interface/record có Javadoc
```

---

## Files KHÔNG được sửa khi chưa review kỹ

| File | Lý do |
|---|---|
| `SepaySignatureVerifier.java` (interface) | Public contract — đổi = breaking change |
| `SepayWebhookPayload.java` | JSON field names phải khớp SePay API thật |
| `SepayWebhookHandler.java` (interface) | Consumer API — đổi = breaking change |
| Parent `pom.xml` version | Đồng bộ với `sepay-webhook-gateway` |

---

## Tài liệu tham chiếu

- SePay Webhooks: https://developer.sepay.vn/vi/sepay-webhooks
- SePay Integration guide: https://developer.sepay.vn/vi/sepay-webhooks/tich-hop-webhook
- Implementation plan: `plan_sepay_sdk.md` trong brain agent session hiện tại

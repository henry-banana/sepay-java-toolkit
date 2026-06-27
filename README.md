# SePay Java Toolkit

Java 21 SDK and Spring Boot starter for verifying SePay webhooks safely.

This repo is a library. It does not run a gateway service, persist webhook events, retry deliveries, or update business payments. A consuming Spring Boot app owns the endpoint and business handler.

## Modules

```txt
sepay-java-toolkit/
├── sepay-core
├── sepay-spring-boot-autoconfigure
├── sepay-spring-boot-starter
└── examples/sample-consumer
```

- `sepay-core`: pure Java payload model, parser, mapper, HMAC/API key verifiers, and constant-time comparison.
- `sepay-spring-boot-autoconfigure`: Spring Boot properties, default beans, and `SepayWebhookService`.
- `sepay-spring-boot-starter`: dependency aggregator only.
- `examples/sample-consumer`: minimal Spring MVC app showing how to wire `/webhooks/sepay`.

## Quick Start

1. Install the toolkit into your local Maven repository:

```powershell
mvn clean install
```

2. Add the starter dependency to your Spring Boot app:

```xml
<dependency>
  <groupId>io.github.henry-banana</groupId>
  <artifactId>sepay-spring-boot-starter</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```

3. Configure SePay webhook verification:

```yaml
sepay:
  webhook:
    enabled: true
    auth-mode: hmac-sha256
    secret: ${SEPAY_WEBHOOK_SECRET}
    timestamp-tolerance-seconds: 300
```

4. Implement a business handler:

```java
@Component
public class TicketboxPaymentHandler implements SepayWebhookHandler {
    @Override
    public void handle(SepayNormalizedEvent event) {
        if (!"in".equalsIgnoreCase(event.transferType())) {
            return;
        }
        // Match event.paymentCode(), validate event.amount(), mark payment paid.
    }
}
```

5. Wire a controller that passes the raw request body unchanged:

```java
@RestController
public class SepayWebhookController {
    private final SepayWebhookService sepayWebhookService;

    public SepayWebhookController(SepayWebhookService sepayWebhookService) {
        this.sepayWebhookService = sepayWebhookService;
    }

    @PostMapping("/webhooks/sepay")
    public Map<String, Boolean> receive(@RequestBody String rawBody,
                                        @RequestHeader HttpHeaders headers) {
        sepayWebhookService.verifyAndHandle(rawBody, headers);
        return Map.of("success", true);
    }
}
```

## HMAC Signing Spec

SePay HMAC verification in this SDK uses:

```txt
signedPayload = timestamp + "." + rawBody
expected      = HMAC_SHA256(secret, signedPayload)
header        = X-SePay-Signature: sha256=<hex>
timestamp     = X-SePay-Timestamp: <unix_seconds>
```

Important: use the raw HTTP request body exactly as received. Do not trim it, parse it, or serialize it again before verifying the signature.

## Auth Modes

```yaml
sepay:
  webhook:
    auth-mode: hmac-sha256 # recommended
```

Supported values:

- `hmac-sha256`: verifies `X-SePay-Signature` and `X-SePay-Timestamp`.
- `api-key`: verifies `Authorization: Apikey <key>` using `sepay.webhook.api-key`.
- `none`: accepts all requests for local experiments only.

## Local Verification Commands

```powershell
$env:MAVEN_OPTS='-Xmx768m -XX:MaxMetaspaceSize=256m'
mvn -q -pl sepay-core test
mvn -q -pl sepay-spring-boot-autoconfigure -am test
mvn -q -pl examples/sample-consumer -am test
mvn -q clean test
mvn -q clean install
```

## Source Notes

- SePay integration requires a fast success ACK body like `{"success":true}` and webhook processing should use the raw request body for verification.
- SePay authentication supports HMAC-SHA256 and API key modes.
- Spring Boot 3 auto-configuration is registered with `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`.

Official references:

- [SePay webhook integration](https://developer.sepay.vn/en/sepay-webhooks/tich-hop-webhook)
- [SePay webhook authentication](https://developer.sepay.vn/en/sepay-webhooks/xac-thuc)
- [Spring Boot auto-configuration](https://docs.spring.io/spring-boot/reference/features/developing-auto-configuration.html)
- [Maven multi-module projects](https://maven.apache.org/guides/mini/guide-multiple-modules.html)

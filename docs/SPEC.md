# Spec: SePay Java Toolkit SDK v0.1

## Objective

Build a reusable Java 21 SDK for Spring Boot services that need to verify and handle SePay webhooks. The SDK must keep webhook security logic in a library while leaving business payment logic in the consuming application.

Success means a Spring Boot app can import `sepay-spring-boot-starter`, read the raw request body, verify HMAC or API key auth, parse the SePay payload, map it into a normalized event, and call a consumer-provided `SepayWebhookHandler`.

## Tech Stack

- Java 21, Maven multi-module build.
- `sepay-core`: pure Java with Jackson, no Spring dependency.
- `sepay-spring-boot-autoconfigure`: Spring Boot 3.3.x auto-configuration.
- `sepay-spring-boot-starter`: dependency aggregator only.
- `examples/sample-consumer`: small Spring Boot MVC app for integration tests and usage examples.

## Public API

- `SepayWebhookPayload`: record matching SePay webhook fields.
- `SepayNormalizedEvent`: internal normalized event for business handlers.
- `SepayTransferType`: enum for `in` and `out` transfer values.
- `SepaySignatureVerifier`: verifier interface with `verify(rawBody, signatureHeader, timestampHeader, secret)`.
- `HmacSha256Verifier`, `ApiKeyVerifier`, `NoOpVerifier`: v0.1 verifier implementations.
- `SepayWebhookParser` and `SepayEventMapper`: parse and normalize SePay payloads.
- `SepayWebhookHandler`: Spring consumer interface.
- `SepayWebhookService`: Spring service that verifies, parses, maps, and dispatches to `SepayWebhookHandler`.

## Security Contract

- HMAC signed payload format is `timestamp + "." + rawBody`.
- HMAC signature header format is `sha256=<lowercase hex>`.
- API key mode expects `Authorization: Apikey <key>`.
- Timestamp tolerance defaults to 300 seconds and is configurable.
- Missing or malformed verification input returns `false`.
- Raw request body must not be parsed, trimmed, or serialized before HMAC verification.
- Secrets and raw body must not be logged by SDK code.
- Signature comparison must use constant-time comparison.

## Commands

```powershell
$env:MAVEN_OPTS='-Xmx768m -XX:MaxMetaspaceSize=256m'
mvn -q -pl sepay-core test
mvn -q -pl sepay-spring-boot-autoconfigure -am test
mvn -q -pl examples/sample-consumer -am test
mvn -q clean test
mvn -q clean install
```

## Boundaries

- Always: keep `sepay-core` free of Spring imports, write tests for public behavior, and compile with Java release 21.
- Ask first: adding gateway runtime, persistence, retry workers, OAuth2, Maven Central publishing, or extra auth schemes.
- Never: log secrets, log raw webhook bodies, hardcode real credentials, or move business payment updates into the SDK.

## Success Criteria

- All planned modules compile and test.
- Sample consumer accepts a valid signed webhook and rejects a bad signature.
- README includes quick start, Maven dependency, YAML config, handler example, raw-body warning, HMAC signing spec, and local install command.
- Requirements traceability maps every v0.1 requirement to tests or documentation.

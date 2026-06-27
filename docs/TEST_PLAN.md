# Test Plan

## Unit Tests

Run:

```powershell
mvn -q -pl sepay-core test
```

Coverage:

- HMAC valid signature, wrong secret, modified body, expired timestamp, future timestamp, missing signature, missing timestamp, malformed timestamp, prefixed signature, and raw hex signature.
- API key valid, invalid, missing, and wrong prefix.
- Payload parse preserves `null` and empty payment codes.
- Mapper creates `eventId`, `provider`, `currency`, and safe transfer type values.

## Spring Auto-Configuration Tests

Run:

```powershell
mvn -q -pl sepay-spring-boot-autoconfigure -am test
```

Coverage:

- Default properties create HMAC verifier, parser, mapper, and service.
- User-defined verifier overrides default verifier.
- Disabled property prevents `SepayWebhookService` registration.

## Low-RAM Sample E2E

Run:

```powershell
mvn -q -pl examples/sample-consumer -am test
```

Coverage:

- MockMvc posts a valid signed webhook to `/webhooks/sepay`.
- Response is HTTP 200 with body `{"success":true}`.
- Handler receives normalized event.
- Bad signature returns HTTP 401 and handler remains untouched.

## Final Gates

Use a bounded heap to keep the run laptop-friendly:

```powershell
$env:MAVEN_OPTS='-Xmx768m -XX:MaxMetaspaceSize=256m'
mvn -q clean test
mvn -q clean install
```

Do not report completion without fresh successful output from these commands.

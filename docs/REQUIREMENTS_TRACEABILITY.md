# Requirements Traceability

| Requirement | Source | Evidence |
|---|---|---|
| Multi-module Maven SDK with core, autoconfigure, starter, and sample consumer | User plan, `AGENTS.md` | Parent POM module list; `mvn -q clean test` |
| `sepay-core` has no Spring dependency | `AGENTS.md` | `sepay-core/pom.xml`; compile succeeds without Spring dependency |
| Payload DTO preserves SePay field names | SePay integration docs, user plan | `SepayWebhookParserTest` |
| HMAC format is `timestamp + "." + rawBody` | SePay auth docs, `AGENTS.md` | `HmacSha256VerifierTest` |
| Signature accepts `sha256=<hex>` and raw hex | User test plan | `HmacSha256VerifierTest` |
| Missing or malformed verification inputs return false | `AGENTS.md`, security plan | `HmacSha256VerifierTest`, `ApiKeyVerifierTest` |
| Timestamp tolerance default is 300 seconds and configurable | User plan, `AGENTS.md` | `HmacSha256VerifierTest`, `SepayWebhookPropertiesTest` |
| API key mode expects `Authorization: Apikey <key>` | SePay auth docs, user plan | `ApiKeyVerifierTest` |
| Constant-time comparison for secrets/signatures | `AGENTS.md`, security plan | `ConstantTimeComparator` implementation and verifier tests |
| Spring beans back off when user provides their own bean | Spring Boot auto-config docs, user plan | `SepayAutoConfigurationTest` |
| Disabled property prevents SDK service registration | User test plan | `SepayAutoConfigurationTest` |
| Sample endpoint returns exactly `{"success":true}` on valid webhook | SePay integration docs, user plan | `SampleConsumerE2ETest` |
| Bad signature returns 401 and handler is not called | User test plan | `SampleConsumerE2ETest` |
| README documents quick start and usage | User plan, `AGENTS.md` | `README.md` review |


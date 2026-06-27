package com.github.henrybanana.sepay.spring.autoconfigure;

import com.github.henrybanana.sepay.core.model.SepayEventMapper;
import com.github.henrybanana.sepay.core.model.SepayWebhookParser;
import com.github.henrybanana.sepay.core.security.ApiKeyVerifier;
import com.github.henrybanana.sepay.core.security.HmacSha256Verifier;
import com.github.henrybanana.sepay.core.security.NoOpVerifier;
import com.github.henrybanana.sepay.core.security.SepaySignatureVerifier;
import java.util.List;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Spring Boot auto-configuration for the SePay Java toolkit.
 */
@AutoConfiguration
@EnableConfigurationProperties(SepayWebhookProperties.class)
@ConditionalOnProperty(name = "sepay.webhook.enabled", havingValue = "true", matchIfMissing = true)
public class SepayAutoConfiguration {

    /**
     * Creates the verifier selected by {@code sepay.webhook.auth-mode}.
     *
     * @param properties webhook properties
     * @return selected verifier
     */
    @Bean
    @ConditionalOnMissingBean
    public SepaySignatureVerifier sepaySignatureVerifier(SepayWebhookProperties properties) {
        return switch (properties.getAuthMode()) {
            case HMAC_SHA256 -> new HmacSha256Verifier(properties.getTimestampToleranceSeconds());
            case API_KEY -> new ApiKeyVerifier();
            case NONE -> new NoOpVerifier();
        };
    }

    /**
     * Creates the default SePay payload parser.
     *
     * @return payload parser
     */
    @Bean
    @ConditionalOnMissingBean
    public SepayWebhookParser sepayWebhookParser() {
        return SepayWebhookParser.createDefault();
    }

    /**
     * Creates the default SePay event mapper.
     *
     * @return event mapper
     */
    @Bean
    @ConditionalOnMissingBean
    public SepayEventMapper sepayEventMapper() {
        return new SepayEventMapper();
    }

    /**
     * Creates the Spring webhook service.
     *
     * @param properties webhook properties
     * @param verifier selected verifier
     * @param parser payload parser
     * @param mapper event mapper
     * @param handlers consumer handlers
     * @return webhook service
     */
    @Bean
    @ConditionalOnMissingBean
    public SepayWebhookService sepayWebhookService(
            SepayWebhookProperties properties,
            SepaySignatureVerifier verifier,
            SepayWebhookParser parser,
            SepayEventMapper mapper,
            List<SepayWebhookHandler> handlers) {
        return new SepayWebhookService(properties, verifier, parser, mapper, handlers);
    }
}

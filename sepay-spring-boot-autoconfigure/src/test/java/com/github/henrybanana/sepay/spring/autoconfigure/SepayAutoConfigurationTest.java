package com.github.henrybanana.sepay.spring.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.henrybanana.sepay.core.model.SepayEventMapper;
import com.github.henrybanana.sepay.core.model.SepayWebhookParser;
import com.github.henrybanana.sepay.core.security.HmacSha256Verifier;
import com.github.henrybanana.sepay.core.security.SepaySignatureVerifier;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class SepayAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SepayAutoConfiguration.class));

    @Test
    void autoConfiguration_whenDefaults_thenCreatesSdkBeans() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(SepayWebhookProperties.class);
            assertThat(context).hasSingleBean(SepaySignatureVerifier.class);
            assertThat(context.getBean(SepaySignatureVerifier.class)).isInstanceOf(HmacSha256Verifier.class);
            assertThat(context).hasSingleBean(SepayWebhookParser.class);
            assertThat(context).hasSingleBean(SepayEventMapper.class);
            assertThat(context).hasSingleBean(SepayWebhookService.class);
        });
    }

    @Test
    void autoConfiguration_whenUserDefinesVerifier_thenBacksOff() {
        SepaySignatureVerifier customVerifier = (rawBody, signatureHeader, timestampHeader, secret) -> true;

        contextRunner
                .withBean(SepaySignatureVerifier.class, () -> customVerifier)
                .run(context -> assertThat(context.getBean(SepaySignatureVerifier.class)).isSameAs(customVerifier));
    }

    @Test
    void autoConfiguration_whenDisabled_thenDoesNotCreateService() {
        contextRunner
                .withPropertyValues("sepay.webhook.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(SepayWebhookService.class));
    }

    @Test
    void properties_whenTimestampToleranceConfigured_thenBindsValue() {
        contextRunner
                .withPropertyValues("sepay.webhook.timestamp-tolerance-seconds=42")
                .run(context -> assertThat(context.getBean(SepayWebhookProperties.class)
                        .getTimestampToleranceSeconds()).isEqualTo(42));
    }
}

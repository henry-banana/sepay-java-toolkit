package com.github.henrybanana.sepay.spring.autoconfigure;

import com.github.henrybanana.sepay.core.model.SepayNormalizedEvent;

/**
 * Consumer business hook invoked after a SePay webhook is verified and normalized.
 */
@FunctionalInterface
public interface SepayWebhookHandler {

    /**
     * Handles a verified normalized SePay payment event.
     *
     * @param event normalized SePay payment event
     */
    void handle(SepayNormalizedEvent event);
}

package com.github.henrybanana.sepay.example;

import com.github.henrybanana.sepay.core.model.SepayNormalizedEvent;
import com.github.henrybanana.sepay.spring.autoconfigure.SepayWebhookHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Example business handler that stores incoming payment events.
 */
@Component
public class TicketboxPaymentHandler implements SepayWebhookHandler {

    private static final Logger log = LoggerFactory.getLogger(TicketboxPaymentHandler.class);

    private final InMemoryPaymentEventStore eventStore;

    /**
     * Creates the sample handler.
     *
     * @param eventStore sample event store
     */
    public TicketboxPaymentHandler(InMemoryPaymentEventStore eventStore) {
        this.eventStore = eventStore;
    }

    /**
     * Handles money-in events and ignores other transfer directions.
     *
     * @param event normalized SePay payment event
     */
    @Override
    public void handle(SepayNormalizedEvent event) {
        if (!"in".equalsIgnoreCase(event.transferType())) {
            return;
        }
        log.info("Received SePay payment event id={}, paymentCode={}, amount={}",
                event.eventId(),
                event.paymentCode(),
                event.amount());
        eventStore.add(event);
    }
}

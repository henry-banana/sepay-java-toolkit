package com.github.henrybanana.sepay.example;

import com.github.henrybanana.sepay.core.model.SepayNormalizedEvent;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

/**
 * Small in-memory store used only by the sample consumer.
 */
@Component
public class InMemoryPaymentEventStore {

    private final CopyOnWriteArrayList<SepayNormalizedEvent> events = new CopyOnWriteArrayList<>();

    /**
     * Stores a normalized payment event.
     *
     * @param event normalized SePay event
     */
    public void add(SepayNormalizedEvent event) {
        events.add(event);
    }

    /**
     * Returns stored events.
     *
     * @return immutable event snapshot
     */
    public List<SepayNormalizedEvent> events() {
        return List.copyOf(events);
    }

    /**
     * Clears stored sample events.
     */
    public void clear() {
        events.clear();
    }
}

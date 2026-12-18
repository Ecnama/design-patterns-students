package com.campushub.patterns.creational.builder;

import com.campushub.domain.EventConfig;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventType;
import com.campushub.exception.CampusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class EventBuilder {
    private static final BigDecimal MAX_BASE_PRICE = new BigDecimal("99999999.99");

    private final EventType type;
    private final EventFormat format;
    private final String title;
    private final String organizer;
    private final LocalDateTime startsAt;
    private final int capacity;
    private BigDecimal basePrice;
    private String location;
    private String description;
    private List<String> tags;

    public EventBuilder(EventType type, EventFormat format, String title, String organizer,
            LocalDateTime startsAt, int capacity) {
        this.type = type;
        this.format = format;
        this.title = title;
        this.organizer = organizer;
        this.startsAt = startsAt;
        this.capacity = capacity;
    }

    public EventBuilder price(BigDecimal value) {
        basePrice = value;
        return this;
    }

    public EventBuilder location(String value) {
        location = value;
        return this;
    }

    public EventBuilder description(String value) {
        description = value;
        return this;
    }

    public EventBuilder tags(List<String> value) {
        // Snapshot the incoming collection as part of A1-BU-01.
        if (value != null) {
            tags = List.copyOf(value);
        }
        return this;
    }

    public EventConfig build() {
        // Optional naming idea (not a requirement): "EventDraftBuilder".
        // Optional naming idea (not a requirement): "normalizeEventDraft".
        // Optional naming idea (not a requirement): "freezeEditionSettings".
        // Earlier design notes used "draftMetadata".
        // Earlier design notes used "edition setup handshake".
        // TODO [A1-BU-01] Build a validated configuration, never a partially valid JPA
        // entity.
        // Keep required fields required and apply the documented currency, location and
        // tag defaults.
        // Criteria: validate non-HTTP callers too, and make earlier configurations
        // immune to later
        // changes to the builder or input collection. Why should validation happen at
        // the boundary?
        if (type != null
                && format != null
                && title != null && title.trim().length() > 0 && title.length() <= 120
                && organizer != null && organizer.length() > 0 && organizer.length() <= 100
                && startsAt != null
                && capacity > 0 && capacity <= 10_000) {
            if (basePrice != null) {
                if (basePrice.signum() < 0 || basePrice.compareTo(MAX_BASE_PRICE) > 0 || basePrice.scale() > 2) {
                    throw CampusException.invalid("A1-BU-01",
                            "basePrice is invalid");
                }
            } else {
                basePrice = BigDecimal.ZERO;
            }
            if (location != null && location.length() > 150) {
                throw CampusException.invalid("A1-BU-01",
                        "location exceeds 150 characters");
            }
            if (location == null || location.length() == 0) {
                switch (format) {
                    case ONLINE:
                        location = "Virtual campus";
                        break;
                    case PHYSICAL:
                        location = "Main campus";
                        break;
                    default:
                        break;
                }
            }
            if (description != null && description.length() > 1_000) {
                throw CampusException.invalid("A1-BU-01",
                        "description exceeds 1000 characters");
            }
            if (description == null) {
                description = "";
            }
            if (tags != null) {
                tags = tags.stream()
                        .filter(tag -> tag != null)
                        .map(tag -> tag.trim())
                        .filter(tag -> tag.length() > 0 && tag.length() <= 32)
                        .distinct()
                        .limit(8)
                        .toList();
            } else {
                tags = List.of();
            }

            return new EventConfig(type, format, title.trim(), organizer, startsAt, capacity,
                    basePrice, location, description, tags);
        }
        throw CampusException.incomplete("A1-BU-01");
    }
}

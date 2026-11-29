package com.example.pocketpcworkshop.domain.model;

import java.util.Objects;

public final class ComponentAttribute {
    private final AttributeType type;
    private final String value;

    public ComponentAttribute(AttributeType type, String value) {
        this.type = Objects.requireNonNull(type);
        this.value = Objects.requireNonNull(value);
    }

    public AttributeType getType() { return type; }
    public String getValue() { return value; }
}

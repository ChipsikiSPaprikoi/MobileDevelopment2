package com.example.pocketpcworkshop.domain.orders;

import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import java.util.*;
public final class OrderIssue {
    public enum Code { RANK, BUDGET, RAM, STORAGE_CAPACITY, STORAGE_KIND, COMPONENT, LOCKED, UNAVAILABLE }
    private final Code code;
    private final List<String> values;
    private final ComponentCategory slot;
    public OrderIssue(Code code, String... values) { this(code,null,values); }
    public OrderIssue(Code code, ComponentCategory slot, String... values) {
        this.code = code; this.slot = slot; this.values = Collections.unmodifiableList(Arrays.asList(values.clone()));
    }
    public Code getCode() { return code; }
    public List<String> getValues() { return values; }
    public ComponentCategory getSlot() { return slot; }
}

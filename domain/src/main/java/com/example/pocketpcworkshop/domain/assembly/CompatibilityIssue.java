package com.example.pocketpcworkshop.domain.assembly;

import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import java.util.*;
public final class CompatibilityIssue {
    public enum Code {
        DATA_MISSING, CPU_SOCKET, CPU_SUPPORT, MEMORY_TYPE, MEMORY_FORM, MEMORY_CAPACITY, MEMORY_MODULES,
        PSU_POWER, GPU_POWER_CONNECTORS, COOLER_SOCKET, CASE_BOARD, CASE_GPU, CASE_COOLER,
        CASE_PSU, STORAGE_PORT, STORAGE_BAY, STORAGE_HEATSINK, FAN_MOUNT, RADIATOR_MOUNT, COOLER_CONNECTION
    }
    private final Code code;
    private final ComponentCategory replacement;
    private final List<String> values;
    public CompatibilityIssue(Code code, ComponentCategory replacement, String... values) {
        this.code = code; this.replacement = replacement;
        this.values = Collections.unmodifiableList(Arrays.asList(values.clone()));
    }
    public Code getCode() { return code; }
    public ComponentCategory getReplacement() { return replacement; }
    public List<String> getValues() { return values; }
}

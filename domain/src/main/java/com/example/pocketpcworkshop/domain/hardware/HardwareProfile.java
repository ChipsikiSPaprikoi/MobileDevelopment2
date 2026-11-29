package com.example.pocketpcworkshop.domain.hardware;

import java.util.*;
/** Machine-readable specifications in explicit units. No localized catalog strings are parsed at runtime. */
public final class HardwareProfile {
    public static final HardwareProfile UNKNOWN = new Builder().build();
    private final Map<Metric, Double> metrics;
    private final Map<Feature, Set<String>> features;
    private final List<RadiatorMount> mounts;
    private HardwareProfile(Builder builder) {
        metrics = Collections.unmodifiableMap(new EnumMap<>(builder.metrics));
        Map<Feature, Set<String>> copy = new EnumMap<>(Feature.class);
        builder.features.forEach((key, values) -> copy.put(key, Collections.unmodifiableSet(new HashSet<>(values))));
        features = Collections.unmodifiableMap(copy);
        mounts = Collections.unmodifiableList(new ArrayList<>(builder.mounts));
    }
    public boolean isKnown() { return !metrics.isEmpty() || !features.isEmpty(); }
    public boolean has(Metric key) { return metrics.containsKey(key); }
    public double number(Metric key) {
        Double value = metrics.get(key);
        if (value == null) throw new IllegalStateException("Missing hardware metric: " + key);
        return value;
    }
    public Set<String> values(Feature key) { return features.getOrDefault(key, Collections.emptySet()); }
    public boolean supports(Feature key, String value) { return values(key).contains(value); }
    public List<RadiatorMount> getMounts() { return mounts; }
    public Builder toBuilder() {
        Builder copy = new Builder();
        copy.metrics.putAll(metrics);
        features.forEach((key, values) -> copy.features.put(key, new HashSet<>(values)));
        copy.mounts.addAll(mounts); return copy;
    }
    public static final class Builder {
        private final EnumMap<Metric, Double> metrics = new EnumMap<>(Metric.class);
        private final EnumMap<Feature, Set<String>> features = new EnumMap<>(Feature.class);
        private final List<RadiatorMount> mounts = new ArrayList<>();
        public Builder number(Metric key, double value) {
            if (!Double.isFinite(value) || value < 0) throw new IllegalArgumentException("Invalid metric: " + key);
            metrics.put(key, value); return this;
        }
        public Builder feature(Feature key, String... values) {
            Set<String> entries = new HashSet<>();
            for (String value : values) {
                if (value == null || value.trim().isEmpty() || !entries.add(value)) throw new IllegalArgumentException("Invalid feature: " + key);
            }
            features.put(key, entries); return this;
        }
        public Builder mount(RadiatorMount mount) { mounts.add(Objects.requireNonNull(mount)); return this; }
        public HardwareProfile build() { return new HardwareProfile(this); }
    }
}

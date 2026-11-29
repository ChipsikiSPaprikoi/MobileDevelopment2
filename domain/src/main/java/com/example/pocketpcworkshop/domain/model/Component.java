package com.example.pocketpcworkshop.domain.model;

import com.example.pocketpcworkshop.domain.hardware.HardwareProfile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Immutable catalog entry. Unknown prices are absent, never treated as zero. */
public final class Component {
    private final HardwareProfile hardware;
    private final String id;
    private final ComponentCategory category;
    private final String name;
    private final String manufacturer;
    private final String summary;
    private final Rank rank;
    private final Long marketPrice;
    private final List<ComponentAttribute> specifications;
    private final List<ComponentAttribute> compatibility;

    public Component(String id, ComponentCategory category, String name, String manufacturer,
                     String summary, Rank rank, Long marketPrice,
                     List<ComponentAttribute> specifications, List<ComponentAttribute> compatibility) {
        this(id, category, name, manufacturer, summary, rank, marketPrice, specifications, compatibility, HardwareProfile.UNKNOWN);
    }

    public Component(String id, ComponentCategory category, String name, String manufacturer,
                     String summary, Rank rank, Long marketPrice, List<ComponentAttribute> specifications,
                     List<ComponentAttribute> compatibility, HardwareProfile hardware) {
        this.hardware = Objects.requireNonNull(hardware);
        this.id = Objects.requireNonNull(id);
        this.category = Objects.requireNonNull(category);
        this.name = Objects.requireNonNull(name);
        this.manufacturer = Objects.requireNonNull(manufacturer);
        this.summary = Objects.requireNonNull(summary);
        this.rank = Objects.requireNonNull(rank);
        this.marketPrice = marketPrice;
        this.specifications = Collections.unmodifiableList(new ArrayList<>(specifications));
        this.compatibility = Collections.unmodifiableList(new ArrayList<>(compatibility));
    }

    public HardwareProfile getHardware() { return hardware; }
    public String getId() { return id; }
    public ComponentCategory getCategory() { return category; }
    public String getName() { return name; }
    public String getManufacturer() { return manufacturer; }
    public String getSummary() { return summary; }
    public Rank getRank() { return rank; }
    public Long getMarketPrice() { return marketPrice; }
    public List<ComponentAttribute> getSpecifications() { return specifications; }
    public List<ComponentAttribute> getCompatibility() { return compatibility; }
}

package com.example.pocketpcworkshop.domain.hardware;

import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import java.util.*;
import static com.example.pocketpcworkshop.domain.hardware.Metric.*;
import static com.example.pocketpcworkshop.domain.hardware.Feature.*;
public final class HardwareRequirements {
    private HardwareRequirements() { }
    public static boolean complete(ComponentCategory category, HardwareProfile p) {
        if (!p.isKnown()) return false;
        Metric[] numbers; Feature[] features;
        switch (category) {
            case CPU: numbers = new Metric[]{CPU_BASE_W, CPU_PEAK_W}; features = new Feature[]{SOCKETS, MEMORY_TYPES}; break;
            case GPU: numbers = new Metric[]{GPU_W, GPU_RECOMMENDED_PSU_W, GPU_LENGTH_MM, GPU_THICKNESS_MM, GPU_6_PIN, GPU_8_PIN, GPU_ADAPTER_8_PIN_CABLES}; features = new Feature[]{}; break;
            case RAM: numbers = new Metric[]{RAM_GB, RAM_MODULES, RAM_HEIGHT_MM}; features = new Feature[]{MEMORY_TYPES, FORM_FACTORS}; break;
            case MOTHERBOARD: numbers = new Metric[]{MEMORY_SLOTS, MAX_MEMORY_GB, PCIE_X16_SLOTS, M2_NVME_SLOTS, M2_HEATSINKS, SATA_PORTS, USB2_HEADERS}; features = new Feature[]{SOCKETS, MEMORY_TYPES, MEMORY_FORM_FACTORS, FORM_FACTORS, SUPPORTED_CPU_IDS}; break;
            case STORAGE: numbers = new Metric[]{NEEDS_M2_HEATSINK, STORAGE_GB}; features = new Feature[]{STORAGE_INTERFACES, STORAGE_TYPES, FORM_FACTORS}; break;
            case PSU: numbers = new Metric[]{PSU_W, PSU_LENGTH_MM, PCIE_8_PIN_CONNECTORS, PCIE_8_PIN_CABLES, NATIVE_16_PIN_CABLES, SATA_POWER_CONNECTORS}; features = new Feature[]{FORM_FACTORS}; break;
            case CASE: numbers = new Metric[]{MAX_GPU_LENGTH_MM, MAX_COOLER_HEIGHT_MM, MAX_PSU_LENGTH_MM, CASE_SLOTS, DRIVE_25_BAYS, DRIVE_35_BAYS}; features = new Feature[]{SUPPORTED_BOARD_FORMS, PSU_FORMS, FAN_SIZES}; break;
            case COOLER:
                numbers = p.supports(COOLER_KIND, "AIO")
                        ? new Metric[]{COOLER_HEIGHT_MM, RAM_CLEARANCE_MM, FAN_RAISE_ALLOWED, NEEDS_USB2, NEEDS_SATA_POWER, RADIATOR_LENGTH_MM, RADIATOR_THICKNESS_MM, FAN_THICKNESS_MM}
                        : new Metric[]{COOLER_HEIGHT_MM, RAM_CLEARANCE_MM, FAN_RAISE_ALLOWED, NEEDS_USB2, NEEDS_SATA_POWER};
                features = new Feature[]{SOCKETS, COOLER_KIND}; break;
            default: numbers = new Metric[]{FAN_SIZE_MM}; features = new Feature[]{};
        }
        for (Metric key : numbers) if (!p.has(key)) return false;
        for (Feature key : features) if (p.values(key).isEmpty()) return false;
        return true;
    }
}

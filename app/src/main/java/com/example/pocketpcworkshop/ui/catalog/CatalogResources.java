package com.example.pocketpcworkshop.ui.catalog;

import android.content.Context;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.domain.model.AttributeType;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import java.text.NumberFormat;
import java.util.Locale;

/** Android presentation mapping; domain models do not depend on R or Context. */
public final class CatalogResources {
    private CatalogResources() { }

    @StringRes public static int categoryName(ComponentCategory category) {
        switch (category) {
            case CPU: return R.string.category_cpu;
            case GPU: return R.string.category_gpu;
            case RAM: return R.string.category_ram;
            case MOTHERBOARD: return R.string.category_motherboard;
            case STORAGE: return R.string.category_storage;
            case PSU: return R.string.category_psu;
            case CASE: return R.string.category_case;
            case COOLER: return R.string.category_cooler;
            case FAN: return R.string.category_fan;
            default: throw new IllegalArgumentException("Unknown category: " + category);
        }
    }

    @DrawableRes public static int categoryImage(ComponentCategory category) {
        switch (category) {
            case CPU: return R.drawable.component_cpu;
            case GPU: return R.drawable.component_gpu;
            case RAM: return R.drawable.component_ram;
            case MOTHERBOARD: return R.drawable.component_motherboard;
            case STORAGE: return R.drawable.component_storage;
            case PSU: return R.drawable.component_psu;
            case CASE: return R.drawable.component_case;
            case COOLER: return R.drawable.component_cooler;
            case FAN: return R.drawable.component_fan;
            default: throw new IllegalArgumentException("Unknown category: " + category);
        }
    }

    @StringRes public static int attributeName(AttributeType attribute) {
        switch (attribute) {
            case CORES_THREADS: return R.string.cores_threads;
            case CORES: return R.string.cores;
            case FREQUENCY: return R.string.frequency;
            case TDP: return R.string.tdp;
            case SOCKET: return R.string.socket;
            case MEMORY_TYPE: return R.string.memory_type;
            case VIDEO_MEMORY: return R.string.video_memory;
            case RAM_CAPACITY: return R.string.ram_capacity;
            case FORM_FACTOR: return R.string.form_factor;
            case STORAGE_CAPACITY: return R.string.storage_capacity;
            case POWER: return R.string.power;
            case FAN_SIZE: return R.string.fan_size;
            case BASE_POWER: return R.string.attribute_base_power;
            case BOOST_FREQUENCY: return R.string.attribute_boost_frequency;
            case CACHE: return R.string.attribute_cache;
            case CASE_TYPE: return R.string.attribute_case_type;
            case CHIPSET: return R.string.attribute_chipset;
            case CONTROL_CONNECTOR: return R.string.attribute_control_connector;
            case COOLER_HEIGHT: return R.string.attribute_cooler_height;
            case COOLER_TYPE: return R.string.attribute_cooler_type;
            case DIMENSIONS: return R.string.attribute_dimensions;
            case EFFICIENCY: return R.string.attribute_efficiency;
            case ENDURANCE: return R.string.attribute_endurance;
            case EXPANSION_SLOTS: return R.string.attribute_expansion_slots;
            case FAN_AIRFLOW: return R.string.attribute_fan_airflow;
            case FAN_MOUNT_SIZE: return R.string.attribute_fan_mount_size;
            case FAN_PRESSURE: return R.string.attribute_fan_pressure;
            case FAN_SPEED: return R.string.attribute_fan_speed;
            case HEATSINK_REQUIREMENT: return R.string.attribute_heatsink_requirement;
            case INTERFACE: return R.string.attribute_interface;
            case M2_SLOTS: return R.string.attribute_m2_slots;
            case MAX_COOLER_HEIGHT: return R.string.attribute_max_cooler_height;
            case MAX_GPU_LENGTH: return R.string.attribute_max_gpu_length;
            case MAX_MEMORY: return R.string.attribute_max_memory;
            case MAX_PSU_LENGTH: return R.string.attribute_max_psu_length;
            case MAX_TURBO_POWER: return R.string.attribute_max_turbo_power;
            case MEMORY_BUS: return R.string.attribute_memory_bus;
            case MEMORY_SLOTS: return R.string.attribute_memory_slots;
            case MODULAR: return R.string.attribute_modular;
            case NOISE_LEVEL: return R.string.attribute_noise_level;
            case PART_NUMBER: return R.string.attribute_part_number;
            case PCIE_SLOT: return R.string.attribute_pcie_slot;
            case POWER_CONNECTORS: return R.string.attribute_power_connectors;
            case PSU_FORM_FACTOR: return R.string.attribute_psu_form_factor;
            case PSU_LENGTH: return R.string.attribute_psu_length;
            case PUMP_SPEED: return R.string.attribute_pump_speed;
            case RADIATOR_DIMENSIONS: return R.string.attribute_radiator_dimensions;
            case RADIATOR_REQUIREMENT: return R.string.attribute_radiator_requirement;
            case RADIATOR_SIZE: return R.string.attribute_radiator_size;
            case RADIATOR_SUPPORT: return R.string.attribute_radiator_support;
            case RAM_MODULES: return R.string.attribute_ram_modules;
            case RAM_SPEED: return R.string.attribute_ram_speed;
            case RAM_TIMINGS: return R.string.attribute_ram_timings;
            case READ_SPEED: return R.string.attribute_read_speed;
            case RECOMMENDED_PSU: return R.string.attribute_recommended_psu;
            case ROTATION_SPEED: return R.string.attribute_rotation_speed;
            case SATA_PORTS: return R.string.attribute_sata_ports;
            case STORAGE_TYPE: return R.string.attribute_storage_type;
            case SUPPORTED_BOARDS: return R.string.attribute_supported_boards;
            case SUPPORTED_SOCKETS: return R.string.attribute_supported_sockets;
            case TRANSFER_RATE: return R.string.attribute_transfer_rate;
            case VOLTAGE: return R.string.attribute_voltage;
            case WRITE_SPEED: return R.string.attribute_write_speed;
            default: throw new IllegalArgumentException("Unknown attribute: " + attribute);
        }
    }

    public static String price(Context context, Long value) {
        if (value == null) return context.getString(R.string.value_unknown);
        String number = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(value);
        return context.getString(R.string.price_coins, number);
    }

    public static String subtitle(Context context, Component component) {
        String summary = context.getString(R.string.catalog_summary,
                component.getManufacturer(), component.getSummary());
        return component.getMarketPrice() == null ? summary : context.getString(
                R.string.catalog_summary, summary, price(context, component.getMarketPrice()));
    }
}

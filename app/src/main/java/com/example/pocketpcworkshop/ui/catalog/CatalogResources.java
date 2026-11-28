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

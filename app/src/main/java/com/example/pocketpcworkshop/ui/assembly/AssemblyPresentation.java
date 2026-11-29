package com.example.pocketpcworkshop.ui.assembly;

import android.content.Context;
import com.example.pocketpcworkshop.R;
import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import java.util.Locale;
public final class AssemblyPresentation {
    private AssemblyPresentation() { }
    public static int slotName(ComponentCategory slot) {
        return new int[]{R.string.slot_cpu, R.string.slot_gpu, R.string.slot_ram, R.string.slot_board, R.string.slot_storage,
                R.string.slot_psu, R.string.slot_case, R.string.slot_cooler, R.string.slot_fan}[slot.ordinal()];
    }
    public static int pickerTitle(ComponentCategory slot) {
        return new int[]{R.string.pick_cpu, R.string.pick_gpu, R.string.pick_ram, R.string.pick_board, R.string.pick_storage,
                R.string.pick_psu, R.string.pick_case, R.string.pick_cooler, R.string.pick_fan}[slot.ordinal()];
    }
    public static int replacement(ComponentCategory slot) {
        return new int[]{R.string.replace_cpu, R.string.replace_gpu, R.string.replace_ram, R.string.replace_board, R.string.replace_storage,
                R.string.replace_psu, R.string.replace_case, R.string.replace_cooler, R.string.replace_fan}[slot.ordinal()];
    }
    public static int detailLabel(ComponentCategory slot) {
        return new int[]{R.string.build_label_cpu, R.string.build_label_gpu, R.string.build_label_ram,
                R.string.build_label_board, R.string.slot_storage, R.string.build_label_psu,
                R.string.slot_case, R.string.build_label_cooler, R.string.build_label_fan}[slot.ordinal()];
    }
    public static int slotId(ComponentCategory slot) {
        return new int[]{R.id.slot_cpu, R.id.slot_gpu, R.id.slot_ram, R.id.slot_board, R.id.slot_storage,
                R.id.slot_psu, R.id.slot_case, R.id.slot_cooler, R.id.slot_fan}[slot.ordinal()];
    }
    public static String buildName(Context context, PcBuild build) {
        return context.getString(R.string.build_number, String.format(Locale.forLanguageTag("ru-RU"), "%02d", build.getNumber()));
    }
    public static int issueTitle(CompatibilityIssue issue) {
        switch (issue.getCode()) {
            case CPU_SOCKET: return R.string.issue_socket_title;
            case MEMORY_TYPE: case MEMORY_FORM: case MEMORY_CAPACITY: case MEMORY_MODULES: return R.string.issue_memory_title;
            case PSU_POWER: case GPU_POWER_CONNECTORS: return R.string.issue_power_title;
            case COOLER_SOCKET: case CASE_COOLER: case RADIATOR_MOUNT: return R.string.issue_cooler_title;
            default: return R.string.assembly_incompatible;
        }
    }
    public static String issue(Context context, CompatibilityIssue issue) {
        int resource;
        switch (issue.getCode()) {
            case CPU_SOCKET: resource = R.string.issue_cpu_socket; break;
            case CPU_SUPPORT: return context.getString(R.string.issue_cpu_support);
            case MEMORY_TYPE: resource = R.string.issue_memory_type; break;
            case MEMORY_FORM: return context.getString(R.string.issue_memory_form);
            case MEMORY_CAPACITY: resource = R.string.issue_memory_capacity; break;
            case MEMORY_MODULES: resource = R.string.issue_memory_modules; break;
            case PSU_POWER: resource = R.string.issue_psu_power; break;
            case GPU_POWER_CONNECTORS: return context.getString(R.string.issue_gpu_power);
            case COOLER_SOCKET: resource = R.string.issue_cooler_socket; break;
            case CASE_BOARD: resource = R.string.issue_case_board; break;
            case CASE_GPU: resource = R.string.issue_case_gpu; break;
            case CASE_COOLER: resource = R.string.issue_case_cooler; break;
            case CASE_PSU: resource = R.string.issue_case_psu; break;
            case STORAGE_PORT: resource = R.string.issue_storage_port; break;
            case STORAGE_BAY: resource = R.string.issue_storage_bay; break;
            case STORAGE_HEATSINK: return context.getString(R.string.issue_storage_heatsink);
            case FAN_MOUNT: resource = R.string.issue_fan; break;
            case RADIATOR_MOUNT: resource = R.string.issue_radiator; break;
            case COOLER_CONNECTION: resource = R.string.issue_cooler_connection; break;
            default: return context.getString(R.string.issue_missing_data);
        }
        return context.getString(resource, issue.getValues().toArray());
    }
}

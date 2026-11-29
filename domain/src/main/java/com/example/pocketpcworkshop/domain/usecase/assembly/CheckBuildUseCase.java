package com.example.pocketpcworkshop.domain.usecase.assembly;

import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.hardware.*;
import com.example.pocketpcworkshop.domain.model.*;
import java.util.*;
import static com.example.pocketpcworkshop.domain.hardware.Metric.*;
import static com.example.pocketpcworkshop.domain.hardware.Feature.*;
import static com.example.pocketpcworkshop.domain.model.ComponentCategory.*;
import static com.example.pocketpcworkshop.domain.assembly.CompatibilityIssue.Code.*;

/** Physical/electrical checks for stock settings, current BIOS and the supplied mounting kits/cables. */
public final class CheckBuildUseCase {
    public BuildCheck execute(Map<ComponentCategory, Component> parts) {
        if (parts.size() != ComponentCategory.values().length) return new BuildCheck(parts.size(), Collections.emptyList(), null);
        List<CompatibilityIssue> issues = new ArrayList<>();
        for (ComponentCategory slot : ComponentCategory.values()) {
            Component component = parts.get(slot);
            if (component == null || component.getCategory() != slot || !HardwareRequirements.complete(slot, component.getHardware()))
                issues.add(new CompatibilityIssue(DATA_MISSING, slot));
        }
        if (!issues.isEmpty()) return new BuildCheck(parts.size(), issues, null);
        try { check(parts, issues); }
        catch (IllegalStateException missingMetric) { issues.add(new CompatibilityIssue(DATA_MISSING, MOTHERBOARD)); }
        int total = 0;
        for (Component component : parts.values()) total += component.getRank().ordinal();
        Rank rank = Rank.values()[Math.round(total / 9f)];
        return new BuildCheck(parts.size(), issues, issues.isEmpty() ? rank : null);
    }
    private void check(Map<ComponentCategory, Component> parts, List<CompatibilityIssue> out) {
        HardwareProfile cpu = hw(parts, CPU), gpu = hw(parts, GPU), ram = hw(parts, RAM), board = hw(parts, MOTHERBOARD);
        HardwareProfile drive = hw(parts, STORAGE), psu = hw(parts, PSU), box = hw(parts, CASE), cooler = hw(parts, COOLER), fan = hw(parts, FAN);
        String socket = first(cpu, SOCKETS);
        if (!board.supports(SOCKETS, socket)) add(out, CPU_SOCKET, CPU, socket, first(board, SOCKETS));
        else if (!board.supports(SUPPORTED_CPU_IDS, parts.get(CPU).getId())) add(out, CPU_SUPPORT, CPU);
        if (!Collections.disjoint(cpu.values(MEMORY_TYPES), ram.values(MEMORY_TYPES))
                && !Collections.disjoint(board.values(MEMORY_TYPES), ram.values(MEMORY_TYPES))) {
            if (ram.number(RAM_GB) > board.number(MAX_MEMORY_GB)) add(out, MEMORY_CAPACITY, RAM, number(ram, RAM_GB), number(board, MAX_MEMORY_GB));
            if (ram.number(RAM_MODULES) > board.number(MEMORY_SLOTS)) add(out, MEMORY_MODULES, RAM, number(ram, RAM_MODULES), number(board, MEMORY_SLOTS));
        } else add(out, MEMORY_TYPE, RAM, first(ram, MEMORY_TYPES), first(board, MEMORY_TYPES));
        if (Collections.disjoint(board.values(MEMORY_FORM_FACTORS), ram.values(FORM_FACTORS))) add(out, MEMORY_FORM, RAM);

        // Manufacturer GPU minimum plus a conservative whole-system power budget; not CPU TDP alone.
        double required = Math.max(gpu.number(GPU_RECOMMENDED_PSU_W), Math.ceil((cpu.number(CPU_PEAK_W) + gpu.number(GPU_W) + 80) * 1.2));
        if (psu.number(PSU_W) < required) add(out, PSU_POWER, PSU, number(psu, PSU_W), format(required));
        double adapter = gpu.number(GPU_ADAPTER_8_PIN_CABLES);
        boolean gpuPower = adapter > 0
                ? psu.number(NATIVE_16_PIN_CABLES) >= 1 || psu.number(PCIE_8_PIN_CABLES) >= adapter
                : psu.number(PCIE_8_PIN_CONNECTORS) >= gpu.number(GPU_6_PIN) + gpu.number(GPU_8_PIN);
        if (!gpuPower) add(out, GPU_POWER_CONNECTORS, PSU);
        if (!cooler.supports(SOCKETS, socket)) add(out, COOLER_SOCKET, COOLER, socket);
        if (!box.values(SUPPORTED_BOARD_FORMS).contains(first(board, FORM_FACTORS))) add(out, CASE_BOARD, CASE, first(board, FORM_FACTORS));
        if (gpu.number(GPU_LENGTH_MM) > box.number(MAX_GPU_LENGTH_MM)
                || Math.ceil(gpu.number(GPU_THICKNESS_MM) / 20.32) > box.number(CASE_SLOTS)) add(out, CASE_GPU, GPU, number(gpu, GPU_LENGTH_MM), number(box, MAX_GPU_LENGTH_MM));
        if (Collections.disjoint(box.values(PSU_FORMS), psu.values(FORM_FACTORS)) || psu.number(PSU_LENGTH_MM) > box.number(MAX_PSU_LENGTH_MM))
            add(out, CASE_PSU, PSU, number(psu, PSU_LENGTH_MM), number(box, MAX_PSU_LENGTH_MM));
        if (board.number(PCIE_X16_SLOTS) < 1) add(out, CASE_BOARD, MOTHERBOARD, "PCIe x16");

        if (drive.supports(STORAGE_INTERFACES, "NVME")) {
            if (board.number(M2_NVME_SLOTS) < 1) add(out, STORAGE_PORT, STORAGE, "M.2 NVMe 2280");
            else if (drive.number(NEEDS_M2_HEATSINK) > 0 && board.number(M2_HEATSINKS) < 1) add(out, STORAGE_HEATSINK, STORAGE);
        } else {
            if (board.number(SATA_PORTS) < 1) add(out, STORAGE_PORT, STORAGE, "SATA");
            Metric bay = drive.supports(FORM_FACTORS, "2.5") ? DRIVE_25_BAYS : DRIVE_35_BAYS;
            if (box.number(bay) < 1) add(out, STORAGE_BAY, STORAGE, first(drive, FORM_FACTORS));
        }
        double sataRequired = (drive.supports(STORAGE_INTERFACES, "SATA") ? 1 : 0) + cooler.number(NEEDS_SATA_POWER);
        if (psu.number(SATA_POWER_CONNECTORS) < sataRequired) add(out, COOLER_CONNECTION, PSU, "SATA Power");
        if (cooler.number(NEEDS_USB2) > board.number(USB2_HEADERS)) add(out, COOLER_CONNECTION, COOLER, "USB 2.0");
        if (!box.supports(FAN_SIZES, format(fan.number(FAN_SIZE_MM)))) add(out, FAN_MOUNT, FAN, number(fan, FAN_SIZE_MM));

        if (cooler.supports(COOLER_KIND, "AIR")) {
            double height = cooler.number(COOLER_HEIGHT_MM);
            double extra = Math.max(0, ram.number(RAM_HEIGHT_MM) - cooler.number(RAM_CLEARANCE_MM));
            if (extra > 0 && cooler.number(FAN_RAISE_ALLOWED) > 0) height += extra;
            else if (extra > 0) add(out, CASE_COOLER, COOLER, number(ram, RAM_HEIGHT_MM), number(cooler, RAM_CLEARANCE_MM));
            if (height > box.number(MAX_COOLER_HEIGHT_MM)) add(out, CASE_COOLER, COOLER, format(height), number(box, MAX_COOLER_HEIGHT_MM));
        } else {
            boolean fits = false;
            for (RadiatorMount mount : box.getMounts()) {
                double stack = cooler.number(RADIATOR_THICKNESS_MM) + cooler.number(FAN_THICKNESS_MM);
                double gpuSpace = mount.getGpuClearance() - (mount.isFront() ? cooler.number(RADIATOR_THICKNESS_MM) : 0);
                if (cooler.number(RADIATOR_LENGTH_MM) <= mount.getMaxLength() && stack <= mount.getMaxStack()
                        && gpu.number(GPU_LENGTH_MM) <= gpuSpace && ram.number(RAM_HEIGHT_MM) <= mount.getRamClearance()) { fits = true; break; }
            }
            if (!fits) add(out, RADIATOR_MOUNT, COOLER, number(cooler, RADIATOR_LENGTH_MM));
        }
    }
    private HardwareProfile hw(Map<ComponentCategory, Component> parts, ComponentCategory slot) { return parts.get(slot).getHardware(); }
    private String first(HardwareProfile hardware, Feature key) {
        return hardware.values(key).stream().sorted().findFirst().orElseThrow(() -> new IllegalStateException("Missing feature: " + key));
    }
    private void add(List<CompatibilityIssue> out, CompatibilityIssue.Code code, ComponentCategory slot, String... values) { out.add(new CompatibilityIssue(code, slot, values)); }
    private static String number(HardwareProfile hardware, Metric metric) { return format(hardware.number(metric)); }
    private static String format(double number) { return number == Math.rint(number) ? Long.toString((long) number) : Double.toString(number); }
}

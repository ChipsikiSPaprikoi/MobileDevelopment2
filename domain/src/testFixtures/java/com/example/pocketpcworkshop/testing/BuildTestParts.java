package com.example.pocketpcworkshop.testing;

import com.example.pocketpcworkshop.domain.game.OwnedComponent;
import com.example.pocketpcworkshop.domain.hardware.*;
import com.example.pocketpcworkshop.domain.model.*;
import java.util.*;
import static com.example.pocketpcworkshop.domain.hardware.Metric.*;
import static com.example.pocketpcworkshop.domain.hardware.Feature.*;
public final class BuildTestParts {
    public static Map<ComponentCategory, Component> compatible() {
        Map<ComponentCategory, Component> result = new EnumMap<>(ComponentCategory.class);
        for (ComponentCategory slot : ComponentCategory.values()) {
            HardwareProfile.Builder p = new HardwareProfile.Builder();
            switch (slot) {
                case CPU: p.number(CPU_BASE_W,65).number(CPU_PEAK_W,88).feature(SOCKETS,"AM4").feature(MEMORY_TYPES,"DDR4"); break;
                case GPU: p.number(GPU_W,170).number(GPU_RECOMMENDED_PSU_W,550).number(GPU_LENGTH_MM,235).number(GPU_THICKNESS_MM,42)
                        .number(GPU_6_PIN,0).number(GPU_8_PIN,1).number(GPU_ADAPTER_8_PIN_CABLES,0); break;
                case RAM: p.number(RAM_GB,16).number(RAM_MODULES,2).number(RAM_HEIGHT_MM,34.1).feature(MEMORY_TYPES,"DDR4").feature(FORM_FACTORS,"DIMM"); break;
                case MOTHERBOARD: p.number(MEMORY_SLOTS,4).number(MAX_MEMORY_GB,128).number(PCIE_X16_SLOTS,1).number(M2_NVME_SLOTS,2)
                        .number(M2_HEATSINKS,1).number(SATA_PORTS,4).number(USB2_HEADERS,1).feature(SOCKETS,"AM4").feature(MEMORY_TYPES,"DDR4")
                        .feature(FORM_FACTORS,"MICRO_ATX").feature(MEMORY_FORM_FACTORS,"DIMM").feature(SUPPORTED_CPU_IDS,"test-cpu"); break;
                case STORAGE: p.number(NEEDS_M2_HEATSINK,0).number(STORAGE_GB,1000).feature(STORAGE_TYPES,"SSD").feature(STORAGE_INTERFACES,"NVME").feature(FORM_FACTORS,"M2_2280"); break;
                case PSU: p.number(PSU_W,650).number(PSU_LENGTH_MM,125).number(PCIE_8_PIN_CONNECTORS,2).number(PCIE_8_PIN_CABLES,1)
                        .number(NATIVE_16_PIN_CABLES,0).number(SATA_POWER_CONNECTORS,3).feature(FORM_FACTORS,"ATX"); break;
                case CASE: p.number(MAX_GPU_LENGTH_MM,320).number(MAX_COOLER_HEIGHT_MM,165).number(MAX_PSU_LENGTH_MM,160).number(CASE_SLOTS,4)
                        .number(DRIVE_25_BAYS,2).number(DRIVE_35_BAYS,2).feature(SUPPORTED_BOARD_FORMS,"MICRO_ATX","MINI_ITX")
                        .feature(PSU_FORMS,"ATX").feature(FAN_SIZES,"120","140"); break;
                case COOLER: p.number(COOLER_HEIGHT_MM,150).number(RAM_CLEARANCE_MM,100).number(FAN_RAISE_ALLOWED,0).number(NEEDS_USB2,0)
                        .number(NEEDS_SATA_POWER,0).feature(SOCKETS,"AM4","AM5","LGA1700").feature(COOLER_KIND,"AIR"); break;
                case FAN: p.number(FAN_SIZE_MM,120); break;
            }
            result.put(slot,component(slot,p.build(),Rank.B));
        }
        return result;
    }
    public static Component component(ComponentCategory slot, HardwareProfile hardware, Rank rank) {
        return new Component("test-"+slot.name().toLowerCase(Locale.ROOT),slot,slot.name(),"Test","Fixture",rank,1000L,
                Collections.emptyList(),Collections.emptyList(),hardware);
    }
    public static Component withProfile(Component original, HardwareProfile hardware) {
        return new Component(original.getId(),original.getCategory(),original.getName(),original.getManufacturer(),original.getSummary(),original.getRank(),
                original.getMarketPrice(),original.getSpecifications(),original.getCompatibility(),hardware);
    }
    public static Map<ComponentCategory, OwnedComponent> owned(Map<ComponentCategory, Component> parts) {
        Map<ComponentCategory,OwnedComponent> result = new EnumMap<>(ComponentCategory.class);
        parts.forEach((slot,item) -> result.put(slot,new OwnedComponent("instance-"+slot.name(),item,1000,1)));
        return result;
    }
}

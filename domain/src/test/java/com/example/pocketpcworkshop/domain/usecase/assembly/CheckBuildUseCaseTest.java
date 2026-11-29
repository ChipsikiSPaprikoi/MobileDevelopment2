package com.example.pocketpcworkshop.domain.usecase.assembly;

import com.example.pocketpcworkshop.domain.assembly.*;
import com.example.pocketpcworkshop.domain.hardware.*;
import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.testing.BuildTestParts;
import java.util.*;
import org.junit.*;
import static org.junit.Assert.*;
import static com.example.pocketpcworkshop.domain.model.ComponentCategory.*;
import static com.example.pocketpcworkshop.domain.hardware.Metric.*;
import static com.example.pocketpcworkshop.domain.hardware.Feature.*;
import static com.example.pocketpcworkshop.domain.assembly.CompatibilityIssue.Code.*;
public class CheckBuildUseCaseTest {
    private final CheckBuildUseCase check = new CheckBuildUseCase();
    private Map<ComponentCategory,Component> parts;
    @Before public void setup() { parts=BuildTestParts.compatible(); }
    private void metric(ComponentCategory slot, Metric key, double value) { profile(slot,parts.get(slot).getHardware().toBuilder().number(key,value).build()); }
    private void feature(ComponentCategory slot, Feature key, String... values) { profile(slot,parts.get(slot).getHardware().toBuilder().feature(key,values).build()); }
    private void profile(ComponentCategory slot, HardwareProfile hardware) { parts.put(slot,BuildTestParts.withProfile(parts.get(slot),hardware)); }
    private void issue(CompatibilityIssue.Code code, ComponentCategory replacement) {
        BuildCheck result=check.execute(parts); assertFalse(result.isCompatible());
        assertTrue(result.getIssues().stream().anyMatch(i -> i.getCode()==code && i.getReplacement()==replacement));
    }
    private void valid() { assertTrue(check.execute(parts).getIssues().toString(),check.execute(parts).isCompatible()); }
    @Test public void incompleteBuildIsNotReadyAndCompleteCompatibleBuildHasRank() {
        valid(); assertEquals(Rank.B,check.execute(parts).getRank());
        parts.remove(FAN); assertFalse(check.execute(parts).isComplete()); assertNull(check.execute(parts).getRank());
    }
    @Test public void matchingSocketStillRequiresCpuSupportList() {
        feature(MOTHERBOARD,SUPPORTED_CPU_IDS,"different-cpu"); issue(CPU_SUPPORT,CPU);
        feature(CPU,SOCKETS,"AM5"); issue(CPU_SOCKET,CPU);
    }
    @Test public void ramTypeCapacityAndKitModuleCountAreChecked() {
        feature(RAM,MEMORY_TYPES,"DDR5"); issue(MEMORY_TYPE,RAM);
        feature(RAM,MEMORY_TYPES,"DDR4"); metric(RAM,RAM_GB,256); issue(MEMORY_CAPACITY,RAM);
        metric(RAM,RAM_GB,128); metric(RAM,RAM_MODULES,4); valid();
        metric(RAM,RAM_MODULES,5); issue(MEMORY_MODULES,RAM);
    }
    @Test public void psuChecksGpuRecommendationAndCpuPeakPowerBudget() {
        metric(PSU,PSU_W,500); issue(PSU_POWER,PSU);
        metric(CPU,CPU_PEAK_W,253); metric(GPU,GPU_W,450); metric(GPU,GPU_RECOMMENDED_PSU_W,850);
        metric(PSU,PSU_W,850); issue(PSU_POWER,PSU);
        metric(PSU,PSU_W,1000); valid();
    }
    @Test public void laptopMemoryCannotBeUsedInDesktopDimmSlots() {
        feature(RAM,FORM_FACTORS,"SO_DIMM"); issue(MEMORY_FORM,RAM);
    }
    @Test public void gpuAdapterNeedsSeparateCablesOrNativeSixteenPin() {
        metric(GPU,GPU_ADAPTER_8_PIN_CABLES,2); metric(PSU,PCIE_8_PIN_CONNECTORS,4); issue(GPU_POWER_CONNECTORS,PSU);
        metric(PSU,PCIE_8_PIN_CABLES,2); valid();
        metric(GPU,GPU_ADAPTER_8_PIN_CABLES,4); metric(PSU,NATIVE_16_PIN_CABLES,1); valid();
        metric(GPU,GPU_ADAPTER_8_PIN_CABLES,0); metric(GPU,GPU_8_PIN,5); issue(GPU_POWER_CONNECTORS,PSU);
    }
    @Test public void coolerSocketAndRamRaisedFanHeightAreChecked() {
        feature(COOLER,SOCKETS,"LGA1700"); issue(COOLER_SOCKET,COOLER);
        feature(COOLER,SOCKETS,"AM4"); metric(COOLER,COOLER_HEIGHT_MM,168); metric(COOLER,RAM_CLEARANCE_MM,32); metric(COOLER,FAN_RAISE_ALLOWED,1);
        metric(CASE,MAX_COOLER_HEIGHT_MM,170); issue(CASE_COOLER,COOLER);
        metric(CASE,MAX_COOLER_HEIGHT_MM,171); valid();
        metric(RAM,RAM_HEIGHT_MM,32); metric(CASE,MAX_COOLER_HEIGHT_MM,168); valid();
    }
    @Test public void boardGpuThicknessAndPsuMustFitTheCase() {
        feature(MOTHERBOARD,FORM_FACTORS,"ATX"); issue(CASE_BOARD,CASE); feature(MOTHERBOARD,FORM_FACTORS,"MICRO_ATX");
        metric(GPU,GPU_LENGTH_MM,321); issue(CASE_GPU,GPU); metric(GPU,GPU_LENGTH_MM,320); valid();
        metric(GPU,GPU_THICKNESS_MM,90); issue(CASE_GPU,GPU); metric(GPU,GPU_THICKNESS_MM,42);
        metric(PSU,PSU_LENGTH_MM,161); issue(CASE_PSU,PSU);
    }
    @Test public void nvmeNeedsARealSlotAndRequiredHeatsinkButNotMatchingPcieGeneration() {
        metric(MOTHERBOARD,M2_NVME_SLOTS,0); issue(STORAGE_PORT,STORAGE);
        metric(MOTHERBOARD,M2_NVME_SLOTS,1); metric(STORAGE,NEEDS_M2_HEATSINK,1); metric(MOTHERBOARD,M2_HEATSINKS,0); issue(STORAGE_HEATSINK,STORAGE);
        metric(MOTHERBOARD,M2_HEATSINKS,1); valid();
    }
    @Test public void sataNeedsPortBayAndPowerAndFanNeedsMount() {
        feature(STORAGE,STORAGE_INTERFACES,"SATA"); feature(STORAGE,FORM_FACTORS,"3.5"); metric(CASE,DRIVE_35_BAYS,0); issue(STORAGE_BAY,STORAGE);
        metric(CASE,DRIVE_35_BAYS,1); metric(MOTHERBOARD,SATA_PORTS,0); issue(STORAGE_PORT,STORAGE);
        metric(MOTHERBOARD,SATA_PORTS,1); metric(PSU,SATA_POWER_CONNECTORS,0); issue(COOLER_CONNECTION,PSU);
        metric(PSU,SATA_POWER_CONNECTORS,1); metric(FAN,FAN_SIZE_MM,140); feature(CASE,FAN_SIZES,"120"); issue(FAN_MOUNT,FAN);
    }
    @Test public void radiatorStackAndSharedGpuSpaceAreConsideredTogether() {
        feature(COOLER,COOLER_KIND,"AIO"); metric(COOLER,RADIATOR_LENGTH_MM,360); metric(COOLER,RADIATOR_THICKNESS_MM,38); metric(COOLER,FAN_THICKNESS_MM,25);
        issue(RADIATOR_MOUNT,COOLER);
        profile(CASE,parts.get(CASE).getHardware().toBuilder().mount(new RadiatorMount("FRONT",360,63,320,100)).build());
        metric(GPU,GPU_LENGTH_MM,300); issue(RADIATOR_MOUNT,COOLER);
        metric(GPU,GPU_LENGTH_MM,282); valid();
        metric(GPU,GPU_LENGTH_MM,300);
        profile(CASE,parts.get(CASE).getHardware().toBuilder().mount(new RadiatorMount("TOP",360,65,320,100)).build()); valid();
    }
    @Test public void missingNumbersNeverSilentlyPassAndProfilesAreImmutable() {
        profile(COOLER,new HardwareProfile.Builder().feature(SOCKETS,"AM4").build()); issue(DATA_MISSING,COOLER);
        assertThrows(UnsupportedOperationException.class, () -> parts.get(CPU).getHardware().values(SOCKETS).add("AM5"));
        assertThrows(IllegalArgumentException.class, () -> new HardwareProfile.Builder().number(CPU_PEAK_W,Double.NaN));
    }
    @Test public void finalRankUsesRoundedAverageOfAllNineComponents() {
        for (ComponentCategory slot : ComponentCategory.values()) parts.put(slot,BuildTestParts.component(slot,parts.get(slot).getHardware(),Rank.S_PLUS));
        valid(); assertEquals(Rank.S_PLUS,check.execute(parts).getRank());
        parts.put(CASE,BuildTestParts.component(CASE,parts.get(CASE).getHardware(),Rank.C));
        parts.put(FAN,BuildTestParts.component(FAN,parts.get(FAN).getHardware(),Rank.C));
        assertEquals(Rank.S,check.execute(parts).getRank());
    }
}

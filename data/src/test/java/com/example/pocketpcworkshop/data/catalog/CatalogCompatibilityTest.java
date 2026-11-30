package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.hardware.HardwareRequirements;
import com.example.pocketpcworkshop.domain.usecase.assembly.CheckBuildUseCase;
import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.Assert.*;
public class CatalogCompatibilityTest {
    @Test public void allOneHundredEightyProfilesAreCompleteAndRealExampleBuildIsCompatible() throws Exception {
        try (InputStream input=getClass().getClassLoader().getResourceAsStream("catalog/components.json")) {
            assertNotNull(input);
            LocalCatalogRepository catalog=new LocalCatalogRepository(new CatalogJsonReader().read(new InputStreamReader(input,StandardCharsets.UTF_8)));
            for (ComponentCategory slot : catalog.getCategories()) for (Component part : catalog.getComponents(slot)) assertTrue(part.getId(),HardwareRequirements.complete(slot,part.getHardware()));
            String[] ids={"amd-ryzen-5-5600","msi-geforce-rtx-3060","kingston-fury-beast","msi-b550m-pro-vdh","wd-blue-sn570","corsair-cx650","deepcool-matrexx-40","deepcool-ag400","arctic-p12-pwm"};
            Map<ComponentCategory,Component> parts=new EnumMap<>(ComponentCategory.class);
            for (String id : ids) { Component part=catalog.findComponent(id); assertNotNull(part); parts.put(part.getCategory(),part); }
            assertTrue(new CheckBuildUseCase().execute(parts).isCompatible());
            assertEquals(Rank.B,new CheckBuildUseCase().execute(parts).getRank());
            parts.put(ComponentCategory.CPU,catalog.findComponent("intel-core-i5-12400f"));
            assertFalse(new CheckBuildUseCase().execute(parts).isCompatible());
        }
    }
}

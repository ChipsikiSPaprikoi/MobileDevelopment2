package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.domain.model.*;
import com.example.pocketpcworkshop.domain.usecase.assembly.CheckBuildUseCase;
import org.json.*;
import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.Assert.*;

public class CatalogCoverageTest {
    private String resource(String name) throws IOException {
        try (InputStream input=getClass().getClassLoader().getResourceAsStream(name)) {
            assertNotNull(name,input);
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            byte[] buffer=new byte[4096];int count;
            while((count=input.read(buffer))!=-1)bytes.write(buffer,0,count);
            return bytes.toString(StandardCharsets.UTF_8.name());
        }
    }
    @Test public void everyComponentHasACompleteCompatibleBuildUsingOnlyItsUnlockedRanks() throws Exception {
        LocalCatalogRepository catalog=new LocalCatalogRepository(LocalCatalogRepositoryTest.readPackagedCatalog());
        JSONArray examples=new JSONArray(resource("catalog/compatible-builds.json"));
        Set<String> covered=new HashSet<>();CheckBuildUseCase check=new CheckBuildUseCase();
        for(int index=0;index<examples.length();index++) {
            JSONObject example=examples.getJSONObject(index);String id=example.getString("componentId");
            Component target=catalog.findComponent(id);assertNotNull(id,target);assertTrue(covered.add(id));
            JSONObject selected=example.getJSONObject("parts");Map<ComponentCategory,Component> parts=new EnumMap<>(ComponentCategory.class);
            for(ComponentCategory slot:ComponentCategory.values()) {
                Component part=catalog.findComponent(selected.getString(slot.name()));assertNotNull(part);
                assertTrue(id+": requires a locked part "+part.getId(),part.getRank().ordinal()<=target.getRank().ordinal());
                assertEquals(slot,part.getCategory());parts.put(slot,part);
            }
            assertEquals(id,parts.get(target.getCategory()).getId());
            assertTrue(id+": "+check.execute(parts).getIssues(),check.execute(parts).isCompatible());
        }
        assertEquals(180,covered.size());
    }
    @Test public void legacyIdentifiersAndPriceBookMetadataRemainValid() throws Exception {
        LocalCatalogRepository catalog=new LocalCatalogRepository(LocalCatalogRepositoryTest.readPackagedCatalog());
        JSONArray oldIds=new JSONArray(resource("catalog/legacy-component-ids.json"));
        assertEquals(90,oldIds.length());
        for(int i=0;i<oldIds.length();i++)assertNotNull(oldIds.getString(i),catalog.findComponent(oldIds.getString(i)));
        JSONObject data=new JSONObject(resource("catalog/components.json"));
        assertEquals("PC coin",data.getJSONObject("pricing").getString("currency"));
        assertEquals(CatalogPriceBook.VERSION,Long.parseLong(data.getJSONObject("pricing").getString("referenceDate").replace("-","")));
        for(int i=0;i<data.getJSONArray("components").length();i++) {
            JSONObject row=data.getJSONArray("components").getJSONObject(i);
            assertEquals("RUB",row.getJSONObject("pricing").getString("referenceCurrency"));
            assertTrue(row.getJSONObject("pricing").getJSONArray("sources").length()>0);
            assertTrue(row.getJSONObject("pricing").getString("basis").matches("estimate|rounded_advertised"));
        }
    }
}

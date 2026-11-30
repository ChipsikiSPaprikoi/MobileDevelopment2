package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.model.Rank;
import org.junit.Test;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static org.junit.Assert.*;

public class LocalCatalogRepositoryTest {
    static List<Component> readPackagedCatalog() throws Exception {
        InputStream stream = LocalCatalogRepositoryTest.class.getResourceAsStream("/catalog/components.json");
        assertNotNull("Packaged catalog must be included in test resources", stream);
        try (InputStreamReader input = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return new CatalogJsonReader().read(input);
        }
    }

    @Test public void everyCategoryHasFourCompleteComponentsOfEveryRank() throws Exception {
        LocalCatalogRepository repository = new LocalCatalogRepository(readPackagedCatalog());
        Set<String> ids = new HashSet<>();
        assertEquals(9, repository.getCategories().size());
        for (ComponentCategory category : repository.getCategories()) {
            EnumMap<Rank, Integer> counts = new EnumMap<>(Rank.class);
            int previousRank = -1;
            for (Component component : repository.getComponents(category)) {
                assertEquals(category, component.getCategory());
                assertTrue(ids.add(component.getId()));
                assertSame(component, repository.findComponent(component.getId()));
                assertTrue(component.getMarketPrice() > 0);
                assertFalse(component.getSpecifications().isEmpty());
                assertFalse(component.getCompatibility().isEmpty());
                assertTrue(component.getRank().ordinal() >= previousRank);
                previousRank = component.getRank().ordinal();
                counts.merge(component.getRank(), 1, Integer::sum);
            }
            for (Rank rank : Rank.values()) assertEquals(category + ": " + rank, Integer.valueOf(4), counts.get(rank));
        }
        assertEquals(180, ids.size());
    }

    @Test public void originalCardIdentifiersStillResolve() throws Exception {
        LocalCatalogRepository repository = new LocalCatalogRepository(readPackagedCatalog());
        for (String id : new String[]{"amd-ryzen-5-5600", "amd-ryzen-5-5500", "intel-core-i5-12400f",
                "msi-geforce-rtx-3060", "kingston-fury-beast", "msi-b550m-pro-vdh", "wd-blue-sn570",
                "corsair-cx650", "deepcool-matrexx-40", "deepcool-ag400", "arctic-p12-pwm"}) {
            assertNotNull(id, repository.findComponent(id));
        }
        assertNull(repository.findComponent("missing-component"));
    }

    @Test public void screensCannotMutateTheSharedSnapshot() throws Exception {
        List<Component> entries = readPackagedCatalog();
        LocalCatalogRepository repository = new LocalCatalogRepository(entries);
        assertThrows(UnsupportedOperationException.class, () -> entries.clear());
        assertThrows(UnsupportedOperationException.class, () -> repository.getCategories().clear());
        assertThrows(UnsupportedOperationException.class, () -> repository.getComponents(ComponentCategory.CPU).clear());
        Component component = repository.findComponent("amd-ryzen-5-5600");
        assertThrows(UnsupportedOperationException.class, () -> component.getSpecifications().clear());
        assertThrows(UnsupportedOperationException.class, () -> component.getCompatibility().clear());
    }

    @Test public void repositoryRejectsAmbiguousIdentifiers() throws Exception {
        Component component = readPackagedCatalog().get(0);
        assertThrows(IllegalArgumentException.class,
                () -> new LocalCatalogRepository(java.util.Arrays.asList(component, component)));
    }
}

package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import org.junit.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

public class PreviewCatalogRepositoryTest {
    private final CatalogRepository repository = new PreviewCatalogRepository();

    @Test public void everyCategoryHasDistinctComponentsThatCanBeFoundById() {
        Set<String> ids = new HashSet<>();
        assertEquals(9, repository.getCategories().size());
        for (ComponentCategory category : repository.getCategories()) {
            assertFalse(repository.getComponents(category).isEmpty());
            for (Component component : repository.getComponents(category)) {
                assertEquals(category, component.getCategory());
                assertTrue("Duplicate ID: " + component.getId(), ids.add(component.getId()));
                assertSame(component, repository.findComponent(component.getId()));
            }
        }
        assertEquals(11, ids.size());
    }

    @Test public void unknownIdDoesNotReturnAnUnrelatedComponent() {
        assertNull(repository.findComponent("missing-component"));
    }

    @Test public void unspecifiedPricesRemainAbsent() {
        for (ComponentCategory category : repository.getCategories()) {
            for (Component component : repository.getComponents(category)) {
                if (category == ComponentCategory.CPU) assertTrue(component.getMarketPrice() > 0);
                else assertNull(component.getMarketPrice());
            }
        }
    }

    @Test public void screensCannotMutateTheSharedCatalogSnapshot() {
        assertThrows(UnsupportedOperationException.class, () -> repository.getCategories().clear());
        assertThrows(UnsupportedOperationException.class, () -> repository.getComponents(ComponentCategory.CPU).clear());
        Component component = repository.findComponent("amd-ryzen-5-5600");
        assertThrows(UnsupportedOperationException.class, () -> component.getSpecifications().clear());
        assertThrows(UnsupportedOperationException.class, () -> component.getCompatibility().clear());
    }
}

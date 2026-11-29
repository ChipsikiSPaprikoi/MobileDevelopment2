package com.example.pocketpcworkshop.ui.catalog;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.Observer;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.model.Rank;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import com.example.pocketpcworkshop.domain.usecase.GetCatalogCategoriesUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetCategoryComponentsUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetComponentUseCase;
import org.junit.Rule;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class CatalogViewModelTest {
    @Rule public InstantTaskExecutorRule executor = new InstantTaskExecutorRule();

    @Test public void recreatedViewReceivesCachedListWithoutRepeatingTheLoad() {
        TestRepository repository = new TestRepository();
        CatalogViewModel model = model(repository);
        List<List<Component>> firstValues = new ArrayList<>();
        Observer<List<Component>> firstView = firstValues::add;
        model.getComponents().observeForever(firstView);
        model.loadComponents(ComponentCategory.CPU);
        model.getComponents().removeObserver(firstView);

        List<List<Component>> restoredValues = new ArrayList<>();
        Observer<List<Component>> restoredView = restoredValues::add;
        model.getComponents().observeForever(restoredView);
        try {
            model.loadComponents(ComponentCategory.CPU);
            assertEquals(1, repository.listReads);
            assertEquals(1, restoredValues.size());
            assertSame(firstValues.get(0), restoredValues.get(0));
            assertSame(repository.cpu, restoredValues.get(0).get(0));
        } finally {
            model.getComponents().removeObserver(restoredView);
        }
    }

    @Test public void missingComponentClearsPreviousCardAndCanBeLoadedAgain() {
        TestRepository repository = new TestRepository();
        CatalogViewModel model = model(repository);
        List<Component> values = new ArrayList<>();
        Observer<Component> observer = values::add;
        model.getComponent().observeForever(observer);
        try {
            model.loadComponent("cpu");
            model.loadComponent("missing");
            model.loadComponent("missing");
            model.loadComponent("cpu");
            assertEquals(Arrays.asList(repository.cpu, null, repository.cpu), values);
        } finally {
            model.getComponent().removeObserver(observer);
        }
    }

    @Test public void differentScreensDoNotOverwriteEachOthersSelection() {
        TestRepository repository = new TestRepository();
        CatalogViewModel cpuScreen = model(repository);
        CatalogViewModel gpuScreen = model(repository);
        cpuScreen.loadComponents(ComponentCategory.CPU);
        gpuScreen.loadComponents(ComponentCategory.GPU);
        gpuScreen.loadComponent("gpu");
        assertSame(repository.cpu, cpuScreen.getComponents().getValue().get(0));
        assertSame(repository.gpu, gpuScreen.getComponents().getValue().get(0));
        assertNull(cpuScreen.getComponent().getValue());
    }

    private static CatalogViewModel model(CatalogRepository repository) {
        return new CatalogViewModel(new GetCatalogCategoriesUseCase(repository),
                new GetCategoryComponentsUseCase(repository), new GetComponentUseCase(repository));
    }

    private static final class TestRepository implements CatalogRepository {
        final Component cpu = component("cpu", ComponentCategory.CPU);
        final Component gpu = component("gpu", ComponentCategory.GPU);
        int listReads;

        @Override public List<ComponentCategory> getCategories() { return Arrays.asList(ComponentCategory.values()); }
        @Override public List<Component> getComponents(ComponentCategory category) {
            listReads++;
            return Collections.singletonList(category == ComponentCategory.CPU ? cpu : gpu);
        }
        @Override public Component findComponent(String id) {
            return "cpu".equals(id) ? cpu : "gpu".equals(id) ? gpu : null;
        }
        private static Component component(String id, ComponentCategory category) {
            return new Component(id, category, id, "Test", "Test", Rank.C, 100L,
                    Collections.emptyList(), Collections.emptyList());
        }
    }
}

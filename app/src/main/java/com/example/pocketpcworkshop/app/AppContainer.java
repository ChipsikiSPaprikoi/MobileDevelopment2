package com.example.pocketpcworkshop.app;

import android.content.Context;
import com.example.pocketpcworkshop.data.auth.FirebaseAuthRepositoryFactory;
import com.example.pocketpcworkshop.domain.repository.AuthRepository;
import com.example.pocketpcworkshop.domain.usecase.auth.RegisterUserUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.SignInUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.SignOutUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.ObserveSessionUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.GetCurrentUserUseCase;
import com.example.pocketpcworkshop.ui.session.SessionViewModelFactory;
import com.example.pocketpcworkshop.data.catalog.CatalogAssetDataSource;
import com.example.pocketpcworkshop.data.catalog.LocalCatalogRepository;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import com.example.pocketpcworkshop.domain.usecase.GetCatalogCategoriesUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetCategoryComponentsUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetComponentUseCase;
import java.io.IOException;

/** Application-level composition root; UI code does not construct data sources. */
public final class AppContainer {
    private final CatalogRepository catalogRepository;
    private final GetCatalogCategoriesUseCase getCatalogCategories;
    private final GetCategoryComponentsUseCase getCategoryComponents;
    private final GetComponentUseCase getComponent;

    private final RegisterUserUseCase registerUser;
    private final SignInUseCase signIn;
    private final SessionViewModelFactory sessionFactory;

    public AppContainer(Context context) {
        this(context, FirebaseAuthRepositoryFactory.create(context));
    }

    public AppContainer(Context context, AuthRepository authRepository) {
        try {
            catalogRepository = new LocalCatalogRepository(new CatalogAssetDataSource(context.getAssets()).load());
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load the packaged component catalog", e);
        }
        getCatalogCategories = new GetCatalogCategoriesUseCase(catalogRepository);
        getCategoryComponents = new GetCategoryComponentsUseCase(catalogRepository);
        getComponent = new GetComponentUseCase(catalogRepository);
        registerUser = new RegisterUserUseCase(authRepository);
        signIn = new SignInUseCase(authRepository);
        sessionFactory = new SessionViewModelFactory(new GetCurrentUserUseCase(authRepository),
                new ObserveSessionUseCase(authRepository), new SignOutUseCase(authRepository));
    }

    public RegisterUserUseCase getRegisterUserUseCase() { return registerUser; }
    public SignInUseCase getSignInUseCase() { return signIn; }
    public SessionViewModelFactory getSessionViewModelFactory() { return sessionFactory; }
    public CatalogRepository getCatalogRepository() { return catalogRepository; }
    public GetCatalogCategoriesUseCase getCatalogCategoriesUseCase() { return getCatalogCategories; }
    public GetCategoryComponentsUseCase getCategoryComponentsUseCase() { return getCategoryComponents; }
    public GetComponentUseCase getComponentUseCase() { return getComponent; }
}

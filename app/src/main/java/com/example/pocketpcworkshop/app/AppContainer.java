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
import com.example.pocketpcworkshop.data.catalog.CatalogRepositories;
import com.example.pocketpcworkshop.domain.usecase.LoadCatalogUseCase;
import com.example.pocketpcworkshop.data.catalog.LocalCatalogRepository;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import com.example.pocketpcworkshop.domain.usecase.GetCatalogCategoriesUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetCategoryComponentsUseCase;
import com.example.pocketpcworkshop.domain.usecase.GetComponentUseCase;
import java.io.IOException;
import java.util.Random;
import androidx.core.content.ContextCompat;
import com.example.pocketpcworkshop.data.game.RoomGameRepository;
import com.example.pocketpcworkshop.domain.repository.GameRepository;
import com.example.pocketpcworkshop.domain.usecase.game.*;
import com.example.pocketpcworkshop.ui.game.PlayerGameViewModelFactory;
import com.example.pocketpcworkshop.domain.usecase.assembly.*;

/** Application-level composition root; UI code does not construct data sources. */
public final class AppContainer {
    private final CatalogRepository catalogRepository;
    private final LoadCatalogUseCase loadCatalog;
    private final GetCatalogCategoriesUseCase getCatalogCategories;
    private final GetCategoryComponentsUseCase getCategoryComponents;
    private final GetComponentUseCase getComponent;

    private final RegisterUserUseCase registerUser;
    private final SignInUseCase signIn;
    private final SessionViewModelFactory sessionFactory;
    private final PlayerGameViewModelFactory gameFactory;
    public interface GameStorageFactory { GameRepository create(CatalogRepository catalog); }

    public AppContainer(Context context) {
        this(context, FirebaseAuthRepositoryFactory.create(context));
    }

    public AppContainer(Context context, AuthRepository authRepository) {
        this(context, authRepository, catalog -> RoomGameRepository.create(context, catalog), new Random(), CatalogRepositories.remote(context));
    }

    public AppContainer(Context context, AuthRepository authRepository, GameStorageFactory storage, Random random) {
        this(context,authRepository,storage,random,packagedCatalog(context));
    }

    private static CatalogRepository packagedCatalog(Context context) {
        try { return new LocalCatalogRepository(new CatalogAssetDataSource(context.getAssets()).load()); }
        catch (IOException error) { throw new IllegalStateException("Unable to load the packaged component catalog",error); }
    }

    private AppContainer(Context context, AuthRepository authRepository, GameStorageFactory storage, Random random, CatalogRepository catalog) {
        catalogRepository = catalog;
        loadCatalog = new LoadCatalogUseCase(catalog);
        getCatalogCategories = new GetCatalogCategoriesUseCase(catalogRepository);
        getCategoryComponents = new GetCategoryComponentsUseCase(catalogRepository);
        getComponent = new GetComponentUseCase(catalogRepository);
        GameRepository game = storage.create(catalogRepository);
        CheckBuildUseCase checkBuild = new CheckBuildUseCase();
        gameFactory = new PlayerGameViewModelFactory(new ObserveSessionUseCase(authRepository),
                new LoadPlayerUseCase(authRepository, game), new BuyComponentUseCase(authRepository, game),
                new GenerateMarketOfferUseCase(authRepository, catalogRepository, random), new SaveBuildUseCase(authRepository, game, checkBuild), checkBuild,
                new com.example.pocketpcworkshop.domain.usecase.orders.SellBuildUseCase(authRepository,game,
                        new com.example.pocketpcworkshop.domain.usecase.orders.CheckOrderUseCase()), ContextCompat.getMainExecutor(context));
        registerUser = new RegisterUserUseCase(authRepository);
        signIn = new SignInUseCase(authRepository);
        sessionFactory = new SessionViewModelFactory(new GetCurrentUserUseCase(authRepository),
                new ObserveSessionUseCase(authRepository), new SignOutUseCase(authRepository));
    }

    public PlayerGameViewModelFactory getPlayerGameViewModelFactory() { return gameFactory; }
    public RegisterUserUseCase getRegisterUserUseCase() { return registerUser; }
    public SignInUseCase getSignInUseCase() { return signIn; }
    public SessionViewModelFactory getSessionViewModelFactory() { return sessionFactory; }
    public LoadCatalogUseCase getLoadCatalogUseCase() { return loadCatalog; }
    public CatalogRepository getCatalogRepository() { return catalogRepository; }
    public GetCatalogCategoriesUseCase getCatalogCategoriesUseCase() { return getCatalogCategories; }
    public GetCategoryComponentsUseCase getCategoryComponentsUseCase() { return getCategoryComponents; }
    public GetComponentUseCase getComponentUseCase() { return getComponent; }
}

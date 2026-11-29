package com.example.pocketpcworkshop.ui.game;

import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import androidx.lifecycle.viewmodel.CreationExtras;
import com.example.pocketpcworkshop.domain.usecase.assembly.*;
import com.example.pocketpcworkshop.domain.usecase.auth.ObserveSessionUseCase;
import com.example.pocketpcworkshop.domain.usecase.game.*;
import java.util.concurrent.Executor;
public final class PlayerGameViewModelFactory implements ViewModelProvider.Factory {
    private final ObserveSessionUseCase observe;
    private final LoadPlayerUseCase load;
    private final BuyComponentUseCase buy;
    private final GenerateMarketOfferUseCase generate;
    private final Executor main;
    private final SaveBuildUseCase save;
    private final CheckBuildUseCase check;
    private final com.example.pocketpcworkshop.domain.usecase.orders.SellBuildUseCase sell;
    public PlayerGameViewModelFactory(ObserveSessionUseCase observe, LoadPlayerUseCase load,
            BuyComponentUseCase buy, GenerateMarketOfferUseCase generate, SaveBuildUseCase save, CheckBuildUseCase check, com.example.pocketpcworkshop.domain.usecase.orders.SellBuildUseCase sell, Executor main) {
        this.sell=sell;this.save = save; this.check = check;
        this.observe = observe; this.load = load; this.buy = buy; this.generate = generate; this.main = main;
    }
    @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass, @NonNull CreationExtras extras) {
        if (modelClass == PlayerGameViewModel.class) return modelClass.cast(new PlayerGameViewModel(observe, load, buy, generate, save, check, sell, main, SavedStateHandleSupport.createSavedStateHandle(extras)));
        throw new IllegalArgumentException("Unsupported ViewModel: " + modelClass.getName());
    }
}

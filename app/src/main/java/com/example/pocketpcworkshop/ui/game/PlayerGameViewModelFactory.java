package com.example.pocketpcworkshop.ui.game;

import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.example.pocketpcworkshop.domain.usecase.auth.ObserveSessionUseCase;
import com.example.pocketpcworkshop.domain.usecase.game.*;
import java.util.concurrent.Executor;
public final class PlayerGameViewModelFactory implements ViewModelProvider.Factory {
    private final ObserveSessionUseCase observe;
    private final LoadPlayerUseCase load;
    private final BuyComponentUseCase buy;
    private final GenerateMarketOfferUseCase generate;
    private final Executor main;
    public PlayerGameViewModelFactory(ObserveSessionUseCase observe, LoadPlayerUseCase load,
            BuyComponentUseCase buy, GenerateMarketOfferUseCase generate, Executor main) {
        this.observe = observe; this.load = load; this.buy = buy; this.generate = generate; this.main = main;
    }
    @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass == PlayerGameViewModel.class) return modelClass.cast(new PlayerGameViewModel(observe, load, buy, generate, main));
        throw new IllegalArgumentException("Unsupported ViewModel: " + modelClass.getName());
    }
}

package com.example.pocketpcworkshop.ui.session;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.pocketpcworkshop.domain.auth.AuthUser;
import com.example.pocketpcworkshop.domain.auth.SessionSubscription;
import com.example.pocketpcworkshop.domain.usecase.auth.GetCurrentUserUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.ObserveSessionUseCase;
import com.example.pocketpcworkshop.domain.usecase.auth.SignOutUseCase;

public final class SessionViewModel extends ViewModel {
    private final MutableLiveData<AuthUser> user;
    private final SessionSubscription subscription;
    private final SignOutUseCase signOut;
    public SessionViewModel(GetCurrentUserUseCase currentUser, ObserveSessionUseCase observe, SignOutUseCase signOut) {
        this.signOut = signOut;
        user = new MutableLiveData<>(currentUser.execute());
        subscription = observe.execute(user::postValue);
    }
    public LiveData<AuthUser> getUser() { return user; }
    public void signOut() { signOut.execute(); }
    @Override protected void onCleared() { subscription.close(); }
}

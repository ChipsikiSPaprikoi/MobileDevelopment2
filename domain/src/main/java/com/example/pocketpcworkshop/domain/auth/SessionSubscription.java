package com.example.pocketpcworkshop.domain.auth;

public interface SessionSubscription extends AutoCloseable {
    @Override void close();
}

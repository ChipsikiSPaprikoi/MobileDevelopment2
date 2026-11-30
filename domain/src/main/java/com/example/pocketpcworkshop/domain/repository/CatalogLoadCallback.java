package com.example.pocketpcworkshop.domain.repository;

/** Completion of catalog preparation; callbacks may arrive on a worker thread. */
public interface CatalogLoadCallback {
    void onLoaded();
    void onFailure();
}

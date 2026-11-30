package com.example.pocketpcworkshop.testing;
import androidx.room.Room;
import androidx.test.espresso.idling.CountingIdlingResource;
import com.example.pocketpcworkshop.app.AppContainer;
import com.example.pocketpcworkshop.app.PocketPcApplication;
import com.example.pocketpcworkshop.data.game.*;
import java.util.Random;
import java.util.concurrent.*;
public class TestPocketPcApplication extends PocketPcApplication {
    private final FakeAuthRepository auth = new FakeAuthRepository();
    public final CountingIdlingResource storageIdle = new CountingIdlingResource("Player storage");
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private PlayerDatabase gameDatabase;
    public int offerIndex;
    private com.example.pocketpcworkshop.domain.repository.ComponentRecognizer recognizer = new ImmediateComponentRecognizer();
    public void setRecognizer(com.example.pocketpcworkshop.domain.repository.ComponentRecognizer value) { recognizer = value; }
    @Override protected AppContainer createContainer() {
        return new AppContainer(this, auth, catalog -> {
            gameDatabase = Room.inMemoryDatabaseBuilder(this, PlayerDatabase.class).build();
            Executor tracked = task -> {
                storageIdle.increment();
                worker.execute(() -> { try { task.run(); } finally { storageIdle.decrement(); } });
            };
            return new RoomGameRepository(gameDatabase, catalog, tracked);
        }, new Random() { @Override public int nextInt(int bound) { return Math.floorMod(offerIndex, bound); } }, (image,callback) -> recognizer.recognize(image,callback));
    }
    public PlayerDatabase getGameDatabase() { return gameDatabase; }
    public FakeAuthRepository getAuth() { return auth; }
}

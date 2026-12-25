package com.oceans;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Owns every in-flight game.
 *
 * GameEngine holds mutable per-game state, so it cannot be a bean itself -- one shared
 * instance would mean every visitor playing the same game. Instead this service is the
 * singleton, and it hands out one engine per game id. The map is concurrent because
 * Tomcat serves requests from a pool of threads.
 *
 * Games live until DELETEd or until they go unused for games.idle-timeout. At most
 * games.max exist at once.
 */
@Service
public class GameManager {

    private static final class Entry {
        final GameEngine engine;
        volatile long lastUsed;

        Entry(GameEngine engine, long lastUsed) {
            this.engine = engine;
            this.lastUsed = lastUsed;
        }
    }

    private final Map<String, Entry> games = new ConcurrentHashMap<>();
    private final Object createLock = new Object();
    private final long idleTimeoutMs;
    private final int maxGames;
    private final Clock clock;

    @Autowired
    public GameManager(@Value("${games.idle-timeout}") Duration idleTimeout,
                       @Value("${games.max}") int maxGames) {
        this(idleTimeout, maxGames, Clock.systemUTC());
    }

    GameManager(Duration idleTimeout, int maxGames, Clock clock) {
        this.idleTimeoutMs = idleTimeout.toMillis();
        this.maxGames = maxGames;
        this.clock = clock;
    }

    /** Build and set up a game, then register it. Returns the id the client uses from here on. */
    public String createGame(GameConfig config) {
        GameEngine engine = new GameEngine();
        engine.setup(config);   // validates first -- a rejected config never lands in the map
        String id = UUID.randomUUID().toString();
        synchronized (createLock) {
            removeExpired();
            if (games.size() >= maxGames) {
                throw new TooManyGamesException(maxGames);
            }
            games.put(id, new Entry(engine, clock.millis()));
        }
        return id;
    }

    public <T> T withGame(String id, Function<GameEngine, T> action) {
        Entry entry = games.get(id);
        if (entry == null) {
            throw new GameNotFoundException(id);
        }
        synchronized (entry) {
            if (isExpired(entry)) {
                games.remove(id, entry);
            }
            if (games.get(id) != entry) {
                throw new GameNotFoundException(id);
            }
            entry.lastUsed = clock.millis();
            return action.apply(entry.engine);
        }
    }

    public void remove(String id) {
        games.remove(id);
    }

    private void removeExpired() {
        games.forEach((id, entry) -> {
            if (isExpired(entry)) {
                synchronized (entry) {
                    if (isExpired(entry)) {
                        games.remove(id, entry);
                    }
                }
            }
        });
    }

    private boolean isExpired(Entry entry) {
        return clock.millis() - entry.lastUsed >= idleTimeoutMs;
    }
}

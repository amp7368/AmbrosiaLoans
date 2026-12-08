package com.ambrosia.loans.database.system.init;

import com.ambrosia.loans.Ambrosia;
import com.ambrosia.loans.database.entity.client.ClientSearch;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

public class InitWarmQueryCache {

    private static final List<Runnable> IMPORTANT_QUERIES = new ArrayList<>();
    private static final int PREPARED_STATEMENT_CACHE_QUERIES = 5;

    public static void initQuery() {
        ClientSearch.initQuery();
        Ambrosia.get().runVirtualAsync(InitWarmQueryCache::repeatingRefreshCache);
    }

    public static void refreshCacheSoon() {
        int delay = new Random().nextInt(1500, 5000);
        Ambrosia.get().schedule(InitWarmQueryCache::refreshCache, delay);
    }

    private static void refreshCache() {
        for (Runnable query : IMPORTANT_QUERIES) {
            for (int i = 0; i < PREPARED_STATEMENT_CACHE_QUERIES; i++) {
                CompletableFuture.runAsync(query);
            }
        }
    }

    private static void repeatingRefreshCache() {
        refreshCache();
        Ambrosia.get().schedule(InitWarmQueryCache::repeatingRefreshCache, Duration.ofDays(1));
    }

    public static void addQueryToCaching(Runnable queryToCache) {
        IMPORTANT_QUERIES.add(queryToCache);
    }
}

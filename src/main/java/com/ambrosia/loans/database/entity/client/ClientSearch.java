package com.ambrosia.loans.database.entity.client;

import com.ambrosia.loans.database.entity.client.query.QDClient;
import com.ambrosia.loans.database.entity.client.username.ClientDiscordDetails;
import com.ambrosia.loans.database.entity.client.username.ClientMinecraftDetails;
import com.ambrosia.loans.database.entity.client.username.DNameHistory;
import com.ambrosia.loans.database.system.prepared_query.PreparedQuery;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import me.xdrop.fuzzywuzzy.FuzzySearch;

public class ClientSearch {

    private static PreparedQuery<DClient, List<DClient>> query;
    private final String match;

    public ClientSearch(String match) {
        this.match = match;
    }

    public static List<DClient> autoComplete(String match, int maxChoices) {
        return query.execute(match, match, maxChoices);
    }

    public static void initQuery() {
        String nativeSql = """
            WITH name_scores AS (SELECT client_id,
                                        similarity(?, name)       AS full_similarity,
                                        word_similarity(?, name)  AS partial_similarity,
                                        CURRENT_DATE - last_used::date AS days_since_use
                                 FROM name_history
                                 WHERE name IS NOT NULL),
                 best_matches AS (SELECT client_id,
                                         MAX(GREATEST(
                                                     full_similarity,
                                                     (full_similarity + partial_similarity) / 2.0
                                             ) / (
                                                 8.0 + CASE
                                                           WHEN days_since_use > 14
                                                               THEN days_since_use / 365.0
                                                           ELSE 0
                                                     END
                                                 )
                                         ) AS score
                                  FROM name_scores
                                  GROUP BY client_id)
            SELECT c.*
            FROM best_matches AS m
                     JOIN client AS c ON c.id = m.client_id
            WHERE m.score > 0
            ORDER BY m.score DESC,
                     UPPER(c.display_name),
                     UPPER(c.minecraft_username),
                     UPPER(c.discord_username)
            LIMIT ?;
            """;

        query = PreparedQuery.builder(DClient.class, nativeSql)
            .bindParameters("apple", "apple")
            .setFindList();
    }

    @Deprecated
    public List<DClient> matchAll() {
        Stream<DClient> clients = new QDClient()
            .fetch("nameHistory")
            .setUseQueryCache(true)
            .setUnmodifiable(true)
            .findStream();

        return clients.parallel()
            .map(this::matchClient)
            .sorted(Comparator.comparing(ClientName::score).reversed())
            .map(ClientName::getClient)
            .toList();
    }

    @Deprecated
    private ClientName matchClient(DClient client) {
        String displayName = client.getDisplayName();
        String minecraft = client.getMinecraft(ClientMinecraftDetails::getUsername);
        ClientDiscordDetails discordDetails = client.getDiscord(false);
        String discord = discordDetails == null ? null : discordDetails.getUsername();

        List<String> names = Stream.concat(
                client.getNameHistory().stream()
                    .map(DNameHistory::getName)
                    .filter(Objects::nonNull),
                Stream.of(displayName, discord, minecraft)
            ).filter(Objects::nonNull)
            .toList();

        return new ClientName(client, names).match(match);
    }

    @Deprecated
    private static class ClientName {

        private final List<String> names;
        private final DClient client;
        private int score;

        private ClientName(DClient client, List<String> names) {
            this.client = client;
            this.names = names;
        }

        protected ClientName match(String match) {
            String matchLower = match.toLowerCase();
            for (String name : names) {
                int score = FuzzySearch.partialRatio(matchLower, name.toLowerCase());
                if (score > this.score)
                    this.score = score;
            }
            return this;
        }

        protected int score() {
            return this.score;
        }

        public DClient getClient() {
            return this.client;
        }
    }
}

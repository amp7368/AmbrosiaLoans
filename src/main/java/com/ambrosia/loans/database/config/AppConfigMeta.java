package com.ambrosia.loans.database.config;

import apple.utilities.util.Pretty;
import com.ambrosia.loans.Ambrosia;
import com.ambrosia.loans.database.config.ConfigApi.ConfigQueryApi;
import com.ambrosia.loans.database.config.model.DConfig;
import com.ambrosia.loans.database.config.model.DConfigType;
import com.ambrosia.loans.database.entity.actor.UserActor;
import com.ambrosia.loans.discord.system.log.DiscordLog;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.dv8tion.jda.api.entities.MessageEmbed;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AppConfigMeta<T> {

    private final Class<T> type;
    private final Supplier<Object> createConfig;
    private final String onCreateUpdateMsg;
    private final String onCreateDiscordMsgReference;
    private final String configTypeName;
    private final String configTypeDescription;
    private Long configTypeId;

    public AppConfigMeta(
        Class<T> type, Supplier<Object> createConfig,
        String onCreateUpdateMsg, String onCreateDiscordMsgReference,
        String configTypeName, String configTypeDescription
    ) {
        this.type = type;
        this.createConfig = createConfig;
        this.onCreateUpdateMsg = onCreateUpdateMsg;
        this.onCreateDiscordMsgReference = onCreateDiscordMsgReference;
        this.configTypeName = configTypeName;
        this.configTypeDescription = configTypeDescription;
    }

    public Class<T> type() {
        return type;
    }

    public Object createConfigData() {
        return createConfig.get();
    }

    public String onCreateUpdateMsg() {
        return onCreateUpdateMsg;
    }

    public String onCreateDiscordMsgReference() {
        return onCreateDiscordMsgReference;
    }

    public String configTypeName() {
        return configTypeName;
    }

    public String configTypeDescription() {
        return configTypeDescription;
    }

    public Long configTypeId() {
        return configTypeId;
    }

    public void setConfigTypeId(long configTypeId) {
        this.configTypeId = configTypeId;
    }

    public void logCreateType(UserActor actor) {
        List<String> allConfigNames = ConfigQueryApi.listConfigTypeNames();

        String header = "Creating new Config Type";

        String name = "Name: " + configTypeName;
        String desc = "Description: " + configTypeDescription;
        String allConfigNamesHeader = "All Config Names:";
        List<String> points = List.of(name, desc, allConfigNamesHeader);

        String allConfigNamesPoints = buildPoints(1, allConfigNames).trim();
        List<String> newNameBold = List.of("**%s**".formatted(name));
        String newConfig = buildPoints(1, newNameBold).trim();
        String bodyFooter = allConfigNamesPoints + "\n" + newConfig;

        log(actor, header, points, bodyFooter, "");
    }

    public void logUpdateType(UserActor actor, DConfigType oldConfigType) {
        List<String> changes = new ArrayList<>();
        if (!configTypeName.equals(oldConfigType.getName())) {
            changes.add(change("name", oldConfigType.getName(), configTypeName));
        } else if (!configTypeDescription.equals(oldConfigType.getDescription())) {
            changes.add(change("description", oldConfigType.getDescription(), configTypeDescription));
        }
        // delay here is a hack to make logUpdateType to be logged after logCreateConfig most of the time.
        // It's unimportant for it to be perfectly accurate.
        log(actor, "Updating config file:", changes, "", "", Duration.ofSeconds(3));
    }

    public void logCreateConfig(UserActor actor, DConfig config) {
        List<String> points = List.of("Contents: ...");
        String comments = comments(actor, config);
        log(actor, "Populating config file contents:", points, "", comments);
    }

    public void logSchemaUpdate(UserActor actor, DConfig config) {
        List<String> points = List.of("Contents: ...");
        String comments = comments(actor, config);
        log(actor, "Updating schema:", points, "", comments);
    }

    public void logUpdate(UserActor actor, DConfig config) {
        List<String> points = List.of("Contents: ...");
        String comments = comments(actor, config);
        log(actor, "Updating config file contents:", points, "", comments);
    }

    private void log(UserActor actor, String header, List<String> points, String bodyFooter, String comments) {
        log(actor, header, points, bodyFooter, comments, null);
    }

    private void log(UserActor actor, String header, List<String> points, String bodyFooter, String comments,
        @Nullable Duration delay) {
        String body = buildPoints(0, points);

        int lengthRemainingForBody = MessageEmbed.DESCRIPTION_MAX_LENGTH;
        lengthRemainingForBody -= header.length() - bodyFooter.length() - comments.length();
        lengthRemainingForBody -= 4;
        body = Pretty.truncate(body, lengthRemainingForBody);

        String msg = String.join("\n", header, body, bodyFooter, "", comments)
            .trim().replaceAll("\n\n\n+", "\n");

        Runnable log = () -> DiscordLog.configFile(actor, this.configTypeName, msg);
        if (delay == null) log.run();
        else Ambrosia.get().schedule(log, delay);
    }

    @NotNull
    private String change(String field, String oldVal, String newVal) {
        return "Changing %s %s => %s".formatted(field, oldVal, newVal);
    }

    private @NotNull String buildPoints(int indent, List<String> points) {
        StringBuilder msg = new StringBuilder();
        msg.append('\n');
        for (String point : points) {
            msg.append("  ".repeat(indent))
                .append("- ")
                .append(point)
                .append('\n');
        }
        return msg.toString();
    }

    private String comments(UserActor actor, DConfig config) {
        String systemComment = config.getSystemComment();
        StringBuilder commentSection = new StringBuilder();
        if (systemComment != null) {
            commentSection.append(systemComment);
            commentSection.append("\n");
        }

        String userComment = config.getUserComment();
        if (userComment != null) {
            String actorName = actor.getName();
            if (actorName != null) commentSection.append("%s: ".formatted(actorName));
            commentSection.append(userComment);
            commentSection.append("\n");
        }

        String discordMsgReference = config.getDiscordMsgReference();
        if (discordMsgReference != null) {
            commentSection.append("Reference(s): ").append(discordMsgReference);
            commentSection.append("\n");
        }
        return commentSection.toString().trim();
    }
}

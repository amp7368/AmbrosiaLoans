package com.ambrosia.loans.database.config;

import com.ambrosia.loans.discord.system.theme.AmbrosiaAssets.AmbrosiaEmoji;

public enum ConfigMessage {
    // ConfigUpdateType messages
    CREATE("Create initial config version."),
    SCHEMA_UPDATE("Schema Updated. Data updating on startup during initial deserialization implies schema change."),
    // update messages
    ADD_TODO_ITEM("Adding TODO task"),
    MARK_COMPLETED("Marking TODO task as COMPLETED " + AmbrosiaEmoji.STATUS_COMPLETE),
    MARK_INCOMPLETED("Marking TODO task as UNCOMPLETED " + AmbrosiaEmoji.STATUS_OFFLINE);

    private final String comment;

    ConfigMessage(String comment) {
        this.comment = comment;
    }

    public String getComment() {
        return comment;
    }
}

package com.ambrosia.loans.database.config;

public enum ConfigMessage {
    // ConfigUpdateType messages
    CREATE("Create initial config version."),
    SCHEMA_UPDATE("Schema Updated. Data updating on startup during initial deserialization implies schema change."),
    // update messages
    ADD_TODO_ITEM("Adding TODO item"),
    ;

    private final String comment;

    ConfigMessage(String comment) {
        this.comment = comment;
    }

    public String getComment() {
        return comment;
    }
}

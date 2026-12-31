package com.ambrosia.loans.database.config;

import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItem;
import com.ambrosia.loans.discord.system.theme.AmbrosiaAssets.AmbrosiaEmoji;
import org.jetbrains.annotations.NotNull;

public enum ConfigMessage {
    // ConfigUpdateType messages
    CREATE("Create initial config version."),
    SCHEMA_UPDATE("Schema Updated. Data updating on startup during initial deserialization implies schema change."),
    // update messages
    ADD_TODO_ITEM("Adding TODO task."),
    MARK_COMPLETED("Marking TODO task as COMPLETED"),
    MARK_INCOMPLETED("Marking TODO task as UNCOMPLETED"),
    DELETE_TODO_ITEM("Archiving TODO task.");

    private final String comment;

    ConfigMessage(String comment) {
        this.comment = comment;
    }

    public static String taskId(ToDoItem task) {
        return "Task Id: %s".formatted(task.getId());
    }

    public static String deleteTodoItem(@NotNull ToDoItem task) {
        return DELETE_TODO_ITEM + "\n" + taskId(task);
    }

    public static String markIncomplete(@NotNull ToDoItem task) {
        return "%s %s %s".formatted(MARK_INCOMPLETED, AmbrosiaEmoji.STATUS_OFFLINE, taskId(task));
    }

    public static String markCompleted(@NotNull ToDoItem task) {
        return "%s %s %s".formatted(MARK_COMPLETED, AmbrosiaEmoji.STATUS_OFFLINE, taskId(task));
    }

    public String getComment() {
        return comment;
    }

    @Override
    public String toString() {
        return getComment();
    }
}

package com.ambrosia.loans.database.config.todo;

import apple.utilities.util.Pretty;
import com.ambrosia.loans.database.config.ConfigApi;
import com.ambrosia.loans.database.config.ConfigApiList;
import com.ambrosia.loans.database.config.ConfigMessage;
import com.ambrosia.loans.database.config.model.DConfig;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItem;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItemType;
import com.ambrosia.loans.database.entity.actor.UserActor;
import com.ambrosia.loans.discord.system.theme.AmbrosiaAssets.AmbrosiaEmoji;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ConfigToDoApi {

    @Nullable
    static DConfig addTodoItem(UserActor actor, ToDoItem task, @Nullable String comment,
        @Nullable String discordMsgReference) {
        ConfigApi<DToDoConfig> todoList = ConfigApiList.TODO_LIST;
        DToDoConfig data = todoList.findData();
        if (data == null) return null;
        data.addTask(task, ToDoItemType.TODO);

        String systemComment = ConfigMessage.ADD_TODO_ITEM.getComment() + "\n" + ConfigMessage.taskId(task);
        return todoList.update(actor, data, systemComment, comment, discordMsgReference);
    }

    @NotNull
    static ConfigUpdateResult<DConfig> deleteTodoItem(UserActor actor, @Nullable ToDoItem task, long taskId) {
        ConfigApi<DToDoConfig> todoList = ConfigApiList.TODO_LIST;
        DToDoConfig data = todoList.findData();
        if (data == null) return ConfigUpdateResult.cannotFindData();

        if (task == null) return ConfigUpdateResult.cannotFindTask(taskId);
        ToDoItem removed = data.removeTask(taskId, task.getListType());
        if (removed == null) return ConfigUpdateResult.cannotFindTask(taskId);

        data.addTask(task, ToDoItemType.ARCHIVED);
        String systemComment = ConfigMessage.deleteTodoItem(task);

        DConfig result = todoList.update(actor, data, systemComment, null, null);
        if (result == null) return ConfigUpdateResult.updateFailure();
        return ConfigUpdateResult.success(result);
    }

    @NotNull
    static ConfigUpdateResult<DConfig> statusChange(UserActor actor, int id, ToDoItemType destList, @Nullable String comment,
        @Nullable String discordMsgReference) {
        ConfigApi<DToDoConfig> todoList = ConfigApiList.TODO_LIST;
        DToDoConfig data = todoList.findData();
        if (data == null)
            return ConfigUpdateResult.cannotFindData();

        String systemComment;
        @Nullable ToDoItem task;
        switch (destList) {
            case COMPLETED -> {
                task = data.removeTask(id, ToDoItemType.TODO);
                if (task == null)
                    return ConfigUpdateResult.cannotFindTask(id, ToDoItemType.TODO);
                systemComment = ConfigMessage.markCompleted(task);
                task.markCompleted();
            }
            case TODO -> {
                task = data.removeTask(id, ToDoItemType.COMPLETED);
                if (task == null)
                    return ConfigUpdateResult.cannotFindTask(id, ToDoItemType.COMPLETED);
                systemComment = ConfigMessage.markIncomplete(task);
                task.markIncompleted();
            }
            default -> throw new IllegalStateException("Unexpected value: " + destList);
        }

        data.addTask(task, destList);
        @Nullable DConfig result = todoList.update(actor, data, systemComment, comment, discordMsgReference);
        if (result == null) return ConfigUpdateResult.updateFailure();
        return ConfigUpdateResult.success(result);
    }

    class ConfigUpdateResult<T> {

        private final T value;
        private final List<String> msgs = new ArrayList<>();
        private boolean isError = false;

        public ConfigUpdateResult(T value) {
            this.value = value;
        }

        public static <T> ConfigUpdateResult<T> success(T result) {
            return new ConfigUpdateResult<>(result);
        }

        public static <T> ConfigUpdateResult<T> failure(String... msgs) {
            return new ConfigUpdateResult<T>(null)
                .setError(msgs);
        }

        public static <T> ConfigUpdateResult<T> cannotFindTask(long id, ToDoItemType listType) {
            String spaced = AmbrosiaEmoji.KEY_ID.spaced(id);
            String listName = Pretty.spaceEnumWords(listType.name());
            String msg = "Cannot find task with id %s in %s list".formatted(spaced, listName);
            return failure(msg);
        }

        public static <T> ConfigUpdateResult<T> cannotFindTask(long id) {
            String spaced = AmbrosiaEmoji.KEY_ID.spaced(id);
            String msg = "Cannot find task with id %s".formatted(spaced);
            return failure(msg);
        }

        public static <T> ConfigUpdateResult<T> cannotFindData() {
            return failure("Cannot find config data. Check logs for details.");
        }

        public static <T> ConfigUpdateResult<T> updateFailure() {
            return failure("Error updating config in DB. Check logs for details.");
        }

        public T value() {
            return value;
        }

        public boolean isError() {
            return isError;
        }

        private ConfigUpdateResult<T> setError(String... msgs) {
            this.msgs.addAll(List.of(msgs));
            this.isError = true;
            return this;
        }

        public String errorMsg() {
            return String.join("\n", msgs);
        }
    }
}

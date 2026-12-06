package com.ambrosia.loans.database.config.todo;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DToDoConfig {

    protected List<ToDoItem> todo = new ArrayList<>();
    protected List<ToDoItem> done = new ArrayList<>();
    private long nextItemId = 1;

    public List<ToDoItem> getDoneTasks() {
        return done;
    }

    public List<ToDoItem> getTodoTasks() {
        return todo;
    }

    public void addTodoItem(ToDoItem todoItem) {
        todoItem.setId(this.nextItemId);
        this.nextItemId += 1;
        todo.add(todoItem);

        todo.sort(Comparator.naturalOrder());
    }

    public enum ToDoPriority {
        HIGH,
        MEDIUM,
        LOW
    }

    public static class ToDoItem implements Comparable<ToDoItem> {

        private static final Comparator<ToDoItem> COMPARATOR = Comparator.comparing(ToDoItem::getPriority)
            .thenComparing(ToDoItem::getCreatedAt);

        protected long id = -1;
        protected String msg;
        protected ToDoPriority priority;
        protected Instant createdAt = Instant.now();
        protected Instant completedAt = null;
        protected String discordReferences = null;

        public ToDoItem() {
        }

        public ToDoItem(String msg, ToDoPriority priority, @Nullable String discordReferences) {
            this.msg = msg;
            this.priority = priority;
            this.discordReferences = discordReferences;
        }

        public long getId() {
            return id;
        }

        private void setId(long id) {
            this.id = id;
        }

        public String getMsg() {
            return msg;
        }

        public ToDoPriority getPriority() {
            return priority;
        }

        @NotNull
        public Instant getCreatedAt() {
            return createdAt;
        }

        @Nullable
        public Instant getCompletedAt() {
            return completedAt;
        }

        @Override
        public int compareTo(@NotNull ToDoItem o) {
            return COMPARATOR.compare(this, o);
        }

        public String getDiscordReferences() {
            if (discordReferences == null) return null;
            return this.discordReferences
                .replace(",", " ")
                .replaceAll("\\s\\s+", " ");
        }
    }
}

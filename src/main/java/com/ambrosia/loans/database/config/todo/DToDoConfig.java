package com.ambrosia.loans.database.config.todo;

import com.ambrosia.loans.database.config.model.AppConfigData;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DToDoConfig implements AppConfigData {

    protected List<ToDoItem> todo = new ArrayList<>();
    protected List<ToDoItem> done = new ArrayList<>();
    protected List<ToDoItem> archived = new ArrayList<>();
    private long nextItemId = 1;

    @Override
    public void onInit() {
        resetNextId();
        for (ToDoItemType listType : ToDoItemType.values()) {
            List<ToDoItem> taskList = getMutableTaskList(listType);
            taskList.sort(Comparator.naturalOrder());
            for (ToDoItem task : taskList) {
                task.setListType(listType);
            }
        }
    }

    public void addTask(ToDoItem task, ToDoItemType listType) {
        if (task.getId() <= 0) {
            resetNextId();
            task.setId(nextItemId++);
        }
        task.setListType(listType);

        List<ToDoItem> taskList = getMutableTaskList(listType);
        taskList.add(task);

        taskList.sort(Comparator.naturalOrder());
    }

    private void resetNextId() {
        for (List<ToDoItem> taskList : getTaskLists()) {
            long maxId = taskList.stream()
                .max(Comparator.comparing(ToDoItem::getId))
                .map(ToDoItem::getId)
                .orElse(0L);
            nextItemId = Math.max(nextItemId, maxId + 1);
        }
    }

    @NotNull
    private List<List<ToDoItem>> getTaskLists() {
        return Arrays.stream(ToDoItemType.values())
            .map(this::getMutableTaskList)
            .toList();
    }

    @NotNull
    private List<ToDoItem> getMutableTaskList(ToDoItemType listType) {
        return switch (listType) {
            case TODO -> todo;
            case COMPLETED -> done;
            case ARCHIVED -> archived;
        };
    }

    @NotNull
    public List<ToDoItem> getTaskListView(ToDoItemType listType) {
        return Collections.unmodifiableList(getMutableTaskList(listType));
    }

    @Nullable
    public ToDoItem findTask(long id, @Nullable ToDoItemType listType) {
        if (listType == null) {
            for (ToDoItemType type : ToDoItemType.values()) {
                ToDoItem task = findTask(id, type);
                if (task != null) return task;
            }
            return null;
        }
        return getMutableTaskList(listType).stream()
            .filter(i -> i.getId() == id)
            .findFirst()
            .orElse(null);
    }

    public ToDoItem removeTask(long id, @NotNull ToDoItemType listType) {
        List<ToDoItem> taskList = getMutableTaskList(listType);
        for (Iterator<ToDoItem> it = taskList.iterator(); it.hasNext(); ) {
            ToDoItem toDoItem = it.next();
            if (toDoItem.getId() == id) {
                it.remove();
                return toDoItem;
            }
        }
        return null;
    }

    public enum ToDoPriority {
        HIGH,
        MEDIUM,
        LOW
    }

    public enum ToDoItemType {
        TODO,
        COMPLETED,
        ARCHIVED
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
        protected transient ToDoItemType listType;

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

        public void markCompleted() {
            this.completedAt = Instant.now();
        }

        public void markIncompleted() {
            this.completedAt = null;
        }

        public ToDoItemType getListType() {
            return listType;
        }

        public void setListType(ToDoItemType listType) {
            this.listType = listType;
        }
    }
}

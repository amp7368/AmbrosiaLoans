package com.ambrosia.loans.discord.command.manager.config.todo;

import apple.utilities.util.Pretty;
import com.ambrosia.loans.database.config.ConfigApiList;
import com.ambrosia.loans.database.config.todo.DToDoConfig;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItem;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItemType;
import com.ambrosia.loans.discord.base.command.SendMessage;
import com.ambrosia.loans.discord.system.log.DiscordLog;
import com.ambrosia.loans.discord.system.theme.AmbrosiaAssets.AmbrosiaEmoji;
import com.ambrosia.loans.discord.system.theme.AmbrosiaColor;
import com.ambrosia.loans.util.AmbrosiaTimeZone;
import discord.util.dcf.gui.base.gui.DCFGui;
import discord.util.dcf.gui.scroll.DCFScrollGui;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.interactions.components.buttons.Button;
import net.dv8tion.jda.api.interactions.components.selections.SelectOption;
import net.dv8tion.jda.api.interactions.components.selections.StringSelectMenu;
import net.dv8tion.jda.api.interactions.components.selections.StringSelectMenu.Builder;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ShowTodoListGui extends DCFScrollGui<DCFGui, Integer> implements SendMessage {

    private final Comparator<DisplayableToDoItem> comparator = Comparator.naturalOrder();
    private TaskType taskType;
    private int idealMaxItemsPerPage = 10;
    private List<DisplayableToDoItem> tasks = List.of();
    private boolean reversed = false;

    public ShowTodoListGui(DCFGui dcfGui) {
        super(dcfGui, Comparator.naturalOrder());
        setEntriesPerPage(1);
        resetEntries(ToDoItemType.TODO);
        initButtons();
    }

    private void initButtons() {
        for (TaskType detailedTaskType : TaskType.values()) {
            String id = detailedTaskType.button().getId();
            ToDoItemType taskType = detailedTaskType.itemType();
            registerButton(id, e -> setTaskType(taskType));
        }
        registerButton(btnFirst().getId(), e -> setEntryPage(0));
        registerButton(btnPrev().getId(), e -> back());
        registerButton(btnNext().getId(), e -> forward());
        registerButton(btnReversed().getId(), e -> {
            reversed = !reversed;
            resetEntries(taskType.itemType());
        });
        registerSelectString(selectTasksPerPage().getId(), this::onSelectTasksPerPage);
    }

    public ShowTodoListGui setTaskType(ToDoItemType taskType) {
        setEntryPage(0);
        resetEntries(taskType);
        return this;
    }

    private void onSelectTasksPerPage(StringSelectInteractionEvent event) {
        List<String> selected = event.getValues();
        if (selected.size() != 1) return;
        int itemsPerPage;
        try {
            itemsPerPage = Integer.parseInt(selected.get(0));
        } catch (NumberFormatException ex) {
            DiscordLog.errorSystem(null, ex, false);
            return;
        }
        int entryPage = getEntryPage();
        DisplayableToDoItem nextItem = tasks.stream()
            .filter(task -> entryPage == task.pageIndex())
            .findFirst()
            .orElse(null);

        setIdealMaxItemsPerPage(itemsPerPage);
        if (nextItem == null) setEntryPage(0);
        else setNextItem(nextItem.getTaskId());
    }


    private int getTotalPages() {
        for (int allowableMaxPage = 10; true; allowableMaxPage *= 10) {
            int totalPages = getTotalPages(allowableMaxPage - 1); // -1 to make it an index
            if (totalPages < allowableMaxPage) return totalPages;
        }
    }

    private int getTotalPages(int allowableEntryMaxPage) {
        int maxLength = MessageEmbed.DESCRIPTION_MAX_LENGTH;
        int pageIndex = 0;
        int descriptionLength = getHeader(pageIndex, allowableEntryMaxPage).length();
        int indexInPage = 0;
        boolean incrementPage = false;
        for (int i = 0; i < tasks.size(); i++) {
            DisplayableToDoItem item = tasks.get(i);
            if (incrementPage) {
                incrementPage = false;
                pageIndex++;
                indexInPage = 0;
                descriptionLength = getHeader(pageIndex, allowableEntryMaxPage).length();
            } else if (i != 0) {
                descriptionLength += 2; // new line between entries
            }
            // try add item
            item.setIndex(i, pageIndex);
            descriptionLength += item.length();
            indexInPage++;
            // check if natural next page
            if (descriptionLength > maxLength && indexInPage != 0) {
                incrementPage = true;
                i--; // put this entry on next page
            } else if (indexInPage >= idealMaxItemsPerPage) {
                incrementPage = true;
            } else if (descriptionLength > maxLength) {
                // put an entry with long description on this page if there's only 1 entry total.
                incrementPage = true;
                item.setDescriptionTooLong();
            }
        }
        return pageIndex + 1;
    }

    private void setTasks(List<DisplayableToDoItem> tasks) {
        this.tasks = tasks;
        int totalPages = getTotalPages();
        List<Integer> pageNumbers = IntStream.range(0, totalPages).boxed().toList();
        setEntries(pageNumbers);
    }

    private void resetEntries(ToDoItemType listType) {
        this.taskType = TaskType.from(listType);
        DToDoConfig data = ConfigApiList.TODO_LIST.findData();
        if (data == null) {
            setTasks(List.of());
            return;
        }

        Comparator<DisplayableToDoItem> effectiveComparator = reversed ? comparator.reversed() : comparator;
        List<DisplayableToDoItem> displayable = data.getTaskListView(listType)
            .stream()
            .map(DisplayableToDoItem::new)
            .sorted(effectiveComparator)
            .toList();
        setTasks(displayable);
    }

    @Override
    public MessageCreateData makeMessage() {
        EmbedBuilder embed = new EmbedBuilder();
        embed.setColor(AmbrosiaColor.BLUE_NORMAL);

        String header = getHeader(getEntryPage(), getTotalPages() - 1);
        StringBuilder desc = new StringBuilder(header);
        for (DisplayableToDoItem entry : tasks) {
            if (entry.pageIndex() == getEntryPage()) {
                desc.append(entry.msg());
                desc.append("\n\n");
            }
        }
        embed.setDescription(desc.toString().trim());

        Button cycle = taskType.cycle().button();
        return new MessageCreateBuilder()
            .addEmbeds(embed.build())
            .addActionRow(selectTasksPerPage())
            .addActionRow(cycle, btnReversed())
            .addActionRow(btnFirst(), btnPrev(), btnNext())
            .build();
    }

    @NotNull
    private StringSelectMenu selectTasksPerPage() {
        Builder selectTasksPerPage = StringSelectMenu.create("select_tasks_per_page")
            .setRequiredRange(1, 1)
            .setPlaceholder("Tasks per Page")
            .setDefaultValues(String.valueOf(this.idealMaxItemsPerPage));
        for (int entriesCount : List.of(1, 3, 5, 10)) {
            String entries = "%d tasks per page".formatted(entriesCount);
            String value = String.valueOf(entriesCount);
            selectTasksPerPage.addOption(entries, value);
        }
        return selectTasksPerPage.build();
    }

    private String getHeader(int entryPage, int entryMaxPage) {
        String title = title(taskType.title(), entryPage, entryMaxPage);
        String endDate = taskType == TaskType.COMPLETED ? " to __EndDate__" : "";
        return """
            ## %s
            - (*Priority*) - __StartDate__%s
            *Task Description*
            
            """.formatted(title, endDate);
    }

    public ShowTodoListGui setIdealMaxItemsPerPage(int itemsPerPage) {
        String itemsPerPageStr = String.valueOf(itemsPerPage);
        List<SelectOption> options = selectTasksPerPage().getOptions();
        for (SelectOption option : options) {
            if (option.getValue().equals(itemsPerPageStr)) {
                this.idealMaxItemsPerPage = Math.max(1, itemsPerPage);
                setTasks(tasks);
                return this;
            }
        }
        String validOptions = options.stream()
            .map(SelectOption::getValue)
            .collect(Collectors.joining(", "));
        String msg = "Bad input! Setting idealMaxItemsPerPage must be one of [%s], but found %d. Defaulting to 1."
            .formatted(validOptions, itemsPerPage);
        IllegalArgumentException ex = new IllegalArgumentException(msg);
        DiscordLog.errorSystem(null, ex, false);
        return this;
    }

    public ShowTodoListGui setNextItem(long targetId) {
        for (DisplayableToDoItem entry : tasks) {
            long entryId = entry.getTaskId();
            if (entryId != targetId) continue;
            setEntryPage(entry.pageIndex());
            break;
        }
        return this;
    }

    private enum TaskType {
        COMPLETED(ToDoItemType.COMPLETED),
        TODO(ToDoItemType.TODO);

        private static final Map<ToDoItemType, TaskType> convertTaskType = Map.of(
            ToDoItemType.COMPLETED, COMPLETED,
            ToDoItemType.TODO, TODO
        );
        private final ToDoItemType itemType;

        TaskType(ToDoItemType itemType) {
            this.itemType = itemType;
        }

        public static TaskType from(ToDoItemType listType) {
            return convertTaskType.get(listType);
        }

        public static ToDoItemType from(TaskType taskType) {
            return taskType.itemType;
        }

        public String title() {
            return switch (this) {
                case COMPLETED -> "Completed Tasks";
                case TODO -> "Incomplete Tasks";
            };
        }

        public Button button() {
            return switch (this) {
                case COMPLETED -> Button.secondary("filter_done", "Completed Tasks");
                case TODO -> Button.secondary("filter_todo", "Incomplete Tasks");
            };
        }

        public TaskType cycle() {
            return switch (this) {
                case COMPLETED -> TODO;
                case TODO -> COMPLETED;
            };
        }

        public ToDoItemType itemType() {
            return itemType;
        }
    }

    public static final class DisplayableToDoItem implements Comparable<DisplayableToDoItem> {

        private final ToDoItem task;
        private String msg;
        private boolean descriptionTooLong = false;
        private int pageIndex = -1;
        private int indexInAll = -1;

        public DisplayableToDoItem(ToDoItem task) {
            this.task = task;
        }

        private void resetMsg() {
            int index = indexInAll + 1;
            @NotNull String id = AmbrosiaEmoji.KEY_ID.spaced(task.getId());
            @NotNull String createdAt = formatDate(task.getCreatedAt());
            @Nullable String completedAt = formatDate(task.getCompletedAt());
            String priority = Pretty.spaceEnumWords(task.getPriority().toString());

            String line1 = line1(index, id, priority, createdAt, completedAt);
            String line2 = line2(index);
            String line3 = line3();

            msg = line1 + line2 + line3;
        }

        @NotNull
        private String line1(int index, @NotNull String id, String priority, @NotNull String createdAt, @Nullable String completedAt) {
            if (completedAt == null)
                return "%d. (*%s*) - __%s__ %s\n".formatted(index, priority, createdAt, id);
            return "%d. (*%s*) - __%s__ to __%s__ %s\n".formatted(index, priority, createdAt, completedAt, id);
        }


        @NotNull
        private String line2(int index) {
            if (descriptionTooLong) {
                String id = AmbrosiaEmoji.KEY_ID.spaced(task.getId());
                return "The description for task %s (index %d) is too long".formatted(id, index);
            }
            return "%s".formatted(task.getMsg());
        }

        @NotNull
        private String line3() {
            String references = task.getDiscordReferences();
            if (references == null) return "";
            return "\n" + references;
        }

        @Contract("null -> null; !null -> !null")
        private String formatDate(Instant date) {
            if (date == null) return null;
            return AmbrosiaTimeZone.formatSimple(date, true);
        }

        public String msg() {
            return msg;
        }

        private int length() {
            return msg.length();
        }

        @Override
        public int compareTo(@NotNull DisplayableToDoItem o) {
            return task.compareTo(o.task);
        }

        public void setDescriptionTooLong() {
            this.descriptionTooLong = true;
            resetMsg();
        }

        public void setIndex(int indexInAll, int pageIndex) {
            this.indexInAll = indexInAll;
            this.pageIndex = pageIndex;
            this.descriptionTooLong = false;
            resetMsg();
        }

        public long getTaskId() {
            return task.getId();
        }

        public int pageIndex() {
            return pageIndex;
        }
    }
}

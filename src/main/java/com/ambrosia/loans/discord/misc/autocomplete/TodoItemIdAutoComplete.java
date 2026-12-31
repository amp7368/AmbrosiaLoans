package com.ambrosia.loans.discord.misc.autocomplete;

import com.ambrosia.loans.database.config.ConfigApiList;
import com.ambrosia.loans.database.config.todo.DToDoConfig;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItem;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItemType;
import com.ambrosia.loans.discord.DiscordPermissions;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.Command.Choice;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class TodoItemIdAutoComplete extends AmbrosiaAutoComplete<Choice> {

    public TodoItemIdAutoComplete(String optionName) {
        super(optionName);
    }

    private static List<ToDoItem> containsString(List<ToDoItem> taskList, Function<ToDoItem, String> filterMap, String search) {
        String regex = Pattern.quote(search);
        Predicate<String> isMatch = Pattern.compile(regex, Pattern.CASE_INSENSITIVE)
            .asPredicate();
        return taskList.stream()
            .filter(task -> isMatch.test(filterMap.apply(task)))
            .toList();
    }

    @Override
    protected Choice choice(Choice obj) {
        return obj;
    }

    @Override
    protected List<Choice> autoComplete(@NotNull CommandAutoCompleteInteractionEvent event, String arg) {
        if (!event.isFromGuild()) return List.of();
        boolean isEmployee = DiscordPermissions.get().isEmployee(event.getMember());
        if (!isEmployee) return List.of();

        DToDoConfig todoList = ConfigApiList.TODO_LIST.findData();
        if (todoList == null) return List.of();

        boolean isDeleting = event.getFullCommandName().endsWith("delete");
        List<ToDoItem> taskList;
        if (isDeleting) {
            taskList = Arrays.stream(ToDoItemType.values())
                .map(todoList::getTaskListView)
                .flatMap(Collection::stream)
                .toList();
        } else {
            boolean isMarkingComplete = event.getFullCommandName().endsWith("complete");
            ToDoItemType listType = isMarkingComplete ? ToDoItemType.TODO : ToDoItemType.COMPLETED;
            taskList = todoList.getTaskListView(listType);
        }
        return filter(event, taskList);
    }

    @NotNull
    private List<Choice> filter(CommandAutoCompleteInteractionEvent event, List<ToDoItem> taskList) {
        String input = event.getFocusedOption().getValue().trim();

        boolean idMatching = input.matches("[0-9]+");

        List<ToDoItem> filtered;
        if (idMatching) {
            Function<ToDoItem, String> map = task -> String.valueOf(task.getId());
            filtered = containsString(taskList, map, input);
        } else filtered = containsString(taskList, ToDoItem::getMsg, input);

        if (!filtered.isEmpty()) return toChoice(filtered);

        String name;
        if (idMatching) name = "No task ids contain '%s'".formatted(input);
        else name = "No tasks were found that match '%s'".formatted(input);
        return List.of(new Choice(name, 0));
    }

    private @NonNull List<Choice> toChoice(List<ToDoItem> filtered) {
        return filtered.stream()
            .map(this::toChoice)
            .toList();
    }

    private Choice toChoice(ToDoItem obj) {
        String msg = obj.getMsg();

        int maxLength = Math.min(25, msg.length());
        msg = msg.substring(0, maxLength);

        String label = "%s - id=%d".formatted(msg, obj.getId());
        return new Choice(label, obj.getId());
    }
}

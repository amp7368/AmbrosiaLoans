package com.ambrosia.loans.discord.command.manager.config.todo;

import apple.utilities.util.Pretty;
import com.ambrosia.loans.database.config.ConfigApiList;
import com.ambrosia.loans.database.config.model.DConfig;
import com.ambrosia.loans.database.config.todo.ConfigToDoApi;
import com.ambrosia.loans.database.config.todo.ConfigToDoApi.ConfigUpdateResult;
import com.ambrosia.loans.database.config.todo.DToDoConfig;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItem;
import com.ambrosia.loans.database.entity.actor.UserActor;
import com.ambrosia.loans.database.entity.staff.DStaffConductor;
import com.ambrosia.loans.discord.base.command.option.CommandOption;
import com.ambrosia.loans.discord.base.command.option.CommandOptionList;
import com.ambrosia.loans.discord.base.command.staff.BaseManagerSubCommand;
import com.ambrosia.loans.discord.system.theme.AmbrosiaAssets.AmbrosiaEmoji;
import com.ambrosia.loans.discord.system.theme.AmbrosiaColor;
import com.ambrosia.loans.util.AmbrosiaTimeZone;
import java.util.List;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StaffTodoDeleteCommand extends BaseManagerSubCommand {

    @Override
    protected void onStaffCommand(SlashCommandInteractionEvent event, DStaffConductor staff) {
        long taskId = CommandOption.CONFIG_TODO_ITEM_ID.getRequired(event);

        DToDoConfig config = ConfigApiList.TODO_LIST.findData();
        if (config == null) {
            replyError(event, "ConfigApiList.TODO_LIST is broken/not found.");
            return;
        }
        UserActor actor = UserActor.of(staff);
        @Nullable ToDoItem task = config.findTask(taskId, null);
        ConfigUpdateResult<DConfig> updated = ConfigToDoApi.deleteTodoItem(actor, task, taskId);

        if (updated.isError() || task == null) {
            replyError(event, updated.errorMsg());
            return;
        }

        MessageEmbed embed = embedArchived(task);
        event.replyEmbeds(embed).queue();
    }

    private MessageEmbed embedArchived(@NotNull ToDoItem task) {
        StringBuilder desc = new StringBuilder();
        String id = AmbrosiaEmoji.KEY_ID.spaced(task.getId());
        String priority = Pretty.spaceEnumWords(task.getPriority().toString());
        String createdAt = AmbrosiaTimeZone.formatSimple(task.getCreatedAt(), true);
        @Nullable String completedAt = AmbrosiaTimeZone.formatSimple(task.getCompletedAt(), true);
        String taskMsg = task.getMsg().trim();
        @Nullable String discordRefs = task.getDiscordReferences();

        desc.append("# Archived Todo Task %s\n".formatted(id));
        desc.append("Priority: *%s*\n".formatted(priority));
        desc.append("Created at: __%s__\n".formatted(createdAt));
        if (completedAt != null) desc.append("Completed at: __%s__\n\n".formatted(completedAt));
        desc.append(taskMsg).append("\n\n");
        if (discordRefs != null) desc.append(discordRefs.trim()).append("\n\n");

        EmbedBuilder embed = new EmbedBuilder();
        embed.setDescription(desc.substring(0, desc.length() - 2));
        embed.setColor(AmbrosiaColor.BLACK);
        return embed.build();
    }

    @Override
    public SubcommandData getData() {
        SubcommandData cmd = new SubcommandData("delete",
            "[Manager] Delete a task from the ToDo List. (It will just be archived in the file and hidden).");
        return CommandOptionList.of(
            List.of(CommandOption.CONFIG_TODO_ITEM_ID)
        ).addToCommand(cmd);
    }
}

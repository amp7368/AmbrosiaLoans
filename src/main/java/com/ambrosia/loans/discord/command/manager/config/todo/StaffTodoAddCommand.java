package com.ambrosia.loans.discord.command.manager.config.todo;

import com.ambrosia.loans.database.config.model.DConfig;
import com.ambrosia.loans.database.config.todo.ConfigToDoApi;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItem;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoPriority;
import com.ambrosia.loans.database.entity.actor.UserActor;
import com.ambrosia.loans.database.entity.staff.DStaffConductor;
import com.ambrosia.loans.discord.base.command.option.CommandOption;
import com.ambrosia.loans.discord.base.command.option.CommandOptionList;
import com.ambrosia.loans.discord.base.command.staff.BaseManagerSubCommand;
import discord.util.dcf.gui.base.gui.DCFGui;
import java.util.List;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import org.jetbrains.annotations.Nullable;

public class StaffTodoAddCommand extends BaseManagerSubCommand {

    @Override
    protected void onStaffCommand(SlashCommandInteractionEvent event, DStaffConductor staff) {
        String description = CommandOption.CONFIG_TODO_ITEM_DESC.getRequired(event);
        if (description == null) return;
        ToDoPriority priority = CommandOption.CONFIG_TODO_ITEM_PRIORITY.getRequired(event);
        if (priority == null) return;
        @Nullable String comment = CommandOption.UPDATE_COMMENT.getOptional(event);
        @Nullable String discordMsgReference = CommandOption.UPDATE_DISCORD_REFERENCE.getOptional(event);

        UserActor actor = UserActor.of(staff);
        ToDoItem todoItem = new ToDoItem(description, priority, discordMsgReference);

        @Nullable DConfig updated = ConfigToDoApi.addTodoItem(actor, todoItem, comment, discordMsgReference);
        if (updated == null) {
            replyError(event, "Error adding TodoItem. Check logs for details.");
            return;
        }

        new ShowTodoListGui(new DCFGui(dcf, event::reply))
            .setIdealMaxItemsPerPage(1)
            .setNextItem(todoItem.getId())
            .addPageToGui()
            .send();
    }

    @Override
    public SubcommandData getData() {
        SubcommandData cmd = new SubcommandData("add", "[Manager] Add a task to the ToDo List");
        return CommandOptionList.of(
            List.of(CommandOption.CONFIG_TODO_ITEM_DESC, CommandOption.CONFIG_TODO_ITEM_PRIORITY),
            List.of(CommandOption.UPDATE_COMMENT, CommandOption.UPDATE_DISCORD_REFERENCE)
        ).addToCommand(cmd);
    }
}

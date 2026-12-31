package com.ambrosia.loans.discord.command.manager.config.todo;

import com.ambrosia.loans.database.config.model.DConfig;
import com.ambrosia.loans.database.config.todo.ConfigToDoApi;
import com.ambrosia.loans.database.config.todo.ConfigToDoApi.ConfigUpdateResult;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItemType;
import com.ambrosia.loans.database.entity.actor.UserActor;
import com.ambrosia.loans.database.entity.staff.DStaffConductor;
import com.ambrosia.loans.discord.base.command.option.CommandOption;
import com.ambrosia.loans.discord.base.command.option.CommandOptionList;
import com.ambrosia.loans.discord.base.command.staff.BaseManagerSubCommand;
import discord.util.dcf.gui.base.gui.DCFGui;
import java.util.List;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StaffTodoCompleteCommand extends BaseManagerSubCommand {

    private final ToDoItemType destList;

    public StaffTodoCompleteCommand(ToDoItemType destList) {
        this.destList = destList;
    }

    @Override
    protected void onStaffCommand(SlashCommandInteractionEvent event, DStaffConductor staff) {
        Integer id = CommandOption.CONFIG_TODO_ITEM_ID.getRequired(event);
        if (id == null) return;

        @Nullable String comment = CommandOption.UPDATE_COMMENT.getOptional(event);
        @Nullable String discordMsgReference = CommandOption.UPDATE_DISCORD_REFERENCE.getOptional(event);

        UserActor actor = UserActor.of(staff);
        @NotNull ConfigUpdateResult<DConfig> result = ConfigToDoApi.statusChange(actor, id, destList, comment, discordMsgReference);
        if (result.isError()) {
            replyError(event, result.errorMsg());
            return;
        }

        new ShowTodoListGui(new DCFGui(dcf, event::reply))
            .setTaskType(ToDoItemType.COMPLETED)
            .setIdealMaxItemsPerPage(1)
            .setNextItem(id)
            .addPageToGui()
            .send();
    }

    @Override
    public SubcommandData getData() {
        String completedDesc = "[Manager] Mark a task as completed and move it to the completed list in the ToDo Config";
        String incompleteDesc = "[Manager] Mark a task as incompleted and re-add it to the ToDo List";

        SubcommandData cmd = switch (destList) {
            case TODO -> new SubcommandData("incomplete", incompleteDesc);
            case COMPLETED -> new SubcommandData("complete", completedDesc);
            case ARCHIVED -> null;
        };
        return CommandOptionList.of(
            List.of(CommandOption.CONFIG_TODO_ITEM_ID),
            List.of(CommandOption.UPDATE_COMMENT, CommandOption.UPDATE_DISCORD_REFERENCE)
        ).addToCommand(cmd);
    }
}

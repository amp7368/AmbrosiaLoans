package com.ambrosia.loans.discord.command.manager.config.todo;

import com.ambrosia.loans.database.entity.staff.DStaffConductor;
import com.ambrosia.loans.discord.base.command.staff.BaseManagerSubCommand;
import discord.util.dcf.gui.base.gui.DCFGui;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;

public class StaffTodoListCommand extends BaseManagerSubCommand {

    @Override
    protected void onStaffCommand(SlashCommandInteractionEvent event, DStaffConductor staff) {
        DCFGui gui = new DCFGui(dcf, event::reply);
        new ShowTodoListGui(gui)
            .addPageToGui()
            .send();
    }

    @Override
    public SubcommandData getData() {
        return new SubcommandData("list", "[Manager] Show the todo list.");
    }
}

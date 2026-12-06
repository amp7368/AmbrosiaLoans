package com.ambrosia.loans.database.config.todo;

import com.ambrosia.loans.database.config.ConfigApi;
import com.ambrosia.loans.database.config.ConfigApiList;
import com.ambrosia.loans.database.config.ConfigMessage;
import com.ambrosia.loans.database.config.model.DConfig;
import com.ambrosia.loans.database.config.todo.DToDoConfig.ToDoItem;
import com.ambrosia.loans.database.entity.actor.UserActor;
import org.jetbrains.annotations.Nullable;

public interface ConfigToDoApi {

    @Nullable
    static DConfig addTodoItem(UserActor actor, ToDoItem todoItem, @Nullable String comment,
        @Nullable String discordMsgReference) {
        ConfigApi<DToDoConfig> todoList = ConfigApiList.TODO_LIST;
        DToDoConfig data = todoList.findData();
        if (data == null) return null;
        data.addTodoItem(todoItem);

        return todoList.update(actor, data, ConfigMessage.ADD_TODO_ITEM, comment, discordMsgReference);
    }

}

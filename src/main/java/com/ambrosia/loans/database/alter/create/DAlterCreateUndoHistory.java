package com.ambrosia.loans.database.alter.create;

import com.ambrosia.loans.database.alter.UndoHistory;
import com.ambrosia.loans.database.entity.staff.DStaffConductor;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "alter_create_undo_history")
public class DAlterCreateUndoHistory extends UndoHistory {

    @ManyToOne(optional = false)
    private final DAlterCreate alterCreate;

    public DAlterCreateUndoHistory(DStaffConductor conductor, DAlterCreate alterCreate, boolean applied) {
        super(conductor, applied);
        this.alterCreate = alterCreate;
    }

    public DAlterCreate getRecord() {
        return alterCreate;
    }

}

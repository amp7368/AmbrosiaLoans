package com.ambrosia.loans.database.alter;

import com.ambrosia.loans.database.entity.staff.DStaffConductor;
import io.ebean.Model;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@MappedSuperclass
public class UndoHistory extends Model {

    @Column(nullable = false)
    private final Timestamp completedAt = Timestamp.from(Instant.now());
    @Column(nullable = false)
    private final boolean applied;
    @ManyToOne(optional = false)
    private final DStaffConductor conductor;
    @Id
    private UUID id;

    public UndoHistory(DStaffConductor conductor, boolean applied) {
        this.applied = applied;
        this.conductor = conductor;
    }

    public Instant getCompletedAt() {
        return completedAt.toInstant();
    }
}

package com.ambrosia.loans.database.config.model;

import com.ambrosia.loans.database.config.ConfigMessage;
import com.fasterxml.jackson.databind.JsonNode;
import io.ebean.Model;
import io.ebean.annotation.DbJson;
import io.ebean.annotation.History;
import io.ebean.annotation.Identity;
import io.ebean.annotation.WhenCreated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import org.jetbrains.annotations.NotNull;

@History
@Entity
@Table(name = "config")
@UniqueConstraint(columnNames = {"config_type_id", "date_effective"})
public class DConfig extends Model {

    @Id
    @Identity(start = 10000)
    protected long id;
    @ManyToOne
    protected DConfigType configType;
    @WhenCreated
    @Column(nullable = false)
    protected Instant dateEffective;

    @Column(nullable = false)
    protected ConfigUpdateType updateType;
    @Column
    protected String systemComment;
    @Column
    protected String userComment;
    @Column
    protected String discordMsgReference;

    @DbJson
    protected JsonNode data;

    public DConfig(@NotNull DConfigType configType, @NotNull ConfigUpdateType updateType,
        ConfigMessage systemComment, String userComment, String discordMsgReference, JsonNode data) {
        this.configType = configType;
        this.updateType = updateType;
        this.systemComment = systemComment.getComment();
        this.userComment = userComment;
        this.discordMsgReference = discordMsgReference;
        this.data = data;
    }

    public Instant getDateEffective() {
        return dateEffective;
    }

    public long getId() {
        return id;
    }

    public DConfigType getConfigType() {
        return configType;
    }

    public ConfigUpdateType getUpdateType() {
        return updateType;
    }

    public String getSystemComment() {
        return systemComment;
    }

    public String getUserComment() {
        return userComment;
    }

    public String getDiscordMsgReference() {
        return discordMsgReference;
    }

    public JsonNode getData() {
        return data;
    }

}

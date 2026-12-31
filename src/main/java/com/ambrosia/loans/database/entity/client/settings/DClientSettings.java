package com.ambrosia.loans.database.entity.client.settings;

import com.ambrosia.loans.database.entity.client.DClient;
import io.ebean.Model;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "client_settings")
public class DClientSettings extends Model {

    @Id
    protected UUID id;

    @OneToOne(optional = false)
    protected DClient client;

    @Embedded(prefix = "messaging_")
    protected DClientMessagingSettings messaging;

    public DClientSettings() {
    }

    public DClientSettings(DClient client) {
        this.client = client;
        this.messaging = new DClientMessagingSettings(client);
    }

    public DClientMessagingSettings getMessaging() {
        if (messaging == null) {
            messaging = new DClientMessagingSettings(client);
            save();
        }
        return messaging;
    }
}

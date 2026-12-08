package com.ambrosia.loans.migrate;

import com.ambrosia.loans.database.entity.client.DClient;
import com.ambrosia.loans.database.system.service.RunBankSimulation;
import com.ambrosia.loans.database.system.service.SimulationOptions;
import com.ambrosia.loans.util.emerald.Emeralds;
import java.time.Instant;

public interface RawMakeAdjustment {

    Emeralds getBalanceAt(Instant date);

    default void confirm(Instant lastDate) {
        SimulationOptions options = SimulationOptions.options()
            .setEndDate(date());
        RunBankSimulation.simulateOrSchedule(Instant.EPOCH, options);
        client().refresh();
        Instant date = this.date();
        Emeralds realBal = getBalanceAt(date);
        Emeralds difference = this.amount().minus(realBal);
        createAdjustment(difference, date);
    }

    void createAdjustment(Emeralds difference, Instant date);

    long getId();

    Emeralds amount();

    DClient client();

    Instant date();
}

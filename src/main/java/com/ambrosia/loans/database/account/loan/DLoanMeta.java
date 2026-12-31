package com.ambrosia.loans.database.account.loan;

import com.ambrosia.loans.database.entity.client.DClient;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.OneToOne;
import java.sql.Timestamp;
import java.time.Instant;
import org.jetbrains.annotations.Nullable;

@Embeddable
public class DLoanMeta {

    private static final String DEFAULT_VALUE = "N/A";
    @Column(columnDefinition = "text")
    private String reason;
    @Column(columnDefinition = "text")
    private String repayment;
    @OneToOne
    private DClient vouch;
    @Column
    private String discount;
    @Column
    private Double unfreezeToRate;
    @Column
    private Timestamp unfreezeDate;

    public DLoanMeta() {
        reason = DEFAULT_VALUE;
        repayment = DEFAULT_VALUE;
        discount = DEFAULT_VALUE;
    }

    public DLoanMeta(LoanBuilder request) {
        this.reason = request.getReason();
        this.repayment = request.getRepayment();
        this.discount = request.getDiscount();
        this.vouch = request.getVouchClient();
    }

    public void setToUnfreeze(@Nullable Instant unfreezeDate, @Nullable Double unfreezeToRate) {
        if (unfreezeDate == null || unfreezeToRate == null) {
            this.clearUnfreeze();
            return;
        }
        this.unfreezeDate = Timestamp.from(unfreezeDate);
        this.unfreezeToRate = unfreezeToRate;
    }

    public void clearUnfreeze() {
        this.unfreezeDate = null;
        this.unfreezeToRate = null;
    }

    public Instant getUnfreezeDate() {
        if (this.unfreezeDate == null) return null;
        return unfreezeDate.toInstant();
    }

    public String getReason() {
        return reason;
    }

    public String getRepayment() {
        return repayment;
    }

    public DClient getVouch() {
        return vouch;
    }

    public String getDiscount() {
        return discount;
    }

    public Double getUnfreezeToRate() {
        return this.unfreezeToRate;
    }

    public void verifyInitialized() {
        if (this.reason == null) this.reason = "N/A";
        if (this.repayment == null) this.repayment = "N/A";
        if (this.discount == null) this.discount = "N/A";
    }
}

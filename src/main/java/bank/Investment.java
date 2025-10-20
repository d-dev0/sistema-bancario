package bank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Investment {
    private final String id;
    private final String ownerAccountId;
    private final BigDecimal principal;
    private final BigDecimal annualRate;
    private final int termMonths;
    private final LocalDateTime createdAt;
    private boolean redeemed = false;

    public Investment(String ownerAccountId, BigDecimal principal, BigDecimal annualRate, int termMonths) {
        this.id = UUID.randomUUID().toString();
        this.ownerAccountId = ownerAccountId;
        this.principal = principal;
        this.annualRate = annualRate;
        this.termMonths = termMonths;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getOwnerAccountId() { return ownerAccountId; }
    public BigDecimal getPrincipal() { return principal; }
    public BigDecimal getAnnualRate() { return annualRate; }
    public int getTermMonths() { return termMonths; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isRedeemed() { return redeemed; }

    public BigDecimal projectedValue() {
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(12), 10, java.math.RoundingMode.HALF_EVEN);
        BigDecimal factor = (BigDecimal.ONE.add(monthlyRate)).pow(termMonths);
        BigDecimal value = principal.multiply(factor);
        return value.setScale(2, java.math.RoundingMode.HALF_EVEN);
    }

    public BigDecimal redeem() {
        if (redeemed) throw new IllegalStateException("Investimento já resgatado");
        redeemed = true;
        return projectedValue();
    }

    @Override
    public String toString() {
        return String.format("Investment[id=%s, owner=%s, principal=%s, rate=%s, months=%d]", id, ownerAccountId, principal, annualRate, termMonths);
    }
}

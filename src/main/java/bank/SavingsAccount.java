package bank;

import java.math.BigDecimal;

public class SavingsAccount extends Account {
    private BigDecimal monthlyInterestRate;

    public SavingsAccount(String id, String holderName, BigDecimal monthlyInterestRate) {
        super(id, holderName);
        this.monthlyInterestRate = monthlyInterestRate == null ? BigDecimal.ZERO : monthlyInterestRate;
    }

    public BigDecimal getMonthlyInterestRate() { return monthlyInterestRate; }

    public synchronized void applyMonthlyInterest() {
        BigDecimal balance = getBalance();
        if (balance.compareTo(BigDecimal.ZERO) <= 0) return;
        BigDecimal interest = balance.multiply(monthlyInterestRate);
        interest = interest.setScale(2, java.math.RoundingMode.HALF_EVEN);
        deposit(interest, "Crédito de juros mensais");
    }
}

package bank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Account {
    private final String id;
    private final String holderName;
    private BigDecimal balance;
    private final List<Transaction> transactions;

    protected Account(String id, String holderName) {
        this.id = id;
        this.holderName = holderName;
        this.balance = BigDecimal.ZERO;
        this.transactions = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getHolderName() { return holderName; }
    public synchronized BigDecimal getBalance() { return balance; }

    protected synchronized void setBalance(BigDecimal newBalance) {
        this.balance = newBalance;
    }

    public synchronized void deposit(BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Valor de depósito deve ser positivo");
        balance = balance.add(amount);
        transactions.add(new Transaction(LocalDateTime.now(), TransactionType.DEPOSIT, amount, balance, description));
    }

    public synchronized void withdraw(BigDecimal amount, String description) throws InsufficientFundsException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Valor de saque deve ser positivo");
        if (balance.compareTo(amount) < 0) throw new InsufficientFundsException("Saldo insuficiente");
        balance = balance.subtract(amount);
        transactions.add(new Transaction(LocalDateTime.now(), TransactionType.WITHDRAW, amount, balance, description));
    }

    public synchronized void recordTransferOut(java.math.BigDecimal amount, String description) throws InsufficientFundsException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Valor deve ser positivo");
        if (balance.compareTo(amount) < 0) throw new InsufficientFundsException("Saldo insuficiente para transferência");
        balance = balance.subtract(amount);
        transactions.add(new Transaction(LocalDateTime.now(), TransactionType.TRANSFER_OUT, amount, balance, description));
    }

    public synchronized void recordTransferIn(java.math.BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Valor deve ser positivo");
        balance = balance.add(amount);
        transactions.add(new Transaction(LocalDateTime.now(), TransactionType.TRANSFER_IN, amount, balance, description));
    }

    public synchronized void addTransaction(Transaction t) {
        if (t == null) return;
        this.transactions.add(t);
    }

    public synchronized List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    @Override
    public String toString() {
        return String.format("Conta[id=%s, holder=%s, balance=%s]", id, holderName, balance);
    }
}

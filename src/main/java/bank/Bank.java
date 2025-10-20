package bank;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Bank {
    private final Map<String, Account> accounts = new HashMap<>();
    private final Map<String, Investment> investments = new HashMap<>();

    public CheckingAccount createCheckingAccount(String holderName) {
        String id = IdGenerator.next();
        CheckingAccount acc = new CheckingAccount(id, holderName);
        accounts.put(id, acc);
        return acc;
    }

    public SavingsAccount createSavingsAccount(String holderName, BigDecimal monthlyInterestRate) {
        String id = IdGenerator.next();
        SavingsAccount acc = new SavingsAccount(id, holderName, monthlyInterestRate);
        accounts.put(id, acc);
        return acc;
    }

    public Account findAccountById(String id) {
        return accounts.get(id);
    }

    public List<Account> listAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public void deposit(String accountId, BigDecimal amount, String description) {
        Account acc = accounts.get(accountId);
        if (acc == null) throw new IllegalArgumentException("Conta não encontrada");
        acc.deposit(amount, description);
    }

    public void withdraw(String accountId, BigDecimal amount, String description) throws InsufficientFundsException {
        Account acc = accounts.get(accountId);
        if (acc == null) throw new IllegalArgumentException("Conta não encontrada");
        acc.withdraw(amount, description);
    }

    public void transferPix(String fromAccountId, String toAccountId, BigDecimal amount, String description) throws InsufficientFundsException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Valor deve ser positivo");
        Account from = accounts.get(fromAccountId);
        Account to = accounts.get(toAccountId);
        if (from == null || to == null) throw new IllegalArgumentException("Conta origem ou destino não encontrada");

        from.recordTransferOut(amount, description == null ? "PIX para " + to.getId() : description);
        to.recordTransferIn(amount, description == null ? "PIX de " + from.getId() : description);
    }

    public Investment createInvestment(String accountId, BigDecimal principal, BigDecimal annualRate, int termMonths) throws InsufficientFundsException {
        Account acc = accounts.get(accountId);
        if (acc == null) throw new IllegalArgumentException("Conta não encontrada");
        acc.recordTransferOut(principal, "Compra de investimento");
        Investment inv = new Investment(accountId, principal, annualRate, termMonths);
        investments.put(inv.getId(), inv);
        acc.addTransaction(new Transaction(java.time.LocalDateTime.now(), TransactionType.INVESTMENT_PURCHASE, principal, acc.getBalance(), "Investimento id="+inv.getId()));
        return inv;
    }

    public BigDecimal redeemInvestment(String investmentId) {
        Investment inv = investments.get(investmentId);
        if (inv == null) throw new IllegalArgumentException("Investimento não encontrado");
        if (inv.isRedeemed()) throw new IllegalStateException("Investimento já resgatado");
        BigDecimal value = inv.redeem();
        Account acc = accounts.get(inv.getOwnerAccountId());
        acc.recordTransferIn(value, "Resgate de investimento id="+inv.getId());
        acc.addTransaction(new Transaction(java.time.LocalDateTime.now(), TransactionType.INVESTMENT_REDEEM, value, acc.getBalance(), "Resgate id="+inv.getId()));
        return value;
    }

    public List<Investment> listInvestments() {
        return new ArrayList<>(investments.values());
    }
}

package bank;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Bank bank = new Bank();

    public static void main(String[] args) {
        System.out.println("Bem-vindo ao Sistema Bancário (Console)\n");
        seedDemoData(); // cria algumas contas iniciais para facilitar
        boolean running = true;
        while (running) {
            printMenu();
            String option = scanner.nextLine().trim();
            switch (option) {
                case "1" -> createAccount();
                case "2" -> deposit();
                case "3" -> withdraw();
                case "4" -> transfer();
                case "5" -> createInvestment();
                case "6" -> redeemInvestment();
                case "7" -> applySavingsInterest();
                case "8" -> showAccounts();
                case "9" -> showTransactions();
                case "0" -> {
                    System.out.println("Saindo... Obrigado por usar o sistema.");
                    running = false;
                }
                default -> System.out.println("Opção inválida. Tente novamente.");
            }
            System.out.println(); // linha em branco entre operações
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("---- Menu ----");
        System.out.println("1) Criar conta (Corrente ou Poupança)");
        System.out.println("2) Depositar");
        System.out.println("3) Sacar");
        System.out.println("4) Transferência (PIX)");
        System.out.println("5) Comprar investimento");
        System.out.println("6) Resgatar investimento");
        System.out.println("7) Aplicar juros da poupança (todas as poupanças)");
        System.out.println("8) Listar contas");
        System.out.println("9) Ver extrato de uma conta");
        System.out.println("0) Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void seedDemoData() {
        // cria duas contas iniciais
        bank.createCheckingAccount("Davi");
        bank.createSavingsAccount("Mariana", new BigDecimal("0.005"));
        System.out.println("(Dados iniciais criados: 1 conta corrente e 1 poupança)");
    }

    private static void createAccount() {
        System.out.print("Nome do titular: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Nome inválido.");
            return;
        }
        System.out.print("Tipo (1=Corrente, 2=Poupança): ");
        String type = scanner.nextLine().trim();
        if (type.equals("1")) {
            var acc = bank.createCheckingAccount(name);
            System.out.println("Conta corrente criada: " + acc.getId());
        } else if (type.equals("2")) {
            System.out.print("Taxa mensal de juros (ex: 0.005 = 0.5%): ");
            String rateStr = scanner.nextLine().trim();
            try {
                BigDecimal rate = new BigDecimal(rateStr);
                var acc = bank.createSavingsAccount(name, rate);
                System.out.println("Conta poupança criada: " + acc.getId());
            } catch (Exception e) {
                System.out.println("Taxa inválida.");
            }
        } else {
            System.out.println("Tipo inválido.");
        }
    }

    private static void deposit() {
        var acc = chooseAccount();
        if (acc == null) return;
        System.out.print("Valor do depósito: ");
        String v = scanner.nextLine().trim();
        try {
            BigDecimal amount = new BigDecimal(v);
            bank.deposit(acc.getId(), amount, "Depósito via menu");
            System.out.println("Depósito realizado. Saldo: " + acc.getBalance());
        } catch (Exception e) {
            System.out.println("Erro ao depositar: " + e.getMessage());
        }
    }

    private static void withdraw() {
        var acc = chooseAccount();
        if (acc == null) return;
        System.out.print("Valor do saque: ");
        String v = scanner.nextLine().trim();
        try {
            BigDecimal amount = new BigDecimal(v);
            bank.withdraw(acc.getId(), amount, "Saque via menu");
            System.out.println("Saque realizado. Saldo: " + acc.getBalance());
        } catch (InsufficientFundsException e) {
            System.out.println("Saldo insuficiente.");
        } catch (Exception e) {
            System.out.println("Erro ao sacar: " + e.getMessage());
        }
    }

    private static void transfer() {
        System.out.println("Conta origem:");
        var from = chooseAccount();
        if (from == null) return;
        System.out.println("Conta destino:");
        var to = chooseAccount();
        if (to == null) return;
        System.out.print("Valor da transferência: ");
        String v = scanner.nextLine().trim();
        try {
            BigDecimal amount = new BigDecimal(v);
            bank.transferPix(from.getId(), to.getId(), amount, "PIX via menu");
            System.out.println("Transferência realizada.");
        } catch (InsufficientFundsException e) {
            System.out.println("Saldo insuficiente para transferência.");
        } catch (Exception e) {
            System.out.println("Erro na transferência: " + e.getMessage());
        }
    }

    private static void createInvestment() {
        var acc = chooseAccount();
        if (acc == null) return;
        System.out.print("Valor do investimento: ");
        String v = scanner.nextLine().trim();
        System.out.print("Taxa anual (ex: 0.08 para 8% a.a.): ");
        String r = scanner.nextLine().trim();
        System.out.print("Prazo em meses: ");
        String m = scanner.nextLine().trim();
        try {
            BigDecimal principal = new BigDecimal(v);
            BigDecimal annualRate = new BigDecimal(r);
            int months = Integer.parseInt(m);
            Investment inv = bank.createInvestment(acc.getId(), principal, annualRate, months);
            System.out.println("Investimento criado: " + inv.getId());
            System.out.println("Valor projetado: " + inv.projectedValue());
        } catch (InsufficientFundsException e) {
            System.out.println("Saldo insuficiente para compra de investimento.");
        } catch (Exception e) {
            System.out.println("Erro ao criar investimento: " + e.getMessage());
        }
    }

    private static void redeemInvestment() {
        List<Investment> invs = bank.listInvestments();
        if (invs.isEmpty()) {
            System.out.println("Nenhum investimento disponível.");
            return;
        }
        System.out.println("Investimentos existentes:");
        for (int i = 0; i < invs.size(); i++) {
            Investment inv = invs.get(i);
            System.out.printf("%d) id=%s owner=%s principal=%s months=%d redeemed=%b%n", i+1, inv.getId(), inv.getOwnerAccountId(), inv.getPrincipal(), inv.getTermMonths(), inv.isRedeemed());
        }
        System.out.print("Escolha o número do investimento para resgatar: ");
        String sel = scanner.nextLine().trim();
        try {
            int idx = Integer.parseInt(sel) - 1;
            if (idx < 0 || idx >= invs.size()) {
                System.out.println("Seleção inválida.");
                return;
            }
            Investment chosen = invs.get(idx);
            if (chosen.isRedeemed()) {
                System.out.println("Investimento já resgatado.");
                return;
            }
            java.math.BigDecimal redeemed = bank.redeemInvestment(chosen.getId());
            System.out.println("Investimento resgatado: " + redeemed);
        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida.");
        } catch (Exception e) {
            System.out.println("Erro ao resgatar investimento: " + e.getMessage());
        }
    }

    private static void applySavingsInterest() {
        List<Account> accounts = bank.listAccounts();
        int count = 0;
        for (Account acc : accounts) {
            if (acc instanceof SavingsAccount sa) {
                sa.applyMonthlyInterest();
                count++;
            }
        }
        System.out.println("Juros aplicados em " + count + " conta(s) poupança.");
    }

    private static void showAccounts() {
        List<Account> accounts = bank.listAccounts();
        if (accounts.isEmpty()) {
            System.out.println("Nenhuma conta cadastrada.");
            return;
        }
        System.out.println("Contas:");
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            System.out.printf("%d) id=%s holder=%s balance=%s%n", i+1, a.getId(), a.getHolderName(), a.getBalance());
        }
    }

    private static void showTransactions() {
        var acc = chooseAccount();
        if (acc == null) return;
        System.out.println("Extrato da conta " + acc.getId() + ":");
        acc.getTransactions().forEach(t -> System.out.println(t));
    }

    private static Account chooseAccount() {
        List<Account> accounts = bank.listAccounts();
        if (accounts.isEmpty()) {
            System.out.println("Nenhuma conta cadastrada.");
            return null;
        }
        System.out.println("Selecione uma conta:");
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            System.out.printf("%d) id=%s holder=%s balance=%s%n", i+1, a.getId(), a.getHolderName(), a.getBalance());
        }
        System.out.print("Número da conta: ");
        String sel = scanner.nextLine().trim();
        try {
            int idx = Integer.parseInt(sel) - 1;
            if (idx < 0 || idx >= accounts.size()) {
                System.out.println("Seleção inválida.");
                return null;
            }
            return accounts.get(idx);
        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida.");
            return null;
        }
    }
}

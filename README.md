Sistema Bancário OOP — README

Projeto educacional em Java (Gradle) que simula um sistema bancário simples para demonstrar conceitos de Programação Orientada a Objetos: contas (corrente/poupança), depósitos, saques, transferências (PIX), investimentos e histórico de transações. Inclui um menu interativo no console.

🚀 Sumário rápido

Linguagem: Java 17

Build: Gradle (wrapper incluído) — testado com Gradle 8.14

Execução: Console interativo (Main.java)

Principais conceitos demonstrados: abstração, encapsulamento, herança, polimorfismo, reuso, tratamento de exceções, uso de BigDecimal para valores monetários.

📁 Estrutura do projeto
sistema-bancario-gradle/
├─ build.gradle
├─ settings.gradle
├─ gradlew
├─ gradlew.bat
├─ src/
│  └─ main/
│     └─ java/
│        └─ bank/
│           ├─ Account.java
│           ├─ CheckingAccount.java
│           ├─ SavingsAccount.java
│           ├─ Transaction.java
│           ├─ TransactionType.java
│           ├─ Investment.java
│           ├─ Bank.java
│           ├─ InsufficientFundsException.java
│           ├─ IdGenerator.java
│           └─ Main.java   ← menu interativo (console)
└─ README.md

✅ Funcionalidades

Criar contas (corrente e poupança)

Depositar e sacar

Transferências entre contas (PIX — débito/ crédito)

Comprar e resgatar investimentos (cálculo de juros compostos mensais)

Aplicar juros mensais nas poupanças

Histórico de transações por conta (timestamp, tipo, valor, saldo após operação)

Menu interativo via console para operar o sistema

🛠 Pré-requisitos

JDK 17+ instalado (recomendado JDK 17)

(Opcional) Gradle instalado globalmente — não necessário se você usar o Gradle Wrapper incluído.

▶️ Como rodar (recomendado: usar o wrapper)

No Windows (PowerShell) — execute dentro da pasta do projeto (onde está build.gradle):

.\gradlew.bat run


No macOS / Linux:

./gradlew run


Se preferir usar Gradle global:

gradle run


Observação: na primeira execução o wrapper baixa o Gradle (requer internet).

🧪 Como compilar / testar

Compilar:

./gradlew build


Limpar artefatos:

./gradlew clean


O build.gradle já tem dependência para JUnit (caso você adicione testes).

💬 Uso (exemplo de sessão)

Ao executar ./gradlew run você verá um menu com opções numeradas:

---- Menu ----
1) Criar conta (Corrente ou Poupança)
2) Depositar
3) Sacar
4) Transferência (PIX)
5) Comprar investimento
6) Resgatar investimento
7) Aplicar juros da poupança (todas as poupanças)
8) Listar contas
9) Ver extrato de uma conta
0) Sair
Escolha uma opção:


Exemplo rápido:

1 → criar conta poupança para "Mariana" com taxa 0.005 (0.5%/mês)

2 → escolher conta → depositar 500.00

5 → comprar investimento: valor 300, taxa anual 0.08, prazo 12 meses

6 → resgatar investimento (lista investimentos, escolha um índice)

9 → ver extrato da conta (transações listadas com timestamp e saldo após cada operação)

🧩 Explicação técnica (resumo)

Account — classe abstrata: id, holderName, balance (BigDecimal), histórico (List<Transaction>). Métodos sincronizados para deposit, withdraw, recordTransferIn/Out.

CheckingAccount & SavingsAccount — herança; SavingsAccount adiciona applyMonthlyInterest().

Transaction & TransactionType — registro e classificação de operações.

Investment — representa investimento com annualRate, termMonths, projectedValue() (juros compostos mensais) e redeem().

Bank — fachada que gerencia contas e investimentos, lida com transferências, compras/resgates e registro de transações.

Main — menu interativo (console) que usa Bank para executar operações.

⚠️ Observações e limitações

Sem persistência: os dados vivem apenas em memória. Ao encerrar o aplicativo os dados são perdidos.

Simplicidade intencional: modelo educacional — não considera taxas, impostos, regras regulatórias, autenticação, ou transações distribuídas ACID.

Concorrência básica: métodos de alteração de saldo são synchronized por conta; para uso real, um design transacional e persistente é necessário.

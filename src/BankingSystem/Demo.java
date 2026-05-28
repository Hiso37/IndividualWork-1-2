package BankingSystem.core;

import BankingSystem.core.*;
import BankingSystem.core.Card.CardType;

import java.util.List;


public class Demo {

    private static final Repo repo = new Repo();

    public static void main(String[] args) {

        header("InterBank v2 — Full Demo");

        section("1. Створення клієнтів");

        Client client1 = new Client(
                "TestName1 TestSurname1", "1990-01-01", "married",
                "male", "Ukrainian", 34, "employed", "AA100001",
                "Ukraine", "test1@email.ua", "+380990000001", "TestCity1, TestStreet1 1");

        Client client2 = new Client(
                "TestName2 TestSurname2", "1995-02-02", "single",
                "female", "Ukrainian", 28, "employed", "BB200002",
                "Ukraine", "test2@email.ua", "+380990000002", "TestCity2, TestStreet2 2");

        Client client3 = new Client(
                "TestName3 TestSurname3", "1980-03-03", "married",
                "male", "German", 44, "employed", "CC300003",
                "Germany", "test3@email.de", "+490000000003", "TestCity3, TestStreet3 3");

        System.out.println(client1);
        System.out.println(client2);
        System.out.println(client3);
        System.out.printf("IBANs: %s | %s%n", client1.getIban(), client3.getIban());

        section("2. Відкриття рахунків (бонуси за кілька рахунків)");

        SavingsAccount client1acc1 = new SavingsAccount(client1, 500.0, "UA001", Currency.UAH);
        CreditAccount  client1acc2 = new CreditAccount(client1, 200.0, "UA002", Currency.UAH, 5000.0);
        PremiumAccount client1acc3 = new PremiumAccount(client1, 2000.0, "UA003", Currency.EUR, "TestManager1");

        repo.addAccount(client1acc1);
        repo.addAccount(client1acc2);
        repo.addAccount(client1acc3);

        SavingsAccount client2acc1 = new SavingsAccount(client2, 1000.0, "UA010", Currency.UAH);
        SavingsAccount client3acc1   = new SavingsAccount(client3, 10000.0, "DE001", Currency.EUR);

        repo.addAccount(client2acc1);
        repo.addAccount(client3acc1);

        System.out.printf("Client1 bonus pts after 3 accounts: %d%n", client1.getBonusPoints());

        section("3. Банківські картки (Luhn, PIN, ліміти, статус)");

        Card debitCard  = new Card(client1acc1, CardType.DEBIT,  2000.0, 20000.0, "1234");
        Card creditCard = new Card(client1acc2, CardType.CREDIT, 5000.0, 50000.0, "5678");
        Card virtualCard= new Card(client2acc1,CardType.VIRTUAL, 500.0,  5000.0, "9999");

        client1.addCard(debitCard);    // 1st
        client1.addCard(creditCard);   // 2nd — +150 pts cashback 1.5%

        client2.addCard(virtualCard);

        System.out.println(debitCard);
        System.out.println(creditCard);

        // Платіж карткою
        debitCard.pay(150.0, "1234");
        System.out.println("Daily used: " + debitCard.getUsedToday());

        // Блокування
        creditCard.block();
        try { creditCard.pay(100.0, "5678"); }
        catch (BankException e) { System.out.println("  [CARD] " + e.getMessage()); }

        creditCard.unblock();

        // Зміна PIN
        debitCard.changePin("1234", "4321");
        System.out.println("PIN changed for *" + debitCard.getLast4());

        System.out.printf("Client1 total bonus pts: %d%n", client1.getBonusPoints());

        section("4. Транзакції та баланси");

        client1acc1.deposit(500.0);
        client1acc1.withdraw(100.0);
        client1acc1.transfer(client2acc1, 200.0);

        client1acc3.deposit(500.0);
        client1acc3.withdraw(300.0);        // premium — без комісії

        System.out.println("\nTransaction history for UA001:");
        for (var tx : client1acc1.getHistory())
            System.out.println("  " + tx);

        section("5. Щомісячні комісії та відсотки");

        // Спочатку поповнимо bankFunds
        BankAccount.setBankFunds(5000.0);

        repo.applyMonthlyFeeAll();
        repo.applyInterestAll();

        System.out.println("\nBalances after fees/interest:");
        for (BankAccount acc : repo.getAll())
            System.out.printf("  %s%n", acc);

        section("6. Кредити (Іпотека та Безвідсотковий)");

        // Підвищуємо рейтинг для іпотеки
        client1.updateCreditScore(+160);   // 500 + 160 = 660 ≥ 650
        System.out.printf("Client1 credit score: %d | Mortgage eligible: %b%n",
                client1.getCreditScore(), client1.isEligibleForMortgage());

        MortgageLoan mortgage = new MortgageLoan(
                "LN001", client1, client1acc1, 100_000.0, 240, "TestCity1, TestStreet1 1 apt.1");
        repo.addLoan(mortgage);
        System.out.println(mortgage);
        System.out.printf("Monthly payment: %.2f UAH%n", mortgage.calculateMonthlyPayment());

        // Безвідсотковий кредит для Client2 (потрібно score ≥ 720 + 2 рахунки)
        client2.updateCreditScore(+230);   // 500 + 230 = 730 ≥ 720
        repo.addAccount(new SavingsAccount(client2, 100.0, "UA011", Currency.UAH)); // 2й рахунок
        System.out.printf("Client2 credit score: %d | ZeroLoan eligible: %b%n",
                client2.getCreditScore(), client2.isEligibleForZeroInterestLoan());

        ZeroInterestLoan zeroLoan = new ZeroInterestLoan(
                "LN002", client2, client2acc1, 10_000.0, 12, "Home renovation project");
        repo.addLoan(zeroLoan);
        System.out.println(zeroLoan);
        System.out.printf("Monthly payment: %.2f UAH (0%% interest)%n",
                zeroLoan.calculateMonthlyPayment());

        // Погашення платежу
        zeroLoan.makePayment(zeroLoan.calculateMonthlyPayment());

        section("7. Сповіщення клієнта");

        List<Notification> notifs = client1.getUnreadNotifications();
        System.out.println("Client1 unread notifications: " + notifs.size());
        notifs.forEach(n -> System.out.println("  " + n));

        section("8. Bank Info");

        System.out.printf("Total accounts   : %d%n",  repo.size());
        System.out.printf("Clients          : %d%n",  repo.getAllClients().size());
        System.out.printf("Active loans     : %d%n",  repo.getLoans().size());
        System.out.printf("Total balance    : %.2f%n", repo.getTotalBalance());
        System.out.printf("Bank funds       : %.2f%n", BankAccount.getBankFunds());

        section("9. Збереження та завантаження");

        repo.save();

        Repo repo2 = new Repo();
        repo2.load();
        System.out.println("Reload accounts: " + repo2.size()
                + " | loans: " + repo2.getLoans().size());
        repo2.getAll().forEach(a -> System.out.println("  " + a));
    }

    private static void header(String t) {
        System.out.println("  " + t);
    }

    private static void section(String t) {
        System.out.println("\n " + t + " " + "".repeat(Math.max(0, 54 - t.length())));
    }
}

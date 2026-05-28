package BankingSystem.core;


import java.io.*;
import java.util.*;


public class Repo {

    private static final String FILE_PATH = "bankv2_data.dat";

    private final List<BankAccount>        accounts    = new ArrayList<>();
    private final Map<String, BankAccount> byId        = new HashMap<>();
    private final Map<String, Client>      clients     = new HashMap<>();
    private final List<Loan>               loans       = new ArrayList<>();

    // Рахунки

    public void addAccount(BankAccount account) {
        if (byId.containsKey(account.getAccountId()))
            throw new BankException("Account ID already exists: " + account.getAccountId());
        accounts.add(account);
        byId.put(account.getAccountId(), account);
        // реєструємо клієнта якщо новий
        clients.putIfAbsent(account.getClient().getClientId(), account.getClient());
        account.getClient().addAccount(account);
    }

    public BankAccount getById(String id) {
        BankAccount acc = byId.get(id);
        if (acc == null) throw new BankException("Account not found: " + id);
        return acc;
    }

    public BankAccount getByIndex(int i) {
        if (i < 0 || i >= accounts.size())
            throw new BankException("Invalid index: " + i);
        return accounts.get(i);
    }

    public List<BankAccount> getAll()             { return Collections.unmodifiableList(accounts); }
    public boolean isEmpty()                       { return accounts.isEmpty(); }
    public int size()                              { return accounts.size(); }

    // Клієнт

    public Client getClientById(String uuid) {
        Client c = clients.get(uuid);
        if (c == null) throw new BankException("Client not found: " + uuid);
        return c;
    }

    public Collection<Client> getAllClients()      { return Collections.unmodifiableCollection(clients.values()); }

    // Кредити

    public void addLoan(Loan loan)                 { loans.add(loan); }
    public List<Loan> getLoans()                   { return Collections.unmodifiableList(loans); }

    // Масові операції

    public void applyMonthlyFeeAll() {
        for (BankAccount acc : accounts) {
            if (!acc.isActive()) continue;
            try { acc.applyMonthlyFee(); }
            catch (BankException e) {
                System.out.printf("  [SKIP] %s: %s%n", acc.getAccountId(), e.getMessage());
            }
        }
    }

    public void applyInterestAll() {
        for (BankAccount acc : accounts) {
            if (!acc.isActive()) continue;
            try { acc.applyInterest(); }
            catch (BankException e) {
                System.out.printf("  [SKIP] %s: %s%n", acc.getAccountId(), e.getMessage());
            }
        }
    }

    public double getTotalBalance() {
        return accounts.stream().mapToDouble(BankAccount::getBalance).sum();
    }

    // Серіалізація

    public void save() {
        try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            // зберігаємо accounts (клієнти і картки збережуться через посилання)
            out.writeObject(new ArrayList<>(accounts));
            out.writeObject(new ArrayList<>(loans));
            System.out.println("Saved " + accounts.size() + " accounts → " + FILE_PATH);
        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void load() {
        File f = new File(FILE_PATH);
        if (!f.exists()) { System.out.println("No save file found."); return; }
        try (ObjectInputStream in =
                     new ObjectInputStream(new FileInputStream(FILE_PATH))) {

            List<BankAccount> loaded      = (List<BankAccount>) in.readObject();
            List<Loan>        loadedLoans = (List<Loan>) in.readObject();

            accounts.clear(); byId.clear(); clients.clear(); loans.clear();

            for (BankAccount acc : loaded) {
                accounts.add(acc);
                byId.put(acc.getAccountId(), acc);
                clients.putIfAbsent(acc.getClient().getClientId(), acc.getClient());
            }
            loans.addAll(loadedLoans);
            System.out.println("Loaded " + accounts.size() + " accounts, "
                    + loans.size() + " loans.");
        } catch (Exception e) {
            System.out.println("Load error: " + e.getMessage());
        }
    }
}

package BankingSystem.core;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;

public class Client implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String    clientId;
    private       String    fullName;
    private       String    birthDate;
    private       String    maritalStatus;
    private       String    gender;
    private       String    nationality;
    private       int       age;
    private       String    employmentStatus;
    private       String    passportNumber;
    private       String    countryOfResidence;

    private String email;
    private String phone;
    private String address;

    private       int       creditScore;
    private final LocalDate registrationDate;
    private final String    iban;

    // Колекції
    private final List<BankAccount>  accounts      = new ArrayList<>();
    private final List<Card>     cards         = new ArrayList<>();
    private final List<Notification> notifications = new ArrayList<>();

    private int bonusPoints = 0;

    // Конструктор

    public Client(String fullName, String birthDate, String maritalStatus,
                  String gender, String nationality, int age,
                  String employmentStatus, String passportNumber,
                  String countryOfResidence, String email,
                  String phone, String address) {
        this.clientId          = UUID.randomUUID().toString();
        this.fullName          = fullName;
        this.birthDate         = birthDate;
        this.maritalStatus     = maritalStatus;
        this.gender            = gender;
        this.nationality       = nationality;
        this.age               = age;
        this.employmentStatus  = employmentStatus;
        this.passportNumber    = passportNumber;
        this.countryOfResidence = countryOfResidence;
        this.email             = email;
        this.phone             = phone;
        this.address           = address;
        this.creditScore       = 500;
        this.registrationDate  = LocalDate.now();
        this.iban              = IbanGenerator.generate(countryOfResidence);
    }

    // Рахунки

    public void addAccount(BankAccount account) {
        accounts.add(account);
        applyMultiAccountBonus();
        addNotification(NotificationType.INFO,
                "New account opened: " + account.getAccountId()
                        + " (" + account.getClass().getSimpleName() + ")");
    }

    private void applyMultiAccountBonus() {
        switch (accounts.size()) {
            case 2 -> {
                bonusPoints += 100;
                addNotification(NotificationType.BONUS,
                        " +100 bonus pts — 2nd account opened! Welcome offer activated.");
            }
            case 3 -> {
                bonusPoints += 250;
                addNotification(NotificationType.BONUS,
                        " +250 bonus pts — 3 accounts! Premium cross-product rate unlocked.");
            }
            default -> {
                if (accounts.size() >= 4) {
                    bonusPoints += 500;
                    addNotification(NotificationType.BONUS,
                            " +500 bonus pts — VIP multi-account holder!");
                }
            }
        }
    }

    // Картки

    public void addCard(Card card) {
        cards.add(card);
        applyMultiCardBonus();
        addNotification(NotificationType.CARD,
                "Card issued: **** " + card.getLast4()
                        + " (" + card.getCardType() + ")");
    }

    private void applyMultiCardBonus() {
        switch (cards.size()) {
            case 2 -> {
                bonusPoints += 150;
                addNotification(NotificationType.BONUS,
                        " +150 pts — 2nd card! Cashback 1.5% activated.");
            }
            case 3 -> {
                bonusPoints += 300;
                addNotification(NotificationType.BONUS,
                        " +300 pts — 3 cards! Cashback 2% + travel insurance.");
            }
            default -> {
                if (cards.size() >= 4) {
                    bonusPoints += 600;
                    addNotification(NotificationType.BONUS,
                            " +600 pts — Elite cardholder! Lounge access granted.");
                }
            }
        }
    }

    // Кредитний рейтинг

    public void updateCreditScore(int delta) {
        int before   = creditScore;
        creditScore  = Math.max(300, Math.min(850, creditScore + delta));
        String dir   = delta >= 0 ? " improved" : " decreased";
        addNotification(NotificationType.INFO,
                String.format("Credit score %s by %d: %d → %d",
                        dir, Math.abs(delta), before, creditScore));
    }

    // Мінімум: score ≥ 650, вік 21–65, employed

    public boolean isEligibleForMortgage() {
        return creditScore >= 650 && age >= 21 && age <= 65
                && "employed".equalsIgnoreCase(employmentStatus);
    }

    // Мінімум: score ≥ 720 + мінімум 2 рахунки в банку

    public boolean isEligibleForZeroInterestLoan() {
        return creditScore >= 720 && accounts.size() >= 2;
    }

    // Сповіщення

    public void addNotification(NotificationType type, String message) {
        notifications.add(new Notification(type, message));
    }

    public List<Notification> getUnreadNotifications() {
        List<Notification> unread = new ArrayList<>();
        for (Notification n : notifications) {
            if (!n.isRead()) { unread.add(n); n.markRead(); }
        }
        return unread;
    }

    public List<Notification> getAllNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    // Геттери

    public String          getClientId()           { return clientId; }
    public String          getFullName()            { return fullName; }
    public String          getBirthDate()           { return birthDate; }
    public String          getGender()              { return gender; }
    public int             getAge()                 { return age; }
    public String          getEmploymentStatus()    { return employmentStatus; }
    public String          getPassportNumber()      { return passportNumber; }
    public String          getCountryOfResidence()  { return countryOfResidence; }
    public String          getEmail()               { return email; }
    public String          getPhone()               { return phone; }
    public String          getAddress()             { return address; }
    public int             getCreditScore()         { return creditScore; }
    public String          getIban()                { return iban; }
    public LocalDate       getRegistrationDate()    { return registrationDate; }
    public int             getBonusPoints()         { return bonusPoints; }
    public List<BankAccount> getAccounts()          { return Collections.unmodifiableList(accounts); }
    public List<Card>    getCards()             { return Collections.unmodifiableList(cards); }

    // Сеттери

    public void setEmail(String email)   { this.email   = email; }
    public void setPhone(String phone)   { this.phone   = phone; }
    public void setAddress(String addr)  { this.address = addr; }

    @Override
    public String toString() {
        return String.format(
                "Client{id=%.8s, name='%s', score=%d, iban='%s', accounts=%d, cards=%d, bonus=%d pts}",
                clientId, fullName, creditScore, iban,
                accounts.size(), cards.size(), bonusPoints);
    }
}

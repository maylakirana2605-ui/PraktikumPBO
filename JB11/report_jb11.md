# Laporan Praktikum: Pertemuan 11 - SOLID Principle dan Collections

**Mata Kuliah:** Praktikum Pemrograman Berbasis Objek (RTI253008)  
**Pertemuan:** 11 (Minggu 11)  
**Topik:** Collections (`ArrayList`, `LinkedHashMap`), Single Responsibility Principle (SRP), Dependency Inversion Principle (DIP), Open/Closed Principle (OCP), Liskov Substitution Principle (LSP), dan Interface Segregation Principle (ISP)  
**Package:** `id.ac.polinema`

---

## Langkah 1 - 3: Baseline Bank Mini (Berbasis Array)

### 1. Kode Program (`src/id/ac/polinema/`)

#### `Customer.java`
```java
package id.ac.polinema;

public class Customer {
    private String name;
    private String phone;

    public Customer(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }
}
```

#### `InsufficientBalanceException.java`
```java
package id.ac.polinema;

public class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
```

#### `InterestBearing.java`
```java
package id.ac.polinema;

public interface InterestBearing {
    void applyInterest();
}
```

#### `SavingsAccount.java`
```java
package id.ac.polinema;

public class SavingsAccount extends Account implements InterestBearing {
    private static final double MINIMUM_BALANCE = 50000;
    private double interestRate;

    public SavingsAccount(String accountNumber, Customer owner, double balance, double interestRate) {
        super(accountNumber, owner, balance);
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return amount > 0 && (getBalance() - amount) >= MINIMUM_BALANCE;
    }

    @Override
    public double monthlyFee() {
        return 0;
    }

    @Override
    public void applyInterest() {
        double interest = getBalance() * interestRate;
        deposit(interest);
    }

    @Override
    public void printInfo() {
        super.printInfo();
        System.out.println("Account type: Savings, interest rate: " + interestRate);
    }
}
```

#### `CheckingAccount.java`
```java
package id.ac.polinema;

public class CheckingAccount extends Account {
    private static final double MONTHLY_FEE = 15000;
    private double overdraftLimit;

    public CheckingAccount(String accountNumber, Customer owner, double balance, double overdraftLimit) {
        super(accountNumber, owner, balance);
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return amount > 0 && amount <= getBalance() + overdraftLimit;
    }

    @Override
    public double monthlyFee() {
        return MONTHLY_FEE;
    }

    @Override
    public void printInfo() {
        super.printInfo();
        System.out.println("Account type: Checking, overdraft limit: " + overdraftLimit);
    }
}
```

### 2. Output Checkpoint Langkah 3
```text
Withdrawal failed: A003: insufficient balance for a withdrawal of 70000.0
Withdrawal succeeded, new balance: 70000.0
A001 interest applied, new balance: 505000.0
A001 monthly fee: 0.0
A002 monthly fee: 15000.0
A003 interest applied, new balance: 71400.0
A003 monthly fee: 0.0
```

---

## Langkah 4 - 6: Versi Final (Collections + SRP + DIP)

Berikut adalah kode program versi final setelah beralih dari `Account[]` ke `LinkedHashMap`, menambahkan `Transaction` & `TransactionType` (SRP), serta memisahkan penyimpanan ke `AccountRepository` dan `InMemoryAccountRepository` (DIP).

#### `TransactionType.java`
```java
package id.ac.polinema;

public enum TransactionType {
    DEPOSIT, WITHDRAW
}
```

#### `Transaction.java`
```java
package id.ac.polinema;

public class Transaction {
    private TransactionType type;
    private double amount;

    public Transaction(TransactionType type, double amount) {
        this.type = type;
        this.amount = amount;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return type + " " + amount;
    }
}
```

#### `Account.java` (Final - dengan riwayat `List<Transaction>`)
```java
package id.ac.polinema;

import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    private String accountNumber;
    private Customer owner;
    private double balance;
    private List<Transaction> history = new ArrayList<>();

    public Account(String accountNumber, Customer owner, double balance) {
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> getHistory() {
        return history;
    }

    public boolean deposit(double amount) {
        if (amount <= 0) {
            return false;
        }
        balance += amount;
        history.add(new Transaction(TransactionType.DEPOSIT, amount));
        return true;
    }

    public boolean deposit(double amount, String note) {
        if (!deposit(amount)) {
            return false;
        }
        System.out.println(accountNumber + " deposit note: " + note);
        return true;
    }

    public void withdraw(double amount) throws InsufficientBalanceException {
        if (!canWithdraw(amount)) {
            throw new InsufficientBalanceException(
                    accountNumber + ": insufficient balance for a withdrawal of " + amount);
        }
        balance -= amount;
        history.add(new Transaction(TransactionType.WITHDRAW, amount));
    }

    protected boolean canWithdraw(double amount) {
        return amount > 0 && amount <= balance;
    }

    public void printInfo() {
        System.out.println(accountNumber + " " + owner.getName() + " balance: " + balance);
    }

    public abstract double monthlyFee();
}
```

#### `AccountRepository.java`
```java
package id.ac.polinema;

import java.util.Collection;

public interface AccountRepository {
    void save(Account account);
    Account findByNumber(String accountNumber);
    Collection<Account> findAll();
}
```

#### `InMemoryAccountRepository.java`
```java
package id.ac.polinema;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class InMemoryAccountRepository implements AccountRepository {
    private Map<String, Account> accounts = new LinkedHashMap<>();

    @Override
    public void save(Account account) {
        accounts.put(account.getAccountNumber(), account);
    }

    @Override
    public Account findByNumber(String accountNumber) {
        return accounts.get(accountNumber);
    }

    @Override
    public Collection<Account> findAll() {
        return accounts.values();
    }
}
```

#### `Bank.java` (Final - bergantung pada `AccountRepository`)
```java
package id.ac.polinema;

public class Bank {
    private AccountRepository repository;

    public Bank(AccountRepository repository) {
        this.repository = repository;
    }

    public boolean addAccount(Account account) {
        if (repository.findByNumber(account.getAccountNumber()) != null) {
            return false;
        }
        repository.save(account);
        return true;
    }

    public Account findAccount(String accountNumber) {
        return repository.findByNumber(accountNumber);
    }

    public void printAllAccounts() {
        for (Account acc : repository.findAll()) {
            acc.printInfo();
        }
    }

    public void printMonthlyFees() {
        for (Account acc : repository.findAll()) {
            System.out.println(acc.getAccountNumber() + " fee: " + acc.monthlyFee());
        }
    }

    public void processMonthEnd() {
        for (Account acc : repository.findAll()) {
            if (acc instanceof InterestBearing bearing) {
                bearing.applyInterest();
                System.out.println(acc.getAccountNumber() + " interest applied, new balance: " + acc.getBalance());
            }
            System.out.println(acc.getAccountNumber() + " monthly fee: " + acc.monthlyFee());
        }
    }

    public void printHistory(String accountNumber) {
        Account acc = findAccount(accountNumber);
        if (acc == null) {
            System.out.println("Account not found: " + accountNumber);
            return;
        }
        for (Transaction t : acc.getHistory()) {
            System.out.println(accountNumber + " " + t);
        }
    }
}
```

### Output Checkpoint Langkah 6
```text
Withdrawal failed: A003: insufficient balance for a withdrawal of 70000.0
Withdrawal succeeded, new balance: 70000.0
A001 interest applied, new balance: 505000.0
A001 monthly fee: 0.0
A002 monthly fee: 15000.0
A003 interest applied, new balance: 71400.0
A003 monthly fee: 0.0
A003 WITHDRAW 30000.0
A003 DEPOSIT 1400.0
```

---

## Langkah 7: Verifikasi OCP, LSP, dan ISP

1. **Open/Closed Principle (OCP):** Hasil pencarian (`Ctrl+F`) kata `SavingsAccount` dan `CheckingAccount` di dalam `Account.java` dan `Bank.java` tidak menemukan satu pun kecocokan. Artinya, kedua kelas tersebut tertutup untuk modifikasi tetapi terbuka untuk perluasan melalui subclass baru.
2. **Liskov Substitution Principle (LSP):** Pada `Bank.processMonthEnd()`, pemanggilan `acc.monthlyFee()` bekerja dengan benar untuk setiap subclass (`0.0` untuk `SavingsAccount` dan `15000.0` untuk `CheckingAccount`) tanpa percabangan `if/else` per jenis class.
3. **Interface Segregation Principle (ISP):** Interface `InterestBearing` hanya diimplementasikan oleh `SavingsAccount` dan tidak muncul sama sekali di `CheckingAccount`, sehingga `CheckingAccount` tidak dipaksa mengimplementasikan method bunga yang tidak relevan.

---

## Tugas Mandiri: `BusinessAccount`

### 1. Kode Program

#### `BusinessAccount.java`
```java
package id.ac.polinema;

public class BusinessAccount extends Account {
    private static final double MINIMUM_BALANCE = 1000000;

    public BusinessAccount(String accountNumber, Customer owner, double balance) {
        super(accountNumber, owner, balance);
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return amount > 0 && (getBalance() - amount) >= MINIMUM_BALANCE;
    }

    @Override
    public double monthlyFee() {
        return 0;
    }

    @Override
    public void printInfo() {
        super.printInfo();
        System.out.println("Account type: Business");
    }
}
```

#### `Main.java` (Final - dengan `BusinessAccount`)
```java
package id.ac.polinema;

public class Main {
    public static void main(String[] args) {
        Customer customer1 = new Customer("Nadia", "0812-0000-0001");
        SavingsAccount acc1 = new SavingsAccount("A001", customer1, 500000, 0.01);

        Customer customer2 = new Customer("Sari", "0812-0000-0002");
        CheckingAccount acc2 = new CheckingAccount("A002", customer2, 200000, 50000);

        Customer customer3 = new Customer("Rian", "0812-0000-0003");
        SavingsAccount savings = new SavingsAccount("A003", customer3, 100000, 0.02);

        Customer customer4 = new Customer("Budi", "0812-0000-0004");
        BusinessAccount business = new BusinessAccount("A004", customer4, 2000000);

        try {
            savings.withdraw(70000);
        } catch (InsufficientBalanceException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }

        try {
            savings.withdraw(30000);
            System.out.println("Withdrawal succeeded, new balance: " + savings.getBalance());
        } catch (InsufficientBalanceException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }

        Bank bank = new Bank(new InMemoryAccountRepository());
        bank.addAccount(acc1);
        bank.addAccount(acc2);
        bank.addAccount(savings);
        bank.addAccount(business);

        bank.processMonthEnd();
        bank.printAllAccounts();
    }
}
```

### 2. Output Program Tugas Mandiri
```text
Withdrawal failed: A003: insufficient balance for a withdrawal of 70000.0
Withdrawal succeeded, new balance: 70000.0
A001 interest applied, new balance: 505000.0
A001 monthly fee: 0.0
A002 monthly fee: 15000.0
A003 interest applied, new balance: 71400.0
A003 monthly fee: 0.0
A004 monthly fee: 0.0
A001 Nadia balance: 505000.0
Account type: Savings, interest rate: 0.01
A002 Sari balance: 200000.0
Account type: Checking, overdraft limit: 50000.0
A003 Rian balance: 71400.0
Account type: Savings, interest rate: 0.02
A004 Budi balance: 2000000.0
Account type: Business
```

### 3. Jawaban Pertanyaan Tugas Mandiri

- **(a) Prinsip SOLID yang dibuktikan oleh fakta bahwa `Account.java` dan `Bank.java` tidak berubah sama sekali setelah `BusinessAccount` ditambahkan:**  
  Fakta ini membuktikan **Open/Closed Principle (OCP)** sekaligus **Liskov Substitution Principle (LSP)**. Sistem terbuka untuk diperluas dengan menambahkan subclass `BusinessAccount`, namun tertutup untuk diubah karena kode lama (`Account.java` dan `Bank.java`) tidak perlu disentuh sedikit pun. `BusinessAccount` juga dapat langsung menggantikan tipe `Account` di dalam `Bank` dan diproses secara polimorfik tanpa menimbulkan error.

- **(b) Mengapa `BusinessAccount` otomatis diperlakukan benar (tidak dikenai bunga) ketika `processMonthEnd()` memakai `instanceof InterestBearing`?**  
  Karena `processMonthEnd()` memeriksa kemampuan (kontrak interface `InterestBearing`), bukan nama class konkret seperti `SavingsAccount`. Oleh karena `BusinessAccount` tidak meng-implements `InterestBearing`, pengecekan `acc instanceof InterestBearing` otomatis bernilai `false`, sehingga bunga tidak diterapkan meskipun `Bank.java` tidak pernah mengetahui keberadaan `BusinessAccount`. Ini merupakan penerapan **Interface Segregation Principle (ISP)**.

- **(c) Mengapa `Bank.java` tidak perlu diubah satu baris pun jika `InMemoryAccountRepository` diganti dengan penyimpanan database, dan prinsip SOLID mana yang membuatnya mungkin?**  
  Hal ini dimungkinkan oleh **Dependency Inversion Principle (DIP)**. Kelas tingkat tinggi (`Bank`) hanya bergantung pada abstraksi (interface `AccountRepository`), bukan pada implementasi konkretnya (`InMemoryAccountRepository`). Selama kelas database baru tersebut meng-implements `AccountRepository`, kita cukup mengganti objek yang dikirim ke constructor `Bank` di `Main.java` tanpa menyentuh `Bank.java`.
# Laporan Praktikum: Pertemuan 9 - Polimorfisme

**Mata Kuliah:** Praktikum Pemrograman Berbasis Objek (RTI253008)  
**Nama:** MAYLA AYU KIRANA NATHANIELA
**Kelas:** TI 2G
**No Absen:** 14
**Pertemuan:** 9 (Minggu 9)  
**Topik:** Polimorfisme, Virtual Method Invocation, Heterogeneous Collection, Polymorphic Argument, `instanceof`, dan Object Casting  

---

## Percobaan 1: Bentuk Dasar Polimorfisme

### 1. Kode Program

#### Package: `id.ac.polinema.polimorfisme.gambaran`

**`GambaranDasar.java`**
```java
package id.ac.polinema.polimorfisme.gambaran;

public class GambaranDasar {
    interface Vegetarian {}
    static class Animal {}
    static class Deer extends Animal implements Vegetarian {}
    static class Lion extends Animal {}

    public static void main(String[] args) {
        Deer d = new Deer();
        Lion l = new Lion();

        Animal a = d;          // valid: Deer adalah Animal
        Animal a2 = l;         // valid: Lion adalah Animal
        Vegetarian v = d;      // valid: Deer implements Vegetarian
        // Vegetarian v2 = l;  // tidak valid: Lion tidak implements Vegetarian

        System.out.println("a menunjuk objek " + a.getClass().getSimpleName());
        System.out.println("a2 menunjuk objek " + a2.getClass().getSimpleName());
        System.out.println("v menunjuk objek " + v.getClass().getSimpleName());
    }
}
```

#### Output `GambaranDasar`
```text
a menunjuk objek Deer
a2 menunjuk objek Lion
v menunjuk objek Deer
```

#### Tabel Eksperimen (Langkah 4)
| Perubahan | Pesan Error |
| :--- | :--- |
| Aktifkan baris `Vegetarian v2 = l;` | `incompatible types: Lion cannot be converted to Vegetarian` |

---

#### Package: `id.ac.polinema.polimorfisme.pegawai`

**`Employee.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public class Employee {
    protected String name;

    public Employee(String name) {
        this.name = name;
    }

    public String getEmployeeInfo() {
        return "Name = " + name;
    }
}
```

**`Payable.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public interface Payable {
    int getPaymentAmount();
}
```

**`InternshipEmployee.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public class InternshipEmployee extends Employee {
    private int length;

    public InternshipEmployee(String name, int length) {
        super(name);
        this.length = length;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    @Override
    public String getEmployeeInfo() {
        String info = super.getEmployeeInfo() + "\n";
        info += "Registered as internship employee for " + length + " month/s\n";
        return info;
    }
}
```

**`PermanentEmployee.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public class PermanentEmployee extends Employee implements Payable {
    private int salary;

    public PermanentEmployee(String name, int salary) {
        super(name);
        this.salary = salary;
    }

    public int getSalary() {
        return salary;
    }

    public void setSalary(int salary) {
        this.salary = salary;
    }

    @Override
    public int getPaymentAmount() {
        return (int) (salary + 0.05 * salary); // gaji + bonus 5%
    }

    @Override
    public String getEmployeeInfo() {
        String info = super.getEmployeeInfo() + "\n";
        info += "Registered as permanent employee with salary " + salary + "\n";
        return info;
    }
}
```

**`ElectricityBill.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public class ElectricityBill implements Payable {
    private int kwh;
    private String category;

    public ElectricityBill(int kwh, String category) {
        this.kwh = kwh;
        this.category = category;
    }

    public int getKwh() {
        return kwh;
    }

    public void setKwh(int kwh) {
        this.kwh = kwh;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public int getPaymentAmount() {
        return kwh * getBasePrice();
    }

    public int getBasePrice() {
        return switch (category) {
            case "R-1" -> 100;
            case "R-2" -> 200;
            default -> 0;
        };
    }

    public String getBillInfo() {
        return "kWH = " + kwh + "\n"
                + "Category = " + category + " (" + getBasePrice() + " per kWH)\n";
    }
}
```

**`MainPercobaan1.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public class MainPercobaan1 {
    public static void main(String[] args) {
        PermanentEmployee pEmp = new PermanentEmployee("Dedik", 500);
        InternshipEmployee iEmp = new InternshipEmployee("Sunarto", 5);
        ElectricityBill eBill = new ElectricityBill(5, "R-1");
        Employee e;
        Payable p;

        e = pEmp;
        System.out.println("e menunjuk objek " + e.getClass().getSimpleName());
        e = iEmp;
        System.out.println("e menunjuk objek " + e.getClass().getSimpleName());
        p = pEmp;
        System.out.println("p menunjuk objek " + p.getClass().getSimpleName());
        p = eBill;
        System.out.println("p menunjuk objek " + p.getClass().getSimpleName());
    }
}
```

#### Output `MainPercobaan1`
```text
e menunjuk objek PermanentEmployee
e menunjuk objek InternshipEmployee
p menunjuk objek PermanentEmployee
p menunjuk objek ElectricityBill
```

#### Tabel Eksperimen (Langkah 10)
| Tambahan pada `main` | Pesan Error |
| :--- | :--- |
| `p = iEmp;` | `incompatible types: InternshipEmployee cannot be converted to Payable` |
| `e = eBill;` | `incompatible types: ElectricityBill cannot be converted to Employee` |

### 2. Jawaban Pertanyaan Percobaan 1
1. **Class apa saja yang merupakan turunan dari class `Employee`?**  
   `PermanentEmployee` dan `InternshipEmployee` (keduanya menggunakan kata kunci `extends Employee`).
2. **Class apa saja yang meng-implements interface `Payable`?**  
   `PermanentEmployee` dan `ElectricityBill` (keduanya menggunakan kata kunci `implements Payable`).
3. **Pada `MainPercobaan1`, mengapa `e` dapat diisi dengan objek `pEmp` (`PermanentEmployee`) dan `iEmp` (`InternshipEmployee`)?**  
   Karena `e` bertipe superclass `Employee`, sedangkan `PermanentEmployee` dan `InternshipEmployee` merupakan subclass dari `Employee` (memiliki relasi *is-a*).
4. **Pada `MainPercobaan1`, mengapa `p` dapat diisi dengan objek `pEmp` (`PermanentEmployee`) dan `eBill` (`ElectricityBill`)?**  
   Karena `p` bertipe interface `Payable`, dan baik `PermanentEmployee` maupun `ElectricityBill` sama-sama meng-implements interface `Payable`.
5. **Apa penyebab error pada `p = iEmp;` dan `e = eBill;`? Bandingkan dengan error pada `Vegetarian v2 = l;`.**  
   Ketiganya menyebabkan error kompilasi `incompatible types`. Pada `p = iEmp;`, `InternshipEmployee` tidak meng-implements `Payable`. Pada `e = eBill;`, `ElectricityBill` bukan turunan dari `Employee`. Hal ini sama persis dengan `Vegetarian v2 = l;` di mana `Lion` tidak meng-implements `Vegetarian`, sehingga tidak memenuhi relasi tipe yang valid bagi compiler.
6. **Pada `GambaranDasar`, variabel `a` bertipe `Animal`, tetapi `getClass()` menampilkan `Deer`. Apa beda tipe referensi dan tipe objek?**  
   **Tipe referensi** adalah tipe data variabel yang dideklarasikan di kode sumber (diperiksa saat kompilasi, menentukan method/atribut apa saja yang boleh diakses), dalam hal ini `Animal`. **Tipe objek** adalah class asli dari objek yang dibuat di memori dengan keyword `new` (diketahui saat runtime), dalam hal ini `Deer`.
7. **Ambil kesimpulan tentang konsep dan bentuk dasar polimorfisme.**  
   Polimorfisme adalah kemampuan satu objek untuk memiliki banyak bentuk. Bentuk dasarnya adalah sebuah variabel referensi bertipe superclass atau interface dapat menunjuk ke objek dari subclass atau class implementornya.

---

## Percobaan 2: Virtual Method Invocation

### 1. Kode Program

**`MainPercobaan2.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public class MainPercobaan2 {
    public static void main(String[] args) {
        PermanentEmployee pEmp = new PermanentEmployee("Dedik", 500);
        Employee e;
        e = pEmp;
        System.out.println(e.getEmployeeInfo());
        System.out.println("--------------------");
        System.out.println(pEmp.getEmployeeInfo());

        InternshipEmployee iEmp = new InternshipEmployee("Sunarto", 5);
        e = iEmp;
        System.out.println("--------------------");
        System.out.println(e.getEmployeeInfo()); // pernyataan sama, objek berbeda
    }
}
```

#### Output `MainPercobaan2`
```text
Name = Dedik
Registered as permanent employee with salary 500

--------------------
Name = Dedik
Registered as permanent employee with salary 500

--------------------
Name = Sunarto
Registered as internship employee for 5 month/s
```

#### Tabel Eksperimen (Langkah 4)
| Perubahan | Pesan Error |
| :--- | :--- |
| Panggil `e.getSalary()` pada `e` bertipe `Employee` | `cannot find symbol: method getSalary() location: variable e of type Employee` |

### 2. Jawaban Pertanyaan Percobaan 2
1. **Pada langkah 1, mengapa `e.getEmployeeInfo()` dan `pEmp.getEmployeeInfo()` menghasilkan hasil yang sama?**  
   Karena baik variabel `e` maupun `pEmp` sama-sama menunjuk ke objek yang sama di memori, yaitu objek `PermanentEmployee` milik "Dedik". Saat dijalankan, JVM memanggil method `getEmployeeInfo()` milik objek `PermanentEmployee`.
2. **Mengapa pemanggilan `e.getEmployeeInfo()` disebut pemanggilan method virtual, sedangkan `pEmp.getEmployeeInfo()` tidak?**  
   Karena `e` bertipe referensi `Employee` (superclass) sehingga saat kompilasi yang dikenali adalah `getEmployeeInfo()` milik `Employee`, namun saat runtime yang dieksekusi adalah versi overriding milik `PermanentEmployee`. Sedangkan pada `pEmp`, tipe referensi dan tipe objeknya sudah sama (`PermanentEmployee`).
3. **Jelaskan maksud virtual method invocation. Mengapa disebut virtual?**  
   *Virtual method invocation* adalah pemanggilan method hasil overriding melalui referensi polimorfik. Disebut virtual karena method yang dikenali compiler (berdasarkan tipe referensi) berbeda dengan method yang benar-benar dijalankan oleh JVM saat program berjalan (berdasarkan tipe objek aslinya / *dynamic method dispatch*).
4. **Pada langkah 3, mengapa pernyataan `e.getEmployeeInfo()` yang sama menghasilkan keluaran berbeda?**  
   Karena objek yang ditunjuk oleh variabel `e` telah berubah dari `PermanentEmployee` menjadi `InternshipEmployee`. JVM secara dinamis memilih versi `getEmployeeInfo()` sesuai tipe objek yang sedang ditunjuk.
5. **Pada langkah 4, mengapa `e.getSalary()` ditolak compiler padahal objek yang ditunjuk `e` adalah `PermanentEmployee`?**  
   Karena compiler hanya memeriksa ketersediaan method berdasarkan **tipe referensi** variabel `e`, yaitu `Employee`. Di dalam class `Employee`, tidak ada method `getSalary()`.

---

## Percobaan 3: Heterogeneous Collection

### 1. Kode Program

**`MainPercobaan3.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public class MainPercobaan3 {
    public static void main(String[] args) {
        PermanentEmployee pEmp = new PermanentEmployee("Dedik", 500);
        InternshipEmployee iEmp = new InternshipEmployee("Sunarto", 5);
        ElectricityBill eBill = new ElectricityBill(5, "R-1");

        Employee[] e = {pEmp, iEmp};
        Payable[] p = {pEmp, eBill};
        // Employee[] e2 = {pEmp, iEmp, eBill}; // tidak valid

        for (Employee emp : e) {
            System.out.println(emp.getEmployeeInfo());
        }

        int total = 0;
        for (Payable tagihan : p) {
            total += tagihan.getPaymentAmount();
        }
        System.out.println("Total tagihan bulan ini = " + total);
    }
}
```

#### Output `MainPercobaan3`
```text
Name = Dedik
Registered as permanent employee with salary 500

Name = Sunarto
Registered as internship employee for 5 month/s

Total tagihan bulan ini = 1025
```

#### Tabel Eksperimen (Langkah 3)
| Perubahan | Pesan Error |
| :--- | :--- |
| Aktifkan baris `Employee[] e2 = {pEmp, iEmp, eBill};` | `incompatible types: ElectricityBill cannot be converted to Employee` |

### 2. Jawaban Pertanyaan Percobaan 3
1. **Mengapa array `e` dapat berisi objek `pEmp` (`PermanentEmployee`) dan `iEmp` (`InternshipEmployee`) yang bertipe berbeda?**  
   Karena array `e` bertipe superclass `Employee`, dan kedua class tersebut merupakan turunan (subclass) dari `Employee`.
2. **Mengapa array `p` dapat berisi objek `pEmp` (`PermanentEmployee`) dan `eBill` (`ElectricityBill`) yang bertipe berbeda?**  
   Karena array `p` bertipe interface `Payable`, dan kedua class tersebut sama-sama meng-implements interface `Payable`.
3. **Mengapa terjadi error pada `Employee[] e2 = {pEmp, iEmp, eBill};`?**  
   Karena `eBill` bertipe `ElectricityBill`, yang bukan merupakan subclass dari `Employee`.
4. **Pada perulangan `for (Employee emp : e)`, mengapa setiap elemen menghasilkan teks yang berbeda padahal pemanggilannya sama? Hubungkan dengan Percobaan 2.**  
   Hal ini terjadi karena *virtual method invocation* (seperti pada Percobaan 2). Meskipun `emp` bertipe referensi `Employee`, JVM mengeksekusi method `getEmployeeInfo()` sesuai tipe objek aslinya pada tiap iterasi (`PermanentEmployee` pada iterasi pertama, dan `InternshipEmployee` pada iterasi kedua).

---

## Percobaan 4: Polymorphic Argument, `instanceof`, dan Casting Objek

### 1. Kode Program

**`Owner.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public class Owner {
    public void pay(Payable p) {
        System.out.println("Total payment = " + p.getPaymentAmount());
        if (p instanceof ElectricityBill) {
            ElectricityBill eb = (ElectricityBill) p;
            System.out.println(eb.getBillInfo());
        } else if (p instanceof PermanentEmployee) {
            PermanentEmployee pe = (PermanentEmployee) p;
            System.out.println(pe.getEmployeeInfo());
        }
    }

    public void showMyEmployee(Employee e) {
        System.out.println(e.getEmployeeInfo());
        if (e instanceof PermanentEmployee) {
            System.out.println("You have to pay her/him monthly!!!");
        } else {
            System.out.println("No need to pay him/her :)");
        }
    }
}
```

**`MainPercobaan4.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public class MainPercobaan4 {
    public static void main(String[] args) {
        Owner ow = new Owner();
        ElectricityBill eBill = new ElectricityBill(5, "R-1");
        ow.pay(eBill); // bayar tagihan listrik
        System.out.println("--------------------");

        PermanentEmployee pEmp = new PermanentEmployee("Dedik", 500);
        ow.pay(pEmp); // bayar pegawai tetap
        System.out.println("--------------------");

        InternshipEmployee iEmp = new InternshipEmployee("Sunarto", 5);
        ow.showMyEmployee(pEmp); // info pegawai tetap
        System.out.println("--------------------");
        ow.showMyEmployee(iEmp); // info pegawai magang
    }
}
```

#### Output `MainPercobaan4`
```text
Total payment = 500
kWH = 5
Category = R-1 (100 per kWH)

--------------------
Total payment = 525
Name = Dedik
Registered as permanent employee with salary 500

--------------------
Name = Dedik
Registered as permanent employee with salary 500

You have to pay her/him monthly!!!
--------------------
Name = Sunarto
Registered as internship employee for 5 month/s

No need to pay him/her :)
```

**`Eksperimen4.java`**
```java
package id.ac.polinema.polimorfisme.pegawai;

public class Eksperimen4 {
    public static void main(String[] args) {
        Employee e = new InternshipEmployee("Sunarto", 5);
        System.out.println("Sebelum casting");
        PermanentEmployee pe = (PermanentEmployee) e;
        System.out.println("Sesudah casting: " + pe.getSalary());
    }
}
```

#### Tabel Eksperimen (Langkah 4)
| Perubahan | Hasil |
| :--- | :--- |
| Tambahkan `ow.pay(iEmp);` di akhir `main` pada `MainPercobaan4` | **Pesan error:** `incompatible types: InternshipEmployee cannot be converted to Payable` |
| Buat class `Eksperimen4` dan jalankan | **Hasil:** Mencetak `Sebelum casting`, lalu terjadi runtime error: `Exception in thread "main" java.lang.ClassCastException: class id.ac.polinema.polimorfisme.pegawai.InternshipEmployee cannot be cast to class id.ac.polinema.polimorfisme.pegawai.PermanentEmployee` |

### 2. Jawaban Pertanyaan Percobaan 4
1. **Pada `MainPercobaan4`, mengapa `ow.pay(eBill)` dan `ow.pay(pEmp)` dapat dilakukan, padahal parameter `pay()` bertipe `Payable`?**  
   Karena `ElectricityBill` dan `PermanentEmployee` sama-sama meng-implements interface `Payable`, sehingga terjadi *upcasting* otomatis saat objek tersebut dikirim sebagai argumen.
2. **Apa tujuan membuat parameter bertipe `Payable` pada method `pay()` di class `Owner`?**  
   Untuk menerapkan *polymorphic argument* agar satu method `pay()` cukup dibuat sekali namun dapat menerima berbagai jenis objek yang berbeda selama objek tersebut meng-implements `Payable`.
3. **Mengapa `ow.pay(iEmp)` menyebabkan error?**  
   Karena `iEmp` bertipe `InternshipEmployee`, dan class tersebut tidak meng-implements interface `Payable`.
4. **Pada `Owner`, untuk apa sintaks `p instanceof ElectricityBill` diperlukan?**  
   Untuk memeriksa secara aman saat runtime apakah objek asli yang ditunjuk oleh referensi `p` benar-benar merupakan instance dari `ElectricityBill`, sehingga menghindari terjadinya `ClassCastException` saat dilakukan *downcasting*.
5. **Pada `Owner`, untuk apa casting `(ElectricityBill) p` diperlukan? Mengapa objek `p` bertipe `Payable` harus di-cast ke `eb` bertipe `ElectricityBill`?**  
   Karena tipe referensi `Payable` hanya mengenal method `getPaymentAmount()`. Untuk dapat memanggil method khusus milik `ElectricityBill` yaitu `getBillInfo()`, referensi `p` harus di-cast terlebih dahulu ke tipe `ElectricityBill`.
6. **Pada `Eksperimen4`, mengapa kode lolos kompilasi tetapi gagal saat dijalankan? Bagaimana `instanceof` mencegah kegagalan tersebut?**  
   Compiler hanya memeriksa bahwa *downcasting* dari `Employee` ke `PermanentEmployee` secara hierarki masuk akal. Namun saat program dijalankan, JVM memeriksa tipe objek aslinya (`InternshipEmployee`) dan menemukan bahwa objek tersebut bukan `PermanentEmployee`, sehingga melempar `ClassCastException`. `instanceof` mencegahnya dengan memastikan kondisi tipe objek bernilai `true` sebelum perintah casting dieksekusi.

---

## Tugas Mandiri

### Tugas 1: Permainan Zombie, Barrier, dan Plant

#### Package: `id.ac.polinema.polimorfisme.zombie`

**`Destroyable.java`**
```java
package id.ac.polinema.polimorfisme.zombie;

public interface Destroyable {
    void destroyed();
}
```

**`Zombie.java`**
```java
package id.ac.polinema.polimorfisme.zombie;

public abstract class Zombie implements Destroyable {
    protected int health;
    protected int level;

    public Zombie(int health, int level) {
        this.health = health;
        this.level = level;
    }

    public abstract void heal();

    @Override
    public abstract void destroyed();

    public String getZombieInfo() {
        return "Health = " + health + "\nLevel = " + level + "\n";
    }
}
```

**`WalkingZombie.java`**
```java
package id.ac.polinema.polimorfisme.zombie;

public class WalkingZombie extends Zombie {
    public WalkingZombie(int health, int level) {
        super(health, level);
    }

    @Override
    public void heal() {
        int bonus = switch (level) {
            case 1 -> health * 10 / 100;
            case 2 -> health * 30 / 100;
            case 3 -> health * 40 / 100;
            default -> 0;
        };
        health = Math.min(100, health + bonus);
    }

    @Override
    public void destroyed() {
        health -= health * 20 / 100;
    }

    @Override
    public String getZombieInfo() {
        return "Walking Zombie Data =\n" + super.getZombieInfo();
    }
}
```

**`JumpingZombie.java`**
```java
package id.ac.polinema.polimorfisme.zombie;

public class JumpingZombie extends Zombie {
    public JumpingZombie(int health, int level) {
        super(health, level);
    }

    @Override
    public void heal() {
        int bonus = switch (level) {
            case 1 -> health * 30 / 100;
            case 2 -> health * 40 / 100;
            case 3 -> health * 50 / 100;
            default -> 0;
        };
        health = Math.min(100, health + bonus);
    }

    @Override
    public void destroyed() {
        health -= health * 10 / 100;
    }

    @Override
    public String getZombieInfo() {
        return "Jumping Zombie Data =\n" + super.getZombieInfo();
    }
}
```

**`Barrier.java`**
```java
package id.ac.polinema.polimorfisme.zombie;

public class Barrier implements Destroyable {
    private int strength;

    public Barrier(int strength) {
        this.strength = strength;
    }

    public int getStrength() {
        return strength;
    }

    public void setStrength(int strength) {
        this.strength = strength;
    }

    @Override
    public void destroyed() {
        strength = strength * 9 / 10;
    }

    public String getBarrierInfo() {
        return "Barrier Strength = " + strength + "\n";
    }
}
```

**`Plant.java`**
```java
package id.ac.polinema.polimorfisme.zombie;

public class Plant {
    public void doDestroy(Destroyable d) {
        d.destroyed();
    }
}
```

**`MainTugas1.java`**
```java
package id.ac.polinema.polimorfisme.zombie;

public class MainTugas1 {
    public static void main(String[] args) {
        WalkingZombie wz = new WalkingZombie(100, 1);
        JumpingZombie jz = new JumpingZombie(100, 2);
        Barrier b = new Barrier(100);
        Plant p = new Plant();

        System.out.println(wz.getZombieInfo());
        System.out.println(jz.getZombieInfo());
        System.out.println(b.getBarrierInfo());
        System.out.println("--------------------");

        for (int i = 0; i < 4; i++) { // hancurkan 4 kali
            p.doDestroy(wz);
            p.doDestroy(jz);
            p.doDestroy(b);
        }

        System.out.println(wz.getZombieInfo());
        System.out.println(jz.getZombieInfo());
        System.out.println(b.getBarrierInfo());
    }
}
```

#### Output `MainTugas1`
```text
Walking Zombie Data =
Health = 100
Level = 1

Jumping Zombie Data =
Health = 100
Level = 2

Barrier Strength = 100

--------------------
Walking Zombie Data =
Health = 42
Level = 1

Jumping Zombie Data =
Health = 66
Level = 2

Barrier Strength = 64
```

#### Jawaban Pertanyaan Analisis Tugas 1
- **(a) Mengapa `Plant.doDestroy()` dapat menerima `WalkingZombie`, `JumpingZombie`, dan `Barrier` padahal ketiganya tidak berada dalam satu hierarki class?**  
  Karena ketiganya sama-sama meng-implements interface `Destroyable` (`Zombie` meng-implements `Destroyable` lalu diwariskan ke `WalkingZombie` dan `JumpingZombie`, sementara `Barrier` langsung meng-implements `Destroyable`).
- **(b) Pada `d.destroyed()` di dalam `Plant`, apa tipe referensi dan tipe objek, dan versi `destroyed()` mana yang dijalankan untuk tiap pemanggilan di `MainTugas1`?**  
  Tipe referensinya adalah `Destroyable`. Tipe objeknya berubah sesuai argumen yang dikirim (`WalkingZombie`, `JumpingZombie`, atau `Barrier`), dan versi `destroyed()` yang dijalankan adalah versi overriding milik masing-masing class objek tersebut.
- **(c) Apa yang terjadi bila Anda menulis `new Zombie(100, 1)`? Tuliskan pesan errornya.**  
  Terjadi error kompilasi karena `Zombie` adalah class `abstract` sehingga tidak dapat diinstansiasi langsung.  
  Pesan error: `Zombie is abstract; cannot be instantiated`.

---

### Tugas 2: Heterogeneous Collection, `instanceof`, dan Casting

**`MainTugas2.java`**
```java
package id.ac.polinema.polimorfisme.zombie;

public class MainTugas2 {
    public static void main(String[] args) {
        Destroyable[] targets = {
            new WalkingZombie(100, 1),
            new JumpingZombie(100, 2),
            new Barrier(100)
        };
        Plant p = new Plant();

        for (int i = 0; i < 4; i++) {
            for (Destroyable d : targets) {
                p.doDestroy(d);
            }
        }

        for (Destroyable d : targets) {
            if (d instanceof Zombie) {
                Zombie z = (Zombie) d;
                z.heal();
                System.out.println(z.getZombieInfo());
            } else if (d instanceof Barrier) {
                Barrier b = (Barrier) d;
                System.out.println(b.getBarrierInfo());
            }
        }
    }
}
```

#### Output `MainTugas2`
```text
Walking Zombie Data =
Health = 46
Level = 1

Jumping Zombie Data =
Health = 92
Level = 2

Barrier Strength = 64
```

#### Jawaban Pertanyaan Analisis Tugas 2
- **(a) Mengapa array harus bertipe `Destroyable`, bukan `Zombie`?**  
  Karena array harus menampung objek `Barrier` yang bukan merupakan turunan `Zombie`, namun sama-sama meng-implements interface `Destroyable`.
- **(b) Mengapa casting ke `Zombie` diperlukan sebelum memanggil `heal()`?**  
  Karena tipe referensi `Destroyable` hanya mengenal method `destroyed()` dan tidak mengenal method `heal()`.
- **(c) Apa yang terjadi bila pemeriksaan `instanceof` dihilangkan dan elemen `Barrier` di-cast ke `Zombie`?**  
  Program akan mengalami runtime error `ClassCastException` karena objek `Barrier` bukan merupakan instance dari `Zombie`.

---

### Tugas 3: Prediksi Hasil Kompilasi

| Pernyataan | Prediksi | Alasan |
| :--- | :--- | :--- |
| `Zombie z = new WalkingZombie(100, 1);` | **OK** | Upcasting valid: `WalkingZombie` adalah subclass dari `Zombie`. |
| `Destroyable d = z;` | **OK** | Upcasting valid: `Zombie` meng-implements interface `Destroyable`. |
| `Zombie z2 = d;` | **Error kompilasi** | Tidak bisa assign referensi interface (`Destroyable`) ke `Zombie` secara otomatis tanpa casting eksplisit (`incompatible types`). |
| `Zombie z3 = (Zombie) d;` | **OK** | Downcasting eksplisit valid saat kompilasi dan aman saat runtime karena objek asli yang ditunjuk `d` memang `WalkingZombie` (turunan `Zombie`). |
| `Zombie z4 = new Zombie(100, 1);` | **Error kompilasi** | `Zombie` adalah class `abstract` sehingga tidak dapat diinstansiasi (`Zombie is abstract; cannot be instantiated`). |
| `Destroyable d2 = new Plant();` | **Error kompilasi** | Class `Plant` tidak meng-implements interface `Destroyable` (`incompatible types`). |
| `Zombie z5 = new JumpingZombie(100, 2);`<br>`WalkingZombie w = (WalkingZombie) z5;` | **Error saat dijalankan** | Lolos kompilasi karena `WalkingZombie` adalah subclass `Zombie`, tetapi gagal saat runtime dengan `ClassCastException` karena objek aslinya adalah `JumpingZombie`. |
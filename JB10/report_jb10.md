# Laporan Praktikum: Jobsheet 9 - Abstract Class dan Interface

**Mata Kuliah:** Pemrograman Berbasis Objek  
**Topik:** Abstract Class, Interface, dan Multiple Interface  
**Project:** `PBOMinggu9`

---

## Percobaan 1: Abstract Class

### 1. Kode Program (Package: `abstractclass`)

#### `Hewan.java`
```java
package abstractclass;

public abstract class Hewan {
    protected int umur;

    protected Hewan() {
        this.umur = 0;
    }

    public void bertambahUmur() {
        this.umur += 1;
    }

    public abstract void bergerak();
}
```

#### `Kucing.java`
```java
package abstractclass;

public class Kucing extends Hewan {
    @Override
    public void bergerak() {
        System.out.println("Berjalan dengan KAKI, \"tap..tap..\"");
    }
}
```

#### `Ikan.java`
```java
package abstractclass;

public class Ikan extends Hewan {
    @Override
    public void bergerak() {
        System.out.println("Berenang dengan SIRIP, \"wush..wush..\"");
    }
}
```

#### `Orang.java`
```java
package abstractclass;

public class Orang {
    private String nama;
    private Hewan hewanPeliharaan;

    public Orang(String nama) {
        this.nama = nama;
    }

    public void peliharaHewan(Hewan hewan) {
        this.hewanPeliharaan = hewan;
    }

    public void ajakPeliharaanJalanJalan() {
        System.out.println("Namaku " + this.nama);
        System.out.println("Hewan peliharaanku berjalan dengan cara: ");
        this.hewanPeliharaan.bergerak();
        System.out.println("-----------------------------------------");
    }
}
```

#### `Program.java`
```java
package abstractclass;

public class Program {
    public static void main(String[] args) {
        Kucing kucingKampung = new Kucing();
        Ikan lumbaLumba = new Ikan();

        Orang ani = new Orang("Ani");
        Orang budi = new Orang("Budi");

        ani.peliharaHewan(kucingKampung);
        budi.peliharaHewan(lumbaLumba);

        ani.ajakPeliharaanJalanJalan();
        budi.ajakPeliharaanJalanJalan();
    }
}
```

### 2. Output Program
```text
Namaku Ani
Hewan peliharaanku berjalan dengan cara: 
Berjalan dengan KAKI, "tap..tap.."
-----------------------------------------
Namaku Budi
Hewan peliharaanku berjalan dengan cara: 
Berenang dengan SIRIP, "wush..wush.."
-----------------------------------------
```

### 3. Jawaban Pertanyaan Percobaan 1

1. **Jelaskan jalannya program di atas. Mengapa pemanggilan `this.hewanPeliharaan.bergerak()` di class `Orang` menghasilkan output yang berbeda untuk Ani dan Budi?**
   * **Penjelasan:** Program membuat objek `Kucing` (`kucingKampung`) dan `Ikan` (`lumbaLumba`), lalu membuat dua objek `Orang` (`ani` dan `budi`). `ani` memelihara `kucingKampung` sedangkan `budi` memelihara `lumbaLumba`. Ketika `ajakPeliharaanJalanJalan()` dipanggil, terjadi *polimorfisme (virtual method invocation)*: meskipun atribut `hewanPeliharaan` bertipe `Hewan` (superclass), method `bergerak()` yang dijalankan oleh JVM menyesuaikan objek aslinya di memori (`Kucing` mencetak `"Berjalan dengan KAKI..."` dan `Ikan` mencetak `"Berenang dengan SIRIP..."`).

2. **Tambahkan baris `Hewan hewan = new Hewan();` pada method `main()`. Tunjukkan hasil kompilasinya dan jelaskan secara singkat.**
   * **Hasil Kompilasi:** `error: Hewan is abstract; cannot be instantiated`
   * **Penjelasan:** `Hewan` dideklarasikan sebagai `abstract class`. Salah satu sifat utama *abstract class* adalah tidak dapat dibuat objeknya (diinstansiasi) secara langsung dengan kata kunci `new`.

3. **Bolehkah sebuah class yang meng-extend abstract class tidak mengimplementasikan abstract method induknya? Buktikan dengan menghapus method `bergerak()` dari class `Ikan`, lalu tunjukkan hasil kompilasinya dan jelaskan.**
   * **Hasil Kompilasi:** `error: Ikan is not abstract and does not override abstract method bergerak() in Hewan`
   * **Penjelasan:** Tidak boleh, kecuali class turunannya (`Ikan`) juga dideklarasikan sebagai `abstract class`. Setiap class konkret (non-abstract) yang mewarisi *abstract class* wajib meng-override semua *abstract method* milik induknya.

4. **Tambahkan abstract method `public abstract void bernapas();` di dalam class `Ikan` tanpa mengubah deklarasi class `Ikan`. Tunjukkan hasil kompilasinya dan jelaskan aturan yang dilanggar.**
   * **Hasil Kompilasi:** `error: Ikan is not abstract and does not override abstract method bernapas() in Ikan`
   * **Penjelasan:** Aturan yang dilanggar adalah sebuah class yang memiliki minimal satu *abstract method* wajib dideklarasikan sebagai `abstract class`.

---

## Percobaan 2: Interface

### 1. Kode Program (Package: `interfacelatihan`)

#### `ICumlaude.java`
```java
package interfacelatihan;

public interface ICumlaude {
    public abstract void lulus();
    public abstract void meraihIPKTinggi();
}
```

#### `Mahasiswa.java`
```java
package interfacelatihan;

public class Mahasiswa {
    protected String nama;

    public Mahasiswa(String nama) {
        this.nama = nama;
    }

    public void kuliahDiKampus() {
        System.out.println("Aku mahasiswa, namaku " + this.nama);
        System.out.println("Aku berkuliah di kampus.");
    }
}
```

#### `Sarjana.java`
```java
package interfacelatihan;

public class Sarjana extends Mahasiswa implements ICumlaude {
    public Sarjana(String nama) {
        super(nama);
    }

    @Override
    public void lulus() {
        System.out.println("Aku sudah menyelesaikan SKRIPSI");
    }

    @Override
    public void meraihIPKTinggi() {
        System.out.println("IPK-ku lebih dari 3,51");
    }
}
```

#### `PascaSarjana.java`
```java
package interfacelatihan;

public class PascaSarjana extends Mahasiswa implements ICumlaude {
    public PascaSarjana(String nama) {
        super(nama);
    }

    @Override
    public void lulus() {
        System.out.println("Aku sudah menyelesaikan TESIS");
    }

    @Override
    public void meraihIPKTinggi() {
        System.out.println("IPK-ku lebih dari 3,71");
    }
}
```

#### `Rektor.java`
```java
package interfacelatihan;

public class Rektor {
    public void beriSertifikatCumlaude(ICumlaude mahasiswaCumlaude) {
        System.out.println("Saya REKTOR, memberikan sertifikat cumlaude.");
        System.out.println("Selamat! Silakan perkenalkan diri Anda..");

        mahasiswaCumlaude.lulus();
        mahasiswaCumlaude.meraihIPKTinggi();

        System.out.println("-----------------------------------------");
    }
}
```

#### `Program.java` (Percobaan 2 - setelah diperbaiki)
```java
package interfacelatihan;

public class Program {
    public static void main(String[] args) {
        Rektor pakRektor = new Rektor();

        // Mahasiswa mhsBiasa = new Mahasiswa("Charlie");
        Sarjana sarjanaCumlaude = new Sarjana("Dini");
        PascaSarjana masterCumlaude = new PascaSarjana("Elok");

        // pakRektor.beriSertifikatCumlaude(mhsBiasa); // error: Mahasiswa tidak implements ICumlaude
        pakRektor.beriSertifikatCumlaude(sarjanaCumlaude);
        pakRektor.beriSertifikatCumlaude(masterCumlaude);
    }
}
```

### 2. Output Program
```text
Saya REKTOR, memberikan sertifikat cumlaude.
Selamat! Silakan perkenalkan diri Anda..
Aku sudah menyelesaikan SKRIPSI
IPK-ku lebih dari 3,51
-----------------------------------------
Saya REKTOR, memberikan sertifikat cumlaude.
Selamat! Silakan perkenalkan diri Anda..
Aku sudah menyelesaikan TESIS
IPK-ku lebih dari 3,71
-----------------------------------------
```

### 3. Jawaban Pertanyaan Percobaan 2

1. **Mengapa pada langkah 7 terjadi error? Tuliskan pesan error-nya dan jelaskan bagaimana Anda memperbaikinya.**
   * **Pesan Error:** `incompatible types: Mahasiswa cannot be converted to ICumlaude` pada baris `pakRektor.beriSertifikatCumlaude(mhsBiasa);`.
   * **Penjelasan & Perbaikan:** Method `beriSertifikatCumlaude()` membutuhkan argumen bertipe `ICumlaude`, sedangkan class `Mahasiswa` tidak meng-implements interface `ICumlaude`. Perbaikannya adalah dengan menghapus atau memberi komentar pada baris `pakRektor.beriSertifikatCumlaude(mhsBiasa);`.

2. **Dapatkah method `kuliahDiKampus()` dipanggil dari objek `sarjanaCumlaude` di class `Program`? Mengapa demikian?**
   * **Jawaban:** **Bisa.** Karena `sarjanaCumlaude` bertipe `Sarjana` yang merupakan subclass (`extends`) dari `Mahasiswa`, sehingga ia mewarisi method `kuliahDiKampus()`.

3. **Dapatkah method `kuliahDiKampus()` dipanggil dari parameter `mahasiswaCumlaude` di method `beriSertifikatCumlaude()` pada class `Rektor`? Mengapa demikian?**
   * **Jawaban:** **Tidak bisa.** Karena parameter `mahasiswaCumlaude` bertipe referensi interface `ICumlaude`. Compiler hanya mengenal method yang dideklarasikan di dalam `ICumlaude` (`lulus()` dan `meraihIPKTinggi()`), dan tidak mengenal method `kuliahDiKampus()` milik `Mahasiswa`.

4. **Hapus kata kunci `public` pada method `lulus()` di class `Sarjana`. Tunjukkan hasil kompilasinya dan jelaskan, lalu kembalikan seperti semula.**
   * **Hasil Kompilasi:** `error: lulus() in Sarjana cannot implement lulus() in ICumlaude; attempting to assign weaker access privileges; was public`
   * **Penjelasan:** Semua method di dalam interface otomatis bersifat `public abstract`. Method hasil implementasi di class wajib menggunakan access modifier `public` (tidak boleh dipersempit menjadi default/package-private).

---

## Percobaan 3: Multiple Interface

### 1. Kode Program (Lanjutan Package: `interfacelatihan`)

#### `IBerprestasi.java`
```java
package interfacelatihan;

public interface IBerprestasi {
    public abstract void menjuaraiKompetisi();
    public abstract void membuatPublikasiIlmiah();
}
```

#### `Sarjana.java` (Diperbarui sesuai Jawaban Pertanyaan No. 3)
```java
package interfacelatihan;

public class Sarjana extends Mahasiswa implements ICumlaude, IBerprestasi {
    public Sarjana(String nama) {
        super(nama);
    }

    @Override
    public void lulus() {
        System.out.println("Aku sudah menyelesaikan SKRIPSI");
    }

    @Override
    public void meraihIPKTinggi() {
        System.out.println("IPK-ku lebih dari 3,51");
    }

    @Override
    public void menjuaraiKompetisi() {
        System.out.println("Saya telah menjuarai kompetisi NASIONAL");
    }

    @Override
    public void membuatPublikasiIlmiah() {
        System.out.println("Saya menerbitkan artikel di jurnal NASIONAL");
    }
}
```

#### `PascaSarjana.java` (Diperbarui)
```java
package interfacelatihan;

public class PascaSarjana extends Mahasiswa implements ICumlaude, IBerprestasi {
    public PascaSarjana(String nama) {
        super(nama);
    }

    @Override
    public void lulus() {
        System.out.println("Aku sudah menyelesaikan TESIS");
    }

    @Override
    public void meraihIPKTinggi() {
        System.out.println("IPK-ku lebih dari 3,71");
    }

    @Override
    public void menjuaraiKompetisi() {
        System.out.println("Saya telah menjuarai kompetisi INTERNASIONAL");
    }

    @Override
    public void membuatPublikasiIlmiah() {
        System.out.println("Saya menerbitkan artikel di jurnal INTERNASIONAL");
    }
}
```

#### `Rektor.java` (Diperbarui)
```java
package interfacelatihan;

public class Rektor {
    public void beriSertifikatCumlaude(ICumlaude mahasiswaCumlaude) {
        System.out.println("Saya REKTOR, memberikan sertifikat cumlaude.");
        System.out.println("Selamat! Silakan perkenalkan diri Anda..");

        mahasiswaCumlaude.lulus();
        mahasiswaCumlaude.meraihIPKTinggi();

        System.out.println("-----------------------------------------");
    }

    public void beriSertifikatMawapres(IBerprestasi mahasiswaBerprestasi) {
        System.out.println("Saya REKTOR, memberikan sertifikat MAWAPRES.");
        System.out.println("Selamat! Bagaimana Anda bisa berprestasi?");

        mahasiswaBerprestasi.menjuaraiKompetisi();
        mahasiswaBerprestasi.membuatPublikasiIlmiah();

        System.out.println("-----------------------------------------");
    }
}
```

#### `Program.java` (Percobaan 3 - Final)
```java
package interfacelatihan;

public class Program {
    public static void main(String[] args) {
        Rektor pakRektor = new Rektor();

        Sarjana sarjanaCumlaude = new Sarjana("Dini");
        PascaSarjana masterCumlaude = new PascaSarjana("Elok");

        // pakRektor.beriSertifikatCumlaude(sarjanaCumlaude);
        // pakRektor.beriSertifikatCumlaude(masterCumlaude);

        pakRektor.beriSertifikatMawapres(sarjanaCumlaude);
        pakRektor.beriSertifikatMawapres(masterCumlaude);
    }
}
```

### 2. Output Program (Setelah `Sarjana` meng-implements `IBerprestasi`)
```text
Saya REKTOR, memberikan sertifikat MAWAPRES.
Selamat! Bagaimana Anda bisa berprestasi?
Saya telah menjuarai kompetisi NASIONAL
Saya menerbitkan artikel di jurnal NASIONAL
-----------------------------------------
Saya REKTOR, memberikan sertifikat MAWAPRES.
Selamat! Bagaimana Anda bisa berprestasi?
Saya telah menjuarai kompetisi INTERNASIONAL
Saya menerbitkan artikel di jurnal INTERNASIONAL
-----------------------------------------
```

### 3. Jawaban Pertanyaan Percobaan 3

1. **Pada interface `IBerprestasi`, ganti modifier `public` pada method `menjuaraiKompetisi()` menjadi `protected` dan pada method `membuatPublikasiIlmiah()` menjadi `private`. Apa yang terjadi? Jelaskan alasannya.**
   * **Hasil Kompilasi:** `error: modifier protected not allowed here` dan `error: modifier private not allowed here` (jika method tidak memiliki body).
   * **Penjelasan:** Method abstrak di dalam interface otomatis bersifat `public abstract` dan tidak boleh diberi modifier `protected` atau `private`.

2. **Tambahkan baris `IBerprestasi prestasi = new IBerprestasi();` pada method `main()`. Mengapa baris tersebut error?**
   * **Hasil Kompilasi:** `error: IBerprestasi is abstract; cannot be instantiated`
   * **Penjelasan:** Sama seperti *abstract class*, *interface* tidak memiliki constructor dan tidak dapat dibuat objeknya (diinstansiasi) secara langsung dengan kata kunci `new`.

3. **Modifikasi agar `sarjanaCumlaude` dapat menerima sertifikat mawapres dengan output NASIONAL.**
   * **Solusi:** Ubah deklarasi class `Sarjana` menjadi `public class Sarjana extends Mahasiswa implements ICumlaude, IBerprestasi`, lalu tambahkan implementasi method `menjuaraiKompetisi()` dan `membuatPublikasiIlmiah()` seperti pada kode program di atas.

---

## Tugas: Sistem Identifikasi Binatang

### 1. Kode Program (Package: `tugas`)

#### `Binatang.java`
```java
package tugas;

public abstract class Binatang {
    protected String nama;
    protected int jmlKaki;

    public Binatang(String nama, int jmlKaki) {
        this.nama = nama;
        this.jmlKaki = jmlKaki;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNama() {
        return nama;
    }

    public void setKaki(int jmlKaki) {
        this.jmlKaki = jmlKaki;
    }

    public int getKaki() {
        return jmlKaki;
    }

    public abstract void displayBinatang();
}
```

#### `IKarnivora.java`
```java
package tugas;

public interface IKarnivora {
    void displayMakan();
}
```

#### `IHerbivora.java`
```java
package tugas;

public interface IHerbivora {
    void displayMakan();
}
```

#### `Singa.java`
```java
package tugas;

public class Singa extends Binatang implements IKarnivora {
    private String suara;
    private String warnaBulu;

    public Singa(String nama, int jmlKaki, String suara, String warnaBulu) {
        super(nama, jmlKaki);
        this.suara = suara;
        this.warnaBulu = warnaBulu;
    }

    @Override
    public void displayMakan() {
        System.out.println("Jenis: Karnivora");
        System.out.println("Makanan: Daging");
    }

    @Override
    public void displayBinatang() {
        System.out.println("Nama: " + nama);
        System.out.println("Jumlah Kaki: " + jmlKaki);
    }

    public void displayData() {
        displayMakan();
        displayBinatang();
        System.out.println("Suara: " + suara);
        System.out.println("Warna Bulu: " + warnaBulu);
        System.out.println();
    }
}
```

#### `Keledai.java`
```java
package tugas;

public class Keledai extends Binatang implements IHerbivora {
    private String suara;
    private String warnaBulu;

    public Keledai(String nama, int jmlKaki, String suara, String warnaBulu) {
        super(nama, jmlKaki);
        this.suara = suara;
        this.warnaBulu = warnaBulu;
    }

    @Override
    public void displayMakan() {
        System.out.println("Jenis: Herbivora");
        System.out.println("Makanan: Tumbuhan");
    }

    @Override
    public void displayBinatang() {
        System.out.println("Nama: " + nama);
        System.out.println("Jumlah Kaki: " + jmlKaki);
    }

    public void displayData() {
        displayMakan();
        displayBinatang();
        System.out.println("Suara: " + suara);
        System.out.println("Warna Bulu: " + warnaBulu);
        System.out.println();
    }
}
```

#### `Gorilla.java`
```java
package tugas;

public class Gorilla extends Binatang implements IKarnivora, IHerbivora {
    private String suara;
    private String warnaBulu;

    public Gorilla(String nama, int jmlKaki, String suara, String warnaBulu) {
        super(nama, jmlKaki);
        this.suara = suara;
        this.warnaBulu = warnaBulu;
    }

    @Override
    public void displayMakan() {
        System.out.println("Jenis: Karnivora + Herbivora");
        System.out.println("Makanan: Daging + Tumbuhan");
    }

    @Override
    public void displayBinatang() {
        System.out.println("Nama: " + nama);
        System.out.println("Jumlah Kaki: " + jmlKaki);
    }

    public void displayData() {
        displayMakan();
        displayBinatang();
        System.out.println("Suara: " + suara);
        System.out.println("Warna Bulu: " + warnaBulu);
        System.out.println();
    }
}
```

#### `MainTugas.java`
```java
package tugas;

public class MainTugas {
    public static void main(String[] args) {
        Keledai keledai = new Keledai("Keledai", 4, "Hehehehe", "Abu-Abu");
        Gorilla gorilla = new Gorilla("Gulali", 4, "Haaum Hauum", "Hitam Manis");
        Singa singa = new Singa("CingaCing", 4, "Roaar Roaaar", "Coklat");

        keledai.displayData();
        gorilla.displayData();
        singa.displayData();
    }
}
```

### 2. Output Program Tugas
```text
Jenis: Herbivora
Makanan: Tumbuhan
Nama: Keledai
Jumlah Kaki: 4
Suara: Hehehehe
Warna Bulu: Abu-Abu

Jenis: Karnivora + Herbivora
Makanan: Daging + Tumbuhan
Nama: Gulali
Jumlah Kaki: 4
Suara: Haaum Hauum
Warna Bulu: Hitam Manis

Jenis: Karnivora
Makanan: Daging
Nama: CingaCing
Jumlah Kaki: 4
Suara: Roaar Roaaar
Warna Bulu: Coklat
```
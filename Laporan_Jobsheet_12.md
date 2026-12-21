# Laporan Praktikum Pertemuan 12
## GUI dan Event Handling dengan Java Swing (NetBeans Matisse)

* **Mata Kuliah:** Praktikum Pemrograman Berbasis Objek (RT1253008)
* **Pertemuan:** 12 (Minggu 12)
* **Topik:** Pemisahan Frontend–Backend, `JTable` & `DefaultTableModel`, Event Handling (`ActionEvent`, `MouseEvent`), `JComboBox`, dan CRUD (`FrmKategori` & `FrmBuku`)
* **IDE:** Apache NetBeans (Java with Ant — `perpustakaan-gui`)

---

## 1. Struktur Proyek & Persiapan di NetBeans

1. Buka Apache NetBeans → **File > New Project > Java with Ant > Java Application**.
2. Isi **Project Name** dengan `perpustakaan-gui`, hapus centang **Create Main Class**, lalu klik **Finish**.
3. Buat dua package di bawah **Source Packages**: `backend` dan `frontend`.
4. Ekstrak/salin file Java ke dalam folder `src`:
   * `src/backend/Kategori.java`
   * `src/backend/Buku.java`
   * `src/frontend/TestBackend.java`
   * `src/frontend/FrmKategori.java`
   * `src/frontend/FrmBuku.java`
5. **Aturan Emas Matisse:** NetBeans menulis `initComponents()` secara otomatis dan menguncinya (blok biru). Jangan mengedit blok tersebut secara manual; seluruh logika inisialisasi dan event handler ditulis di luar blok (constructor dan method handler).

---

## 2. Backend (`package backend`)

### 2.1 `Kategori.java`
Menyimpan data kategori di memori (`ArrayList`), menyediakan API `getAll()`, `getById(int)`, `search(String)`, `save()`, `delete()`, serta meng-override `toString()`, `equals()`, dan `hashCode()` agar `JComboBox` menampilkan nama kategori dan `setSelectedItem(...)` mencocokkan objek berdasarkan `idkategori`.

```java
package backend;

import java.util.ArrayList;
import java.util.Objects;

public class Kategori {
    private int idkategori;
    private String nama;
    private String keterangan;
    private static final ArrayList<Kategori> DATA = new ArrayList<>();
    private static int nextId = 1;

    static {
        Kategori k1 = new Kategori();
        k1.idkategori = nextId++;
        k1.nama = "Novel";
        k1.keterangan = "Koleksi buku novel";
        DATA.add(k1);

        Kategori k2 = new Kategori();
        k2.idkategori = nextId++;
        k2.nama = "Referensi";
        k2.keterangan = "Buku referensi ilmiah";
        DATA.add(k2);

        Kategori k3 = new Kategori();
        k3.idkategori = nextId++;
        k3.nama = "Komik";
        k3.keterangan = "Komik anak-anak";
        DATA.add(k3);
    }

    public int getIdkategori() { return idkategori; }
    public void setIdkategori(int idkategori) { this.idkategori = idkategori; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public Kategori getById(int id) {
        for (Kategori k : DATA) {
            if (k.idkategori == id) return k;
        }
        return null;
    }

    public ArrayList<Kategori> getAll() { return new ArrayList<>(DATA); }

    public ArrayList<Kategori> search(String keyword) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        ArrayList<Kategori> hasil = new ArrayList<>();
        for (Kategori k : DATA) {
            if (k.nama.toLowerCase().contains(key) || k.keterangan.toLowerCase().contains(key)) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public void save() {
        if (this.idkategori == 0) {
            this.idkategori = nextId++;
            DATA.add(this);
        } else {
            for (int i = 0; i < DATA.size(); i++) {
                if (DATA.get(i).idkategori == this.idkategori) {
                    DATA.set(i, this);
                    return;
                }
            }
            DATA.add(this);
        }
    }

    public void delete() {
        DATA.removeIf(k -> k.idkategori == this.idkategori);
    }

    @Override
    public String toString() { return nama; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Kategori)) return false;
        Kategori kategori = (Kategori) o;
        return idkategori == kategori.idkategori;
    }

    @Override
    public int hashCode() { return Objects.hash(idkategori); }
}
```

### 2.2 `Buku.java`
Menyimpan data buku dengan relasi komposisi `Kategori` (`has-a`) serta operasi CRUD di memori.

```java
package backend;

import java.util.ArrayList;

public class Buku {
    private int idbuku;
    private Kategori kategori;
    private String judul;
    private String penerbit;
    private String penulis;
    private static final ArrayList<Buku> DATA = new ArrayList<>();
    private static int nextId = 1;

    static {
        Kategori novel = new Kategori().getById(1);
        Kategori referensi = new Kategori().getById(2);

        Buku b1 = new Buku();
        b1.idbuku = nextId++;
        b1.kategori = novel;
        b1.judul = "Timun Mas";
        b1.penerbit = "Balai Pustaka";
        b1.penulis = "Anonim";
        DATA.add(b1);

        Buku b2 = new Buku();
        b2.idbuku = nextId++;
        b2.kategori = referensi;
        b2.judul = "Struktur Data";
        b2.penerbit = "Informatika";
        b2.penulis = "Rinaldi Munir";
        DATA.add(b2);
    }

    public int getIdbuku() { return idbuku; }
    public void setIdbuku(int idbuku) { this.idbuku = idbuku; }
    public Kategori getKategori() { return kategori; }
    public void setKategori(Kategori kategori) { this.kategori = kategori; }
    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }
    public String getPenerbit() { return penerbit; }
    public void setPenerbit(String penerbit) { this.penerbit = penerbit; }
    public String getPenulis() { return penulis; }
    public void setPenulis(String penulis) { this.penulis = penulis; }

    public Buku getById(int id) {
        for (Buku b : DATA) {
            if (b.idbuku == id) return b;
        }
        return null;
    }

    public ArrayList<Buku> getAll() { return new ArrayList<>(DATA); }

    public ArrayList<Buku> search(String keyword) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        ArrayList<Buku> hasil = new ArrayList<>();
        for (Buku b : DATA) {
            String katNama = b.kategori != null ? b.kategori.getNama().toLowerCase() : "";
            if (b.judul.toLowerCase().contains(key)
                    || b.penulis.toLowerCase().contains(key)
                    || b.penerbit.toLowerCase().contains(key)
                    || katNama.contains(key)) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public void save() {
        if (this.idbuku == 0) {
            this.idbuku = nextId++;
            DATA.add(this);
        } else {
            for (int i = 0; i < DATA.size(); i++) {
                if (DATA.get(i).idbuku == this.idbuku) {
                    DATA.set(i, this);
                    return;
                }
            }
            DATA.add(this);
        }
    }

    public void delete() {
        DATA.removeIf(b -> b.idbuku == this.idbuku);
    }
}
```

---

## 3. Langkah 1 — Pengujian Backend (`TestBackend.java`)

```java
package frontend;

import backend.*;

public class TestBackend {
    public static void main(String[] args) {
        for (Kategori k : new Kategori().getAll()) {
            System.out.println(k.getIdkategori() + " " + k.getNama());
        }
        Buku b = new Buku().getById(1);
        System.out.println(b.getJudul() + " - " + b.getKategori().getNama());
    }
}
```

**Output yang diharapkan:**
```text
1 Novel
2 Referensi
3 Komik
Timun Mas - Novel
```

---

## 4. Langkah 2–5 — `FrmKategori.java`

### Komponen Swing yang Digunakan
| No | Komponen | Nama Variabel | Keterangan |
| :--- | :--- | :--- | :--- |
| 1 | `JTextField` | `txtIdKategori` | Kosong; `enabled = false` |
| 2 | `JTextField` | `txtNama` | Kosong |
| 3 | `JTextField` | `txtKeterangan` | Kosong |
| 4 | `JButton` | `btnSimpan` | Simpan |
| 5 | `JButton` | `btnTambahBaru` | Tambah Baru |
| 6 | `JButton` | `btnHapus` | Hapus |
| 7 | `JTextField` | `txtCari` | Kosong |
| 8 | `JButton` | `btnCari` | Cari |
| 9 | `JTable` | `tblKategori` | Kolom: `ID`, `Nama`, `Keterangan` |

### Logika Utama `FrmKategori`
* **Menampilkan Data (`tampilkanData()` & `tampilkan(ArrayList<Kategori>)`):** membuat `DefaultTableModel` dengan `isCellEditable()` di-override menjadi `false`, mengisi baris via `addRow(...)`, lalu memasangnya dengan `tblKategori.setModel(model)`.
* **Tambah / Ubah (`btnSimpanActionPerformed`):** memvalidasi `txtNama` tidak kosong dengan `JOptionPane.showMessageDialog`, memanggil `kat.save()`, memperbarui `txtIdKategori`, lalu memanggil `tampilkanData()`.
* **Tambah Baru (`btnTambahBaruActionPerformed`):** memanggil `kosongkanForm()` (mengatur ID kembali ke `"0"`) dan `tblKategori.clearSelection()`.
* **Klik Baris (`tblKategoriMouseClicked`):** membaca `getSelectedRow()` dan menyalin nilai kolom 0, 1, 2 ke `txtIdKategori`, `txtNama`, `txtKeterangan`.
* **Hapus (`btnHapusActionPerformed`):** memeriksa `row < 0`, menampilkan konfirmasi `JOptionPane.YES_NO_OPTION`, menghapus berdasarkan ID via `new Kategori().getById(id).delete()`, lalu me-refresh form dan tabel.
* **Cari (`btnCariActionPerformed`):** memanggil `tampilkan(new Kategori().search(txtCari.getText()))`.

---

## 5. Tugas Mandiri — `FrmBuku.java`

Mengikuti pola `FrmKategori`, dengan komponen:
`txtIdBuku`, `cmbKategori`, `txtJudul`, `txtPenerbit`, `txtPenulis`, `btnSimpan`, `btnTambahBaru`, `btnHapus`, `txtCari`, `btnCari`, dan `tblBuku`.

### Penyesuaian Utama
* **`JComboBox` Kategori (`tampilkanCmbKategori()`):**
  ```java
  @SuppressWarnings("unchecked")
  public void tampilkanCmbKategori() {
      cmbKategori.setModel(new DefaultComboBoxModel(new Kategori().getAll().toArray()));
  }
  ```
* **Kolom Tabel:** `ID`, `Kategori`, `Judul`, `Penulis`, `Penerbit` (tidak dapat diedit langsung).
* **Simpan:** validasi `txtJudul` wajib diisi, lalu `buku.setKategori((Kategori) cmbKategori.getSelectedItem())`.
* **Klik Baris Tabel:** menggunakan `cmbKategori.setSelectedItem(buku.getKategori())` untuk memilih kategori yang sesuai.

---

## 6. Jawaban Pertanyaan Konsep

* **(a) Perbedaan *event source*, *listener*, dan *handler* serta alasan blok `initComponents()` tidak boleh diedit:**
  * *Event source* adalah komponen pemicu kejadian (contoh: `btnSimpan`), *listener* adalah objek penerima kejadian yang didaftarkan ke source (`ActionListener`), dan *handler* adalah method yang dieksekusi saat kejadian terjadi (`btnSimpanActionPerformed`).
  * Blok `initComponents()` tidak boleh diedit secara manual karena dikelola otomatis oleh GUI Builder Matisse; perubahan manual dapat merusak sinkronisasi tab Design dan memicu error saat regenerasi kode.

* **(b) Mengapa setelah `save()` kode memanggil `tampilkanData()` dan tidak menambah baris ke tabel secara langsung?**
  * Backend adalah satu-satunya sumber data (*source of truth*), termasuk dalam menentukan ID otomatis, pembaruan data, dan urutan data. Memuat ulang dari `getAll()` memastikan tampilan `JTable` selalu konsisten dengan data sebenarnya di backend.

* **(c) Bagian mana dari form yang perlu diubah jika penyimpanan diganti dari memori ke database?**
  * **Tidak ada bagian form yang perlu diubah**, karena form (`FrmKategori` dan `FrmBuku`) hanya memanggil method publik backend (`getAll()`, `getById()`, `search()`, `save()`, `delete()`). Perubahan cukup dilakukan pada implementasi di dalam package `backend`.

---

## 7. Ringkasan Konsep OOP pada Jobsheet Ini

| Konsep OOP | Contoh Penerapan |
| :--- | :--- |
| **Class dan Object** | `Kategori`, `Buku`, `FrmKategori`, `FrmBuku` |
| **Encapsulation** | Field `private` dengan getter dan setter di class `backend` |
| **Composition (`has-a`)** | `Buku` memiliki atribut `Kategori`; form memiliki komponen Swing |
| **Inheritance** | `FrmKategori` dan `FrmBuku` mewarisi `JFrame`; `MouseAdapter` |
| **Interface & Polymorphism** | `TableModel` (`DefaultTableModel`), `ActionListener`, casting `Object` dari `getValueAt` |
| **Overriding & Anonymous Class** | `isCellEditable()`, `toString()`, `equals()`, `hashCode()`, listener dari NetBeans |

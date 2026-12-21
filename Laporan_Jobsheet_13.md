# Laporan Praktikum Pertemuan 13: Database dengan JDBC dan MySQL

> **Mata Kuliah:** Praktikum Pemrograman Berbasis Objek (`RT1253008`)
>
> **Pertemuan:** 13 (Minggu 13)
>
> **Topik:** Pemetaan Objek-Relasional (ORM Manual), Koneksi JDBC (`MySQL Connector/J`), `DBHelper`, `PreparedStatement`, `ResultSet`, `JOIN`, dan Penanganan Error Foreign Key
>
> **IDE & Tools:** Apache NetBeans, JDK 17+, XAMPP (MySQL/MariaDB & phpMyAdmin)

---

## 1. Struktur Proyek `perpustakaan-gui`

```text
perpustakaan-gui/
├── Libraries/
│   └── mysql-connector-j-x.y.z.jar
└── src/
    ├── backend/
    │   ├── DBHelper.java
    │   ├── Kategori.java      (Migrasi dari memori ke MySQL)
    │   └── Buku.java          (Tugas Mandiri: migrasi ke MySQL dengan JOIN)
    └── frontend/
        ├── TestKoneksi.java
        ├── TestBackend.java   (Tidak diubah dari Pertemuan 12)
        ├── FrmKategori.java   (Hanya ditambah try-catch di btnHapus)
        └── FrmBuku.java       (Tidak diubah dari Pertemuan 12)
```

---

## 2. Langkah 1 — Membuat Database dan Tabel (`dbperpus`)

1. Jalankan **MySQL** dan **Apache** melalui XAMPP Control Panel.
2. Buka `http://localhost/phpmyadmin`, pilih tab **Import**, lalu impor berkas `dbperpus.sql`.
3. Jalankan query `JOIN` berikut pada tab **SQL** database `dbperpus`:

```sql
SELECT b.judul, k.nama
FROM buku b
JOIN kategori k ON b.idkategori = k.idkategori;
```

### Output Checkpoint Langkah 1

| judul | nama |
| :--- | :--- |
| Timun Mas | Novel |
| Aljabar Linier | Referensi |
| Bintang Terang | Novel |

---

## 3. Langkah 2 — Menghubungkan Java ke MySQL (JDBC)

Tambahkan `mysql-connector-j-x.y.z.jar` ke **Libraries** proyek `perpustakaan-gui` di NetBeans (*klik kanan Libraries > Add JAR/Folder*).

### 3.1 `src/backend/DBHelper.java`

```java
package backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBHelper {
    private static final String URL = "jdbc:mysql://localhost:3306/dbperpus";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
```

### 3.2 `src/frontend/TestKoneksi.java`

```java
package frontend;

import backend.DBHelper;
import java.sql.Connection;
import java.sql.SQLException;

public class TestKoneksi {
    public static void main(String[] args) {
        try (Connection con = DBHelper.getConnection()) {
            System.out.println("Koneksi berhasil ke database: " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }
}
```

### Output Checkpoint Langkah 2

```text
Koneksi berhasil ke database: dbperpus
```

---

## 4. Langkah 3 & 4 — Migrasi `Kategori.java` ke MySQL

Method `DATA`, `nextId`, blok `static`, dan `copy()` dihapus, lalu seluruh operasi baca/tulis (`getById`, `getAll`, `search`, `save`, `delete`) menggunakan `PreparedStatement` dan `ResultSet`.

### `src/backend/Kategori.java`

```java
package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Objects;

public class Kategori {
    private int idkategori;
    private String nama;
    private String keterangan;

    public Kategori() {
    }

    public Kategori(String nama, String keterangan) {
        this.nama = nama;
        this.keterangan = keterangan;
    }

    public int getIdkategori() {
        return idkategori;
    }

    public void setIdkategori(int idkategori) {
        this.idkategori = idkategori;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    private static Kategori fromRow(ResultSet rs) throws SQLException {
        Kategori k = new Kategori(rs.getString("nama"), rs.getString("keterangan"));
        k.idkategori = rs.getInt("idkategori");
        return k;
    }

    private ArrayList<Kategori> query(String sql, String... params) {
        ArrayList<Kategori> list = new ArrayList<>();
        try (Connection con = DBHelper.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(fromRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca kategori", e);
        }
        return list;
    }

    public Kategori getById(int id) {
        String sql = "SELECT idkategori, nama, keterangan FROM kategori WHERE idkategori = ?";
        try (Connection con = DBHelper.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca kategori", e);
        }
        return new Kategori();
    }

    public ArrayList<Kategori> getAll() {
        return query("SELECT idkategori, nama, keterangan FROM kategori ORDER BY idkategori");
    }

    public ArrayList<Kategori> search(String keyword) {
        String sql = "SELECT idkategori, nama, keterangan FROM kategori "
                + "WHERE nama LIKE ? OR keterangan LIKE ? ORDER BY idkategori";
        String like = "%" + keyword + "%";
        return query(sql, like, like);
    }

    public void save() {
        try (Connection con = DBHelper.getConnection()) {
            if (idkategori == 0) {
                String sql = "INSERT INTO kategori (nama, keterangan) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nama);
                    ps.setString(2, keterangan);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            idkategori = keys.getInt(1);
                        }
                    }
                }
            } else {
                String sql = "UPDATE kategori SET nama = ?, keterangan = ? WHERE idkategori = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, nama);
                    ps.setString(2, keterangan);
                    ps.setInt(3, idkategori);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan kategori", e);
        }
    }

    public void delete() {
        String sql = "DELETE FROM kategori WHERE idkategori = ?";
        try (Connection con = DBHelper.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idkategori);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus kategori", e);
        }
    }

    @Override
    public String toString() {
        return nama;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Kategori)) return false;
        Kategori kategori = (Kategori) o;
        return idkategori == kategori.idkategori;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idkategori);
    }
}
```

### Output Checkpoint Langkah 3 (`TestBackend`)

```text
1 Novel
2 Referensi
3 Komik
Timun Mas - Novel
```

### Verifikasi Checkpoint Langkah 4
- Data baru (`Majalah`) tetap tersimpan di MySQL setelah aplikasi ditutup dan dibuka kembali.
- Kategori dengan tanda petik (`Sci-fi's`) tersimpan tanpa error karena dikirim sebagai parameter `?` pada `PreparedStatement`.

---

## 5. Langkah 5 — Menangani Error Foreign Key di `FrmKategori.java`

Menghapus kategori yang masih dirujuk oleh tabel `buku` (misalnya `Novel`) akan ditolak oleh *foreign key constraint* MySQL dan melempar `RuntimeException` dari backend. Bagian akhir `btnHapusActionPerformed` dibungkus `try-catch`:

```java
private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {
    int row = tblKategori.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu.");
        return;
    }
    int jawab = JOptionPane.showConfirmDialog(this, "Hapus data ini?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
    if (jawab != JOptionPane.YES_OPTION) {
        return;
    }

    int id = (int) tblKategori.getValueAt(row, 0);
    try {
        new Kategori().getById(id).delete();
    } catch (RuntimeException ex) {
        JOptionPane.showMessageDialog(this,
                "Kategori tidak dapat dihapus karena masih dipakai oleh data buku.");
        return;
    }
    kosongkanForm();
    tampilkanData();
}
```

### Hasil Verifikasi
- Menghapus **Novel** memunculkan dialog `"Kategori tidak dapat dihapus karena masih dipakai oleh data buku."` dan baris tetap utuh.
- Menghapus **Komik** berhasil karena tidak ada buku yang merujuknya.

---

## 6. Tugas Mandiri — Migrasi `Buku.java` ke Database (dengan `JOIN`)

`Buku.java` dialihkan dari `ArrayList` memori ke MySQL dengan API publik yang tetap sama (`getById`, `getAll`, `search`, `save`, `delete`). `FrmBuku` dan `TestBackend` tidak diubah sama sekali.

### `src/backend/Buku.java`

```java
package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class Buku {
    private int idbuku;
    private Kategori kategori;
    private String judul;
    private String penerbit;
    private String penulis;

    private static final String SELECT = "SELECT b.idbuku, b.judul, b.penerbit, b.penulis, "
            + "k.idkategori, k.nama, k.keterangan "
            + "FROM buku b JOIN kategori k ON b.idkategori = k.idkategori ";

    public Buku() {
    }

    public Buku(Kategori kategori, String judul, String penerbit, String penulis) {
        this.kategori = kategori;
        this.judul = judul;
        this.penerbit = penerbit;
        this.penulis = penulis;
    }

    public int getIdbuku() {
        return idbuku;
    }

    public void setIdbuku(int idbuku) {
        this.idbuku = idbuku;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        this.penerbit = penerbit;
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }

    private static Buku fromRow(ResultSet rs) throws SQLException {
        Kategori k = new Kategori(rs.getString("nama"), rs.getString("keterangan"));
        k.setIdkategori(rs.getInt("idkategori"));
        Buku b = new Buku(k, rs.getString("judul"), rs.getString("penerbit"), rs.getString("penulis"));
        b.idbuku = rs.getInt("idbuku");
        return b;
    }

    private ArrayList<Buku> query(String sql, String... params) {
        ArrayList<Buku> list = new ArrayList<>();
        try (Connection con = DBHelper.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(fromRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca buku", e);
        }
        return list;
    }

    public Buku getById(int id) {
        String sql = SELECT + "WHERE b.idbuku = ?";
        try (Connection con = DBHelper.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca buku", e);
        }
        return new Buku();
    }

    public ArrayList<Buku> getAll() {
        return query(SELECT + "ORDER BY b.idbuku");
    }

    public ArrayList<Buku> search(String keyword) {
        String sql = SELECT
                + "WHERE b.judul LIKE ? OR b.penerbit LIKE ? OR b.penulis LIKE ? "
                + "ORDER BY b.idbuku";
        String like = "%" + keyword + "%";
        return query(sql, like, like, like);
    }

    public void save() {
        try (Connection con = DBHelper.getConnection()) {
            if (idbuku == 0) {
                String sql = "INSERT INTO buku (idkategori, judul, penerbit, penulis) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, kategori.getIdkategori());
                    ps.setString(2, judul);
                    ps.setString(3, penerbit);
                    ps.setString(4, penulis);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            idbuku = keys.getInt(1);
                        }
                    }
                }
            } else {
                String sql = "UPDATE buku SET idkategori = ?, judul = ?, penerbit = ?, penulis = ? WHERE idbuku = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, kategori.getIdkategori());
                    ps.setString(2, judul);
                    ps.setString(3, penerbit);
                    ps.setString(4, penulis);
                    ps.setInt(5, idbuku);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan buku", e);
        }
    }

    public void delete() {
        String sql = "DELETE FROM buku WHERE idbuku = ?";
        try (Connection con = DBHelper.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idbuku);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus buku", e);
        }
    }
}
```

---

## 7. Jawaban Pertanyaan Konsep

### (a) Mengapa query ditulis dengan `?` pada `PreparedStatement`, dan apa yang terjadi pada `Sci-fi's` bila memakai penyambungan teks?
Tanda `?` memisahkan struktur perintah SQL dari nilai data sehingga nilai selalu diperlakukan sebagai teks biasa oleh driver database dan mencegah *SQL injection*. Jika SQL dirakit dengan penyambungan teks, tanda petik tunggal di dalam `Sci-fi's` akan memotong string SQL secara tidak sengaja dan menyebabkan *syntax error* dari MySQL.

### (b) Konsep OOP yang memungkinkan `FrmKategori` hampir tidak berubah saat backend pindah ke database
Hal ini dimungkinkan oleh **abstraction** dan **information hiding** (serta *encapsulation*). Kontraknya ditulis pada tanda tangan method publik di kelas `backend/Kategori.java` (`getById(int)`, `getAll()`, `search(String)`, `save()`, `delete()`), sehingga form hanya tahu *apa* yang dilakukan method tanpa bergantung pada *bagaimana* data disimpan.

### (c) Satu kelebihan dan satu kekurangan `DBHelper.getConnection()` yang selalu membuka koneksi baru
- **Kelebihan:** Kode sangat sederhana, mudah dipahami, dan aman dari *state* koneksi yang saling bertabrakan ketika digabungkan dengan `try-with-resources`.
- **Kekurangan:** Performa lebih lambat dan membebani database karena proses *handshake* TCP serta autentikasi harus diulang pada setiap operasi CRUD (tidak menggunakan *connection pool*).

---

## 8. Ringkasan Konsep OOP pada Jobsheet Ini

| Konsep OOP | Penerapan pada Jobsheet |
| :--- | :--- |
| **Class, Object, Composition** | Pemetaan class `Kategori`/`Buku` ke tabel, atribut `Buku.kategori` ke *foreign key* |
| **Interface & Factory** | `Connection`, `PreparedStatement`, `ResultSet`; `DriverManager.getConnection()` |
| **Interface `AutoCloseable`** | Penutupan otomatis koneksi/statement/result set melalui `try-with-resources` |
| **Encapsulation** | URL, user, dan password disembunyikan di dalam `DBHelper` |
| **Abstraction** | Tanda tangan method backend tetap sama saat beralih dari memori ke MySQL |
| **Exception & Inheritance** | `SQLException` dibungkus `RuntimeException`; ditangkap `catch (RuntimeException)` di GUI |

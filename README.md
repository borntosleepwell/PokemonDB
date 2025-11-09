# ⚡ Database Pokémon - Java Thread, GUI, & JDBC

Program ini adalah implementasi gabungan GUI Swing, Thread, dan Database (JDBC) di Java untuk mengelola database Pokémon.

Fokus utamanya adalah menggunakan **Multithreading** untuk menjalankan operasi database yang (disimulasikan) lambat di *background thread*. Ini mencegah antarmuka pengguna (GUI) menjadi *freeze* atau "Not Responding" saat memuat data atau menambahkan data baru.

## ⚙️ Fitur & Konsep Utama

* **GUI (Swing):** Menyediakan antarmuka `JFrame` untuk menampilkan data dalam `JTable` dan menambahkan data baru melalui `JTextField`.
* **Multithreading (`Thread`):**
    * `LoadPokemonThread`: Dijalankan di *thread* terpisah untuk mengambil data dari database dan memuatnya ke tabel, satu per satu (dengan simulasi `Thread.sleep`).
    * `InsertPokemonThread`: Dijalankan di *thread* terpisah untuk memasukkan Pokémon baru ke database.
* **JDBC (MySQL):** Melakukan koneksi dan operasi CRUD (Create, Read) ke database MySQL untuk menyimpan dan mengambil data Pokémon.
* **GUI Responsif:** Karena operasi database berjalan di *background*, GUI tetap responsif dan tidak macet, bahkan saat proses `SELECT` atau `INSERT` sedang berlangsung.

---

## 📸 Tangkapan Layar

``

![Screenshot Aplikasi Pokémon Database](pic/dasboard.png)

---

## 🎯 Skenario Simulasi

1.  **Menjalankan Program:** GUI akan muncul dengan tabel kosong dan form input.
2.  **Menambahkan Pokémon:**
    * Pengguna mengisi "Name" (misal: "Pikachu") dan "Type" (misal: "Electric").
    * Pengguna mengklik tombol **"Add Pokémon"**.
    * Sebuah `InsertPokemonThread` baru dibuat dan dijalankan (`.start()`).
    * **Secara bersamaan**, GUI langsung merespons dengan mengosongkan *text field*. Operasi `INSERT` ke database terjadi di *background* tanpa membuat GUI menunggu.
3.  **Memuat Pokémon:**
    * Pengguna mengklik tombol **"Load Pokémon"**.
    * Sebuah `LoadPokemonThread` baru dibuat dan dijalankan (`.start()`).
    * *Thread* ini mulai mengambil data dari database. Berkat `Thread.sleep(200)`, data akan muncul satu per satu di `JTable` secara visual.
    * Selama proses memuat data ini, pengguna **masih bisa berinteraksi** dengan GUI (misal: mengetik di *text field* atau memindahkan *window*) karena *thread* utama tidak diblokir.

---

## 📦 Prasyarat

Sebelum menjalankan, pastikan Anda memiliki:
* Java Development Kit (JDK) 11 atau lebih baru.
* MySQL Server (bisa menggunakan XAMPP, WAMP, atau sejenisnya).
* MySQL Connector/J (file `.jar` driver JDBC), contoh: `mysql-connector-j-9.5.0.jar`.

---

## 🚀 Panduan Menjalankan

### 1. Persiapan Database

1.  **Jalankan XAMPP/MySQL Server:** Pastikan service MySQL Anda sudah berjalan.
2.  **Buat Database dan Tabel:** Buka phpMyAdmin atau MySQL command line, lalu jalankan query berikut:

    ```sql
    -- 1. Buat database baru (jika belum ada, Anda sudah punya)
    -- CREATE DATABASE belajar;

    -- 2. Gunakan database
    USE belajar;

    -- 3. Buat tabel pokemons (jika belum ada)
    CREATE TABLE pokemons (
        id INT AUTO_INCREMENT PRIMARY KEY,
        name VARCHAR(100) NOT NULL,
        type VARCHAR(50) NOT NULL
    );

    -- 4. (Opsional) Insert beberapa data awal
    INSERT INTO pokemons (name, type) VALUES ('Bulbasaur', 'Grass');
    INSERT INTO pokemons (name, type) VALUES ('Charmander', 'Fire');

    -- 5. (Opsional) Cek datanya
    SELECT * FROM pokemons;
    ```

### 2. Konfigurasi Kode

1.  **Struktur Folder:** Pastikan Anda mengikuti struktur folder yang Anda gunakan sebelumnya:
    ```
    Project/
    ├── src/
    │   └── PokemonDBThreadGUI.java
    ├── lib/
    │   └── mysql-connector-j-9.5.0.jar
    └── bin/
    ```
2.  **Konfigurasi Koneksi:** Pastikan di dalam `PokemonDBThreadGUI.java`, koneksi Anda sudah benar:

    ```java
    String url = "jdbc:mysql://localhost:3306/belajar?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    String user = "root";
    String pass = ""; // Sesuaikan jika database Anda memiliki password
    ```

### 3. Compile & Run (via Terminal)

1.  **Buka Terminal/CMD** dan `cd` ke folder proyek Anda.

2.  **Compile (Windows):**
    ```bash
    javac -d bin -cp ".;lib/mysql-connector-j-9.5.0.jar" src\PokemonDBThreadGUI.java
    ```

3.  **Run (Windows):**
    ```bash
    java -cp "bin;lib/mysql-connector-j-9.5.0.jar" PokemonDBThreadGUI
    ```
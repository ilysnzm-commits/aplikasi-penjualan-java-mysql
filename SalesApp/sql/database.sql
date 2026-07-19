-- =========================================================
-- DATABASE: db_penjualan
-- Aplikasi Penjualan Berbasis Java GUI dan MySQL
-- =========================================================

DROP DATABASE IF EXISTS db_penjualan;
CREATE DATABASE db_penjualan;
USE db_penjualan;

-- =========================================================
-- 1. TABEL USER (untuk Login & CRUD Data User)
-- =========================================================
CREATE TABLE tb_user (
    id_user     INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    nama        VARCHAR(100) NOT NULL,
    role        ENUM('ADMIN','KASIR') NOT NULL DEFAULT 'KASIR',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================
-- 2. TABEL BARANG
-- =========================================================
CREATE TABLE tb_barang (
    id_barang    INT AUTO_INCREMENT PRIMARY KEY,
    kode_barang  VARCHAR(20)  NOT NULL UNIQUE,
    nama_barang  VARCHAR(100) NOT NULL,
    kategori     VARCHAR(50),
    harga        DECIMAL(12,2) NOT NULL DEFAULT 0,
    stok         INT NOT NULL DEFAULT 0
);

-- =========================================================
-- 3. TABEL PELANGGAN
-- =========================================================
CREATE TABLE tb_pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama         VARCHAR(100) NOT NULL,
    alamat       VARCHAR(200),
    telepon      VARCHAR(20)
);

-- =========================================================
-- 4. TABEL TRANSAKSI (header) & DETAIL TRANSAKSI (item)
-- =========================================================
CREATE TABLE tb_transaksi (
    id_transaksi  INT AUTO_INCREMENT PRIMARY KEY,
    tanggal       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_pelanggan  INT NOT NULL,
    id_user       INT NOT NULL,
    total         DECIMAL(14,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_trx_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES tb_pelanggan(id_pelanggan),
    CONSTRAINT fk_trx_user      FOREIGN KEY (id_user)      REFERENCES tb_user(id_user)
);

CREATE TABLE tb_detail_transaksi (
    id_detail     INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi  INT NOT NULL,
    id_barang     INT NOT NULL,
    qty           INT NOT NULL,
    harga_satuan  DECIMAL(12,2) NOT NULL,
    subtotal      DECIMAL(14,2) NOT NULL,
    CONSTRAINT fk_detail_transaksi FOREIGN KEY (id_transaksi) REFERENCES tb_transaksi(id_transaksi),
    CONSTRAINT fk_detail_barang    FOREIGN KEY (id_barang)    REFERENCES tb_barang(id_barang)
);

-- =========================================================
-- TRIGGER 1: Cegah transaksi jika stok tidak cukup
-- (dijalankan SEBELUM baris detail dimasukkan)
-- =========================================================
DELIMITER $$
CREATE TRIGGER trg_cek_stok
BEFORE INSERT ON tb_detail_transaksi
FOR EACH ROW
BEGIN
    DECLARE stok_tersedia INT;
    SELECT stok INTO stok_tersedia FROM tb_barang WHERE id_barang = NEW.id_barang;

    IF stok_tersedia IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Barang tidak ditemukan';
    ELSEIF stok_tersedia < NEW.qty THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Stok barang tidak mencukupi';
    END IF;
END$$
DELIMITER ;

-- =========================================================
-- TRIGGER 2: Otomatis kurangi stok barang setelah detail
-- transaksi berhasil disimpan
-- =========================================================
DELIMITER $$
CREATE TRIGGER trg_update_stok
AFTER INSERT ON tb_detail_transaksi
FOR EACH ROW
BEGIN
    UPDATE tb_barang
    SET stok = stok - NEW.qty
    WHERE id_barang = NEW.id_barang;
END$$
DELIMITER ;

-- =========================================================
-- FUNCTION: Menghitung total belanja sebuah transaksi
-- dari data tb_detail_transaksi
-- =========================================================
DELIMITER $$
CREATE FUNCTION fn_hitung_total_transaksi(p_id_transaksi INT)
RETURNS DECIMAL(14,2)
DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE v_total DECIMAL(14,2);
    SELECT IFNULL(SUM(subtotal), 0) INTO v_total
    FROM tb_detail_transaksi
    WHERE id_transaksi = p_id_transaksi;
    RETURN v_total;
END$$
DELIMITER ;

-- =========================================================
-- STORED PROCEDURE 1: Membuat header transaksi baru
-- =========================================================
DELIMITER $$
CREATE PROCEDURE sp_buat_transaksi(
    IN  p_id_pelanggan INT,
    IN  p_id_user      INT,
    OUT p_id_transaksi INT
)
BEGIN
    INSERT INTO tb_transaksi (tanggal, id_pelanggan, id_user, total)
    VALUES (NOW(), p_id_pelanggan, p_id_user, 0);
    SET p_id_transaksi = LAST_INSERT_ID();
END$$
DELIMITER ;

-- =========================================================
-- STORED PROCEDURE 2: Menambahkan item barang ke transaksi
-- (memicu trigger cek stok & update stok di atas),
-- lalu memperbarui total transaksi memakai FUNCTION di atas
-- =========================================================
DELIMITER $$
CREATE PROCEDURE sp_tambah_item_transaksi(
    IN p_id_transaksi INT,
    IN p_id_barang    INT,
    IN p_qty          INT
)
BEGIN
    DECLARE v_harga DECIMAL(12,2);

    SELECT harga INTO v_harga FROM tb_barang WHERE id_barang = p_id_barang;

    INSERT INTO tb_detail_transaksi (id_transaksi, id_barang, qty, harga_satuan, subtotal)
    VALUES (p_id_transaksi, p_id_barang, p_qty, v_harga, v_harga * p_qty);

    UPDATE tb_transaksi
    SET total = fn_hitung_total_transaksi(p_id_transaksi)
    WHERE id_transaksi = p_id_transaksi;
END$$
DELIMITER ;

-- =========================================================
-- VIEW: Laporan Penjualan (gabungan transaksi + pelanggan + kasir)
-- =========================================================
CREATE VIEW view_laporan_penjualan AS
SELECT
    t.id_transaksi,
    t.tanggal,
    p.nama   AS nama_pelanggan,
    u.nama   AS nama_kasir,
    t.total
FROM tb_transaksi t
JOIN tb_pelanggan p ON p.id_pelanggan = t.id_pelanggan
JOIN tb_user u       ON u.id_user     = t.id_user
ORDER BY t.tanggal DESC;

-- View tambahan: detail per item, memudahkan laporan rinci
CREATE VIEW view_detail_penjualan AS
SELECT
    dt.id_detail,
    t.id_transaksi,
    t.tanggal,
    b.nama_barang,
    dt.qty,
    dt.harga_satuan,
    dt.subtotal
FROM tb_detail_transaksi dt
JOIN tb_transaksi t ON t.id_transaksi = dt.id_transaksi
JOIN tb_barang b    ON b.id_barang    = dt.id_barang;

-- =========================================================
-- DATA AWAL (SEED)
-- =========================================================
INSERT INTO tb_user (username, password, nama, role) VALUES
('admin', 'admin123', 'Administrator', 'ADMIN'),
('kasir1', 'kasir123', 'Budi Kasir', 'KASIR');

INSERT INTO tb_barang (kode_barang, nama_barang, kategori, harga, stok) VALUES
('BRG001', 'Indomie Goreng', 'Makanan', 3500, 100),
('BRG002', 'Aqua 600ml', 'Minuman', 4000, 150),
('BRG003', 'Teh Botol Sosro', 'Minuman', 5000, 80),
('BRG004', 'Beras 5kg', 'Sembako', 65000, 40),
('BRG005', 'Minyak Goreng 1L', 'Sembako', 18000, 60);

INSERT INTO tb_pelanggan (nama, alamat, telepon) VALUES
('Andi Saputra', 'Jl. Merdeka No. 1, Bandung', '081234567890'),
('Siti Aminah', 'Jl. Sudirman No. 12, Jakarta', '081298765432');

-- =========================================================
-- CONTOH PEMAKAIAN (boleh dihapus, hanya ilustrasi)
-- =========================================================
-- CALL sp_buat_transaksi(1, 1, @id_trx);
-- CALL sp_tambah_item_transaksi(@id_trx, 1, 2);
-- CALL sp_tambah_item_transaksi(@id_trx, 3, 1);
-- SELECT * FROM view_laporan_penjualan;
-- SELECT * FROM view_detail_penjualan;

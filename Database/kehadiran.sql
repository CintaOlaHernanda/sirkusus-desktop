-- ============================================================
-- UAS III - Modul Kehadiran (SIKURSUS Desktop)
-- Jalankan file ini SEKALI pada database db_sikursus yang sudah ada.
-- Tidak mengubah/menghapus tabel lama.
-- ============================================================
USE db_sikursus;

CREATE TABLE IF NOT EXISTS kehadiran (
  id_kehadiran   INT AUTO_INCREMENT PRIMARY KEY,
  id_pendaftaran INT NOT NULL,
  pertemuan      INT NOT NULL CHECK (pertemuan > 0),
  tanggal        DATE NOT NULL,
  status         ENUM('HADIR','IZIN','SAKIT','ALPA') NOT NULL DEFAULT 'HADIR',
  keterangan     VARCHAR(255) NULL,
  -- satu peserta hanya boleh punya satu catatan per pertemuan
  UNIQUE KEY uk_pendaftaran_pertemuan (id_pendaftaran, pertemuan),
  CONSTRAINT fk_kehadiran_pendaftaran
    FOREIGN KEY (id_pendaftaran) REFERENCES pendaftaran(id_pendaftaran)
    ON DELETE CASCADE
);

-- Data contoh (aman dijalankan ulang)
INSERT IGNORE INTO kehadiran (id_pendaftaran, pertemuan, tanggal, status, keterangan) VALUES
(1, 1, '2026-11-10', 'HADIR', NULL),
(1, 2, '2026-11-17', 'IZIN',  'Ada keperluan keluarga'),
(2, 1, '2026-11-12', 'HADIR', NULL),
(2, 2, '2026-11-19', 'SAKIT', 'Demam');

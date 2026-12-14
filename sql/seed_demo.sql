-- ============================================================
--  Seed Data Demo untuk Database prevo_pbo (Idempoten)
--  Password hash = SHA-256 hex:
--    123456   -> 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
--    admin123 -> 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
-- ============================================================

-- 1. Categories
INSERT INTO categories (name, description) VALUES
    ('Buku & Modul', 'Buku kuliah, modul praktikum, dan catatan semester'),
    ('Elektronik', 'Laptop, mouse, kalkulator ilmiah, dan aksesoris'),
    ('Perlengkapan Kost', 'Lampu belajar, rak buku, dan kebutuhan harian')
ON CONFLICT (name) DO NOTHING;

-- 2. Users (2 Mahasiswa + 1 Admin)
INSERT INTO users (nim, email, name, password, jurusan, prodi, whatsapp, role, is_active, email_verified_at, whatsapp_verified_at) VALUES
    ('244107020001', 'budi@student.polinema.ac.id', 'Budi Santoso',
     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92',
     'Teknologi Informasi', 'D4 Teknik Informatika', '081234567801',
     'mahasiswa', TRUE, NOW(), NOW()),
    ('244107020002', 'siti@student.polinema.ac.id', 'Siti Rahmawati',
     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92',
     'Teknologi Informasi', 'D4 Sistem Informasi Bisnis', '081234567802',
     'mahasiswa', TRUE, NOW(), NOW()),
    ('ADMIN001', 'admin@polinema.ac.id', 'Admin PREVO',
     '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
     NULL, NULL, '081200000000',
     'admin', TRUE, NOW(), NOW())
ON CONFLICT (email) DO NOTHING;

-- 3. Items (hanya isi jika tabel items masih kosong agar aman dijalankan berulang)
INSERT INTO items (seller_id, category_id, title, description, price, condition, status, image_url)
SELECT u.id, c.id, v.title, v.description, v.price, v.condition::item_condition, v.status::item_status, v.image_url
FROM (VALUES
    ('budi@student.polinema.ac.id', 'Buku & Modul', 'Buku Pemrograman Java OOP (Segel)',
     'Masih tersegel rapi, bonus e-book latihan.', 95000, 'baru', 'tersedia', 'img/java-oop.jpg'),
    ('budi@student.polinema.ac.id', 'Elektronik', 'Kalkulator Casio fx-991EX',
     'Pemakaian 1 semester, fungsi 100% normal.', 240000, 'bekas_baik', 'tersedia', 'img/casio.jpg'),
    ('budi@student.polinema.ac.id', 'Elektronik', 'Mouse Wireless Logitech M331',
     'Scroll sedikit keras tapi klik kiri-kanan aman.', 75000, 'bekas_rusak', 'tersedia', 'img/mouse.jpg'),
    ('budi@student.polinema.ac.id', 'Perlengkapan Kost', 'Lampu Belajar LED Lipat',
     'Baru beli bulan lalu, jarang dipakai.', 65000, 'bekas_baik', 'menunggu_persetujuan', 'img/lampu.jpg')
) AS v(seller_email, cat_name, title, description, price, condition, status, image_url)
JOIN users u ON u.email = v.seller_email
JOIN categories c ON c.name = v.cat_name
WHERE NOT EXISTS (SELECT 1 FROM items);

-- 4. Reports (hanya isi jika tabel reports masih kosong)
INSERT INTO reports (reporter_id, item_id, reason, description, status)
SELECT u.id, i.id, 'Foto kurang jelas', 'Foto minus pada bagian scroll belum ditampilkan.', 'pending'::report_status
FROM users u
JOIN items i ON i.title = 'Mouse Wireless Logitech M331'
WHERE u.email = 'siti@student.polinema.ac.id'
  AND NOT EXISTS (SELECT 1 FROM reports);

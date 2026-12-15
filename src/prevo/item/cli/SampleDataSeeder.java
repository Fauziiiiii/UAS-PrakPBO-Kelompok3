package prevo.item.cli;

import java.util.List;
import java.util.Map;
import prevo.item.entity.Category;
import prevo.item.entity.Item;
import prevo.item.entity.ItemFactory;
import prevo.item.entity.SellerInfo;
import prevo.item.repository.CategoryRepository;
import prevo.item.repository.InMemoryBuyerBookingLookup;
import prevo.item.repository.InMemoryFavoriteRepository;
import prevo.item.repository.InMemoryItemRepository;

/**
 * Data awal untuk CLI agar langsung bisa didemonstrasikan seperti web PREVO.
 */
public final class SampleDataSeeder {
    private SampleDataSeeder() {
    }

    public static List<SellerInfo> defaultUsers() {
        return List.of(
            new SellerInfo(2, "Reyhandhika Zikri Prijadi", "254107020219", "Teknologi Informasi", "D4 Teknik Informatika", "6281234000001", "reyhandhika_z", null, 4.9, 5),
            new SellerInfo(3, "Muhammad Fauzi Fadillah", "254107020085", "Teknologi Informasi", "D4 Teknik Informatika", "6281234000002", "fauzi_fade", null, 4.7, 3),
            new SellerInfo(4, "L.G Adama Vito", "254107020047", "Teknologi Informasi", "D4 Teknik Informatika", "6281234000003", "adama_vito", null, 4.5, 2),
            new SellerInfo(6, "Budi Santoso", "244107020001", "Teknik Mesin", "D4 Teknik Mesin Produksi dan Perawatan", "6281234000005", "budi_santoso", null, 0.0, 0)
        );
    }

    public static List<Category> defaultCategories() {
        return List.of(
            new Category(1, "Elektronik", "Laptop, HP, aksesoris, charger, dll.", "devices", 0),
            new Category(2, "Buku & Alat Tulis", "Buku kuliah, modul, ATK, kalkulator", "menu_book", 0),
            new Category(3, "Perabot Kos", "Kipas angin, meja belajar, kursi, rak", "single_bed", 0),
            new Category(4, "Fashion", "Pakaian, sepatu, tas, aksesoris fashion", "checkroom", 0),
            new Category(5, "Alat Masak & Dapur", "Rice cooker, kompor, peralatan dapur", "soup_kitchen", 0),
            new Category(6, "Olahraga & Hobi", "Peralatan olahraga, alat musik, dll.", "sports_soccer", 0),
            new Category(7, "Lain-lain", "Barang yang tidak masuk kategori di atas", "more_horiz", 0)
        );
    }

    public static List<String> defaultCodLocations() {
        return List.of(
            "Graha Polinema (Lobi Utama / Gazebo)",
            "Pos Satpam & ATM Center Gerbang Utama (Suhat)",
            "Pusat Informasi Polinema (Gedung AW)",
            "Masjid Raya An-Nur Polinema",
            "Kantin Kampus Pusat (Dekat Gedung AB)",
            "Gedung Kuliah Bersama & TI (GKB / Gedung AX)",
            "Kantin Teknik / Gazebo Mesin"
        );
    }

    public static void seedItems(
        ItemFactory factory,
        CategoryRepository categories,
        InMemoryItemRepository items,
        InMemoryFavoriteRepository favorites,
        InMemoryBuyerBookingLookup bookings
    ) {
        Map<Integer, SellerInfo> sellerById = new java.util.HashMap<>();
        for (SellerInfo s : defaultUsers()) {
            sellerById.put(s.getId(), s);
        }

        Category cElek = categories.findById(1).orElseThrow();
        Category cBuku = categories.findById(2).orElseThrow();
        Category cKos  = categories.findById(3).orElseThrow();
        Category cFash = categories.findById(4).orElseThrow();

        items.save(factory.createExisting(
            "bekas_baik", 1, 2, cElek,
            "Laptop ASUS VivoBook 14 Core i5",
            "Laptop kuliah kondisi mulus, baterai awet 4 jam, RAM 16GB.",
            3500000, Item.STATUS_AVAILABLE,
            "Graha Polinema (Lobi Utama / Gazebo)", null, null, "2026-12-10 09:00:00",
            sellerById.get(2)
        ));

        items.save(factory.createExisting(
            "bekas_baik", 2, 2, cBuku,
            "Buku Algoritma & Pemrograman Edisi 4",
            "Buku kuliah algoritma lengkap, ada sedikit coretan pensil.",
            55000, Item.STATUS_AVAILABLE,
            "Gedung Kuliah Bersama & TI (GKB / Gedung AX)", null, null, "2026-12-11 10:30:00",
            sellerById.get(2)
        ));

        items.save(factory.createExisting(
            "bekas_baik", 3, 3, cKos,
            "Kipas Angin Cosmos 16 inch",
            "Berfungsi normal, jual karena pindah kos ber-AC.",
            120000, Item.STATUS_AVAILABLE,
            "Kantin Kampus Pusat (Dekat Gedung AB)", null, null, "2026-12-09 14:15:00",
            sellerById.get(3)
        ));

        items.save(factory.createExisting(
            "baru", 4, 3, cFash,
            "Jaket Hoodie Polinema Size L",
            "Hoodie Polinema baru belum pernah dipakai, salah ukuran.",
            110000, Item.STATUS_AVAILABLE,
            "Pos Satpam & ATM Center Gerbang Utama (Suhat)", null, null, "2026-12-12 08:20:00",
            sellerById.get(3)
        ));

        items.save(factory.createExisting(
            "bekas_rusak", 5, 4, cElek,
            "Keyboard Mechanical TKL (Switch Kanan Agak Seret)",
            "Masih nyala normal, hanya tombol panah kanan perlu dibersihkan/ganti switch.",
            95000, Item.STATUS_BOOKING,
            "Gedung Kuliah Bersama & TI (GKB / Gedung AX)", null, null, "2026-12-08 16:45:00",
            sellerById.get(4)
        ));

        items.save(factory.createExisting(
            "baru", 6, 2, cBuku,
            "Kalkulator Scientific Casio fx-991ES Plus",
            "Masih segel, bonus baterai cadangan.",
            175000, Item.STATUS_PENDING,
            "Graha Polinema (Lobi Utama / Gazebo)", null, null, "2026-12-13 11:00:00",
            sellerById.get(2)
        ));

        items.save(factory.createExisting(
            "bekas_rusak", 7, 2, cElek,
            "Mouse Wireless Logitech (Scroll Lompat)",
            "Klik kiri/kanan aman, scroll kadang lompat. Cocok buat kanibal/servis.",
            35000, Item.STATUS_REJECTED,
            "Kantin Teknik / Gazebo Mesin", null,
            "Foto barang kurang jelas, mohon unggah foto terbaru yang fokus.", "2026-12-07 13:10:00",
            sellerById.get(2)
        ));

        favorites.add(6, 1);
        bookings.registerPendingBooking(5, 6, 101, 95000);
    }
}

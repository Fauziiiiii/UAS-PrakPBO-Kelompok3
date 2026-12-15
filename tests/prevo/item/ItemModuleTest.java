package prevo.item;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import prevo.item.entity.Category;
import prevo.item.entity.Item;
import prevo.item.entity.ItemFactory;
import prevo.item.repository.CategoryRepository;
import prevo.item.repository.FileItemRepository;
import prevo.item.repository.InMemoryBuyerBookingLookup;
import prevo.item.repository.InMemoryCategoryRepository;
import prevo.item.repository.InMemoryCodLocationRepository;
import prevo.item.repository.InMemoryFavoriteRepository;
import prevo.item.repository.InMemoryItemReportRepository;
import prevo.item.repository.InMemoryItemRepository;
import prevo.item.repository.ItemRepository;
import prevo.item.service.ItemInteractionService;
import prevo.item.service.ItemService;
import prevo.item.service.ServiceResult;
import prevo.item.storage.ItemPhotoStorage;
import prevo.item.types.DamagedUsedItem;
import prevo.item.types.GoodUsedItem;
import prevo.item.types.NewItem;

/**
 * Uji modul Barang Java tanpa dependensi eksternal (JUnit/DB).
 * Membuktikan SRP, DIP, polimorfisme, serta OCP dengan menambah class RefurbishedItem.
 */
public class ItemModuleTest {
    private static int passed = 0;
    private static int failed = 0;

    static class StubPhotoStorage implements ItemPhotoStorage {
        @Override
        public PhotoStoreResult store(String sourcePath) {
            return PhotoStoreResult.ok("uploads/items/stub.jpg");
        }
    }

    /** Jenis baru untuk uji OCP: tidak mengubah class lain. */
    public static class RefurbishedItem extends Item {
        public RefurbishedItem(
            Integer id, int sellerId, Category category, String title, String description,
            double price, String status, String locationInfo, String imageUrl,
            String rejectionReason, String createdAt, prevo.item.entity.SellerInfo seller
        ) {
            super(id, sellerId, category, title, description, price, status,
                  locationInfo, imageUrl, rejectionReason, createdAt, seller);
        }

        @Override public String getConditionCode()  { return "rekondisi"; }
        @Override public int getDisplayOrder()      { return 25; }
        @Override public String getConditionLabel() { return "Rekondisi"; }
        @Override public String getFormLabel()      { return "Rekondisi (Sudah Diperbaiki)"; }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  [OK]    " + name);
        } else {
            failed++;
            System.out.println("  [GAGAL] " + name);
        }
    }

    private static ItemService makeService(ItemFactory factory, ItemRepository repo, CategoryRepository cats) {
        return new ItemService(
            repo,
            cats,
            new InMemoryCodLocationRepository(List.of("Graha Polinema")),
            new StubPhotoStorage(),
            factory
        );
    }

    public static void main(String[] args) throws IOException {
        ItemFactory factory = ItemFactory.discover("prevo.item.types");
        Category catBuku = new Category(1, "Buku");
        Category catElek = new Category(2, "Elektronik");
        CategoryRepository cats = new InMemoryCategoryRepository(List.of(catBuku, catElek));

        System.out.println("\n== Factory & polimorfisme ==");
        check("3 jenis kondisi ditemukan otomatis", factory.getConditionCodes().size() == 3);
        List<String> labels = factory.getConditionOptions().stream().map(Item::getConditionLabel).toList();
        check("urutan dropdown: Baru, Bekas Baik, Bekas / Minus",
            labels.equals(List.of("Baru", "Bekas Baik", "Bekas / Minus")));
        Item itemNew = factory.createNew("baru", 1, catBuku, "A", "B", 1000.0, null, null);
        Item itemDmg = factory.createNew("bekas_rusak", 1, catBuku, "A", "B", 1000.0, null, null);
        check("NewItem dibuat untuk kode baru", itemNew instanceof NewItem);
        check("DamagedUsedItem dibuat untuk kode bekas_rusak", itemDmg instanceof DamagedUsedItem);
        check("label dipanggil lewat tipe induk Item", "Bekas / Minus".equals(itemDmg.getConditionLabel()));
        check("kondisi tidak dikenal ditolak factory", !factory.supports("antik"));

        System.out.println("\n== ItemService.createItem ==");
        InMemoryItemRepository repo = new InMemoryItemRepository();
        ItemService service = makeService(factory, repo, cats);
        ServiceResult res = service.createItem(7, 2, "Kalkulator Casio", "Masih mulus", 90000, "bekas_baik", "Gazebo", "foto.jpg");
        check("berhasil dan mengembalikan item_id", res.isSuccess() && res.getItemId() == 1);
        Item saved = repo.findById(1).orElseThrow();
        check("status awal menunggu_persetujuan", saved.isPendingReview());
        check("objek tersimpan bertipe GoodUsedItem", saved instanceof GoodUsedItem);
        check("foto dari storage stub tersimpan", "uploads/items/stub.jpg".equals(saved.getImageUrl()));
        check("input tidak lengkap ditolak", !service.createItem(7, 2, "", "desc", 1000, "baru", null, null).isSuccess());
        check("kondisi tidak valid ditolak", "Kondisi barang tidak valid.".equals(
            service.createItem(7, 2, "Judul", "desc", 1000, "antik", null, null).getError()));
        check("kategori tidak ada ditolak", !service.createItem(7, 99, "Judul", "desc", 1000, "baru", null, null).isSuccess());

        System.out.println("\n== ItemService.updateItem & deleteItem ==");
        check("bukan pemilik ditolak", !service.updateItem(1, 8, 2, "Judul", "desc", 50000, "baru", null, null).isSuccess());
        ServiceResult upd = service.updateItem(1, 7, 2, "Kalkulator", "minus tombol", 50000, "bekas_rusak", "Gazebo", null);
        check("pemilik boleh mengubah, status kembali pending", upd.isSuccess() && Item.STATUS_PENDING.equals(upd.getNewStatus()));
        check("mengubah kondisi mengganti kelas objek", repo.findById(1).orElseThrow() instanceof DamagedUsedItem);
        check("id dan penjual dipertahankan", repo.findById(1).orElseThrow().getId() == 1 && repo.findById(1).orElseThrow().getSellerId() == 7);

        Item booked = factory.createNew("baru", 7, catBuku, "Booked", "x", 1000.0, null, null).withStatus(Item.STATUS_BOOKING);
        int bookedId = repo.save(booked);
        check("barang booking tidak bisa diubah", "Saat ini barang tidak dapat diubah.".equals(
            service.updateItem(bookedId, 7, 1, "X", "Y", 1000, "baru", null, null).getError()));
        check("barang booking tidak bisa dihapus", !service.deleteItem(bookedId, 7).isSuccess());
        check("hapus oleh pemilik berhasil", service.deleteItem(1, 7).isSuccess());
        check("barang terhapus tidak ditemukan lagi", service.getItemDetail(1).isEmpty());

        System.out.println("\n== Katalog & FileItemRepository ==");
        InMemoryItemRepository repo2 = new InMemoryItemRepository(List.of(
            factory.createNew("baru", 1, catBuku, "Buku Algoritma", "baru segel", 80000, "Gazebo", null).withStatus(Item.STATUS_AVAILABLE),
            factory.createNew("bekas_baik", 2, catElek, "Kipas Angin", "dingin", 50000, "Kantin", null).withStatus(Item.STATUS_AVAILABLE),
            factory.createNew("bekas_baik", 2, catElek, "Mouse", "normal", 20000, "Kantin", null).withStatus(Item.STATUS_BOOKING),
            factory.createNew("baru", 2, catElek, "Draft", "belum tayang", 10000, null, null)
        ));
        ItemService svc2 = makeService(factory, repo2, cats);
        check("katalog hanya memuat tersedia/booking", svc2.getCatalogItems().size() == 3);
        check("filter kondisi", svc2.getCatalogItems(null, "baru", null, null).size() == 1);
        check("filter kondisi tidak valid diabaikan", svc2.getCatalogItems(null, "antik", null, null).size() == 3);
        check("filter kategori", svc2.getCatalogItems(2, null, null, null).size() == 2);
        check("pencarian teks", svc2.getCatalogItems(null, null, "kipas", null).size() == 1);
        List<Item> cheap = svc2.getCatalogItems(null, null, null, "termurah");
        check("urut termurah: tersedia dulu lalu harga naik",
            "Kipas Angin".equals(cheap.get(0).getTitle()) && "Mouse".equals(cheap.get(2).getTitle()));

        Path tempFile = Files.createTempFile("prevo-items-", ".tsv");
        try {
            FileItemRepository fileRepo = new FileItemRepository(tempFile, factory, cats, id -> null);
            ItemService fileSvc = makeService(factory, fileRepo, cats);
            ServiceResult fileRes = fileSvc.createItem(3, 1, "Penggaris Besi", "30cm", 15000, "baru", "GKB", null);
            FileItemRepository reloaded = new FileItemRepository(tempFile, factory, cats, id -> null);
            check("FileItemRepository memuat ulang item tersimpan",
                fileRes.isSuccess() && reloaded.findById(fileRes.getItemId()).isPresent());
        } finally {
            Files.deleteIfExists(tempFile);
        }

        System.out.println("\n== ItemInteractionService ==");
        InMemoryFavoriteRepository favRepo = new InMemoryFavoriteRepository(repo2);
        InMemoryItemReportRepository repRepo = new InMemoryItemReportRepository();
        InMemoryBuyerBookingLookup bookLookup = new InMemoryBuyerBookingLookup();
        bookLookup.registerPendingBooking(3, 9, 55, 20000);
        ItemInteractionService interaction = new ItemInteractionService(favRepo, repRepo, bookLookup);
        check("toggle favorit menambah item", interaction.toggleFavorite(9, 1));
        check("daftar favorit memuat item", interaction.getUserFavorites(9).size() == 1);
        check("toggle favorit kedua menghapus item", !interaction.toggleFavorite(9, 1));
        check("lapor tanpa alasan ditolak", !interaction.reportItem(9, 1, "", "isi").isSuccess());
        check("lapor valid tersimpan", interaction.reportItem(9, 1, "Penipuan", "harga janggal").isSuccess() && repRepo.findAll().size() == 1);
        check("cek booking aktif berhasil", interaction.getActiveBooking(3, 9).isPresent());

        System.out.println("\n== OCP: menambah jenis baru tanpa mengubah class lain ==");
        ItemFactory factory2 = new ItemFactory(List.of(
            NewItem.class, GoodUsedItem.class, DamagedUsedItem.class, RefurbishedItem.class
        ));
        InMemoryItemRepository repo3 = new InMemoryItemRepository();
        ItemService svc3 = makeService(factory2, repo3, cats);
        ServiceResult ocpRes = svc3.createItem(7, 2, "Printer Rekondisi", "Sudah diservis", 450000, "rekondisi", "Gazebo", null);
        check("ItemService menerima kondisi baru tanpa diubah", ocpRes.isSuccess());
        check("objek tersimpan bertipe RefurbishedItem", repo3.findById(ocpRes.getItemId()).orElseThrow() instanceof RefurbishedItem);
        List<String> ocpLabels = svc3.getConditionOptions().stream().map(Item::getConditionLabel).toList();
        check("menu otomatis memuat jenis baru pada urutannya",
            ocpLabels.equals(List.of("Baru", "Bekas Baik", "Rekondisi", "Bekas / Minus")));
        check("filter katalog mengenali jenis baru", svc3.getCatalogItems(null, "rekondisi", null, null).isEmpty());

        System.out.printf("%nHasil: %d lulus, %d gagal%n", passed, failed);
        System.exit(failed == 0 ? 0 : 1);
    }
}

package prevo.item.cli;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;
import prevo.item.ItemModule;
import prevo.item.entity.CatalogFilter;
import prevo.item.entity.Category;
import prevo.item.entity.Item;
import prevo.item.entity.SellerInfo;
import prevo.item.repository.BuyerBookingLookup.BookingSummary;
import prevo.item.repository.InMemoryItemRepository;
import prevo.item.service.ItemInteractionService;
import prevo.item.service.ItemService;
import prevo.item.service.ServiceResult;

/**
 * Antarmuka CLI untuk Modul Barang PREVO.
 * Hanya menangani input/output terminal dan menampilkan objek Item secara polimorfik.
 * Tidak mengandung query SQL maupun aturan bisnis barang.
 */
public class ItemCliApp {
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    private final Scanner scanner = new Scanner(System.in);
    private final ItemModule module;
    private final ItemService itemService;
    private final ItemInteractionService interactionService;
    private final List<SellerInfo> users;
    private SellerInfo currentUser;

    public ItemCliApp(ItemModule module) {
        this.module = module;
        this.itemService = module.getItemService();
        this.interactionService = module.getInteractionService();
        this.users = SampleDataSeeder.defaultUsers();
        this.currentUser = users.get(0);
    }

    public static void main(String[] args) {
        ItemCliApp app = new ItemCliApp(ItemModule.createDefault());
        app.run();
    }

    public void run() {
        while (true) {
            printHeader();
            System.out.println("1. Katalog Barang & Filter");
            System.out.println("2. Lihat Detail Barang (Favorit / Lapor)");
            System.out.println("3. Pasang Iklan Barang Baru");
            System.out.println("4. Kelola Barang Saya (Edit / Hapus)");
            System.out.println("5. Barang Favorit Saya");
            System.out.println("6. Simulasi Moderasi Admin (Approve / Tolak)");
            System.out.println("7. Ganti Pengguna Aktif");
            System.out.println("0. Keluar");

            String choice = prompt("Pilih menu");
            switch (choice) {
                case "1" -> showCatalogMenu();
                case "2" -> showDetailMenu();
                case "3" -> showCreateItemMenu();
                case "4" -> showManageMyItemsMenu();
                case "5" -> showFavoritesMenu();
                case "6" -> showAdminModerationMenu();
                case "7" -> switchUserMenu();
                case "0" -> {
                    System.out.println("Sampai jumpa!");
                    return;
                }
                default -> System.out.println("[!] Pilihan menu tidak valid.");
            }
        }
    }

    private void printHeader() {
        System.out.println("\n============================================================");
        System.out.println("  PREVO - Modul Barang (Java OOP CLI)");
        System.out.printf("  Login sebagai: %s (ID %d | %s)%n",
            currentUser.getName(), currentUser.getId(), currentUser.getProdi());
        System.out.print("  Jenis Kondisi Terdaftar: ");
        List<Item> opts = itemService.getConditionOptions();
        for (int i = 0; i < opts.size(); i++) {
            if (i > 0) System.out.print(", ");
            System.out.print(opts.get(i).getConditionLabel());
        }
        System.out.println("\n============================================================");
    }

    private void showCatalogMenu() {
        System.out.println("\n--- Katalog Barang ---");
        List<Category> cats = itemService.getCategories();
        System.out.println("Kategori tersedia:");
        System.out.println("  0. Semua Kategori");
        for (Category c : cats) {
            System.out.printf("  %d. %s (%d tersedia)%n", c.getId(), c.getName(), c.getActiveCount());
        }
        Integer catId = promptOptionalInt("Filter ID kategori (Enter = semua)");

        List<Item> condOptions = itemService.getConditionOptions();
        System.out.println("Kondisi tersedia:");
        System.out.println("  [Enter] Semua Kondisi");
        for (int i = 0; i < condOptions.size(); i++) {
            Item opt = condOptions.get(i);
            System.out.printf("  %d. %s (%s)%n", i + 1, opt.getConditionLabel(), opt.getConditionCode());
        }
        Integer condIdx = promptOptionalInt("Pilih nomor kondisi (Enter = semua)");
        String condCode = (condIdx != null && condIdx >= 1 && condIdx <= condOptions.size())
            ? condOptions.get(condIdx - 1).getConditionCode()
            : null;

        String query = prompt("Kata kunci pencarian (Enter = semua)");
        System.out.println("Urutan: 1. Terbaru  2. Termurah  3. Termahal");
        String sortChoice = prompt("Pilih urutan (Enter = Terbaru)");
        String sort = switch (sortChoice) {
            case "2" -> CatalogFilter.SORT_CHEAPEST;
            case "3" -> CatalogFilter.SORT_PRICIEST;
            default -> CatalogFilter.SORT_NEWEST;
        };

        List<Item> items = itemService.getCatalogItems(catId, condCode, query, sort);
        printItemList("Hasil Katalog", items);
    }

    private void showDetailMenu() {
        Integer id = promptOptionalInt("Masukkan ID barang");
        if (id == null) return;

        Optional<Item> found = itemService.getItemDetail(id);
        if (found.isEmpty()) {
            System.out.println("[!] Barang tidak ditemukan.");
            return;
        }

        Item item = found.get();
        boolean isSeller = item.isOwnedBy(currentUser.getId());
        boolean isFav = interactionService.isFavorited(currentUser.getId(), item.getId());
        Optional<BookingSummary> booking = interactionService.getActiveBooking(item.getId(), currentUser.getId());

        System.out.println("\n--- Detail Barang ---");
        System.out.println("ID         : " + item.getId());
        System.out.println("Judul      : " + item.getTitle());
        System.out.println("Kategori   : " + item.getCategory().getName());
        System.out.println("Kondisi    : " + item.getConditionLabel() + " (" + item.getConditionCode() + ")");
        System.out.println("Harga      : " + formatRupiah(item.getPrice()));
        System.out.println("Status     : " + item.getStatus());
        System.out.println("Lokasi COD : " + (item.getLocationInfo() != null ? item.getLocationInfo() : "-"));
        System.out.println("Deskripsi  : " + item.getDescription());
        if (item.getImageUrl() != null) {
            System.out.println("Foto       : " + item.getImageUrl());
        }
        if (item.getSeller() != null) {
            System.out.printf("Penjual    : %s (Rating %.1f dari %d ulasan)%n",
                item.getSeller().getName(), item.getSeller().getAvgRating(), item.getSeller().getTotalReviews());
        }
        if (booking.isPresent()) {
            System.out.printf("Booking Anda: Transaksi #%d (%s) - %s%n",
                booking.get().getTransactionId(), booking.get().getStatus(),
                formatRupiah(booking.get().getAgreedPrice()));
        }
        if (!isSeller) {
            System.out.println("Favorit    : " + (isFav ? "Sudah disimpan di Favorit" : "Belum difavoritkan"));
            System.out.println("\nAksi: [1] Toggle Favorit  [2] Laporkan Barang  [Enter] Kembali");
            String action = prompt("Pilih aksi");
            if ("1".equals(action)) {
                boolean added = interactionService.toggleFavorite(currentUser.getId(), item.getId());
                System.out.println(added ? "[OK] Ditambahkan ke favorit." : "[OK] Dihapus dari favorit.");
            } else if ("2".equals(action)) {
                String reason = prompt("Alasan laporan (mis. Penipuan / Barang Dilarang)");
                String desc = prompt("Keterangan tambahan");
                ServiceResult res = interactionService.reportItem(currentUser.getId(), item.getId(), reason, desc);
                printResult(res, "Laporan berhasil dikirim ke admin.");
            }
        }
    }

    private void showCreateItemMenu() {
        System.out.println("\n--- Pasang Iklan Barang Baru ---");
        Integer catId = chooseCategoryId();
        if (catId == null) return;

        String condCode = chooseConditionCode(true);
        if (condCode == null) return;

        String title = prompt("Judul barang");
        String desc = prompt("Deskripsi barang");
        Double price = promptOptionalDouble("Harga (Rp)");
        if (price == null) {
            System.out.println("[!] Harga harus berupa angka.");
            return;
        }
        String location = chooseLocation();
        String photoPath = prompt("Path file foto lokal (opsional, Enter = lewati)");

        ServiceResult res = itemService.createItem(
            currentUser.getId(), catId, title, desc, price, condCode, location, photoPath
        );
        if (res.isSuccess()) {
            // Pasang SellerInfo pada item tersimpan agar tampil lengkap di katalog/detail
            module.getItemRepository().findById(res.getItemId()).ifPresent(saved ->
                module.getItemRepository().save(saved.withSeller(currentUser))
            );
            System.out.println("[OK] Barang berhasil dibuat dengan ID #" + res.getItemId()
                + " (status: menunggu_persetujuan).");
            System.out.println("     Gunakan menu 6 untuk mensimulasikan persetujuan admin agar tayang di katalog.");
        } else {
            System.out.println("[GAGAL] " + res.getError());
        }
    }

    private void showManageMyItemsMenu() {
        System.out.println("\n--- Kelola Barang Saya ---");
        List<Item> mine = itemService.getSellerItems(currentUser.getId());
        printItemList("Barang Milik " + currentUser.getFirstName(), mine);
        if (mine.isEmpty()) return;

        System.out.println("Aksi: [1] Edit Barang  [2] Hapus Barang  [Enter] Kembali");
        String action = prompt("Pilih aksi");
        if ("1".equals(action)) {
            Integer id = promptOptionalInt("ID barang yang ingin diedit");
            if (id == null) return;
            Integer catId = chooseCategoryId();
            if (catId == null) return;
            String condCode = chooseConditionCode(false);
            if (condCode == null) return;
            String title = prompt("Judul baru");
            String desc = prompt("Deskripsi baru");
            Double price = promptOptionalDouble("Harga baru (Rp)");
            if (price == null) {
                System.out.println("[!] Harga harus berupa angka.");
                return;
            }
            String location = chooseLocation();
            String photoPath = prompt("Path foto baru (Enter = pertahankan foto lama)");

            ServiceResult res = itemService.updateItem(
                id, currentUser.getId(), catId, title, desc, price, condCode, location, photoPath
            );
            printResult(res, "Barang diperbarui! Status kembali: " + res.getNewStatus());
        } else if ("2".equals(action)) {
            Integer id = promptOptionalInt("ID barang yang ingin dihapus");
            if (id == null) return;
            ServiceResult res = itemService.deleteItem(id, currentUser.getId());
            printResult(res, "Barang berhasil dihapus (soft delete).");
        }
    }

    private void showFavoritesMenu() {
        System.out.println("\n--- Barang Favorit Saya ---");
        List<Item> favs = interactionService.getUserFavorites(currentUser.getId());
        printItemList("Daftar Favorit", favs);
    }

    private void showAdminModerationMenu() {
        System.out.println("\n--- Simulasi Moderasi Admin ---");
        InMemoryItemRepository repo = module.getItemRepository();
        List<Item> pending = repo.findPendingModeration();
        printItemList("Antrean Menunggu Persetujuan", pending);
        if (pending.isEmpty()) return;

        Integer id = promptOptionalInt("Masukkan ID barang untuk dimoderasi (Enter = batal)");
        if (id == null) return;
        Optional<Item> target = repo.findById(id);
        if (target.isEmpty() || !target.get().isPendingReview()) {
            System.out.println("[!] Barang tersebut tidak sedang menunggu persetujuan.");
            return;
        }
        String decision = prompt("Keputusan: [1] Setujui (tayang)  [2] Tolak");
        if ("1".equals(decision)) {
            repo.save(target.get().withStatus(Item.STATUS_AVAILABLE).withRejectionReason(null));
            System.out.println("[OK] Barang disetujui dan sekarang tampil di katalog publik.");
        } else if ("2".equals(decision)) {
            String reason = prompt("Alasan penolakan");
            repo.save(target.get().withStatus(Item.STATUS_REJECTED).withRejectionReason(reason));
            System.out.println("[OK] Barang ditolak dengan catatan untuk penjual.");
        }
    }

    private void switchUserMenu() {
        System.out.println("\n--- Pilih Pengguna Aktif ---");
        for (int i = 0; i < users.size(); i++) {
            SellerInfo u = users.get(i);
            System.out.printf("  %d. %s (ID %d - %s)%n", i + 1, u.getName(), u.getId(), u.getProdi());
        }
        Integer idx = promptOptionalInt("Nomor pengguna");
        if (idx != null && idx >= 1 && idx <= users.size()) {
            currentUser = users.get(idx - 1);
            System.out.println("[OK] Sekarang login sebagai " + currentUser.getName());
        }
    }

    private Integer chooseCategoryId() {
        List<Category> cats = itemService.getCategories();
        System.out.println("Kategori:");
        for (Category c : cats) {
            System.out.printf("  %d. %s%n", c.getId(), c.getName());
        }
        return promptOptionalInt("Pilih ID kategori");
    }

    private String chooseConditionCode(boolean useFormLabel) {
        List<Item> opts = itemService.getConditionOptions();
        System.out.println("Kondisi Barang:");
        for (int i = 0; i < opts.size(); i++) {
            Item opt = opts.get(i);
            String label = useFormLabel ? opt.getFormLabel() : opt.getConditionLabel();
            System.out.printf("  %d. %s [%s]%n", i + 1, label, opt.getConditionCode());
        }
        Integer idx = promptOptionalInt("Pilih nomor kondisi");
        if (idx == null || idx < 1 || idx > opts.size()) {
            System.out.println("[!] Pilihan kondisi tidak valid.");
            return null;
        }
        return opts.get(idx - 1).getConditionCode();
    }

    private String chooseLocation() {
        List<String> locs = itemService.getActiveLocations();
        System.out.println("Lokasi COD Kampus:");
        for (int i = 0; i < locs.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, locs.get(i));
        }
        String raw = prompt("Pilih nomor lokasi atau ketik manual");
        try {
            int idx = Integer.parseInt(raw);
            if (idx >= 1 && idx <= locs.size()) {
                return locs.get(idx - 1);
            }
        } catch (NumberFormatException ignored) {
            // Gunakan teks input manual
        }
        return raw;
    }

    private void printItemList(String heading, List<Item> items) {
        System.out.println("\n>> " + heading + " (" + items.size() + " barang)");
        if (items.isEmpty()) {
            System.out.println("   (Belum ada barang)");
            return;
        }
        for (Item item : items) {
            System.out.printf("   #%d | %-40s | %-14s | %-12s | %-10s | %s%n",
                item.getId(),
                truncate(item.getTitle(), 40),
                item.getConditionLabel(),
                formatRupiah(item.getPrice()),
                item.getStatus(),
                item.getCategory().getName()
            );
            if (item.isRejected() && item.getRejectionReason() != null) {
                System.out.println("       Alasan ditolak: " + item.getRejectionReason());
            }
        }
    }

    private void printResult(ServiceResult res, String successMsg) {
        if (res.isSuccess()) {
            System.out.println("[OK] " + successMsg);
        } else {
            System.out.println("[GAGAL] " + res.getError());
        }
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    private Integer promptOptionalInt(String label) {
        String raw = prompt(label);
        if (raw.isEmpty()) return null;
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            System.out.println("[!] Masukkan angka yang valid.");
            return null;
        }
    }

    private Double promptOptionalDouble(String label) {
        String raw = prompt(label);
        if (raw.isEmpty()) return null;
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String formatRupiah(double price) {
        NumberFormat nf = NumberFormat.getNumberInstance(ID_LOCALE);
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(price);
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}

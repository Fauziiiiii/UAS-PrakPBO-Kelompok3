package prevo.transaction;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Scanner;
import prevo.auth.AuthMain;
import prevo.auth.AuthService;
import prevo.auth.InMemoryUserRepository;
import prevo.auth.PostgresUserRepository;
import prevo.auth.User;
import prevo.auth.UserRepository;
import prevo.auth.WhatsAppOtpChannel;
import prevo.core.PrevoException;
import prevo.core.Rupiah;

public class TransactionMain {

    private final TransactionService txService;
    private final BookableItemRepository itemRepository;

    public TransactionMain(TransactionService txService, BookableItemRepository itemRepository) {
        this.txService = txService;
        this.itemRepository = itemRepository;
    }

    public void doListAvailableItems() {
        List<BookableItem> items = itemRepository.findAllAvailable();
        if (items.isEmpty()) {
            System.out.println("Belum ada barang yang tersedia untuk dibooking.");
            return;
        }
        System.out.println("\n--- BARANG TERSEDIA ---");
        for (BookableItem item : items) {
            System.out.printf("#%d | %s | %s | Penjual: %s | Status: %s%n",
                    item.getId(),
                    item.getTitle(),
                    Rupiah.format(item.getPrice()),
                    item.getSeller().getName(),
                    item.getStatus());
        }
    }

    public void doCreateBooking(Scanner sc, User currentUser) {
        doListAvailableItems();
        int itemId = promptInt(sc, "ID barang yang ingin dibooking (0 batal): ", 0);
        if (itemId <= 0) {
            return;
        }
        int txId = txService.createBooking(itemId, currentUser);
        printSummary("Booking berhasil dibuat", txService.getById(txId));
    }

    public void doUpdateDeal(Scanner sc, User currentUser) {
        int txId = promptInt(sc, "ID transaksi (0 batal): ", 0);
        if (txId <= 0) {
            return;
        }
        long price = promptLong(sc, "Harga kesepakatan (Rp): ");
        String location = prompt(sc, "Lokasi COD            : ");
        int hours = promptInt(sc, "Jadwal COD (jam lagi) : ", 2);
        Instant meetupTime = Instant.now().plus(Math.max(1, hours), ChronoUnit.HOURS);

        txService.updateDeal(txId, currentUser, price, location, meetupTime);
        printSummary("Kesepakatan diperbarui", txService.getById(txId));
    }

    public void doLockDeal(Scanner sc, User currentUser) {
        int txId = promptInt(sc, "ID transaksi yang dikunci (0 batal): ", 0);
        if (txId <= 0) {
            return;
        }
        txService.lockDeal(txId, currentUser);
        printSummary("Deal dikunci (tanpa expiry)", txService.getById(txId));
    }

    public void doConfirmHandover(Scanner sc, User currentUser) {
        int txId = promptInt(sc, "ID transaksi serah terima (0 batal): ", 0);
        if (txId <= 0) {
            return;
        }
        txService.confirm(txId, currentUser, new SellerHandoverHandler());
        printSummary("Serah terima dikonfirmasi penjual", txService.getById(txId));
    }

    public void doConfirmComplete(Scanner sc, User currentUser) {
        int txId = promptInt(sc, "ID transaksi selesai (0 batal): ", 0);
        if (txId <= 0) {
            return;
        }
        txService.confirm(txId, currentUser, new BuyerCompletionHandler());
        printSummary("Transaksi selesai", txService.getById(txId));
    }

    public void doCancel(Scanner sc, User currentUser) {
        int txId = promptInt(sc, "ID transaksi yang dibatalkan (0 batal): ", 0);
        if (txId <= 0) {
            return;
        }
        String reason = prompt(sc, "Alasan pembatalan: ");
        txService.cancel(txId, currentUser, reason);
        printSummary("Transaksi dibatalkan", txService.getById(txId));
    }

    public void doListTransactions(User currentUser) {
        System.out.println("\n--- TRANSAKSI SEBAGAI PEMBELI ---");
        printList(txService.listByBuyer(currentUser));
        System.out.println("\n--- TRANSAKSI SEBAGAI PENJUAL ---");
        printList(txService.listBySeller(currentUser));
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            runDemo(false);
            return;
        }
        if (args.length > 0 && "--demo-postgres".equalsIgnoreCase(args[0])) {
            runDemo(true);
            return;
        }

        Scanner sc = new Scanner(System.in);
        System.out.println("=============================================");
        System.out.println("  PREVO - Modul Transaksi (Standalone CLI)");
        System.out.println("=============================================");
        System.out.println("1. InMemory (tanpa PostgreSQL)");
        System.out.println("2. PostgreSQL (database prevo_pbo)");
        boolean usePostgres = "2".equals(prompt(sc, "Pilih mode [1/2]: "));

        UserRepository userRepo = usePostgres
                ? new PostgresUserRepository()
                : new InMemoryUserRepository();
        BookableItemRepository itemRepo = usePostgres
                ? new PostgresBookableItemRepository(userRepo)
                : new InMemoryBookableItemRepository(userRepo);
        TransactionRepository txRepo = usePostgres
                ? new PostgresTransactionRepository(itemRepo, userRepo)
                : new InMemoryTransactionRepository(itemRepo, userRepo);

        AuthMain authMain = new AuthMain(new AuthService(userRepo, new WhatsAppOtpChannel()));
        TransactionMain txMain = new TransactionMain(new TransactionService(txRepo, itemRepo), itemRepo);
        txMain.runStandalone(sc, authMain);
    }

    private void runStandalone(Scanner sc, AuthMain authMain) {
        User currentUser = null;
        while (true) {
            try {
                if (currentUser == null) {
                    System.out.println("\n--- MENU TRANSAKSI (BELUM LOGIN) ---");
                    System.out.println("1. Login");
                    System.out.println("2. Lihat Barang Tersedia");
                    System.out.println("0. Keluar");
                    switch (prompt(sc, "Pilih: ")) {
                        case "1" -> currentUser = authMain.doLogin(sc);
                        case "2" -> doListAvailableItems();
                        case "0" -> {
                            System.out.println("Keluar dari Modul Transaksi.");
                            return;
                        }
                        default -> System.out.println("Pilihan tidak valid.");
                    }
                } else {
                    System.out.println("\n=== TRANSAKSI (" + currentUser.getName() + " - " + currentUser.getRole() + ") ===");
                    System.out.println("1. Lihat Barang Tersedia");
                    System.out.println("2. Buat Booking (Pembeli)");
                    System.out.println("3. Update Kesepakatan COD (Penjual)");
                    System.out.println("4. Kunci Deal / Nonaktifkan Expiry (Penjual)");
                    System.out.println("5. Konfirmasi Serah Terima (Penjual)");
                    System.out.println("6. Konfirmasi Penerimaan / Selesai (Pembeli)");
                    System.out.println("7. Batalkan Transaksi");
                    System.out.println("8. Lihat Daftar Transaksi Saya");
                    System.out.println("0. Logout / Ganti Akun");
                    switch (prompt(sc, "Pilih: ")) {
                        case "1" -> doListAvailableItems();
                        case "2" -> doCreateBooking(sc, currentUser);
                        case "3" -> doUpdateDeal(sc, currentUser);
                        case "4" -> doLockDeal(sc, currentUser);
                        case "5" -> doConfirmHandover(sc, currentUser);
                        case "6" -> doConfirmComplete(sc, currentUser);
                        case "7" -> doCancel(sc, currentUser);
                        case "8" -> doListTransactions(currentUser);
                        case "0" -> {
                            currentUser = null;
                            System.out.println("Anda telah logout.");
                        }
                        default -> System.out.println("Pilihan tidak valid.");
                    }
                }
            } catch (PrevoException e) {
                System.out.println("[!] " + e.getMessage());
            } catch (Exception e) {
                String detail = e.getCause() != null ? " (" + e.getCause().getMessage() + ")" : "";
                System.out.println("[ERROR] " + e.getMessage() + detail);
            }
        }
    }

    private static void runDemo(boolean usePostgres) {
        System.out.println("=== Demo Modul Transaksi (" + (usePostgres ? "PostgreSQL" : "InMemory") + ") ===");
        UserRepository userRepo = usePostgres
                ? new PostgresUserRepository()
                : new InMemoryUserRepository();
        BookableItemRepository itemRepo = usePostgres
                ? new PostgresBookableItemRepository(userRepo)
                : new InMemoryBookableItemRepository(userRepo);
        TransactionRepository txRepo = usePostgres
                ? new PostgresTransactionRepository(itemRepo, userRepo)
                : new InMemoryTransactionRepository(itemRepo, userRepo);
        TransactionService txService = new TransactionService(txRepo, itemRepo);

        User seller = userRepo.findByEmail("budi@student.polinema.ac.id")
                .orElseThrow(() -> new PrevoException("Akun penjual demo tidak ditemukan."));
        User buyer = userRepo.findByEmail("siti@student.polinema.ac.id")
                .orElseThrow(() -> new PrevoException("Akun pembeli demo tidak ditemukan."));

        List<BookableItem> available = itemRepo.findAllAvailable();
        if (available.isEmpty()) {
            throw new PrevoException("Tidak ada barang tersedia untuk demo.");
        }
        BookableItem firstItem = available.get(0);

        if (usePostgres) {
            // Alur berakhir dibatalkan agar status barang di DB kembali TERSEDIA.
            int txId = txService.createBooking(firstItem.getId(), buyer);
            printSummary("1. Booking", txService.getById(txId));

            txService.updateDeal(txId, seller, firstItem.getPrice() - 5_000L,
                    "Lobby Gedung Sipil", Instant.now().plus(3, ChronoUnit.HOURS));
            txService.lockDeal(txId, seller);
            printSummary("2. Update & kunci deal", txService.getById(txId));

            txService.cancel(txId, buyer, "Demo PostgreSQL selesai");
            printSummary("3. Batal", txService.getById(txId));
            return;
        }

        int tx1 = txService.createBooking(firstItem.getId(), buyer);
        printSummary("1. Booking", txService.getById(tx1));

        try {
            txService.confirm(tx1, buyer, new BuyerCompletionHandler());
            throw new IllegalStateException("State guard gagal menahan konfirmasi pembeli lebih awal.");
        } catch (PrevoException expected) {
            System.out.println("2. Guard state aktif: " + expected.getMessage());
        }

        txService.updateDeal(tx1, seller, firstItem.getPrice() - 5_000L,
                "Gazebo Sipil Polinema", Instant.now().plus(2, ChronoUnit.HOURS));
        txService.lockDeal(tx1, seller);
        printSummary("3. Deal dikunci", txService.getById(tx1));

        txService.confirm(tx1, seller, new SellerHandoverHandler());
        printSummary("4. Serah terima penjual", txService.getById(tx1));

        txService.confirm(tx1, buyer, new BuyerCompletionHandler());
        Transaction selesai = txService.getById(tx1);
        printSummary("5. Selesai", selesai);
        System.out.println("   canReview=" + selesai.getState().canReview()
                + " | status barang=" + itemRepo.findById(firstItem.getId()).orElseThrow().getStatus());

        if (available.size() > 1) {
            BookableItem secondItem = available.get(1);
            int tx2 = txService.createBooking(secondItem.getId(), buyer);
            txService.cancel(tx2, buyer, "Jadwal COD berubah");
            printSummary("6. Pembatalan", txService.getById(tx2));
            System.out.println("   status barang kembali="
                    + itemRepo.findById(secondItem.getId()).orElseThrow().getStatus());
        }
    }

    private static void printList(List<Transaction> list) {
        if (list.isEmpty()) {
            System.out.println("(kosong)");
            return;
        }
        for (Transaction tx : list) {
            printSummary("•", tx);
        }
    }

    private static void printSummary(String prefix, Transaction tx) {
        System.out.printf("%s TX#%d | %s | State: %s | Harga: %s | COD: %s%n",
                prefix,
                tx.getId(),
                tx.getItem().getTitle(),
                tx.getState().getStatusLabel(),
                Rupiah.format(tx.getAgreedPrice()),
                tx.getMeetupLocation().isEmpty() ? "-" : tx.getMeetupLocation());
    }

    private static String prompt(Scanner sc, String label) {
        System.out.print(label);
        return sc.hasNextLine() ? sc.nextLine().trim() : "";
    }

    private static int promptInt(Scanner sc, String label, int fallback) {
        String raw = prompt(sc, label);
        if (raw.isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new PrevoException("Masukkan angka bulat yang valid.");
        }
    }

    private static long promptLong(Scanner sc, String label) {
        String raw = prompt(sc, label);
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new PrevoException("Masukkan nominal rupiah yang valid.");
        }
    }
}

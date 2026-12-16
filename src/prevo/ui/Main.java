package prevo.ui;

import java.util.Scanner;
import prevo.admin.AdminMain;
import prevo.admin.AdminRepository;
import prevo.admin.AdminService;
import prevo.admin.ConsoleReportExporter;
import prevo.admin.InMemoryAdminRepository;
import prevo.admin.InMemoryModerationItemRepository;
import prevo.admin.ModerationItemRepository;
import prevo.admin.PostgresAdminRepository;
import prevo.admin.PostgresModerationItemRepository;
import prevo.auth.AuthMain;
import prevo.auth.AuthService;
import prevo.auth.InMemoryUserRepository;
import prevo.auth.PostgresUserRepository;
import prevo.auth.User;
import prevo.auth.UserRepository;
import prevo.auth.WhatsAppOtpChannel;
import prevo.core.PrevoException;
import prevo.item.ItemModule;
import prevo.item.cli.ItemCliApp;
import prevo.transaction.BookableItemRepository;
import prevo.transaction.InMemoryBookableItemRepository;
import prevo.transaction.InMemoryTransactionRepository;
import prevo.transaction.PostgresBookableItemRepository;
import prevo.transaction.PostgresTransactionRepository;
import prevo.transaction.TransactionMain;
import prevo.transaction.TransactionRepository;
import prevo.transaction.TransactionService;

public class Main {

    private final AuthMain authMain;
    private final ItemCliApp itemCli;
    private final TransactionMain transactionMain;
    private final AdminMain adminMain;
    private User currentUser;

    public Main(
            AuthMain authMain,
            ItemCliApp itemCli,
            TransactionMain transactionMain,
            AdminMain adminMain) {
        this.authMain = authMain;
        this.itemCli = itemCli;
        this.transactionMain = transactionMain;
        this.adminMain = adminMain;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=============================================");
        System.out.println("  PREVO - Marketplace Preloved Mahasiswa");
        System.out.println("=============================================");
        System.out.println("Pilih mode penyimpanan:");
        System.out.println("1. InMemory (tanpa PostgreSQL)");
        System.out.println("2. PostgreSQL (database prevo_pbo)");
        boolean usePostgres = "2".equals(prompt(sc, "Pilihan [1/2]: "));

        // Composition root: seluruh implementasi konkret dirakit di sini (DIP).
        UserRepository userRepo = usePostgres
                ? new PostgresUserRepository()
                : new InMemoryUserRepository();

        BookableItemRepository bookableRepo = usePostgres
                ? new PostgresBookableItemRepository(userRepo)
                : new InMemoryBookableItemRepository(userRepo);
        TransactionRepository txRepo = usePostgres
                ? new PostgresTransactionRepository(bookableRepo, userRepo)
                : new InMemoryTransactionRepository(bookableRepo, userRepo);

        ModerationItemRepository modItemRepo = usePostgres
                ? new PostgresModerationItemRepository(userRepo)
                : new InMemoryModerationItemRepository(userRepo);
        AdminRepository adminRepo = usePostgres
                ? new PostgresAdminRepository(modItemRepo, userRepo)
                : new InMemoryAdminRepository(modItemRepo, userRepo);

        AuthMain authMain = new AuthMain(new AuthService(userRepo, new WhatsAppOtpChannel()));
        ItemCliApp itemCli = new ItemCliApp(ItemModule.createDefault());
        TransactionMain txMain = new TransactionMain(new TransactionService(txRepo, bookableRepo), bookableRepo);
        AdminMain adminMain = new AdminMain(new AdminService(adminRepo, modItemRepo, new ConsoleReportExporter()));

        new Main(authMain, itemCli, txMain, adminMain).run(sc);
    }

    private void run(Scanner sc) {
        while (true) {
            try {
                if (currentUser == null) {
                    if (!handleGuestMenu(sc)) {
                        System.out.println("Terima kasih telah menggunakan PREVO.");
                        return;
                    }
                } else if (currentUser.canModerate()) {
                    handleAdminMenu(sc);
                } else {
                    handleMahasiswaMenu(sc);
                }
            } catch (PrevoException e) {
                System.out.println("[!] " + e.getMessage());
            } catch (Exception e) {
                String detail = e.getCause() != null ? " (" + e.getCause().getMessage() + ")" : "";
                System.out.println("[ERROR] " + e.getMessage() + detail);
            }
        }
    }

    private boolean handleGuestMenu(Scanner sc) {
        System.out.println("\n--- MENU UTAMA (BELUM LOGIN) ---");
        System.out.println("1. Login");
        System.out.println("2. Register Mahasiswa");
        System.out.println("3. Demo Kanal Verifikasi (Email vs WA)");
        System.out.println("4. Buka Katalog & Kelola Barang (Modul Item)");
        System.out.println("0. Keluar");
        switch (prompt(sc, "Pilih: ")) {
            case "1" -> currentUser = authMain.doLogin(sc);
            case "2" -> authMain.doRegister(sc);
            case "3" -> authMain.doDemoVerificationChannels(sc);
            case "4" -> itemCli.run();
            case "0" -> {
                return false;
            }
            default -> System.out.println("Pilihan tidak valid.");
        }
        return true;
    }

    private void handleMahasiswaMenu(Scanner sc) {
        System.out.println("\n=== " + currentUser.getDashboardTitle().toUpperCase()
                + " (" + currentUser.getName() + ") ===");
        System.out.println("1. Buka Katalog & Kelola Barang (Modul Item)");
        System.out.println("2. Lihat Barang Tersedia untuk COD");
        System.out.println("3. Buat Booking COD (Pembeli)");
        System.out.println("4. Update Kesepakatan COD (Penjual)");
        System.out.println("5. Kunci Deal / Nonaktifkan Expiry (Penjual)");
        System.out.println("6. Konfirmasi Serah Terima (Penjual)");
        System.out.println("7. Konfirmasi Penerimaan / Selesai (Pembeli)");
        System.out.println("8. Batalkan Transaksi");
        System.out.println("9. Lihat Daftar Transaksi Saya");
        System.out.println("10. Laporkan Barang Bermasalah");
        System.out.println("0. Logout");
        switch (prompt(sc, "Pilih: ")) {
            case "1" -> itemCli.run();
            case "2" -> transactionMain.doListAvailableItems();
            case "3" -> transactionMain.doCreateBooking(sc, currentUser);
            case "4" -> transactionMain.doUpdateDeal(sc, currentUser);
            case "5" -> transactionMain.doLockDeal(sc, currentUser);
            case "6" -> transactionMain.doConfirmHandover(sc, currentUser);
            case "7" -> transactionMain.doConfirmComplete(sc, currentUser);
            case "8" -> transactionMain.doCancel(sc, currentUser);
            case "9" -> transactionMain.doListTransactions(currentUser);
            case "10" -> adminMain.doSubmitReport(sc, currentUser);
            case "0" -> {
                currentUser = null;
                System.out.println("Anda telah logout.");
            }
            default -> System.out.println("Pilihan tidak valid.");
        }
    }

    private void handleAdminMenu(Scanner sc) {
        System.out.println("\n=== " + currentUser.getDashboardTitle().toUpperCase()
                + " (" + currentUser.getName() + ") ===");
        System.out.println("1. Moderasi Barang Menunggu Persetujuan");
        System.out.println("2. Tangani Laporan Pelanggaran");
        System.out.println("3. Ekspor Laporan (Konsol / CSV)");
        System.out.println("4. Kelola Pengguna (Aktifkan / Nonaktifkan)");
        System.out.println("5. Buka Katalog Barang (Modul Item)");
        System.out.println("0. Logout");
        switch (prompt(sc, "Pilih: ")) {
            case "1" -> adminMain.doModeratePendingItems(sc, currentUser);
            case "2" -> adminMain.doHandleReports(sc, currentUser);
            case "3" -> adminMain.doExportReports(sc, currentUser);
            case "4" -> authMain.doManageUsers(sc, currentUser);
            case "5" -> itemCli.run();
            case "0" -> {
                currentUser = null;
                System.out.println("Anda telah logout.");
            }
            default -> System.out.println("Pilihan tidak valid.");
        }
    }

    private static String prompt(Scanner sc, String label) {
        System.out.print(label);
        return sc.hasNextLine() ? sc.nextLine().trim() : "";
    }
}

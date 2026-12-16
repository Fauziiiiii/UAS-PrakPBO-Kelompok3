package prevo.admin;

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
import prevo.core.enums.ReportStatus;

public class AdminMain {

    private final AdminService adminService;

    public AdminMain(AdminService adminService) {
        this.adminService = adminService;
    }

    public void doModeratePendingItems(Scanner sc, User currentUser) {
        List<ModeratableItem> pending = adminService.listPendingItems(currentUser);
        if (pending.isEmpty()) {
            System.out.println("Tidak ada barang menunggu moderasi.");
            return;
        }
        System.out.println("\n--- ANTREAN MODERASI BARANG ---");
        for (ModeratableItem item : pending) {
            System.out.printf("#%d | %s | %s | Penjual: %s | Status: %s%n",
                    item.getId(),
                    item.getTitle(),
                    Rupiah.format(item.getPrice()),
                    item.getSeller().getName(),
                    item.getStatus());
        }
        int itemId = promptInt(sc, "ID barang yang dimoderasi (0 batal): ", 0);
        if (itemId <= 0) {
            return;
        }
        System.out.println("1. Setujui (TERSEDIA)");
        System.out.println("2. Minta Revisi (DITOLAK, wajib catatan)");
        System.out.println("3. Takedown Permanen (DIHAPUS, wajib catatan)");
        ModerationDecision decision = switch (prompt(sc, "Keputusan [1-3]: ")) {
            case "1" -> new ApproveDecision();
            case "2" -> new RejectRevisionDecision();
            case "3" -> new PermanentTakedownDecision();
            default -> throw new PrevoException("Pilihan keputusan tidak valid.");
        };
        String note = decision.requiresNote() ? prompt(sc, "Catatan moderasi: ") : null;
        adminService.decideItem(itemId, decision, currentUser, note);
        System.out.println("Keputusan \"" + decision.getDecisionLabel() + "\" diterapkan untuk barang #" + itemId + ".");
    }

    public void doSubmitReport(Scanner sc, User currentUser) {
        int itemId = promptInt(sc, "ID barang yang dilaporkan (0 batal): ", 0);
        if (itemId <= 0) {
            return;
        }
        String reason = prompt(sc, "Alasan laporan  : ");
        String desc = prompt(sc, "Detail tambahan : ");
        int id = adminService.submitReport(currentUser, itemId, reason, desc);
        System.out.println("Laporan berhasil dikirim (ID #" + id + ").");
    }

    public void doHandleReports(Scanner sc, User currentUser) {
        System.out.println(adminService.exportReports(null, currentUser, new ConsoleReportExporter()));
        int reportId = promptInt(sc, "ID laporan yang ditangani (0 batal): ", 0);
        if (reportId <= 0) {
            return;
        }
        String choice = prompt(sc, "Status akhir [1=DITANGANI, 2=DITOLAK]: ");
        ReportStatus status = "2".equals(choice) ? ReportStatus.DITOLAK : ReportStatus.DITANGANI;
        String note = prompt(sc, "Catatan admin: ");
        adminService.handleReport(reportId, status, currentUser, note);
        System.out.println("Laporan #" + reportId + " diperbarui menjadi " + status + ".");
    }

    public void doExportReports(Scanner sc, User currentUser) {
        System.out.println("1. Tabel Konsol");
        System.out.println("2. CSV");
        ReportExporter exporter = "2".equals(prompt(sc, "Pilih format ekspor [1/2]: "))
                ? new CsvReportExporter()
                : new ConsoleReportExporter();
        System.out.println("\nFormat: " + exporter.getFormatName());
        System.out.println(adminService.exportReports(null, currentUser, exporter));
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
        System.out.println("=========================================");
        System.out.println("  PREVO - Modul Admin (Standalone CLI)");
        System.out.println("=========================================");
        System.out.println("1. InMemory (tanpa PostgreSQL)");
        System.out.println("2. PostgreSQL (database prevo_pbo)");
        boolean usePostgres = "2".equals(prompt(sc, "Pilih mode [1/2]: "));

        UserRepository userRepo = usePostgres
                ? new PostgresUserRepository()
                : new InMemoryUserRepository();
        ModerationItemRepository itemRepo = usePostgres
                ? new PostgresModerationItemRepository(userRepo)
                : new InMemoryModerationItemRepository(userRepo);
        AdminRepository adminRepo = usePostgres
                ? new PostgresAdminRepository(itemRepo, userRepo)
                : new InMemoryAdminRepository(itemRepo, userRepo);

        AuthMain authMain = new AuthMain(new AuthService(userRepo, new WhatsAppOtpChannel()));
        AdminMain adminMain = new AdminMain(new AdminService(adminRepo, itemRepo, new ConsoleReportExporter()));
        adminMain.runStandalone(sc, authMain);
    }

    private void runStandalone(Scanner sc, AuthMain authMain) {
        User currentUser = null;
        while (true) {
            try {
                if (currentUser == null) {
                    System.out.println("\n--- MENU ADMIN (BELUM LOGIN) ---");
                    System.out.println("1. Login");
                    System.out.println("0. Keluar");
                    switch (prompt(sc, "Pilih: ")) {
                        case "1" -> currentUser = authMain.doLogin(sc);
                        case "0" -> {
                            System.out.println("Keluar dari Modul Admin.");
                            return;
                        }
                        default -> System.out.println("Pilihan tidak valid.");
                    }
                } else {
                    System.out.println("\n=== ADMIN & MODERASI (" + currentUser.getName() + " - " + currentUser.getRole() + ") ===");
                    if (currentUser.canModerate()) {
                        System.out.println("1. Moderasi Barang Menunggu Persetujuan");
                        System.out.println("2. Tangani Laporan Pelanggaran");
                        System.out.println("3. Ekspor Laporan (Konsol / CSV)");
                    } else {
                        System.out.println("1. Laporkan Barang Bermasalah");
                    }
                    System.out.println("0. Logout / Ganti Akun");
                    String choice = prompt(sc, "Pilih: ");
                    if ("0".equals(choice)) {
                        currentUser = null;
                        System.out.println("Anda telah logout.");
                    } else if (currentUser.canModerate()) {
                        switch (choice) {
                            case "1" -> doModeratePendingItems(sc, currentUser);
                            case "2" -> doHandleReports(sc, currentUser);
                            case "3" -> doExportReports(sc, currentUser);
                            default -> System.out.println("Pilihan tidak valid.");
                        }
                    } else if ("1".equals(choice)) {
                        doSubmitReport(sc, currentUser);
                    } else {
                        System.out.println("Pilihan tidak valid.");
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
        System.out.println("=== Demo Modul Admin (" + (usePostgres ? "PostgreSQL" : "InMemory") + ") ===");
        UserRepository userRepo = usePostgres
                ? new PostgresUserRepository()
                : new InMemoryUserRepository();
        ModerationItemRepository itemRepo = usePostgres
                ? new PostgresModerationItemRepository(userRepo)
                : new InMemoryModerationItemRepository(userRepo);
        AdminRepository adminRepo = usePostgres
                ? new PostgresAdminRepository(itemRepo, userRepo)
                : new InMemoryAdminRepository(itemRepo, userRepo);
        AdminService adminService = new AdminService(adminRepo, itemRepo, new ConsoleReportExporter());

        User admin = userRepo.findByEmail("admin@polinema.ac.id")
                .orElseThrow(() -> new PrevoException("Akun admin demo tidak ditemukan."));
        User mahasiswa = userRepo.findByEmail("siti@student.polinema.ac.id")
                .orElseThrow(() -> new PrevoException("Akun mahasiswa demo tidak ditemukan."));

        List<ModeratableItem> pending = adminService.listPendingItems(admin);
        System.out.println("1. Barang menunggu moderasi: " + pending.size());

        try {
            adminService.listPendingItems(mahasiswa);
            throw new IllegalStateException("Guard moderator gagal menolak akun mahasiswa.");
        } catch (PrevoException expected) {
            System.out.println("2. Guard akses aktif: " + expected.getMessage());
        }

        if (!usePostgres && !pending.isEmpty()) {
            int itemId = pending.get(0).getId();
            try {
                adminService.decideItem(itemId, new RejectRevisionDecision(), admin, "");
                throw new IllegalStateException("Validasi catatan revisi gagal.");
            } catch (PrevoException expected) {
                System.out.println("3. Validasi catatan aktif: " + expected.getMessage());
            }

            adminService.decideItem(itemId, new ApproveDecision(), admin, null);
            System.out.println("4. Setelah ApproveDecision, status item #" + itemId
                    + " = " + itemRepo.findById(itemId).orElseThrow().getStatus());

            int repId = adminService.submitReport(mahasiswa, 1, "Harga tidak wajar", "Perlu pengecekan admin.");
            adminService.handleReport(repId, ReportStatus.DITANGANI, admin, "Sudah diverifikasi.");
            System.out.println("5. Laporan #" + repId + " ditangani.");
        }

        System.out.println("6. Ekspor Konsol:");
        System.out.print(adminService.exportReports(null, admin, new ConsoleReportExporter()));
        System.out.println("7. Ekspor CSV:");
        System.out.print(adminService.exportReports(null, admin, new CsvReportExporter()));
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
}

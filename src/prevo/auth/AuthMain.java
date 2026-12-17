package prevo.auth;

import java.util.Scanner;
import prevo.core.PrevoException;

public class AuthMain {

    private final AuthService authService;

    public AuthMain(AuthService authService) {
        this.authService = authService;
    }

    public User doLogin(Scanner sc) {
        System.out.println("Akun contoh: budi@student.polinema.ac.id / 123456 | siti@student.polinema.ac.id / 123456 | admin@polinema.ac.id / admin123");
        String email = prompt(sc, "Email   : ");
        String pass = prompt(sc, "Password: ");
        User user = authService.login(email, pass);
        System.out.println("Login berhasil! Selamat datang, " + user.getName()
                + " (" + user.getDashboardTitle() + ")");
        return user;
    }

    public void doRegister(Scanner sc) {
        String nim = prompt(sc, "NIM     : ");
        String email = prompt(sc, "Email   : ");
        String name = prompt(sc, "Nama    : ");
        String pass = prompt(sc, "Password: ");
        String wa = prompt(sc, "WhatsApp: ");
        String jur = prompt(sc, "Jurusan : ");
        String prodi = prompt(sc, "Prodi   : ");

        User calon = authService.prepareMahasiswa(nim, email, name, pass, wa, jur, prodi);

        if (!verifyDefaultOtp(sc, calon)
                || !verifyOtp(sc, calon, new EmailVerificationChannel())) {
            System.out.println("Registrasi dibatalkan.");
            return;
        }

        int id = authService.saveVerifiedMahasiswa(calon);
        System.out.println("Registrasi berhasil! ID pengguna baru: " + id + " (WA & Email terverifikasi)");
    }

    private boolean verifyDefaultOtp(Scanner sc, User user) {
        String kode = authService.sendCode(user);
        for (int i = 1; i <= 3; i++) {
            String input = prompt(sc, "Masukkan kode " + authService.getDefaultChannelLabel() + ": ");
            if (kode.equals(input)) {
                System.out.println(authService.getDefaultChannelLabel() + " terverifikasi!");
                return true;
            }
            System.out.println("[!] Kode salah (" + i + "/3)");
        }
        return false;
    }

    private boolean verifyOtp(Scanner sc, User user, VerificationChannel channel) {
        String kode = authService.sendCode(user, channel);
        for (int i = 1; i <= 3; i++) {
            String input = prompt(sc, "Masukkan kode " + channel.getChannelLabel() + ": ");
            if (kode.equals(input)) {
                System.out.println(channel.getChannelLabel() + " terverifikasi!");
                return true;
            }
            System.out.println("[!] Kode salah (" + i + "/3)");
        }
        return false;
    }

    public void doDemoVerificationChannels(Scanner sc) {
        String email = prompt(sc, "Email terdaftar untuk demo kanal: ");
        String pass = prompt(sc, "Password: ");
        User u = authService.login(email, pass);
        VerificationChannel emailChannel = new EmailVerificationChannel();
        VerificationChannel waChannel = new WhatsAppOtpChannel();
        emailChannel.sendCode(u, "EMAIL-9012");
        waChannel.sendCode(u, "WA-445566");
    }

    public void doManageUsers(Scanner sc, User currentUser) {
        for (User u : authService.listAllUsers(currentUser)) {
            System.out.printf("#%d | %s (%s) | Role: %s | Aktif: %s%n",
                    u.getId(), u.getName(), u.getEmail(), u.getRole(), u.isActive());
        }
        int uid = promptInt(sc, "ID pengguna (0 batal): ", 0);
        if (uid <= 0) {
            return;
        }
        String act = prompt(sc, "Status [1=Aktifkan, 2=Nonaktifkan]: ");
        authService.setActive(currentUser, uid, !"2".equals(act));
        System.out.println("Status pengguna #" + uid + " diperbarui.");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("==========================================");
        System.out.println("   PREVO - Modul Auth (Standalone CLI)");
        System.out.println("==========================================");
        System.out.println("Pilih mode penyimpanan (bukti DIP):");
        System.out.println("1. InMemory (tanpa PostgreSQL)");
        System.out.println("2. PostgreSQL (database prevo_pbo)");
        String mode = prompt(sc, "Pilihan [1/2]: ");
        boolean usePostgres = "2".equals(mode);

        UserRepository userRepo = usePostgres
                ? new PostgresUserRepository()
                : new InMemoryUserRepository();
        VerificationChannel channel = new WhatsAppOtpChannel();
        AuthMain authMain = new AuthMain(new AuthService(userRepo, channel));

        authMain.runStandalone(sc);
    }

    private void runStandalone(Scanner sc) {
        User currentUser = null;
        while (true) {
            try {
                if (currentUser == null) {
                    System.out.println("\n--- MENU AUTH ---");
                    System.out.println("1. Login");
                    System.out.println("2. Register Mahasiswa");
                    System.out.println("3. Demo Kirim Kode Verifikasi (Email vs WA)");
                    System.out.println("0. Keluar");
                    String choice = prompt(sc, "Pilih: ");
                    switch (choice) {
                        case "1" ->
                            currentUser = doLogin(sc);
                        case "2" ->
                            doRegister(sc);
                        case "3" ->
                            doDemoVerificationChannels(sc);
                        case "0" -> {
                            System.out.println("Keluar dari Modul Auth.");
                            return;
                        }
                        default ->
                            System.out.println("Pilihan tidak valid.");
                    }
                } else {
                    System.out.println("\n=== " + currentUser.getDashboardTitle().toUpperCase()
                            + " (" + currentUser.getName() + ") ===");
                    System.out.println("1. Lihat Info Akun Saya");
                    if (currentUser.canModerate()) {
                        System.out.println("2. Kelola Pengguna (Aktifkan / Nonaktifkan)");
                    }
                    System.out.println("0. Logout");
                    String choice = prompt(sc, "Pilih: ");
                    switch (choice) {
                        case "1" ->
                            System.out.printf("ID: #%d | NIM: %s | Nama: %s | Email: %s (Verified: %s) | WA: %s (Verified: %s) | Role: %s | Aktif: %s%n",
                                    currentUser.getId(), currentUser.getNim(), currentUser.getName(),
                                    currentUser.getEmail(), currentUser.isEmailVerified(),
                                    currentUser.getWhatsapp(), currentUser.isWhatsappVerified(),
                                    currentUser.getRole(), currentUser.isActive());
                        case "2" -> {
                            if (currentUser.canModerate()) {
                                doManageUsers(sc, currentUser);
                            } else {
                                System.out.println("Pilihan tidak valid.");
                            }
                        }
                        case "0" -> {
                            currentUser = null;
                            System.out.println("Anda telah logout.");
                        }
                        default ->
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

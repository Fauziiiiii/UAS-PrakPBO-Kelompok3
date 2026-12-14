package prevo.auth;

import java.util.List;
import java.util.Random;
import prevo.core.PrevoException;

public class AuthService {

    private final UserRepository users;
    private final VerificationChannel channel;
    private final Random random = new Random();

    public AuthService(UserRepository users, VerificationChannel channel) {
        this.users = users;
        this.channel = channel;
    }

    public User login(String email, String rawPassword) {
        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new PrevoException("Email dan password wajib diisi.");
        }
        User user = users.findByEmail(email.trim())
                .orElseThrow(() -> new PrevoException("Email atau password salah."));
        if (!user.isActive()) {
            throw new PrevoException("Akun ini sedang dinonaktifkan.");
        }
        String inputHash = UserFactory.hashPassword(rawPassword);
        if (!inputHash.equals(user.getPasswordHash())) {
            throw new PrevoException("Email atau password salah.");
        }
        return user;
    }

    public int register(
            String nim,
            String email,
            String name,
            String rawPassword,
            String whatsapp,
            String jurusan,
            String prodi) {
        if (nim == null || nim.isBlank() || email == null || email.isBlank() || name == null || name.isBlank()) {
            throw new PrevoException("NIM, email, dan nama wajib diisi.");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new PrevoException("Password minimal 6 karakter.");
        }
        if (users.existsByNimOrEmail(nim, email)) {
            throw new PrevoException("NIM atau email sudah terdaftar.");
        }
        User newUser = UserFactory.createMahasiswa(nim.trim(), email.trim(), name.trim(), rawPassword, whatsapp, jurusan, prodi);
        int id = users.save(newUser);
        String code = String.format("%06d", random.nextInt(1_000_000));
        channel.sendCode(newUser, code);
        return id;
    }

    public User prepareMahasiswa(
            String nim, String email, String name, String rawPassword,
            String whatsapp, String jurusan, String prodi) {
        if (nim == null || nim.isBlank() || email == null || email.isBlank()
                || name == null || name.isBlank() || whatsapp == null || whatsapp.isBlank()) {
            throw new PrevoException("NIM, email, nama, dan WhatsApp wajib diisi.");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new PrevoException("Password minimal 6 karakter.");
        }
        if (users.existsByNimOrEmail(nim, email)) {
            throw new PrevoException("NIM atau email sudah terdaftar.");
        }
        return UserFactory.createMahasiswa(
                nim.trim(), email.trim(), name.trim(), rawPassword, whatsapp.trim(), jurusan, prodi);
    }

    public String sendCode(User user, VerificationChannel targetChannel) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        targetChannel.sendCode(user, code);
        return code;
    }

    public int saveVerifiedMahasiswa(User user) {
        int id = users.save(user);
        users.markVerified(id);
        return id;
    }

    public void setActive(User actor, int targetUserId, boolean active) {
        if (actor == null || !actor.canModerate()) {
            throw new PrevoException("Hanya pengelola yang dapat mengubah status aktif pengguna.");
        }
        users.updateActive(targetUserId, active);
    }

    public List<User> listAllUsers(User actor) {
        if (actor == null || !actor.canModerate()) {
            throw new PrevoException("Akses ditolak.");
        }
        return users.findAll();
    }
}

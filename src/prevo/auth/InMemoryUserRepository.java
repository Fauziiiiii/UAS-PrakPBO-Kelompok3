package prevo.auth;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import prevo.core.PrevoException;

public class InMemoryUserRepository implements UserRepository {

    private final Map<Integer, User> store = new LinkedHashMap<>();
    private int sequence = 0;

    public InMemoryUserRepository() {
        save(new Mahasiswa(
                0,
                "244107020001",
                "Budi Santoso",
                "budi@student.polinema.ac.id",
                UserFactory.hashPassword("123456"),
                "081234567801",
                true,
                true,
                true,
                "Teknologi Informasi",
                "D4 Teknik Informatika"));
        save(new Mahasiswa(
                0,
                "244107020002",
                "Siti Rahmawati",
                "siti@student.polinema.ac.id",
                UserFactory.hashPassword("123456"),
                "081234567802",
                true,
                true,
                true,
                "Teknologi Informasi",
                "D4 Sistem Informasi Bisnis"));
        save(new Admin(
                0,
                "ADMIN001",
                "Admin PREVO",
                "admin@polinema.ac.id",
                UserFactory.hashPassword("admin123"),
                "081200000000",
                true,
                true,
                true));
    }

    @Override
    public Optional<User> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        String target = email.trim().toLowerCase(Locale.ROOT);
        for (User u : store.values()) {
            if (u.getEmail().toLowerCase(Locale.ROOT).equals(target)) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public boolean existsByNimOrEmail(String nim, String email) {
        String normNim = nim == null ? "" : nim.trim().toLowerCase(Locale.ROOT);
        String normEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        for (User u : store.values()) {
            if (u.getNim().toLowerCase(Locale.ROOT).equals(normNim)
                    || u.getEmail().toLowerCase(Locale.ROOT).equals(normEmail)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int save(User user) {
        int id = user.getId() > 0 ? user.getId() : ++sequence;
        User stored;
        if (user instanceof Mahasiswa m) {
            stored = new Mahasiswa(
                    id,
                    m.getNim(),
                    m.getName(),
                    m.getEmail(),
                    m.getPasswordHash(),
                    m.getWhatsapp(),
                    m.isActive(),
                    m.isEmailVerified(),
                    m.isWhatsappVerified(),
                    m.getJurusan(),
                    m.getProdi());
        } else {
            stored = new Admin(
                    id,
                    user.getNim(),
                    user.getName(),
                    user.getEmail(),
                    user.getPasswordHash(),
                    user.getWhatsapp(),
                    user.isActive(),
                    user.isEmailVerified(),
                    user.isWhatsappVerified());
        }
        store.put(id, stored);
        return id;
    }

    @Override
    public void updateActive(int userId, boolean active) {
        User u = store.get(userId);
        if (u == null) {
            throw new PrevoException("Pengguna dengan ID " + userId + " tidak ditemukan.");
        }
        User updated;
        if (u instanceof Mahasiswa m) {
            updated = new Mahasiswa(
                    m.getId(),
                    m.getNim(),
                    m.getName(),
                    m.getEmail(),
                    m.getPasswordHash(),
                    m.getWhatsapp(),
                    active,
                    m.isEmailVerified(),
                    m.isWhatsappVerified(),
                    m.getJurusan(),
                    m.getProdi());
        } else {
            updated = new Admin(
                    u.getId(),
                    u.getNim(),
                    u.getName(),
                    u.getEmail(),
                    u.getPasswordHash(),
                    u.getWhatsapp(),
                    active,
                    u.isEmailVerified(),
                    u.isWhatsappVerified());
        }
        store.put(userId, updated);
    }

    @Override
    public void markVerified(int userId) {
        User u = store.get(userId);
        if (u == null) {
            throw new PrevoException("Pengguna dengan ID " + userId + " tidak ditemukan.");
        }
        User updated = (u instanceof Mahasiswa m)
                ? new Mahasiswa(m.getId(), m.getNim(), m.getName(), m.getEmail(), m.getPasswordHash(),
                        m.getWhatsapp(), m.isActive(), true, true, m.getJurusan(), m.getProdi())
                : new Admin(u.getId(), u.getNim(), u.getName(), u.getEmail(), u.getPasswordHash(),
                        u.getWhatsapp(), u.isActive(), true, true);
        store.put(userId, updated);
    }
}

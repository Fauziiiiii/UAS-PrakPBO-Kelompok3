package prevo.auth;

import prevo.core.PrevoException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Factory pembuatan subclass {@link User} agar service tidak menyebut nama subclass konkret.
 */
public final class UserFactory {

    private UserFactory() {
    }

    public static User createMahasiswa(
            String nim,
            String email,
            String name,
            String rawPassword,
            String whatsapp,
            String jurusan,
            String prodi) {
        return new Mahasiswa(
                0,
                nim,
                name,
                email,
                hashPassword(rawPassword),
                whatsapp,
                true,
                false,
                false,
                jurusan,
                prodi);
    }

    public static User createAdmin(String nim, String email, String name, String rawPassword) {
        return new Admin(
                0,
                nim,
                name,
                email,
                hashPassword(rawPassword),
                "",
                true,
                true,
                true);
    }

    public static String hashPassword(String rawPassword) {
        if (rawPassword == null) {
            throw new PrevoException("Password tidak boleh kosong.");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", e);
        }
    }
}

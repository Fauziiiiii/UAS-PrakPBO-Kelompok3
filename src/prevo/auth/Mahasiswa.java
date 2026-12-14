package prevo.auth;

import prevo.core.enums.UserRole;

public class Mahasiswa extends User {

    private final String jurusan;
    private final String prodi;

    public Mahasiswa(
            int id,
            String nim,
            String name,
            String email,
            String passwordHash,
            String whatsapp,
            boolean active,
            boolean emailVerified,
            boolean whatsappVerified,
            String jurusan,
            String prodi) {
        super(id, nim, name, email, passwordHash, whatsapp, active, emailVerified, whatsappVerified);
        this.jurusan = jurusan == null ? "" : jurusan;
        this.prodi = prodi == null ? "" : prodi;
    }

    public String getJurusan() {
        return jurusan;
    }

    public String getProdi() {
        return prodi;
    }

    @Override
    public boolean canTransact() {
        return true;
    }

    @Override
    public boolean canModerate() {
        return false;
    }

    @Override
    public String getDashboardTitle() {
        return "Dashboard Mahasiswa";
    }

    @Override
    public UserRole getRole() {
        return UserRole.MAHASISWA;
    }
}

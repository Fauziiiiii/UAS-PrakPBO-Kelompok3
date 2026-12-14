package prevo.auth;

import prevo.core.enums.UserRole;

/**
 * Induk abstrak pengguna PREVO (hubungan "adalah": Mahasiswa adalah User, Admin adalah User).
 */
public abstract class User {

    private final int id;
    private final String nim;
    private final String name;
    private final String email;
    private final String passwordHash;
    private final String whatsapp;
    private final boolean active;
    private final boolean emailVerified;
    private final boolean whatsappVerified;

    protected User(
            int id,
            String nim,
            String name,
            String email,
            String passwordHash,
            String whatsapp,
            boolean active,
            boolean emailVerified,
            boolean whatsappVerified) {
        this.id = id;
        this.nim = nim;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.whatsapp = whatsapp;
        this.active = active;
        this.emailVerified = emailVerified;
        this.whatsappVerified = whatsappVerified;
    }

    public int getId() {
        return id;
    }

    public String getNim() {
        return nim;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public boolean isWhatsappVerified() {
        return whatsappVerified;
    }

    public abstract boolean canTransact();

    public abstract boolean canModerate();

    public abstract String getDashboardTitle();

    public abstract UserRole getRole();
}

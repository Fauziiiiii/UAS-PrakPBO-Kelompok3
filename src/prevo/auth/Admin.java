package prevo.auth;

import prevo.core.enums.UserRole;

public class Admin extends User {

    public Admin(
            int id,
            String nim,
            String name,
            String email,
            String passwordHash,
            String whatsapp,
            boolean active,
            boolean emailVerified,
            boolean whatsappVerified) {
        super(id, nim, name, email, passwordHash, whatsapp, active, emailVerified, whatsappVerified);
    }

    @Override
    public boolean canTransact() {
        return false;
    }

    @Override
    public boolean canModerate() {
        return true;
    }

    @Override
    public String getDashboardTitle() {
        return "Dashboard Admin";
    }

    @Override
    public UserRole getRole() {
        return UserRole.ADMIN;
    }
}

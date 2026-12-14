package prevo.auth;


/** Kontrak kanal pengiriman kode verifikasi akun (hubungan "dapat"). */
public interface VerificationChannel {

    String getChannelLabel();

    void sendCode(User user, String code);
}

package prevo.auth;


public class EmailVerificationChannel implements VerificationChannel {

    @Override
    public String getChannelLabel() {
        return "Email Kampus";
    }

    @Override
    public void sendCode(User user, String code) {
        System.out.println("[" + getChannelLabel() + "] Kode verifikasi " + code
                + " dikirim ke " + user.getEmail());
    }
}

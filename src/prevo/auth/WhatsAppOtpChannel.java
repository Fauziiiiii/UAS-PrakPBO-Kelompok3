package prevo.auth;


public class WhatsAppOtpChannel implements VerificationChannel {

    @Override
    public String getChannelLabel() {
        return "WhatsApp OTP";
    }

    @Override
    public void sendCode(User user, String code) {
        System.out.println("[" + getChannelLabel() + "] OTP " + code
                + " dikirim ke WA " + user.getWhatsapp());
    }
}

package prevo.core;

import java.text.NumberFormat;
import java.util.Locale;

/** Format nominal rupiah bulat ({@code long}) untuk tampilan. */
public final class Rupiah {

    private static final Locale ID_LOCALE = new Locale("id", "ID");

    private Rupiah() {
    }

    public static String format(long amount) {
        NumberFormat nf = NumberFormat.getIntegerInstance(ID_LOCALE);
        return "Rp" + nf.format(amount);
    }
}

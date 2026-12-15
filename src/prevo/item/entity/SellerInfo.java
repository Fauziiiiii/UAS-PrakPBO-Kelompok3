package prevo.item.entity;

/**
 * Value object: ringkasan data penjual yang tampil bersama barang.
 */
public class SellerInfo {
    private final int id;
    private final String name;
    private final String nim;
    private final String jurusan;
    private final String prodi;
    private final String whatsapp;
    private final String instagram;
    private final String telegram;
    private final double avgRating;
    private final int totalReviews;

    public SellerInfo(
        int id,
        String name,
        String nim,
        String jurusan,
        String prodi,
        String whatsapp,
        String instagram,
        String telegram,
        double avgRating,
        int totalReviews
    ) {
        this.id = id;
        this.name = name;
        this.nim = nim;
        this.jurusan = jurusan;
        this.prodi = prodi;
        this.whatsapp = whatsapp;
        this.instagram = instagram;
        this.telegram = telegram;
        this.avgRating = avgRating;
        this.totalReviews = totalReviews;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getNim() { return nim; }
    public String getJurusan() { return jurusan; }
    public String getProdi() { return prodi; }
    public String getWhatsapp() { return whatsapp; }
    public String getInstagram() { return instagram; }
    public String getTelegram() { return telegram; }
    public double getAvgRating() { return avgRating; }
    public int getTotalReviews() { return totalReviews; }

    public String getFirstName() {
        if (name == null || name.isBlank()) {
            return "Mahasiswa";
        }
        return name.trim().split("\\s+")[0];
    }

    public String getInitial() {
        if (name == null || name.isBlank()) {
            return "?";
        }
        return name.trim().substring(0, 1).toUpperCase();
    }

    public boolean hasReviews() {
        return totalReviews > 0;
    }
}

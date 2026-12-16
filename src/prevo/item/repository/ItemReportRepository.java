package prevo.item.repository;

/**
 * Kontrak penyimpanan laporan pelanggaran barang (DIP).
 */
public interface ItemReportRepository {
    void submit(int reporterId, int itemId, String reason, String description);
}

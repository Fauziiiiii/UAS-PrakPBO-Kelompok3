<?php
// Kontrak penyimpanan laporan pelanggaran barang dari sisi pelapor.
// (Penanganan laporan oleh admin adalah tanggung jawab modul Admin.)

interface ItemReportRepository {
    /** Mengirim laporan; laporan ulang oleh pelapor yang sama memperbarui laporan lama.
     *  @throws ItemPersistenceException */
    public function submit(int $reporterId, int $itemId, string $reason, string $description): void;
}

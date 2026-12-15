<?php
// ============================================================
//  PREVO - Service interaksi pengguna dengan barang
//  Favorit, pelaporan pelanggaran, dan pengecekan booking aktif pembeli.
//  Dipisah dari ItemService agar tiap service punya satu tanggung jawab.
// ============================================================

class ItemInteractionService {
    public function __construct(
        private FavoriteRepository $favorites,
        private ItemReportRepository $reports,
        private BuyerBookingLookup $bookings
    ) {
    }

    public function isFavorited(int $userId, int $itemId): bool {
        return $this->favorites->isFavorited($userId, $itemId);
    }

    /** @return bool true jika sekarang menjadi favorit, false jika dihapus dari favorit */
    public function toggleFavorite(int $userId, int $itemId): bool {
        if ($this->favorites->isFavorited($userId, $itemId)) {
            $this->favorites->remove($userId, $itemId);
            return false;
        }
        $this->favorites->add($userId, $itemId);
        return true;
    }

    /** @return Item[] */
    public function getUserFavorites(int $userId): array {
        return $this->favorites->findItemsFavoritedBy($userId);
    }

    public function reportItem(int $reporterId, int $itemId, string $reason, string $description): array {
        if (empty($reason)) {
            return ['success' => false, 'error' => 'Alasan pelaporan wajib dipilih.'];
        }

        try {
            $this->reports->submit($reporterId, $itemId, $reason, $description);
            return ['success' => true];
        } catch (ItemPersistenceException $e) {
            return ['success' => false, 'error' => 'Gagal mengirim laporan: ' . $e->getMessage()];
        }
    }

    public function getActiveBooking(int $itemId, int $buyerId): ?array {
        return $this->bookings->findPendingBooking($itemId, $buyerId);
    }
}

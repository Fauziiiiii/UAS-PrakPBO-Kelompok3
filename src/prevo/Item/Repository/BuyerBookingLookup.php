<?php
// Seam ke modul Transaksi: halaman detail barang perlu tahu apakah pembeli
// yang sedang login punya booking aktif pada barang tersebut.

interface BuyerBookingLookup {
    /** @return array|null data booking pending (id, status, agreed_price) atau null. */
    public function findPendingBooking(int $itemId, int $buyerId): ?array;
}

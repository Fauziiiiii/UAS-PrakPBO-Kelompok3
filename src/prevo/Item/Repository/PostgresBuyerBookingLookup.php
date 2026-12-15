<?php

class PostgresBuyerBookingLookup implements BuyerBookingLookup {
    public function __construct(private PDO $db) {
    }

    public function findPendingBooking(int $itemId, int $buyerId): ?array {
        $stmt = $this->db->prepare(
            "SELECT id, status, agreed_price FROM transactions
             WHERE item_id = :item_id AND buyer_id = :buyer_id AND status = 'pending'"
        );
        $stmt->execute(['item_id' => $itemId, 'buyer_id' => $buyerId]);
        $row = $stmt->fetch();
        return $row ?: null;
    }
}

<?php

class PostgresFavoriteRepository implements FavoriteRepository {
    public function __construct(private PDO $db, private ItemFactory $factory) {
    }

    public function isFavorited(int $userId, int $itemId): bool {
        $stmt = $this->db->prepare("SELECT 1 FROM favorites WHERE user_id = :uid AND item_id = :iid");
        $stmt->execute(['uid' => $userId, 'iid' => $itemId]);
        return (bool)$stmt->fetchColumn();
    }

    public function add(int $userId, int $itemId): void {
        $stmt = $this->db->prepare(
            "INSERT INTO favorites (user_id, item_id) VALUES (:uid, :iid) ON CONFLICT DO NOTHING"
        );
        $stmt->execute(['uid' => $userId, 'iid' => $itemId]);
    }

    public function remove(int $userId, int $itemId): void {
        $stmt = $this->db->prepare("DELETE FROM favorites WHERE user_id = :uid AND item_id = :iid");
        $stmt->execute(['uid' => $userId, 'iid' => $itemId]);
    }

    public function findItemsFavoritedBy(int $userId): array {
        $sql = "SELECT i.*,
                       c.name AS category_name,
                       u.name AS seller_name,
                       COALESCE(sr.avg_rating, 0.0) AS avg_rating,
                       COALESCE(sr.total_reviews, 0) AS total_reviews
                FROM favorites f
                JOIN items i ON i.id = f.item_id
                JOIN categories c ON c.id = i.category_id
                JOIN users u ON u.id = i.seller_id
                LEFT JOIN seller_ratings sr ON sr.seller_id = u.id
                WHERE f.user_id = :uid AND i.status <> 'dihapus'
                ORDER BY f.created_at DESC";
        $stmt = $this->db->prepare($sql);
        $stmt->execute(['uid' => $userId]);
        return array_map(fn(array $row) => $this->factory->fromRow($row), $stmt->fetchAll());
    }
}

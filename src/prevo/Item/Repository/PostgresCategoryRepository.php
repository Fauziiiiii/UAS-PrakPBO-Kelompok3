<?php

class PostgresCategoryRepository implements CategoryRepository {
    public function __construct(private PDO $db) {
    }

    public function findAllWithActiveCount(): array {
        $stmt = $this->db->query(
            "SELECT c.*, COUNT(i.id) FILTER (WHERE i.status = 'tersedia') AS active_count
             FROM categories c
             LEFT JOIN items i ON i.category_id = c.id
             GROUP BY c.id
             ORDER BY c.name ASC"
        );
        return array_map(fn(array $row) => $this->toCategory($row), $stmt->fetchAll());
    }

    public function findById(int $id): ?Category {
        $stmt = $this->db->prepare("SELECT * FROM categories WHERE id = :id");
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();
        return $row ? $this->toCategory($row) : null;
    }

    private function toCategory(array $row): Category {
        return new Category(
            (int)$row['id'],
            (string)$row['name'],
            $row['description'] ?? null,
            $row['icon'] ?? null,
            (int)($row['active_count'] ?? 0)
        );
    }
}

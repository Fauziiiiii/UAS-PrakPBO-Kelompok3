<?php

class PostgresCodLocationRepository implements CodLocationRepository {
    public function __construct(private PDO $db) {
    }

    public function findActive(): array {
        $stmt = $this->db->query("SELECT id, name FROM cod_locations WHERE is_active = TRUE ORDER BY name ASC");
        return $stmt->fetchAll();
    }
}

<?php

class PostgresItemReportRepository implements ItemReportRepository {
    public function __construct(private PDO $db) {
    }

    public function submit(int $reporterId, int $itemId, string $reason, string $description): void {
        try {
            $stmt = $this->db->prepare(
                "INSERT INTO reports (reporter_id, item_id, reason, description, status)
                 VALUES (:rid, :iid, :reason, :desc, 'pending')
                 ON CONFLICT (reporter_id, item_id)
                 DO UPDATE SET reason = EXCLUDED.reason, description = EXCLUDED.description, updated_at = NOW()"
            );
            $stmt->execute([
                'rid'    => $reporterId,
                'iid'    => $itemId,
                'reason' => $reason,
                'desc'   => $description,
            ]);
        } catch (PDOException $e) {
            throw new ItemPersistenceException($e->getMessage(), 0, $e);
        }
    }
}

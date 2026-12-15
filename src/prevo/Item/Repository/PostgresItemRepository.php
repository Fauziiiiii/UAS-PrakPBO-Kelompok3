<?php
// Implementasi ItemRepository untuk PostgreSQL. Seluruh SQL barang ada di sini.

class PostgresItemRepository implements ItemRepository {
    private const FROM_JOINS = "FROM items i
                JOIN categories c ON c.id = i.category_id
                JOIN users u      ON u.id = i.seller_id
                LEFT JOIN seller_ratings sr ON sr.seller_id = u.id";

    private const CARD_COLUMNS = "i.*,
                       c.name AS category_name,
                       u.name AS seller_name,
                       u.nim  AS seller_nim,
                       u.prodi AS seller_prodi,
                       COALESCE(sr.avg_rating, 0.0) AS avg_rating,
                       COALESCE(sr.total_reviews, 0) AS total_reviews";

    private const DETAIL_COLUMNS = "i.*,
                       c.name AS category_name,
                       u.id   AS seller_id,
                       u.name AS seller_name,
                       u.nim  AS seller_nim,
                       u.jurusan AS seller_jurusan,
                       u.prodi AS seller_prodi,
                       u.whatsapp AS seller_whatsapp,
                       u.instagram AS seller_instagram,
                       u.telegram AS seller_telegram,
                       COALESCE(sr.avg_rating, 0.0) AS avg_rating,
                       COALESCE(sr.total_reviews, 0) AS total_reviews";

    private const ORDER_BY = [
        CatalogFilter::SORT_NEWEST   => "(i.status = 'tersedia') DESC, i.created_at DESC",
        CatalogFilter::SORT_CHEAPEST => "(i.status = 'tersedia') DESC, i.price ASC, i.created_at DESC",
        CatalogFilter::SORT_PRICIEST => "(i.status = 'tersedia') DESC, i.price DESC, i.created_at DESC",
    ];

    public function __construct(private PDO $db, private ItemFactory $factory) {
    }

    public function findById(int $id): ?Item {
        $sql = "SELECT " . self::DETAIL_COLUMNS . " " . self::FROM_JOINS . "
                WHERE i.id = :id AND i.status <> 'dihapus'";
        $stmt = $this->db->prepare($sql);
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();
        return $row ? $this->factory->fromRow($row) : null;
    }

    public function findCatalog(CatalogFilter $filter): array {
        $sql = "SELECT " . self::CARD_COLUMNS . " " . self::FROM_JOINS . "
                WHERE i.status IN ('tersedia', 'booking')";
        $params = [];

        if ($filter->getCategoryId() !== null) {
            $sql .= " AND i.category_id = :cat_id";
            $params['cat_id'] = $filter->getCategoryId();
        }

        if ($filter->getConditionCode() !== null) {
            $sql .= " AND i.condition = :condition";
            $params['condition'] = $filter->getConditionCode();
        }

        if ($filter->getSearchTerm() !== null) {
            $sql .= " AND (
                to_tsvector('simple', i.title || ' ' || i.description) @@ plainto_tsquery('simple', :query_fts)
                OR i.title ILIKE :query_like
                OR c.name ILIKE :query_like
                OR i.location_info ILIKE :query_like
            )";
            $params['query_fts']  = $filter->getSearchTerm();
            $params['query_like'] = '%' . $filter->getSearchTerm() . '%';
        }

        $sql .= " ORDER BY " . (self::ORDER_BY[$filter->getSort()] ?? self::ORDER_BY[CatalogFilter::SORT_NEWEST]);

        $stmt = $this->db->prepare($sql);
        $stmt->execute($params);
        return $this->hydrate($stmt->fetchAll());
    }

    public function findBySeller(int $sellerId): array {
        $sql = "SELECT i.*, c.name AS category_name
                FROM items i
                JOIN categories c ON c.id = i.category_id
                WHERE i.seller_id = :sid AND i.status <> 'dihapus'
                ORDER BY i.created_at DESC";
        $stmt = $this->db->prepare($sql);
        $stmt->execute(['sid' => $sellerId]);
        return $this->hydrate($stmt->fetchAll());
    }

    public function findActiveBySeller(int $sellerId): array {
        $sql = "SELECT " . self::CARD_COLUMNS . " " . self::FROM_JOINS . "
                WHERE i.seller_id = :sid AND i.status IN ('tersedia', 'booking')
                ORDER BY i.created_at DESC";
        $stmt = $this->db->prepare($sql);
        $stmt->execute(['sid' => $sellerId]);
        return $this->hydrate($stmt->fetchAll());
    }

    public function save(Item $item): int {
        try {
            if ($item->getId() === null) {
                return $this->insert($item);
            }
            $this->update($item);
            return (int)$item->getId();
        } catch (PDOException $e) {
            throw new ItemPersistenceException($e->getMessage(), 0, $e);
        }
    }

    public function softDelete(int $id, int $sellerId): bool {
        try {
            $stmt = $this->db->prepare(
                "UPDATE items SET status = 'dihapus', updated_at = NOW() WHERE id = :id AND seller_id = :sid"
            );
            $stmt->execute(['id' => $id, 'sid' => $sellerId]);
            return $stmt->rowCount() > 0;
        } catch (PDOException $e) {
            throw new ItemPersistenceException($e->getMessage(), 0, $e);
        }
    }

    private function insert(Item $item): int {
        $sql = "INSERT INTO items (
                    seller_id, category_id, title, description, price, condition,
                    location_info, image_url, status
                ) VALUES (
                    :sid, :cid, :title, :desc, :price, :cond,
                    :loc, :img, :status
                ) RETURNING id";
        $stmt = $this->db->prepare($sql);
        $stmt->execute([
            'sid'    => $item->getSellerId(),
            'cid'    => $item->getCategory()->getId(),
            'title'  => $item->getTitle(),
            'desc'   => $item->getDescription(),
            'price'  => $item->getPrice(),
            'cond'   => $item->getConditionCode(),
            'loc'    => $item->getLocationInfo(),
            'img'    => $item->getImageUrl(),
            'status' => $item->getStatus(),
        ]);
        return (int)$stmt->fetchColumn();
    }

    private function update(Item $item): void {
        $sql = "UPDATE items
                SET title = :title,
                    category_id = :cid,
                    price = :price,
                    condition = :cond,
                    description = :desc,
                    location_info = :loc,
                    image_url = :img,
                    status = :status,
                    rejection_reason = :rej,
                    updated_at = NOW()
                WHERE id = :id AND seller_id = :sid";
        $stmt = $this->db->prepare($sql);
        $stmt->execute([
            'title'  => $item->getTitle(),
            'cid'    => $item->getCategory()->getId(),
            'price'  => $item->getPrice(),
            'cond'   => $item->getConditionCode(),
            'desc'   => $item->getDescription(),
            'loc'    => $item->getLocationInfo(),
            'img'    => $item->getImageUrl(),
            'status' => $item->getStatus(),
            'rej'    => $item->getRejectionReason(),
            'id'     => $item->getId(),
            'sid'    => $item->getSellerId(),
        ]);
    }

    /** @return Item[] */
    private function hydrate(array $rows): array {
        return array_map(fn(array $row) => $this->factory->fromRow($row), $rows);
    }
}

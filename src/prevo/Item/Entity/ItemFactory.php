<?php
// ============================================================
//  PREVO - ItemFactory
//  Satu-satunya tempat yang memetakan kode kondisi -> subclass Item.
//  Jenis barang ditemukan otomatis dari folder Types/, sehingga
//  menambah jenis baru cukup dengan menambah satu file class (OCP).
// ============================================================

class ItemFactory {
    /** @var array<string,string> kode kondisi => nama class */
    private array $classByCode = [];

    /** @param string[] $itemClasses nama class turunan Item */
    public function __construct(array $itemClasses) {
        foreach ($itemClasses as $class) {
            $this->register($class);
        }
        uasort($this->classByCode, fn(string $a, string $b) => $a::DISPLAY_ORDER <=> $b::DISPLAY_ORDER);
    }

    /** Membuat factory dengan memindai semua class *.php di folder $typesDir. */
    public static function discover(string $typesDir): self {
        $classes = [];
        foreach (glob(rtrim($typesDir, '/\\') . '/*.php') ?: [] as $file) {
            $class = basename($file, '.php');
            if (class_exists($class) && is_subclass_of($class, Item::class)) {
                $classes[] = $class;
            }
        }
        return new self($classes);
    }

    private function register(string $class): void {
        if (!is_subclass_of($class, Item::class) || (new ReflectionClass($class))->isAbstract()) {
            throw new InvalidArgumentException("$class bukan subclass konkret dari Item.");
        }
        $code = $class::CONDITION_CODE;
        if ($code === '') {
            throw new InvalidArgumentException("$class belum mendefinisikan CONDITION_CODE.");
        }
        $this->classByCode[$code] = $class;
    }

    public function supports(string $conditionCode): bool {
        return isset($this->classByCode[$conditionCode]);
    }

    /** @return string[] */
    public function getConditionCodes(): array {
        return array_keys($this->classByCode);
    }

    /**
     * Contoh objek kosong tiap jenis, untuk mengisi dropdown (kode + label).
     * @return Item[]
     */
    public function getConditionOptions(): array {
        $options = [];
        foreach ($this->classByCode as $code => $class) {
            $options[] = $this->instantiate($class, null, 0, new Category(0, ''), '', '', 0.0, Item::STATUS_PENDING);
        }
        return $options;
    }

    /** Membuat barang baru (draft) yang akan masuk antrean moderasi. */
    public function createNew(
        string $conditionCode,
        int $sellerId,
        Category $category,
        string $title,
        string $description,
        float $price,
        ?string $locationInfo,
        ?string $imageUrl
    ): Item {
        return $this->instantiate(
            $this->classFor($conditionCode), null, $sellerId, $category, $title, $description,
            $price, Item::STATUS_PENDING, $locationInfo, $imageUrl
        );
    }

    /**
     * Versi revisi dari barang yang sudah ada: id, penjual, dan tanggal dibuat dipertahankan,
     * status kembali ke antrean moderasi dan alasan penolakan dibersihkan.
     */
    public function createRevision(
        Item $current,
        string $conditionCode,
        Category $category,
        string $title,
        string $description,
        float $price,
        ?string $locationInfo,
        ?string $imageUrl
    ): Item {
        return $this->instantiate(
            $this->classFor($conditionCode), $current->getId(), $current->getSellerId(), $category, $title,
            $description, $price, Item::STATUS_PENDING, $locationInfo, $imageUrl, null, $current->getCreatedAt()
        );
    }

    /** Membangun objek Item dari satu baris hasil query. */
    public function fromRow(array $row): Item {
        $category = new Category(
            (int)$row['category_id'],
            (string)($row['category_name'] ?? ''),
            null,
            null,
            0
        );

        $seller = null;
        if (isset($row['seller_name'])) {
            $seller = new SellerInfo(
                (int)$row['seller_id'],
                (string)$row['seller_name'],
                $row['seller_nim'] ?? null,
                $row['seller_jurusan'] ?? null,
                $row['seller_prodi'] ?? null,
                $row['seller_whatsapp'] ?? null,
                $row['seller_instagram'] ?? null,
                $row['seller_telegram'] ?? null,
                (float)($row['avg_rating'] ?? 0),
                (int)($row['total_reviews'] ?? 0)
            );
        }

        return $this->instantiate(
            $this->classFor((string)$row['condition']),
            (int)$row['id'],
            (int)$row['seller_id'],
            $category,
            (string)$row['title'],
            (string)$row['description'],
            (float)$row['price'],
            (string)$row['status'],
            $row['location_info'] ?? null,
            $row['image_url'] ?? null,
            $row['rejection_reason'] ?? null,
            $row['created_at'] ?? null,
            $seller
        );
    }

    private function classFor(string $conditionCode): string {
        if (!$this->supports($conditionCode)) {
            throw new InvalidArgumentException("Kondisi barang tidak dikenal: $conditionCode");
        }
        return $this->classByCode[$conditionCode];
    }

    private function instantiate(
        string $class,
        ?int $id,
        int $sellerId,
        Category $category,
        string $title,
        string $description,
        float $price,
        string $status,
        ?string $locationInfo = null,
        ?string $imageUrl = null,
        ?string $rejectionReason = null,
        ?string $createdAt = null,
        ?SellerInfo $seller = null
    ): Item {
        return new $class(
            $id, $sellerId, $category, $title, $description, $price, $status,
            $locationInfo, $imageUrl, $rejectionReason, $createdAt, $seller
        );
    }
}

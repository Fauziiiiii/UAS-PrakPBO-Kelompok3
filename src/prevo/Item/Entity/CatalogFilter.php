<?php
// Value object: kriteria pencarian katalog yang sudah tervalidasi.

class CatalogFilter {
    public const SORT_NEWEST   = 'terbaru';
    public const SORT_CHEAPEST = 'termurah';
    public const SORT_PRICIEST = 'termahal';

    public function __construct(
        private ?int $categoryId = null,
        private ?string $conditionCode = null,
        private ?string $searchTerm = null,
        private string $sort = self::SORT_NEWEST
    ) {
    }

    /** Membangun filter dari input mentah ($_GET). Nilai yang tidak valid diabaikan. */
    public static function fromArray(array $input, ItemFactory $factory): self {
        $categoryId = (!empty($input['category_id']) && is_numeric($input['category_id']))
            ? (int)$input['category_id'] : null;

        $condition = (!empty($input['condition']) && $factory->supports((string)$input['condition']))
            ? (string)$input['condition'] : null;

        $term = isset($input['q']) ? trim((string)$input['q']) : '';
        $term = $term !== '' ? $term : null;

        $sort = (string)($input['sort'] ?? self::SORT_NEWEST);
        if (!in_array($sort, [self::SORT_NEWEST, self::SORT_CHEAPEST, self::SORT_PRICIEST], true)) {
            $sort = self::SORT_NEWEST;
        }

        return new self($categoryId, $condition, $term, $sort);
    }

    public function getCategoryId(): ?int { return $this->categoryId; }
    public function getConditionCode(): ?string { return $this->conditionCode; }
    public function getSearchTerm(): ?string { return $this->searchTerm; }
    public function getSort(): string { return $this->sort; }
}

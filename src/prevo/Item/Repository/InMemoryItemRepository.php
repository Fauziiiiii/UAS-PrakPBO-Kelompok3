<?php
// Implementasi ItemRepository di memori. Dipakai sebagai stub saat pengujian
// dan membuktikan bahwa ItemService tidak terikat ke PostgreSQL.

class InMemoryItemRepository implements ItemRepository {
    /** @var array<int,Item> */
    private array $items = [];
    private int $nextId = 1;

    /** @param Item[] $items */
    public function __construct(array $items = []) {
        foreach ($items as $item) {
            $this->save($item);
        }
    }

    public function findById(int $id): ?Item {
        $item = $this->items[$id] ?? null;
        return ($item !== null && $item->getStatus() !== Item::STATUS_DELETED) ? $item : null;
    }

    public function findCatalog(CatalogFilter $filter): array {
        $result = array_filter($this->items, function (Item $item) use ($filter) {
            if (!$item->isPubliclyListed()) {
                return false;
            }
            if ($filter->getCategoryId() !== null && $item->getCategory()->getId() !== $filter->getCategoryId()) {
                return false;
            }
            if ($filter->getConditionCode() !== null && $item->getConditionCode() !== $filter->getConditionCode()) {
                return false;
            }
            if ($filter->getSearchTerm() !== null) {
                $haystack = $item->getTitle() . ' ' . $item->getDescription() . ' '
                          . $item->getCategory()->getName() . ' ' . $item->getLocationInfo();
                if (stripos($haystack, $filter->getSearchTerm()) === false) {
                    return false;
                }
            }
            return true;
        });

        $result = array_values($result);
        $sort = $filter->getSort();
        usort($result, function (Item $a, Item $b) use ($sort) {
            $byAvailability = (int)$b->isAvailable() <=> (int)$a->isAvailable();
            if ($byAvailability !== 0) {
                return $byAvailability;
            }
            if ($sort === CatalogFilter::SORT_CHEAPEST && $a->getPrice() !== $b->getPrice()) {
                return $a->getPrice() <=> $b->getPrice();
            }
            if ($sort === CatalogFilter::SORT_PRICIEST && $a->getPrice() !== $b->getPrice()) {
                return $b->getPrice() <=> $a->getPrice();
            }
            return strcmp((string)$b->getCreatedAt(), (string)$a->getCreatedAt());
        });
        return $result;
    }

    public function findBySeller(int $sellerId): array {
        return array_values(array_filter(
            $this->items,
            fn(Item $i) => $i->getSellerId() === $sellerId && $i->getStatus() !== Item::STATUS_DELETED
        ));
    }

    public function findActiveBySeller(int $sellerId): array {
        return array_values(array_filter(
            $this->items,
            fn(Item $i) => $i->getSellerId() === $sellerId && $i->isPubliclyListed()
        ));
    }

    public function save(Item $item): int {
        $id = $item->getId();
        if ($id === null) {
            $id = $this->nextId;
            $item = $this->withId($item, $id);
        }
        $this->items[$id] = $item;
        $this->nextId = max($this->nextId, $id + 1);
        return $id;
    }

    public function softDelete(int $id, int $sellerId): bool {
        $item = $this->items[$id] ?? null;
        if ($item === null || !$item->isOwnedBy($sellerId)) {
            return false;
        }
        $this->items[$id] = $item->withStatus(Item::STATUS_DELETED);
        return true;
    }

    /** Menyalin item dengan id baru memakai konstruktor kelas konkretnya. */
    private function withId(Item $item, int $id): Item {
        $class = get_class($item);
        return new $class(
            $id, $item->getSellerId(), $item->getCategory(), $item->getTitle(), $item->getDescription(),
            $item->getPrice(), $item->getStatus(), $item->getLocationInfo(), $item->getImageUrl(),
            $item->getRejectionReason(), $item->getCreatedAt(), $item->getSeller()
        );
    }
}

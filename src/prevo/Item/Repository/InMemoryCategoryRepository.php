<?php
// Stub CategoryRepository untuk pengujian.

class InMemoryCategoryRepository implements CategoryRepository {
    /** @var array<int,Category> */
    private array $categories = [];

    /** @param Category[] $categories */
    public function __construct(array $categories = []) {
        foreach ($categories as $category) {
            $this->categories[$category->getId()] = $category;
        }
    }

    public function findAllWithActiveCount(): array {
        $list = array_values($this->categories);
        usort($list, fn(Category $a, Category $b) => strcmp($a->getName(), $b->getName()));
        return $list;
    }

    public function findById(int $id): ?Category {
        return $this->categories[$id] ?? null;
    }
}

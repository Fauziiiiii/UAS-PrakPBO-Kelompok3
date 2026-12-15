<?php
// Entitas kategori barang. Hanya menyimpan data, tanpa query.

class Category {
    public function __construct(
        private int $id,
        private string $name,
        private ?string $description = null,
        private ?string $icon = null,
        private int $activeCount = 0
    ) {
    }

    public function getId(): int { return $this->id; }
    public function getName(): string { return $this->name; }
    public function getDescription(): ?string { return $this->description; }
    public function getIcon(): ?string { return $this->icon; }

    /** Jumlah barang berstatus 'tersedia' pada kategori ini. */
    public function getActiveCount(): int { return $this->activeCount; }
}

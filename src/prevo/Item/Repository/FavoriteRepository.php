<?php
// Kontrak akses data favorit (bookmark) barang.

interface FavoriteRepository {
    public function isFavorited(int $userId, int $itemId): bool;

    public function add(int $userId, int $itemId): void;

    public function remove(int $userId, int $itemId): void;

    /** @return Item[] barang favorit pengguna, terbaru dulu. */
    public function findItemsFavoritedBy(int $userId): array;
}

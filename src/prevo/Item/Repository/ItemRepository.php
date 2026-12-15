<?php
// Kontrak akses data barang. Service hanya bergantung pada interface ini (DIP).

interface ItemRepository {
    /** Barang yang belum dihapus, lengkap dengan kategori dan data penjual. */
    public function findById(int $id): ?Item;

    /** @return Item[] barang berstatus tersedia/booking sesuai filter. */
    public function findCatalog(CatalogFilter $filter): array;

    /** @return Item[] seluruh listing milik penjual (kecuali yang dihapus). */
    public function findBySeller(int $sellerId): array;

    /** @return Item[] listing tersedia/booking milik penjual, lengkap dengan data penjual. */
    public function findActiveBySeller(int $sellerId): array;

    /**
     * Menyimpan barang: INSERT jika id null, UPDATE jika sudah punya id.
     * @return int id barang
     * @throws ItemPersistenceException
     */
    public function save(Item $item): int;

    /** Soft delete: status menjadi 'dihapus'. */
    public function softDelete(int $id, int $sellerId): bool;
}

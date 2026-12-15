<?php
// Kontrak akses data kategori barang.

interface CategoryRepository {
    /** @return Category[] diurutkan menurut nama, lengkap dengan jumlah barang tersedia. */
    public function findAllWithActiveCount(): array;

    public function findById(int $id): ?Category;
}

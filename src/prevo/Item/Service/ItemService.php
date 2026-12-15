<?php
// ============================================================
//  PREVO - Service Pengelolaan & Katalog Barang
//  Berisi logika bisnis barang saja. Semua akses data dan penyimpanan
//  file diterima lewat constructor dalam bentuk interface (DIP),
//  sehingga tidak ada SQL di class ini.
// ============================================================

class ItemService {
    public function __construct(
        private ItemRepository $items,
        private CategoryRepository $categories,
        private CodLocationRepository $locations,
        private ItemPhotoStorage $photos,
        private ItemFactory $factory
    ) {
    }

    // ---------- Katalog & detail ----------

    /** @return Item[] */
    public function getCatalogItems(array $filters = []): array {
        return $this->items->findCatalog(CatalogFilter::fromArray($filters, $this->factory));
    }

    public function getItemDetail(int $itemId): ?Item {
        return $this->items->findById($itemId);
    }

    /** @return Item[] */
    public function getSellerItems(int $sellerId): array {
        return $this->items->findBySeller($sellerId);
    }

    /** @return Item[] */
    public function getActiveItemsBySeller(int $sellerId): array {
        return $this->items->findActiveBySeller($sellerId);
    }

    // ---------- Data pendukung form & filter ----------

    /** @return Category[] */
    public function getCategories(): array {
        return $this->categories->findAllWithActiveCount();
    }

    public function getActiveLocations(): array {
        return $this->locations->findActive();
    }

    /**
     * Pilihan kondisi untuk dropdown. Dibangun dari jenis Item yang terdaftar,
     * sehingga jenis baru otomatis muncul tanpa mengubah halaman.
     * @return Item[]
     */
    public function getConditionOptions(): array {
        return $this->factory->getConditionOptions();
    }

    // ---------- Tambah, ubah, hapus ----------

    public function createItem(int $sellerId, array $data, ?array $file = null): array {
        $input = $this->readInput($data);

        if (!$this->isComplete($input)) {
            return ['success' => false, 'error' => 'Mohon lengkapi seluruh informasi barang dengan benar.'];
        }
        if (!$this->factory->supports($input['condition'])) {
            return ['success' => false, 'error' => 'Kondisi barang tidak valid.'];
        }

        $category = $this->categories->findById($input['categoryId']);
        if ($category === null) {
            return ['success' => false, 'error' => 'Kategori barang tidak valid.'];
        }

        $imageUrl = null;
        if (!empty($file) && !empty($file['tmp_name'])) {
            $upload = $this->photos->store($file);
            if (!$upload['success']) {
                return ['success' => false, 'error' => $upload['error']];
            }
            $imageUrl = $upload['path'];
        }

        $item = $this->factory->createNew(
            $input['condition'], $sellerId, $category, $input['title'], $input['description'],
            $input['price'], $input['locationInfo'], $imageUrl
        );

        try {
            return ['success' => true, 'item_id' => $this->items->save($item)];
        } catch (ItemPersistenceException $e) {
            return ['success' => false, 'error' => 'Gagal menyimpan barang: ' . $e->getMessage()];
        }
    }

    public function updateItem(int $itemId, int $sellerId, array $data, ?array $file = null): array {
        $current = $this->items->findById($itemId);
        if ($current === null || !$current->isOwnedBy($sellerId)) {
            return ['success' => false, 'error' => 'Anda tidak memiliki hak akses untuk mengedit barang ini.'];
        }
        if (!$current->canBeEdited()) {
            return ['success' => false, 'error' => 'Saat ini barang tidak dapat diubah.'];
        }

        $input = $this->readInput($data);
        if (!$this->isComplete($input)) {
            return ['success' => false, 'error' => 'Mohon lengkapi seluruh kolom wajib.'];
        }
        if (!$this->factory->supports($input['condition'])) {
            return ['success' => false, 'error' => 'Kondisi barang tidak valid.'];
        }

        $category = $this->categories->findById($input['categoryId']);
        if ($category === null) {
            return ['success' => false, 'error' => 'Kategori barang tidak valid.'];
        }

        $imageUrl = $current->getImageUrl();
        if (!empty($file) && !empty($file['tmp_name'])) {
            $upload = $this->photos->store($file);
            if (!$upload['success']) {
                return ['success' => false, 'error' => $upload['error']];
            }
            $imageUrl = $upload['path'];
        }

        // Setiap perubahan mengembalikan barang ke antrean moderasi dan membersihkan alasan penolakan.
        $revised = $this->factory->createRevision(
            $current, $input['condition'], $category, $input['title'], $input['description'],
            $input['price'], $input['locationInfo'], $imageUrl
        );

        try {
            $this->items->save($revised);
            return ['success' => true, 'new_status' => $revised->getStatus()];
        } catch (ItemPersistenceException $e) {
            return ['success' => false, 'error' => 'Gagal memperbarui barang: ' . $e->getMessage()];
        }
    }

    public function deleteItem(int $itemId, int $sellerId): array {
        $current = $this->items->findById($itemId);
        if ($current === null || !$current->isOwnedBy($sellerId)) {
            return ['success' => false, 'error' => 'Anda tidak memiliki hak akses untuk menghapus barang ini.'];
        }
        if (!$current->canBeDeleted()) {
            return ['success' => false, 'error' => 'Barang yang sedang dalam proses booking tidak dapat dihapus. Batalkan booking terlebih dahulu.'];
        }

        try {
            $this->items->softDelete($itemId, $sellerId);
            return ['success' => true];
        } catch (ItemPersistenceException $e) {
            return ['success' => false, 'error' => 'Gagal menghapus barang: ' . $e->getMessage()];
        }
    }

    // ---------- Helper privat ----------

    private function readInput(array $data): array {
        return [
            'title'        => trim((string)($data['title'] ?? '')),
            'categoryId'   => (int)($data['category_id'] ?? 0),
            'price'        => (float)($data['price'] ?? 0),
            'condition'    => (string)($data['condition'] ?? ''),
            'description'  => trim((string)($data['description'] ?? '')),
            'locationInfo' => trim((string)($data['location_info'] ?? '')),
        ];
    }

    private function isComplete(array $input): bool {
        return !empty($input['title'])
            && !empty($input['categoryId'])
            && $input['price'] >= 0
            && !empty($input['condition'])
            && !empty($input['description']);
    }
}

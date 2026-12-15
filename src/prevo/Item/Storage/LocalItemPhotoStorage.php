<?php
// Menyimpan foto ke folder uploads/items memakai helper upload_item_photo().

class LocalItemPhotoStorage implements ItemPhotoStorage {
    public function store(array $file): array {
        return upload_item_photo($file);
    }
}

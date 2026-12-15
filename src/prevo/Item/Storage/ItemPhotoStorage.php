<?php
// Kontrak penyimpanan foto barang.

interface ItemPhotoStorage {
    /** @return array{success:bool,path?:string,error?:string} */
    public function store(array $file): array;
}

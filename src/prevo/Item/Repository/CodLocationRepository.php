<?php
// Kontrak akses master titik lokasi COD.

interface CodLocationRepository {
    /** @return array<int,array{id:int,name:string}> lokasi aktif, urut nama. */
    public function findActive(): array;
}

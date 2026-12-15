<?php
// Barang bekas dengan minus atau perlu servis.

class DamagedUsedItem extends Item {
    public const CONDITION_CODE = 'bekas_rusak';
    public const DISPLAY_ORDER  = 30;

    public function getConditionLabel(): string {
        return 'Bekas / Minus';
    }

    public function getFormLabel(): string {
        return 'Bekas / Minus (Perlu Servis)';
    }
}

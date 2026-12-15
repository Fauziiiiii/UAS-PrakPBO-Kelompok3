<?php
// Barang bekas yang masih berfungsi normal.

class GoodUsedItem extends Item {
    public const CONDITION_CODE = 'bekas_baik';
    public const DISPLAY_ORDER  = 20;

    public function getConditionLabel(): string {
        return 'Bekas Baik';
    }

    public function getFormLabel(): string {
        return 'Bekas Baik (Fungsi Normal)';
    }
}

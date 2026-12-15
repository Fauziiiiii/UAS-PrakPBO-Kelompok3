<?php
// Barang berkondisi baru (belum pernah dipakai).

class NewItem extends Item {
    public const CONDITION_CODE = 'baru';
    public const DISPLAY_ORDER  = 10;

    public function getConditionLabel(): string {
        return 'Baru';
    }

    public function getFormLabel(): string {
        return 'Baru (Belum Pernah Dipakai)';
    }
}

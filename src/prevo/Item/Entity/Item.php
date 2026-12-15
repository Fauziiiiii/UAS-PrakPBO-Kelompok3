<?php
// ============================================================
//  PREVO - Entitas Barang (abstract)
//  Class induk hierarki barang. Perilaku yang berbeda menurut
//  kondisi (kode, label tampilan, label form) dideklarasikan abstract
//  dan di-override oleh subclass di folder Types/.
//  Entitas ini TIDAK memuat query SQL.
// ============================================================

abstract class Item {
    public const STATUS_PENDING   = 'menunggu_persetujuan';
    public const STATUS_AVAILABLE = 'tersedia';
    public const STATUS_BOOKING   = 'booking';
    public const STATUS_SOLD      = 'terjual';
    public const STATUS_REJECTED  = 'ditolak';
    public const STATUS_DELETED   = 'dihapus';

    /** Kode kondisi sesuai enum item_condition di database. Wajib diisi subclass. */
    public const CONDITION_CODE = '';

    /** Urutan tampil pada dropdown. Subclass boleh mengubahnya. */
    public const DISPLAY_ORDER = 0;

    public function __construct(
        private ?int $id,
        private int $sellerId,
        private Category $category,
        private string $title,
        private string $description,
        private float $price,
        private string $status,
        private ?string $locationInfo = null,
        private ?string $imageUrl = null,
        private ?string $rejectionReason = null,
        private ?string $createdAt = null,
        private ?SellerInfo $seller = null
    ) {
    }

    // ---------- Perilaku yang berbeda per kondisi (polimorfisme) ----------

    /** Label singkat kondisi untuk badge dan dropdown edit. */
    abstract public function getConditionLabel(): string;

    /** Label panjang kondisi untuk dropdown form pasang iklan. */
    abstract public function getFormLabel(): string;

    /** Kode kondisi yang disimpan ke database. */
    public function getConditionCode(): string {
        return static::CONDITION_CODE;
    }

    // ---------- Getter ----------

    public function getId(): ?int { return $this->id; }
    public function getSellerId(): int { return $this->sellerId; }
    public function getCategory(): Category { return $this->category; }
    public function getTitle(): string { return $this->title; }
    public function getDescription(): string { return $this->description; }
    public function getPrice(): float { return $this->price; }
    public function getStatus(): string { return $this->status; }
    public function getLocationInfo(): ?string { return $this->locationInfo; }
    public function getImageUrl(): ?string { return $this->imageUrl; }
    public function getRejectionReason(): ?string { return $this->rejectionReason; }
    public function getCreatedAt(): ?string { return $this->createdAt; }
    public function getSeller(): ?SellerInfo { return $this->seller; }

    // ---------- Aturan domain barang ----------

    public function isOwnedBy(int $userId): bool {
        return $this->sellerId === $userId;
    }

    public function isAvailable(): bool { return $this->status === self::STATUS_AVAILABLE; }
    public function isBooked(): bool { return $this->status === self::STATUS_BOOKING; }
    public function isSold(): bool { return $this->status === self::STATUS_SOLD; }
    public function isRejected(): bool { return $this->status === self::STATUS_REJECTED; }
    public function isPendingReview(): bool { return $this->status === self::STATUS_PENDING; }

    /** Barang tampil di katalog publik hanya saat tersedia atau sedang dibooking. */
    public function isPubliclyListed(): bool {
        return $this->isAvailable() || $this->isBooked();
    }

    /** Barang yang sudah terjual, dihapus, atau sedang dibooking tidak boleh diubah. */
    public function canBeEdited(): bool {
        return !in_array($this->status, [self::STATUS_SOLD, self::STATUS_DELETED, self::STATUS_BOOKING], true);
    }

    /** Barang yang sedang dibooking tidak boleh dihapus. */
    public function canBeDeleted(): bool {
        return $this->status !== self::STATUS_BOOKING;
    }

    /** Salinan barang dengan status baru (entitas diperlakukan immutable). */
    public function withStatus(string $status): static {
        $copy = clone $this;
        $copy->status = $status;
        return $copy;
    }
}

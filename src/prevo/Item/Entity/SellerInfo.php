<?php
// Value object: ringkasan data penjual yang tampil bersama barang.

class SellerInfo {
    public function __construct(
        private int $id,
        private string $name,
        private ?string $nim = null,
        private ?string $jurusan = null,
        private ?string $prodi = null,
        private ?string $whatsapp = null,
        private ?string $instagram = null,
        private ?string $telegram = null,
        private float $avgRating = 0.0,
        private int $totalReviews = 0
    ) {
    }

    public function getId(): int { return $this->id; }
    public function getName(): string { return $this->name; }
    public function getNim(): ?string { return $this->nim; }
    public function getJurusan(): ?string { return $this->jurusan; }
    public function getProdi(): ?string { return $this->prodi; }
    public function getWhatsapp(): ?string { return $this->whatsapp; }
    public function getInstagram(): ?string { return $this->instagram; }
    public function getTelegram(): ?string { return $this->telegram; }
    public function getAvgRating(): float { return $this->avgRating; }
    public function getTotalReviews(): int { return $this->totalReviews; }

    public function getFirstName(): string {
        return explode(' ', trim($this->name))[0];
    }

    public function getInitial(): string {
        return strtoupper(substr($this->name, 0, 1));
    }

    public function hasReviews(): bool {
        return $this->totalReviews > 0;
    }
}

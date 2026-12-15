<?php
// ============================================================
//  PREVO - Composition root modul Barang
//  Satu-satunya tempat yang memilih implementasi konkret
//  (PostgreSQL, penyimpanan lokal) lalu menyuntikkannya ke service.
//  Halaman cukup memanggil ItemModule::itemService() dst.
// ============================================================

final class ItemModule {
    private static ?ItemFactory $factory = null;
    private static ?ItemService $itemService = null;
    private static ?ItemInteractionService $interactionService = null;

    public static function factory(): ItemFactory {
        if (self::$factory === null) {
            self::$factory = ItemFactory::discover(__DIR__ . '/Types');
        }
        return self::$factory;
    }

    public static function itemService(): ItemService {
        if (self::$itemService === null) {
            $db = get_db();
            self::$itemService = new ItemService(
                new PostgresItemRepository($db, self::factory()),
                new PostgresCategoryRepository($db),
                new PostgresCodLocationRepository($db),
                new LocalItemPhotoStorage(),
                self::factory()
            );
        }
        return self::$itemService;
    }

    public static function interactionService(): ItemInteractionService {
        if (self::$interactionService === null) {
            $db = get_db();
            self::$interactionService = new ItemInteractionService(
                new PostgresFavoriteRepository($db, self::factory()),
                new PostgresItemReportRepository($db),
                new PostgresBuyerBookingLookup($db)
            );
        }
        return self::$interactionService;
    }
}

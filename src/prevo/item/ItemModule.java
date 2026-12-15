package prevo.item;

import java.nio.file.Path;
import prevo.item.cli.SampleDataSeeder;
import prevo.item.entity.ItemFactory;
import prevo.item.repository.InMemoryBuyerBookingLookup;
import prevo.item.repository.InMemoryCategoryRepository;
import prevo.item.repository.InMemoryCodLocationRepository;
import prevo.item.repository.InMemoryFavoriteRepository;
import prevo.item.repository.InMemoryItemReportRepository;
import prevo.item.repository.InMemoryItemRepository;
import prevo.item.service.ItemInteractionService;
import prevo.item.service.ItemService;
import prevo.item.storage.LocalItemPhotoStorage;

/**
 * Composition root modul Barang.
 * Satu-satunya tempat yang memilih implementasi konkret lalu menyuntikkannya
 * ke ItemService dan ItemInteractionService lewat constructor (DIP).
 */
public final class ItemModule {
    private final ItemFactory factory;
    private final InMemoryItemRepository itemRepository;
    private final InMemoryCategoryRepository categoryRepository;
    private final InMemoryCodLocationRepository codLocationRepository;
    private final InMemoryFavoriteRepository favoriteRepository;
    private final InMemoryItemReportRepository reportRepository;
    private final InMemoryBuyerBookingLookup bookingLookup;
    private final ItemService itemService;
    private final ItemInteractionService interactionService;

    private ItemModule() {
        this.factory = ItemFactory.discover("prevo.item.types");
        this.itemRepository = new InMemoryItemRepository();
        this.categoryRepository = new InMemoryCategoryRepository(
            SampleDataSeeder.defaultCategories(),
            itemRepository::findAllNonDeleted
        );
        this.codLocationRepository = new InMemoryCodLocationRepository(
            SampleDataSeeder.defaultCodLocations()
        );
        this.favoriteRepository = new InMemoryFavoriteRepository(itemRepository);
        this.reportRepository = new InMemoryItemReportRepository();
        this.bookingLookup = new InMemoryBuyerBookingLookup();

        SampleDataSeeder.seedItems(factory, categoryRepository, itemRepository, favoriteRepository, bookingLookup);

        this.itemService = new ItemService(
            itemRepository,
            categoryRepository,
            codLocationRepository,
            new LocalItemPhotoStorage(Path.of("uploads", "items")),
            factory
        );
        this.interactionService = new ItemInteractionService(
            favoriteRepository,
            reportRepository,
            bookingLookup
        );
    }

    public static ItemModule createDefault() {
        return new ItemModule();
    }

    public ItemFactory getFactory() { return factory; }
    public ItemService getItemService() { return itemService; }
    public ItemInteractionService getInteractionService() { return interactionService; }
    public InMemoryItemRepository getItemRepository() { return itemRepository; }
    public InMemoryItemReportRepository getReportRepository() { return reportRepository; }
}

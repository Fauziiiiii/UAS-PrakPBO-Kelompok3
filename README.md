# PREVO - Modul Barang (Java OOP CLI)

Versi Java CLI untuk **Modul Barang** PREVO yang menerapkan seluruh prinsip OOP sesuai panduan proyek akhir PBO:
- **Enkapsulasi**: seluruh atribut `private`, diakses lewat constructor dan getter; `Item` bersifat immutable (`withStatus()`, `withRejectionReason()`, `withId()`, `withSeller()`).
- **Pewarisan & Polimorfisme**: `abstract class Item` (`src/prevo/item/entity/Item.java`) dengan 3 subclass di `src/prevo/item/types/` (`NewItem`, `GoodUsedItem`, `DamagedUsedItem`).
- **Interface & DIP**: `ItemRepository` (diimplementasikan oleh `InMemoryItemRepository` & `FileItemRepository`), `CategoryRepository`, `CodLocationRepository`, `ItemPhotoStorage`, `FavoriteRepository`, `ItemReportRepository`, dan `BuyerBookingLookup` disuntikkan lewat constructor oleh `ItemModule`.
- **SRP**: Entity (`entity/`, `types/`), Repository (`repository/`), Storage (`storage/`), Service (`service/`), dan tampilan CLI (`cli/`) dipisah.
- **OCP**: Menambah jenis kondisi baru cukup menambahkan satu subclass di `src/prevo/item/types/` — `ItemFactory.discover("prevo.item.types")` mendeteksinya otomatis tanpa mengubah `ItemService`, `ItemFactory`, repository, maupun `ItemCliApp`.

## Cara Menjalankan

### 1. Jalankan Aplikasi Java CLI
```bat
cd java-modul-barang
run.bat
```

### 2. Jalankan Unit Test (tanpa database)
```bat
cd java-modul-barang
run-test.bat
```

### 3. Demo OCP (Menambah Jenis `Rekondisi`)
1. Salin `docs/demo-ocp/RefurbishedItem.java` ke `src/prevo/item/types/RefurbishedItem.java`.
2. Jalankan kembali `run.bat` — jenis **Rekondisi** otomatis muncul di header, filter katalog, form pasang iklan, dan edit barang tanpa menyentuh file lain.

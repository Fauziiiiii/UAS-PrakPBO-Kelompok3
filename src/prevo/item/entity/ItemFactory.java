package prevo.item.entity;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ItemFactory: satu-satunya tempat yang memetakan kode kondisi -> subclass Item.
 * Jenis barang ditemukan otomatis dari package prevo.item.types, sehingga
 * menambah jenis baru cukup dengan menambah satu class turunan Item (OCP).
 */
public class ItemFactory {
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Map<String, Class<? extends Item>> classByCode = new LinkedHashMap<>();

    public ItemFactory(List<Class<? extends Item>> itemClasses) {
        List<Item> prototypes = new ArrayList<>();
        for (Class<? extends Item> cls : itemClasses) {
            validateAndCollect(cls, prototypes);
        }
        prototypes.sort(Comparator.comparingInt(Item::getDisplayOrder));
        for (Item proto : prototypes) {
            classByCode.put(proto.getConditionCode(), proto.getClass());
        }
    }

    /**
     * Memindai seluruh class konkret turunan Item pada package yang diberikan (mis. "prevo.item.types").
     */
    public static ItemFactory discover(String packageName) {
        String resourcePath = packageName.replace('.', '/');
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        URL url = loader.getResource(resourcePath);
        if (url == null) {
            throw new IllegalStateException("Package jenis barang tidak ditemukan: " + packageName);
        }

        List<Class<? extends Item>> discovered = new ArrayList<>();
        try {
            Path dir = Paths.get(url.toURI());
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.class")) {
                for (Path file : stream) {
                    String fileName = file.getFileName().toString();
                    if (fileName.contains("$")) {
                        continue;
                    }
                    String simpleName = fileName.substring(0, fileName.length() - ".class".length());
                    Class<?> rawClass = Class.forName(packageName + "." + simpleName);
                    if (Item.class.isAssignableFrom(rawClass) && !Modifier.isAbstract(rawClass.getModifiers())) {
                        @SuppressWarnings("unchecked")
                        Class<? extends Item> itemClass = (Class<? extends Item>) rawClass;
                        discovered.add(itemClass);
                    }
                }
            }
        } catch (URISyntaxException | IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Gagal memindai jenis barang di " + packageName + ": " + e.getMessage(), e);
        }

        return new ItemFactory(discovered);
    }

    private void validateAndCollect(Class<? extends Item> cls, List<Item> prototypes) {
        if (!Item.class.isAssignableFrom(cls) || Modifier.isAbstract(cls.getModifiers())) {
            throw new IllegalArgumentException(cls.getSimpleName() + " bukan subclass konkret dari Item.");
        }
        Item proto = instantiate(cls, null, 0, new Category(0, ""), "", "", 0.0, Item.STATUS_PENDING, null, null, null, null, null);
        String code = proto.getConditionCode();
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(cls.getSimpleName() + " belum mendefinisikan getConditionCode().");
        }
        prototypes.add(proto);
    }

    public boolean supports(String conditionCode) {
        return conditionCode != null && classByCode.containsKey(conditionCode);
    }

    public List<String> getConditionCodes() {
        return new ArrayList<>(classByCode.keySet());
    }

    /**
     * Contoh objek tiap jenis kondisi sesuai urutan tampil, untuk menu/dropdown CLI.
     */
    public List<Item> getConditionOptions() {
        List<Item> options = new ArrayList<>();
        Category dummy = new Category(0, "");
        for (Class<? extends Item> cls : classByCode.values()) {
            options.add(instantiate(cls, null, 0, dummy, "", "", 0.0, Item.STATUS_PENDING, null, null, null, null, null));
        }
        return options;
    }

    /** Membuat barang baru yang masuk antrean moderasi. */
    public Item createNew(
        String conditionCode,
        int sellerId,
        Category category,
        String title,
        String description,
        double price,
        String locationInfo,
        String imageUrl
    ) {
        String now = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        return instantiate(
            classFor(conditionCode), null, sellerId, category, title, description,
            price, Item.STATUS_PENDING, locationInfo, imageUrl, null, now, null
        );
    }

    /**
     * Membuat versi revisi barang yang sudah ada: id, penjual, dan waktu dibuat
     * dipertahankan; status kembali ke menunggu_persetujuan dan alasan penolakan dibersihkan.
     */
    public Item createRevision(
        Item current,
        String conditionCode,
        Category category,
        String title,
        String description,
        double price,
        String locationInfo,
        String imageUrl
    ) {
        return instantiate(
            classFor(conditionCode), current.getId(), current.getSellerId(), category, title,
            description, price, Item.STATUS_PENDING, locationInfo, imageUrl, null,
            current.getCreatedAt(), current.getSeller()
        );
    }

    /** Membangun objek Item dengan data lengkap (untuk data seed / persistence). */
    public Item createExisting(
        String conditionCode,
        Integer id,
        int sellerId,
        Category category,
        String title,
        String description,
        double price,
        String status,
        String locationInfo,
        String imageUrl,
        String rejectionReason,
        String createdAt,
        SellerInfo seller
    ) {
        return instantiate(
            classFor(conditionCode), id, sellerId, category, title, description,
            price, status, locationInfo, imageUrl, rejectionReason, createdAt, seller
        );
    }

    private Class<? extends Item> classFor(String conditionCode) {
        if (!supports(conditionCode)) {
            throw new IllegalArgumentException("Kondisi barang tidak dikenal: " + conditionCode);
        }
        return classByCode.get(conditionCode);
    }

    private Item instantiate(
        Class<? extends Item> cls,
        Integer id,
        int sellerId,
        Category category,
        String title,
        String description,
        double price,
        String status,
        String locationInfo,
        String imageUrl,
        String rejectionReason,
        String createdAt,
        SellerInfo seller
    ) {
        try {
            Constructor<? extends Item> ctor = cls.getDeclaredConstructor(
                Integer.class, int.class, Category.class, String.class, String.class,
                double.class, String.class, String.class, String.class,
                String.class, String.class, SellerInfo.class
            );
            return ctor.newInstance(
                id, sellerId, category, title, description, price, status,
                locationInfo, imageUrl, rejectionReason, createdAt, seller
            );
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Gagal menginstansiasi " + cls.getSimpleName() + ": " + e.getMessage(), e);
        }
    }
}

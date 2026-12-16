package prevo.item.entity;

/**
 * Entitas kategori barang. Hanya menyimpan data domain, tanpa query SQL.
 */
public class Category {
    private final int id;
    private final String name;
    private final String description;
    private final String icon;
    private final int activeCount;

    public Category(int id, String name) {
        this(id, name, null, null, 0);
    }

    public Category(int id, String name, String description, String icon, int activeCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.activeCount = activeCount;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getIcon() {
        return icon;
    }

    /** Jumlah barang berstatus 'tersedia' pada kategori ini. */
    public int getActiveCount() {
        return activeCount;
    }

    public Category withActiveCount(int newActiveCount) {
        return new Category(id, name, description, icon, newActiveCount);
    }
}

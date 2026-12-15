package prevo.item.entity;

import java.util.Set;

/**
 * Value object: kriteria pencarian katalog yang sudah tervalidasi.
 */
public class CatalogFilter {
    public static final String SORT_NEWEST   = "terbaru";
    public static final String SORT_CHEAPEST = "termurah";
    public static final String SORT_PRICIEST = "termahal";

    private static final Set<String> VALID_SORTS = Set.of(
        SORT_NEWEST, SORT_CHEAPEST, SORT_PRICIEST
    );

    private final Integer categoryId;
    private final String conditionCode;
    private final String searchTerm;
    private final String sort;

    public CatalogFilter(Integer categoryId, String conditionCode, String searchTerm, String sort) {
        this.categoryId = categoryId;
        this.conditionCode = conditionCode;
        this.searchTerm = searchTerm;
        this.sort = VALID_SORTS.contains(sort) ? sort : SORT_NEWEST;
    }

    /**
     * Membangun filter dari input pengguna. Nilai kondisi/sort yang tidak valid diabaikan.
     */
    public static CatalogFilter fromInput(Integer categoryId, String condition, String query, String sort, ItemFactory factory) {
        Integer validCategory = (categoryId != null && categoryId > 0) ? categoryId : null;
        String validCondition = (condition != null && !condition.isBlank() && factory.supports(condition.trim()))
            ? condition.trim()
            : null;
        String validQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        String validSort = (sort != null && VALID_SORTS.contains(sort.trim())) ? sort.trim() : SORT_NEWEST;
        return new CatalogFilter(validCategory, validCondition, validQuery, validSort);
    }

    public Integer getCategoryId() { return categoryId; }
    public String getConditionCode() { return conditionCode; }
    public String getSearchTerm() { return searchTerm; }
    public String getSort() { return sort; }
}

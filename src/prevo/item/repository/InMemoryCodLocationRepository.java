package prevo.item.repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi CodLocationRepository di memori.
 */
public class InMemoryCodLocationRepository implements CodLocationRepository {
    private final List<String> locations;

    public InMemoryCodLocationRepository(List<String> locations) {
        this.locations = new ArrayList<>(locations);
    }

    @Override
    public List<String> findActiveLocations() {
        return new ArrayList<>(locations);
    }
}

package prevo.item.repository;

import java.util.List;

/**
 * Kontrak akses daftar lokasi COD aktif di area kampus Polinema (DIP).
 */
public interface CodLocationRepository {
    List<String> findActiveLocations();
}

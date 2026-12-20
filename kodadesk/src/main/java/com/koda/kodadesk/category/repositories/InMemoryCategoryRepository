package com.koda.kodadesk.category.repositories;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.koda.kodadesk.category.models.Category;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Repository
public class InMemoryCategoryRepository implements CategoryRepository {
    private static final Logger log = LoggerFactory.getLogger(InMemoryCategoryRepository.class);
    private final ConcurrentNavigableMap<Long, Category> categories = new ConcurrentSkipListMap<>(
            Map.of(
                    1L,
                    new Category(1L, "Hardware",
                            "Kendala perangkat keras seperti laptop, monitor, keyboard, mouse, printer, atau scanner.",
                            LocalDateTime.now()),
                    2L,
                    new Category(2L, "Software",
                            "Error aplikasi kerja, instalasi software baru, bug sistem internal, atau pembaruan lisensi.",
                            LocalDateTime.now()),
                    3L,
                    new Category(3L, "Network",
                            "Gangguan koneksi internet, Wi-Fi kantor, VPN, LAN, atau akses server lokal.",
                            LocalDateTime.now()),
                    4L,
                    new Category(4L, "General Inquiry",
                            "Pertanyaan teknis umum, permintaan konsultasi IT, atau layanan lain di luar kategori teknis di atas.",
                            LocalDateTime.now()),
                    5L, new Category(5L, "category 5L", "desc 5L", LocalDateTime.now())));

    private final AtomicLong lastId = new AtomicLong(categories.lastKey());

    @PostConstruct
    void insertedSeedData() {
        log.info("Category repository initialized with {} categories", categories.size());
    }

    @PreDestroy
    public void shutdown() {
        log.info("Category repository shutting down");
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(categories.values());
    }

    @Override
    public Optional<Category> findById(long id) {
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public Category create(String name, String description) {
        Category category;

        do {
            long id = lastId.incrementAndGet();
            category = new Category(id, name, description, LocalDateTime.now());

        } while (!insertIfAbsent(category));

        return category;
    }

    @Override
    public Optional<Category> update(Category category) {
        Objects.requireNonNull(category, "Ticket is required");

        Category previous = categories.replace(category.id(), category);

        return previous == null
                ? Optional.empty()
                : Optional.of(category);
    }

    @Override
    public boolean insertIfAbsent(Category category) {
        Objects.requireNonNull(category, "category is required");

        boolean inserted = categories.putIfAbsent(category.id(), category) == null;

        if (inserted) {
            lastId.accumulateAndGet(category.id(), Math::max);
        }

        return inserted;
    }

    @Override
    public boolean deleteById(long id) {
        return categories.remove(id) != null;
    }

}

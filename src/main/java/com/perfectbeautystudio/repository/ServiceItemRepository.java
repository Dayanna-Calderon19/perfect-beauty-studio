package com.perfectbeautystudio.repository;

import com.perfectbeautystudio.model.ServiceCategory;
import com.perfectbeautystudio.model.ServiceItem;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ServiceItemRepository {
    private final Map<Long, ServiceItem> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public ServiceItem save(ServiceItem item) {
        if (item.getId() == null) {
            item.setId(idGenerator.getAndIncrement());
        }
        storage.put(item.getId(), item);
        return item;
    }

    public Optional<ServiceItem> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<ServiceItem> findAll() {
        return new ArrayList<>(storage.values());
    }

    public List<ServiceItem> findByCategory(ServiceCategory category) {
        return storage.values().stream()
                .filter(item -> item.getCategory() == category)
                .collect(Collectors.toList());
    }

    public List<ServiceItem> findByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return ids.stream()
                .map(storage::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public long count() {
        return storage.size();
    }
}

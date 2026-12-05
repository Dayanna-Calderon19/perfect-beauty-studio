package com.perfectbeautystudio.service;

import com.perfectbeautystudio.model.ServiceCategory;
import com.perfectbeautystudio.model.ServiceItem;
import com.perfectbeautystudio.repository.ServiceItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ServiceCatalogService {
    private final ServiceItemRepository repository;

    public ServiceCatalogService(ServiceItemRepository repository) {
        this.repository = repository;
    }

    public List<ServiceItem> getAllServices() {
        return repository.findAll();
    }

    public List<ServiceItem> getByCategory(ServiceCategory category) {
        return repository.findByCategory(category);
    }

    public List<ServiceItem> getFeatured() {
        return repository.findAll().stream()
                .filter(ServiceItem::isFeatured)
                .collect(Collectors.toList());
    }

    public Optional<ServiceItem> getById(Long id) {
        return repository.findById(id);
    }

    public List<ServiceItem> getByIds(List<Long> ids) {
        return repository.findByIds(ids);
    }

    public ServiceItem saveService(ServiceItem item) {
        return repository.save(item);
    }

    public Optional<ServiceItem> toggleActive(Long id) {
        Optional<ServiceItem> opt = repository.findById(id);
        if (opt.isPresent()) {
            ServiceItem item = opt.get();
            item.setActive(!item.isActive());
            repository.save(item);
            return Optional.of(item);
        }
        return Optional.empty();
    }
}

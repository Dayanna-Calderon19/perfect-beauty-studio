package com.perfectbeautystudio.model;

import java.math.BigDecimal;

public class ServiceItem {
    private Long id;
    private String name;
    private ServiceCategory category;
    private String description;
    private int durationMinutes;
    private BigDecimal price;
    private String imageUrl;
    private boolean active;
    private boolean featured;

    public ServiceItem() {
    }

    public ServiceItem(Long id, String name, ServiceCategory category, String description, int durationMinutes, BigDecimal price, String imageUrl, boolean active, boolean featured) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.imageUrl = imageUrl;
        this.active = active;
        this.featured = featured;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ServiceCategory getCategory() {
        return category;
    }

    public void setCategory(ServiceCategory category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getFormattedDuration() {
        if (durationMinutes < 60) {
            return durationMinutes + " min";
        } else if (durationMinutes % 60 == 0) {
            return (durationMinutes / 60) + " h";
        } else {
            int hours = durationMinutes / 60;
            int mins = durationMinutes % 60;
            return hours + " h " + mins + " min";
        }
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getFormattedPrice() {
        return "S/ " + price.setScale(2);
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }
}

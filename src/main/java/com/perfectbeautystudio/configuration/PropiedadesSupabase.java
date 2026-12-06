package com.perfectbeautystudio.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "supabase")
public class PropiedadesSupabase {

    private String url;
    private String anonKey;
    private String publishableKey;
    private String serviceRoleKey;
    private String storageBucket = "servicios";

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getAnonKey() {
        return anonKey;
    }

    public void setAnonKey(String anonKey) {
        this.anonKey = anonKey;
    }

    public String getPublishableKey() {
        return publishableKey;
    }

    public void setPublishableKey(String publishableKey) {
        this.publishableKey = publishableKey;
    }

    public String getServiceRoleKey() {
        return serviceRoleKey;
    }

    public void setServiceRoleKey(String serviceRoleKey) {
        this.serviceRoleKey = serviceRoleKey;
    }

    public String getStorageBucket() {
        return storageBucket;
    }

    public void setStorageBucket(String storageBucket) {
        this.storageBucket = storageBucket;
    }

    public String getClavePublica() {
        if (publishableKey != null && !publishableKey.isBlank()) {
            return publishableKey;
        }
        return anonKey;
    }

    public boolean tieneServiceRole() {
        return serviceRoleKey != null && !serviceRoleKey.isBlank();
    }
}

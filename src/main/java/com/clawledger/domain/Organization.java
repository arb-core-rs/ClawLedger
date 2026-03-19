package com.clawledger.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "organizations")
public class Organization extends AuditableEntity {
    @Column(nullable = false)
    private String type;
    @Column(nullable = false)
    private String name;
    @Column(unique = true)
    private String slug;
    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;
    @Column(nullable = false)
    private String status;
    @Column(name = "default_locale", nullable = false)
    private String defaultLocale = "zh-CN";
    @Column(name = "default_currency", nullable = false)
    private String defaultCurrency = "CNY";
    @Column(nullable = false)
    private String timezone = "Asia/Shanghai";

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public UUID getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(UUID ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDefaultLocale() { return defaultLocale; }
    public void setDefaultLocale(String defaultLocale) { this.defaultLocale = defaultLocale; }
    public String getDefaultCurrency() { return defaultCurrency; }
    public void setDefaultCurrency(String defaultCurrency) { this.defaultCurrency = defaultCurrency; }
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
}

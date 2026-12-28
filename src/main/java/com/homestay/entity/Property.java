package com.homestay.entity;

import com.homestay.enums.ActiveStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "properties")
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false, foreignKey = @ForeignKey(name = "fk_properties_branch_id"))
    private Branch branch;

    @Column(name = "name", columnDefinition = "text")
    private String name;

    @Column(name = "slug", unique = true, columnDefinition = "text")
    private String slug;

    @Column(name = "address", columnDefinition = "text")
    private String address;

    @Column(name = "latitude", columnDefinition = "numeric")
    private BigDecimal latitude;

    @Column(name = "longitude", columnDefinition = "numeric")
    private BigDecimal longitude;

    @Column(name = "timezone", columnDefinition = "text")
    private String timezone;

    @Column(name = "daily_check_in")
    private LocalTime dailyCheckIn;

    @Column(name = "daily_check_out")
    private LocalTime dailyCheckOut;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", columnDefinition = "text")
    private ActiveStatus status;

    public Long getId() {
        return id;
    }

    public Branch getBranch() {
        return branch;
    }

    public void setBranch(Branch branch) {
        this.branch = branch;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public LocalTime getDailyCheckIn() {
        return dailyCheckIn;
    }

    public void setDailyCheckIn(LocalTime dailyCheckIn) {
        this.dailyCheckIn = dailyCheckIn;
    }

    public LocalTime getDailyCheckOut() {
        return dailyCheckOut;
    }

    public void setDailyCheckOut(LocalTime dailyCheckOut) {
        this.dailyCheckOut = dailyCheckOut;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ActiveStatus getStatus() {
        return status;
    }

    public void setStatus(ActiveStatus status) {
        this.status = status;
    }
}

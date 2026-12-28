package com.homestay.entity;

import com.homestay.enums.RoomStatus;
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
import java.time.OffsetDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rooms_property_id"))
    private Property property;

    @Column(name = "room_code", columnDefinition = "text")
    private String roomCode;

    @Column(name = "name", columnDefinition = "text")
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "area", columnDefinition = "numeric")
    private BigDecimal area;

    @Column(name = "max_guests")
    private Integer maxGuests;

    @Column(name = "bed_count")
    private Integer bedCount;

    @Column(name = "price_daily", columnDefinition = "numeric")
    private BigDecimal priceDaily;

    @Column(name = "price_3_hours", columnDefinition = "numeric")
    private BigDecimal price3Hours;

    @Column(name = "allow_daily")
    private Boolean allowDaily;

    @Column(name = "allow_3_hours")
    private Boolean allow3Hours;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", columnDefinition = "text")
    private RoomStatus status;

    @Column(name = "is_featured")
    private Boolean isFeatured;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "price_extra_hour", columnDefinition = "numeric")
    private BigDecimal priceExtraHour;

    public Long getId() {
        return id;
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getArea() {
        return area;
    }

    public void setArea(BigDecimal area) {
        this.area = area;
    }

    public Integer getMaxGuests() {
        return maxGuests;
    }

    public void setMaxGuests(Integer maxGuests) {
        this.maxGuests = maxGuests;
    }

    public Integer getBedCount() {
        return bedCount;
    }

    public void setBedCount(Integer bedCount) {
        this.bedCount = bedCount;
    }

    public BigDecimal getPriceDaily() {
        return priceDaily;
    }

    public void setPriceDaily(BigDecimal priceDaily) {
        this.priceDaily = priceDaily;
    }

    public BigDecimal getPrice3Hours() {
        return price3Hours;
    }

    public void setPrice3Hours(BigDecimal price3Hours) {
        this.price3Hours = price3Hours;
    }

    public Boolean getAllowDaily() {
        return allowDaily;
    }

    public void setAllowDaily(Boolean allowDaily) {
        this.allowDaily = allowDaily;
    }

    public Boolean getAllow3Hours() {
        return allow3Hours;
    }

    public void setAllow3Hours(Boolean allow3Hours) {
        this.allow3Hours = allow3Hours;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public BigDecimal getPriceExtraHour() {
        return priceExtraHour;
    }

    public void setPriceExtraHour(BigDecimal priceExtraHour) {
        this.priceExtraHour = priceExtraHour;
    }
}

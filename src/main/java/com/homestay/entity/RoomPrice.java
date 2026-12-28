package com.homestay.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "room_prices")
public class RoomPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room_prices_room_id"))
    private Room room;

    @Column(name = "name", columnDefinition = "text")
    private String name;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "booking_start_date")
    private LocalDate bookingStartDate;

    @Column(name = "booking_end_date")
    private LocalDate bookingEndDate;

    @Column(name = "price_daily", columnDefinition = "numeric")
    private BigDecimal priceDaily;

    @Column(name = "price_3_hours", columnDefinition = "numeric")
    private BigDecimal price3Hours;

    @Column(name = "price_extra_hour", columnDefinition = "numeric")
    private BigDecimal priceExtraHour;

    @Column(name = "days_of_week", columnDefinition = "smallint[]")
    private Short[] daysOfWeek;

    @Column(name = "priority")
    private Integer priority;

    @Column(name = "is_active")
    private Boolean isActive;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private OffsetDateTime createdAt;

    public Long getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDate getBookingStartDate() {
        return bookingStartDate;
    }

    public void setBookingStartDate(LocalDate bookingStartDate) {
        this.bookingStartDate = bookingStartDate;
    }

    public LocalDate getBookingEndDate() {
        return bookingEndDate;
    }

    public void setBookingEndDate(LocalDate bookingEndDate) {
        this.bookingEndDate = bookingEndDate;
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

    public BigDecimal getPriceExtraHour() {
        return priceExtraHour;
    }

    public void setPriceExtraHour(BigDecimal priceExtraHour) {
        this.priceExtraHour = priceExtraHour;
    }

    public Short[] getDaysOfWeek() {
        return daysOfWeek;
    }

    public void setDaysOfWeek(Short[] daysOfWeek) {
        this.daysOfWeek = daysOfWeek;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}

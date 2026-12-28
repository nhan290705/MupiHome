package com.homestay.entity;

import com.homestay.enums.BookingStatus;
import com.homestay.enums.RentalType;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "booking_code", unique = true, columnDefinition = "text")
    private String bookingCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_bookings_user_id"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_bookings_room_id"))
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_id", foreignKey = @ForeignKey(name = "fk_bookings_promotion_id"))
    private Promotion promotion;

    @Enumerated(EnumType.STRING)
    @Column(name = "rental_type", columnDefinition = "text")
    private RentalType rentalType;

    @Column(name = "customer_name", columnDefinition = "text")
    private String customerName;

    @Column(name = "customer_phone", columnDefinition = "text")
    private String customerPhone;

    @Column(name = "customer_email", columnDefinition = "text")
    private String customerEmail;

    @Column(name = "guest_count")
    private Integer guestCount;

    @Column(name = "check_in")
    private OffsetDateTime checkIn;

    @Column(name = "check_out")
    private OffsetDateTime checkOut;

    @Column(name = "actual_check_in")
    private OffsetDateTime actualCheckIn;

    @Column(name = "actual_check_out")
    private OffsetDateTime actualCheckOut;

    @Column(name = "hold_expires_at")
    private OffsetDateTime holdExpiresAt;

    @Column(name = "original_price", columnDefinition = "numeric")
    private BigDecimal originalPrice;

    @Column(name = "discount_amount", columnDefinition = "numeric")
    private BigDecimal discountAmount;

    @Column(name = "total_amount", columnDefinition = "numeric")
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", columnDefinition = "text")
    private BookingStatus status;

    @Column(name = "note", columnDefinition = "text")
    private String note;

    @Column(name = "cancel_reason", columnDefinition = "text")
    private String cancelReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "extra_hours")
    private Integer extraHours;

    @Column(name = "extra_hour_price", columnDefinition = "numeric")
    private BigDecimal extraHourPrice;

    @Column(name = "extra_hour_amount", columnDefinition = "numeric")
    private BigDecimal extraHourAmount;

    @Column(name = "surcharge_amount", columnDefinition = "numeric")
    private BigDecimal surchargeAmount;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "price_details", columnDefinition = "jsonb")
    private String priceDetails;

    public Long getId() {
        return id;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public void setBookingCode(String bookingCode) {
        this.bookingCode = bookingCode;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public Promotion getPromotion() {
        return promotion;
    }

    public void setPromotion(Promotion promotion) {
        this.promotion = promotion;
    }

    public RentalType getRentalType() {
        return rentalType;
    }

    public void setRentalType(RentalType rentalType) {
        this.rentalType = rentalType;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public Integer getGuestCount() {
        return guestCount;
    }

    public void setGuestCount(Integer guestCount) {
        this.guestCount = guestCount;
    }

    public OffsetDateTime getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(OffsetDateTime checkIn) {
        this.checkIn = checkIn;
    }

    public OffsetDateTime getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(OffsetDateTime checkOut) {
        this.checkOut = checkOut;
    }

    public OffsetDateTime getActualCheckIn() {
        return actualCheckIn;
    }

    public void setActualCheckIn(OffsetDateTime actualCheckIn) {
        this.actualCheckIn = actualCheckIn;
    }

    public OffsetDateTime getActualCheckOut() {
        return actualCheckOut;
    }

    public void setActualCheckOut(OffsetDateTime actualCheckOut) {
        this.actualCheckOut = actualCheckOut;
    }

    public OffsetDateTime getHoldExpiresAt() {
        return holdExpiresAt;
    }

    public void setHoldExpiresAt(OffsetDateTime holdExpiresAt) {
        this.holdExpiresAt = holdExpiresAt;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Integer getExtraHours() {
        return extraHours;
    }

    public void setExtraHours(Integer extraHours) {
        this.extraHours = extraHours;
    }

    public BigDecimal getExtraHourPrice() {
        return extraHourPrice;
    }

    public void setExtraHourPrice(BigDecimal extraHourPrice) {
        this.extraHourPrice = extraHourPrice;
    }

    public BigDecimal getExtraHourAmount() {
        return extraHourAmount;
    }

    public void setExtraHourAmount(BigDecimal extraHourAmount) {
        this.extraHourAmount = extraHourAmount;
    }

    public BigDecimal getSurchargeAmount() {
        return surchargeAmount;
    }

    public void setSurchargeAmount(BigDecimal surchargeAmount) {
        this.surchargeAmount = surchargeAmount;
    }

    public String getPriceDetails() {
        return priceDetails;
    }

    public void setPriceDetails(String priceDetails) {
        this.priceDetails = priceDetails;
    }
}

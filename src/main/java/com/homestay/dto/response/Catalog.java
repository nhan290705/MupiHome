package com.homestay.dto.response;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

public final class Catalog {
    private Catalog() {}

    public record Branch(Long id, String slug, String name, String region) {}
    public record Amenity(Long id, String name, String iconUrl) {}
    public record Property(Long id, String slug, String name, String branchSlug, String address,
                           String description, BigDecimal latitude, BigDecimal longitude,
                           String timezone, LocalTime dailyCheckIn, LocalTime dailyCheckOut, String coverUrl) {}
    public record Room(Long id, String roomCode, String name, String propertySlug, String branchSlug,
                       String description, BigDecimal area, Integer maxGuests, Integer bedCount,
                       BigDecimal priceDaily, BigDecimal price3Hours, BigDecimal priceExtraHour,
                       Boolean allowDaily, Boolean allow3Hours, String coverUrl) {}
    public record PropertyDetail(Property property, List<String> images, List<Amenity> amenities) {}
    public record RoomDetail(Room room, List<String> images, List<Amenity> amenities) {}
}

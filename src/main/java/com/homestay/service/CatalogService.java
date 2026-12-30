package com.homestay.service;

import com.homestay.dto.response.Catalog.*;

import java.math.BigDecimal;
import java.util.List;

public interface CatalogService {
    List<Branch> branches();

    List<Amenity> amenities();

    List<Property> properties(String branch);

    PropertyDetail property(String slug);

    List<Room> rooms(String branch, String property, String code, BigDecimal min, BigDecimal max,
                            int limit, int offset);

    RoomDetail room(long id);
}

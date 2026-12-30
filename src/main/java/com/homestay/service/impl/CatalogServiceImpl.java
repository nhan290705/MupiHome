package com.homestay.service.impl;

import com.homestay.service.*;
import com.homestay.repository.*;

import com.homestay.dto.response.Catalog.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogServiceImpl implements CatalogService {
    private final AmenityRepository amenityRepository;
    private final BranchRepository branchRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyAmenityRepository propertyAmenityRepository;
    private final PropertyImageRepository propertyImageRepository;
    private final RoomRepository roomRepository;
    private final RoomAmenityRepository roomAmenityRepository;
    private final RoomImageRepository roomImageRepository;

    public CatalogServiceImpl(AmenityRepository amenityRepository,
            BranchRepository branchRepository,
            PropertyRepository propertyRepository,
            PropertyAmenityRepository propertyAmenityRepository,
            PropertyImageRepository propertyImageRepository,
            RoomRepository roomRepository,
            RoomAmenityRepository roomAmenityRepository,
            RoomImageRepository roomImageRepository) {
        this.amenityRepository = amenityRepository;
        this.branchRepository = branchRepository;
        this.propertyRepository = propertyRepository;
        this.propertyAmenityRepository = propertyAmenityRepository;
        this.propertyImageRepository = propertyImageRepository;
        this.roomRepository = roomRepository;
        this.roomAmenityRepository = roomAmenityRepository;
        this.roomImageRepository = roomImageRepository;

    }

    @Override
    public List<Branch> branches() {
        return branchRepository.branches();
    }

    @Override
    public List<Amenity> amenities() {
        return amenityRepository.amenities();
    }

    @Override
    public List<Property> properties(String branch) {
        return propertyRepository.properties(branch.strip());
    }

    @Override
    public PropertyDetail property(String slug) {
        Property p = propertyRepository.property(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy cơ sở"));
        return new PropertyDetail(p, propertyImageRepository.propertyImages(p.id()), propertyAmenityRepository.propertyAmenities(p.id()));
    }

    @Override
    public List<Room> rooms(String branch, String property, String code, BigDecimal min, BigDecimal max,
                            int limit, int offset) {
        if (min != null && max != null && min.compareTo(max) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giá tối thiểu vượt giá tối đa");
        }
        return roomRepository.rooms(branch.strip(), property.strip(), code.strip(), min, max, limit, offset);
    }

    @Override
    public RoomDetail room(long id) {
        Room r = roomRepository.room(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng"));
        return new RoomDetail(r, roomImageRepository.roomImages(id), roomAmenityRepository.roomAmenities(id));
    }
}

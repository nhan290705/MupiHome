package com.homestay.repository;
import com.homestay.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
public interface RoomLock extends org.springframework.data.repository.Repository<Room,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select r from Room r where r.id=:id")
 java.util.Optional<Room> acquire(long id);
}
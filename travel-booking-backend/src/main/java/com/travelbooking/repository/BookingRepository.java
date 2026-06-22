package com.travelbooking.repository;

import com.travelbooking.model.Booking;
import com.travelbooking.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByBookingDateDesc(Long userId);
    List<Booking> findByTravelId(Long travelId);
    long countByTravelId(Long travelId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.travel.id = :travelId AND (b.status IS NULL OR b.status <> :cancelledStatus)")
    long countActiveBookings(@Param("travelId") Long travelId, @Param("cancelledStatus") BookingStatus cancelledStatus);

    @Modifying
    @Query("DELETE FROM Booking b WHERE b.travel.id = :travelId")
    void deleteByTravelId(@Param("travelId") Long travelId);
}

package com.travelbooking.repository;

import com.travelbooking.model.PackageBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PackageBookingRepository extends JpaRepository<PackageBooking, Long> {
    List<PackageBooking> findByUserIdOrderByBookingDateDesc(Long userId);

    @Query("SELECT COUNT(pb) FROM PackageBooking pb WHERE pb.touristPackage.id = :packageId AND pb.status NOT IN ('CANCELLED', 'FAILED')")
    long countActiveBookings(@Param("packageId") Long packageId);
}

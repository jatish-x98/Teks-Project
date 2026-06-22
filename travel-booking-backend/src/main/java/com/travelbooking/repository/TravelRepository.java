package com.travelbooking.repository;

import com.travelbooking.model.ServiceType;
import com.travelbooking.model.Travel;
import com.travelbooking.model.TravelStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TravelRepository extends JpaRepository<Travel, Long> {

    @Query("""
            SELECT t FROM Travel t
            WHERE t.status = :status
              AND t.availableSeats > 0
              AND (:source IS NULL OR LOWER(t.source) LIKE LOWER(CONCAT('%', :source, '%')))
              AND (:destination IS NULL OR LOWER(t.destination) LIKE LOWER(CONCAT('%', :destination, '%')))
              AND (:serviceType IS NULL OR t.serviceType = :serviceType)
              AND ((:date IS NULL AND :endDate IS NULL)
                   OR (:date IS NOT NULL AND :endDate IS NULL AND t.travelDate = :date)
                   OR (:date IS NOT NULL AND :endDate IS NOT NULL AND t.travelDate BETWEEN :date AND :endDate))
            """)
    List<Travel> searchAvailableTravels(
            @Param("source") String source,
            @Param("destination") String destination,
            @Param("serviceType") ServiceType serviceType,
            @Param("date") LocalDate date,
            @Param("endDate") LocalDate endDate,
            @Param("status") TravelStatus status);
}

package com.travelbooking.controller;

import com.travelbooking.dto.BookingResponse;
import com.travelbooking.dto.PackageBookingResponse;
import com.travelbooking.dto.TouristPackageRequest;
import com.travelbooking.dto.TouristPackageResponse;
import com.travelbooking.dto.TravelRequest;
import com.travelbooking.model.Travel;
import com.travelbooking.service.BookingService;
import com.travelbooking.service.PackageBookingService;
import com.travelbooking.service.TouristPackageService;
import com.travelbooking.service.TravelService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final TravelService travelService;
    private final BookingService bookingService;
    private final TouristPackageService packageService;
    private final PackageBookingService packageBookingService;

    public AdminController(
            TravelService travelService,
            BookingService bookingService,
            TouristPackageService packageService,
            PackageBookingService packageBookingService) {
        this.travelService = travelService;
        this.bookingService = bookingService;
        this.packageService = packageService;
        this.packageBookingService = packageBookingService;
    }

    @GetMapping("/travels")
    public ResponseEntity<List<Travel>> getAllTravels() {
        return ResponseEntity.ok(travelService.getAllTravels());
    }

    @PostMapping("/travels")
    public ResponseEntity<Travel> createTravel(@Valid @RequestBody TravelRequest request) {
        return ResponseEntity.ok(travelService.createTravel(request));
    }

    @PutMapping("/travels/{id}")
    public ResponseEntity<Travel> updateTravel(
            @PathVariable Long id,
            @Valid @RequestBody TravelRequest request) {
        return ResponseEntity.ok(travelService.updateTravel(id, request));
    }

    @DeleteMapping("/travels/{id}")
    public ResponseEntity<Void> deleteTravel(@PathVariable Long id) {
        travelService.deleteTravel(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/travels/{id}/cancel")
    public ResponseEntity<Travel> cancelTravel(@PathVariable Long id) {
        return ResponseEntity.ok(travelService.cancelTravel(id));
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/packages")
    public ResponseEntity<List<TouristPackageResponse>> getAllPackages() {
        return ResponseEntity.ok(packageService.getAllPackages());
    }

    @PostMapping("/packages")
    public ResponseEntity<TouristPackageResponse> createPackage(
            @Valid @RequestBody TouristPackageRequest request) {
        return ResponseEntity.ok(packageService.createPackage(request));
    }

    @PutMapping("/packages/{id}")
    public ResponseEntity<TouristPackageResponse> updatePackage(
            @PathVariable Long id,
            @Valid @RequestBody TouristPackageRequest request) {
        return ResponseEntity.ok(packageService.updatePackage(id, request));
    }

    @PutMapping("/packages/{id}/approve")
    public ResponseEntity<TouristPackageResponse> approvePackage(@PathVariable Long id) {
        return ResponseEntity.ok(packageService.approvePackage(id));
    }

    @PutMapping("/packages/{id}/reject")
    public ResponseEntity<TouristPackageResponse> rejectPackage(@PathVariable Long id) {
        return ResponseEntity.ok(packageService.rejectPackage(id));
    }

    @DeleteMapping("/packages/{id}")
    public ResponseEntity<Void> deletePackage(@PathVariable Long id) {
        packageService.deletePackage(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/package-bookings")
    public ResponseEntity<List<PackageBookingResponse>> getAllPackageBookings() {
        return ResponseEntity.ok(packageBookingService.getAllBookings());
    }

    @DeleteMapping("/package-bookings/{id}")
    public ResponseEntity<Void> deletePackageBooking(@PathVariable Long id) {
        packageBookingService.deleteBooking(id);
        return ResponseEntity.noContent().build();
    }
}

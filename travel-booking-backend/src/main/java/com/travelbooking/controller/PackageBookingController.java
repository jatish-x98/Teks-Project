package com.travelbooking.controller;

import com.travelbooking.dto.PackageBookingRequest;
import com.travelbooking.dto.PackageBookingResponse;
import com.travelbooking.service.PackageBookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/package-bookings")
public class PackageBookingController {

    private final PackageBookingService packageBookingService;

    public PackageBookingController(PackageBookingService packageBookingService) {
        this.packageBookingService = packageBookingService;
    }

    @PostMapping
    public ResponseEntity<PackageBookingResponse> createBooking(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PackageBookingRequest request) {
        return ResponseEntity.ok(packageBookingService.createBooking(userDetails.getUsername(), request));
    }

    @GetMapping("/my")
    public ResponseEntity<List<PackageBookingResponse>> getMyBookings(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(packageBookingService.getUserBookings(userDetails.getUsername()));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<PackageBookingResponse> cancelBooking(@PathVariable Long id) {
        return ResponseEntity.ok(packageBookingService.cancelBooking(id));
    }
}

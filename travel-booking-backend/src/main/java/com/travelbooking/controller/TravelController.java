package com.travelbooking.controller;

import com.travelbooking.model.ServiceType;
import com.travelbooking.model.Travel;
import com.travelbooking.service.TravelService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/travels")
public class TravelController {

    private final TravelService travelService;

    public TravelController(TravelService travelService) {
        this.travelService = travelService;
    }

    @GetMapping
    public ResponseEntity<List<Travel>> getAvailableTravels(
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) ServiceType serviceType) {
        return ResponseEntity.ok(travelService.getAvailableTravels(source, destination, date, endDate, serviceType));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Travel> getTravel(@PathVariable Long id) {
        return ResponseEntity.ok(travelService.getTravelById(id));
    }
}

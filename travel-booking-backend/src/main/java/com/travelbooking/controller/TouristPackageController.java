package com.travelbooking.controller;

import com.travelbooking.dto.TouristPackageResponse;
import com.travelbooking.service.TouristPackageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/packages")
public class TouristPackageController {

    private final TouristPackageService packageService;

    public TouristPackageController(TouristPackageService packageService) {
        this.packageService = packageService;
    }

    @GetMapping
    public ResponseEntity<List<TouristPackageResponse>> getApprovedPackages() {
        return ResponseEntity.ok(packageService.getApprovedPackages());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TouristPackageResponse> getPackage(@PathVariable Long id) {
        return ResponseEntity.ok(packageService.getById(id));
    }
}
